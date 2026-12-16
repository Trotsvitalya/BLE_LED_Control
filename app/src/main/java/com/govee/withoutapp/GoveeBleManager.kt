package com.govee.withoutapp

import android.annotation.SuppressLint
import android.bluetooth.*
import android.bluetooth.le.*
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.ParcelUuid
import android.os.SystemClock
import java.util.ArrayDeque
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

data class GoveeDeviceItem(
    val address: String,
    val name: String,
    val rssi: Int,
    val device: BluetoothDevice,
    val sku: String?,
    val spec: GoveeModelSpec,
    val advEncrypted: Boolean = false,
    val support: DeviceSupport = DeviceSupport.forName(name)
)

@SuppressLint("MissingPermission")
class GoveeBleManager(
    private val context: Context,
    private val onLog: (String) -> Unit,
    private val onDevicesUpdated: (List<GoveeDeviceItem>) -> Unit,
    private val onCommandStatus: (String, Long, CommandStatus) -> Unit = { _, _, _ -> },
    private val onObservation: (String, GoveeObservation) -> Unit = { _, _ -> }
) {
    val diagnostics = BleDiagnostics()
    private val adapter: BluetoothAdapter? =
        (context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager).adapter
    private val scanner: BluetoothLeScanner? get() = adapter?.bluetoothLeScanner
    private val mainHandler = Handler(Looper.getMainLooper())
    private val foundMap = LinkedHashMap<String, GoveeDeviceItem>()
    private val lastDisconnectMs = ConcurrentHashMap<String, Long>()
    private val cachedEncryptedMap = ConcurrentHashMap<String, Boolean>()
    private var scanning = false
    private var closed = false
    private var scanGeneration = 0
    private var operationGeneration = 0
    private var activeAddress: String? = null
    private val authorized = mutableSetOf<String>()
    private var cancelActive: (() -> Unit)? = null

    fun isAuthorized(address: String): Boolean = address in authorized

    fun authorize(device: GoveeDeviceItem, allow: Boolean) {
        if (closed) return
        if (allow && foundMap[device.address]?.device == device.device && device.support.controllable) {
            authorized.add(device.address)
        } else {
            authorized.remove(device.address)
            queue.remove(device.address).forEach { onCommandStatus(it.device.address, it.id, CommandStatus.FAILED) }
            // Cancel the current session on revocation, then resume other selected devices.
            if (activeAddress == device.address) {
                ++operationGeneration
                cancelActive?.invoke()
                cancelActive = null
                busy = false
                processNext()
            }
        }
        onDevicesUpdated(foundMap.values.sortedByDescending { it.rssi })
    }

    private fun cancelPending() {
        queue.drain().forEach { onCommandStatus(it.device.address, it.id, CommandStatus.FAILED) }
    }

    fun pause() {
        stopScan()
        ++operationGeneration
        cancelPending()
        cancelActive?.invoke()
        cancelActive = null
        busy = false
        activeAddress = null
    }

    fun close() {
        if (closed) return
        closed = true
        ++operationGeneration
        stopScan()
        cancelPending()
        authorized.clear()
        cancelActive?.invoke()
        cancelActive = null
        mainHandler.removeCallbacksAndMessages(null)
    }

    private fun dispatchBle(action: () -> Unit) {
        mainHandler.post { if (!closed) bleOperation(action) }
    }

    private fun delayBle(action: () -> Unit, delay: Long) {
        mainHandler.postDelayed({ if (!closed) bleOperation(action) }, delay)
    }

    private inline fun bleOperation(action: () -> Unit) {
        try { action() }
        catch (_: SecurityException) {
            cancelPending()
            authorized.clear()
            ++operationGeneration
            cancelActive?.invoke()
            cancelActive = null
            busy = false
            onLog(context.getString(R.string.perm_required))
        }
    }

    private fun hasPermissions(): Boolean {
        val permissions = if (android.os.Build.VERSION.SDK_INT >= 31)
        listOf(android.Manifest.permission.BLUETOOTH_SCAN, android.Manifest.permission.BLUETOOTH_CONNECT)
        else listOf(android.Manifest.permission.ACCESS_FINE_LOCATION)
        return permissions.all { context.checkSelfPermission(it) == android.content.pm.PackageManager.PERMISSION_GRANTED }
    }

    private var nextCommandId = 0L
    private data class WriteJob(val device: GoveeDeviceItem, val packets: List<ByteArray>, val id: Long, val queryOnly: Boolean)
    private val queue = PendingCommands<WriteJob>()
    private var busy = false

    private val goveeSvcUuid = ParcelUuid.fromString(GoveePackets.GOVEE_SERVICE_UUID)

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            dispatchBle {
                if (closed || !scanning || !hasPermissions()) return@dispatchBle
                val dev = result.device ?: return@dispatchBle
                val name = result.scanRecord?.deviceName ?: ""
                val low = name.lowercase()
                var hasGoveeMfg = false
                var advEncrypted = false
                result.scanRecord?.manufacturerSpecificData?.let { arr ->
                    for (i in 0 until arr.size()) {
                        val id = arr.keyAt(i)
                        if ((id shr 8) == 0x88) {
                            hasGoveeMfg = true
                            if (GoveeEncryptionPolicy.isEncryptedManufacturerId(id)) advEncrypted = true
                        }
                    }
                }

                val advUuids = result.scanRecord?.serviceUuids.orEmpty()
                val hasKnownUuid = advUuids.any { it == goveeSvcUuid || it.uuid == UUID.fromString(GoveePackets.FFE0_SERVICE_UUID) }

                val nameMatch = listOf(
                "govee", "ihoment", "minger", "gbk_", "h70", "h61", "h60", "h1a",
                "b708", "r14", "r16", "r17", "r2a", "r61", "r68", "r70",
                "bj_led", "mohuan",
                "elk-", "elk~", "elk_", "melk", "elbu", "led light strip",
                "shy-lampl", "byc-", "cs-fanled", "helk", "glx-", "mhrs-",
                "sxy-", "yd-bledw", "oy-rgbw", "el#", "jackyled",
                "ks03", "bledom", "hilight", "duoco", "lotus",
                "hx6-", "hcw-", "jsy-bt5v", "azumi", "merkury", "thunderobot", "led constellation",
                "triones", "ledblue", "ledble", "dream~", "qhm-", "lednet", "happylighting",
                "zengge", "surplife", "magichue", "led_dmx", "dmx-", "idl-", "isp-", "ideal",
                "sp110e", "sp105e", "sp107e", "sp108e",
                "sp611e", "sp601e", "sp602e", "sp608e", "sp617e", "sp620e", "sp630e", "sp511e", "sp621e", "banlanx",
                "playbulb", "mipow"
                ).any { low.contains(it) }

                if (!hasGoveeMfg && !hasKnownUuid && !nameMatch) return@dispatchBle

                val sku = GoveeDeviceCatalog.extractSku(name)
                val spec = GoveeDeviceCatalog.specFor(name)
                val isEnc = advEncrypted
                    || (foundMap[dev.address]?.advEncrypted == true)
                    || (cachedEncryptedMap[dev.address] == true)
                val item = GoveeDeviceItem(
                address = dev.address,
                name = name.ifEmpty { context.getString(R.string.unknown_device) },
                rssi = result.rssi,
                device = dev,
                sku = sku,
                spec = spec,
                advEncrypted = isEnc
                )
                if (foundMap.size >= 256 && dev.address !in foundMap) return@dispatchBle
                if (advEncrypted) cachedEncryptedMap[dev.address] = true
                val previous = foundMap[dev.address]
                if (previous != null && (previous.sku != item.sku || previous.spec != item.spec || previous.advEncrypted != item.advEncrypted))
                    authorized.remove(dev.address)
                foundMap[dev.address] = item
                dispatchBle {
                    onDevicesUpdated(foundMap.values.sortedByDescending { it.rssi })
                }

            }
        }
        override fun onScanFailed(errorCode: Int) {
            dispatchBle {
                scanning = false
                onLog(context.getString(R.string.scan_failed, errorCode))
            }
        }
    }

    fun startScan(durationMs: Long = 6000L) {
        bleOperation {
            if (closed || busy) return
            if (!hasPermissions()) { onLog(context.getString(R.string.perm_required)); return }
            val sc = scanner
            if (sc == null || adapter?.isEnabled != true) {
                onLog(context.getString(R.string.enable_bt))
                return
            }
            if (scanning) return
            foundMap.entries.removeAll { it.key !in authorized }
            cachedEncryptedMap.keys.retainAll(foundMap.keys)
            lastDisconnectMs.keys.retainAll(foundMap.keys)
            onDevicesUpdated(foundMap.values.sortedByDescending { it.rssi })
            scanning = true
            onLog(context.getString(R.string.scanning_start, (durationMs / 1000).toInt()))
            val generation = ++scanGeneration
            try { sc.startScan(scanCallback) }
            catch (_: SecurityException) { scanning = false; onLog(context.getString(R.string.perm_required)); return }
            catch (_: IllegalStateException) { scanning = false; onLog(context.getString(R.string.enable_bt)); return }
            delayBle({ if (scanGeneration == generation) stopScan() }, durationMs.coerceIn(1000, 30000))

        }
    }

    fun stopScan() {
        ++scanGeneration
        if (!scanning) return
        scanning = false
        try {
            scanner?.stopScan(scanCallback)
        } catch (_: SecurityException) { onLog(context.getString(R.string.perm_required)) }
        catch (_: IllegalStateException) { onLog(context.getString(R.string.enable_bt)) }
        onLog(context.getString(R.string.scanning_done, foundMap.size))
    }

    fun refreshState(device: GoveeDeviceItem) = enqueuePackets(device, emptyList(), "readback", queryOnly = true)

    fun enqueuePackets(device: GoveeDeviceItem, packets: List<ByteArray>, coalesceKey: String? = null, queryOnly: Boolean = false) {
        if (closed || (packets.isEmpty() && !queryOnly)) return
        if (queryOnly && Capability.READBACK !in device.support.capabilities) return
        diagnostics.record(device.address, "requested", device.spec.scheme)
        if (!isAuthorized(device.address) || !device.support.controllable) {
            onLog(context.getString(R.string.select_device_first)); return
        }
        if (packets.size > 64 || packets.any { it.isEmpty() || it.size > 20 }) {
            onLog(context.getString(R.string.invalid_packet)); return
        }
        val job = WriteJob(device, packets.map { it.copyOf() }, ++nextCommandId, queryOnly)
        onCommandStatus(device.address, job.id, CommandStatus.REQUESTED)
        if (!queue.offer(device.address, coalesceKey, job)) {
            onCommandStatus(device.address, job.id, CommandStatus.FAILED)
            onLog(context.getString(R.string.queue_full)); return
        }
        onCommandStatus(device.address, job.id, CommandStatus.PENDING)
        diagnostics.record(device.address, "pending")
        processNext()
    }

    private fun processNext() {
        if (closed || busy) return
        val job = queue.poll() ?: run { activeAddress = null; return }
        activeAddress = job.device.address
        val generation = ++operationGeneration
        busy = true
        val minGapMs = 1150L
        val lastDisc = lastDisconnectMs[job.device.address] ?: 0L
        val elapsed = SystemClock.elapsedRealtime() - lastDisc
        val gapDelay = if (lastDisc > 0L && elapsed < minGapMs) (minGapMs - elapsed) else 0L

        if (scanning) {
            stopScan()
            delayBle({ connectAndSend(job, 1, generation) }, maxOf(180L, gapDelay))
        } else if (gapDelay > 0L) {
            delayBle({ connectAndSend(job, 1, generation) }, gapDelay)
        } else {
            connectAndSend(job, 1, generation)
        }
    }

    private fun connectAndSend(job: WriteJob, attempt: Int, generation: Int) {
        bleOperation {
            if (generation != operationGeneration) return
            if (closed || !isAuthorized(job.device.address)) { busy = false; processNext(); return }
            if (!hasPermissions()) {
                onCommandStatus(job.device.address, job.id, CommandStatus.FAILED)
                cancelPending(); authorized.clear(); busy = false
                onLog(context.getString(R.string.perm_required)); return
            }
            if (adapter?.isEnabled != true) {
                onCommandStatus(job.device.address, job.id, CommandStatus.FAILED)
                cancelPending(); busy = false; onLog(context.getString(R.string.enable_bt)); return
            }
            diagnostics.record(job.device.address, if (attempt == 1) "connect" else "retry", "attempt=$attempt; model=${job.device.sku}; protocol=${job.device.spec.scheme}; rssi=${job.device.rssi}; mtu=unqueried; defaultMtu=23; capabilities=${job.device.support.capabilities.joinToString(",")}; compatibility=${job.device.support.status}")
            val label = if (attempt == 1) "" else context.getString(R.string.attempt_fmt, attempt)
            onLog(context.getString(R.string.connecting_fmt, job.device.name, label))

            val remote = job.device.device

            var done = false
            val writeGate = GattWriteGate()
            var cleanup: () -> Unit = {}
            var activeGatt: BluetoothGatt? = null
            val timeoutRunnable = Runnable {
                if (!done) {
                    done = true
                    diagnostics.record(job.device.address, "timeout")
                    cleanup()
                    cancelActive = null
                    try { activeGatt?.disconnect() } catch (_: SecurityException) { onLog(context.getString(R.string.perm_required)) }
                    try { activeGatt?.close() } catch (_: SecurityException) { onLog(context.getString(R.string.perm_required)) }
                    lastDisconnectMs[job.device.address] = SystemClock.elapsedRealtime()
                    if (writeGate.retryAllowed(attempt)) {
                        onLog(context.getString(R.string.timeout_retry, job.device.name))
                        delayBle({ connectAndSend(job, attempt + 1, generation) }, BleRetryPolicy.delayMs(attempt))
                    } else {
                        onCommandStatus(job.device.address, job.id, CommandStatus.FAILED)
                        onLog(context.getString(R.string.timeout_failed, job.device.name))
                        busy = false
                        delayBle({ processNext() }, 250)
                    }
                }
            }
            mainHandler.postDelayed(timeoutRunnable, 15000)

            val transport = if (attempt >= 3) BluetoothDevice.TRANSPORT_AUTO else BluetoothDevice.TRANSPORT_LE
            cancelActive = {
                done = true
                onCommandStatus(job.device.address, job.id, CommandStatus.FAILED)
                cleanup()
                mainHandler.removeCallbacks(timeoutRunnable)
                try { activeGatt?.disconnect(); activeGatt?.close() }
                catch (_: SecurityException) { onLog(context.getString(R.string.perm_required)) }
                lastDisconnectMs[job.device.address] = SystemClock.elapsedRealtime()
            }
            try {
                activeGatt = remote.connectGatt(context, false, object : BluetoothGattCallback() {
                    private var pktIndex = 0
                    private var targetChar: BluetoothGattCharacteristic? = null
                    private var notifyChar: BluetoothGattCharacteristic? = null
                    private var isGoveeChannel = false
                    private var encrypted = false
                    private var bgcHandled = false
                    // 0 = setup, 3 = sending plaintext application frames
                    private var phase = 0

                    // Serialize GATT characteristic writes so e7 step2 never collides with step1 in-flight write
                    private val writeInFlight get() = writeGate.inFlight
                    private val readbackSession = ReadbackSession(job.device.sku)
                    private var writeStartedAt = 0L
                    private var sendScheduled = false
                    private var completionScheduled = false
                    private val rawWriteQueue = ArrayDeque<ByteArray>()

                    init { cleanup = { writeGate.close(); rawWriteQueue.clear() } }

                    private fun failProtocol(gatt: BluetoothGatt) {
                        onLog(context.getString(R.string.unsupported_protocol))
                        finishGatt(gatt)
                    }

                    private fun finishGatt(gatt: BluetoothGatt, retryStatus: Int? = null, completed: Boolean = false) {
                        if (done) return
                        done = true
                        writeGate.close()
                        cancelActive = null
                        mainHandler.removeCallbacks(timeoutRunnable)
                        rawWriteQueue.clear()
                        try { gatt.disconnect() } catch (_: SecurityException) { onLog(context.getString(R.string.perm_required)) }
                        try { gatt.close() } catch (_: SecurityException) { onLog(context.getString(R.string.perm_required)) }
                        lastDisconnectMs[job.device.address] = SystemClock.elapsedRealtime()
                        diagnostics.record(job.device.address, "disconnect", "status=$retryStatus")

                        val retryable = retryStatus != null && retryStatus in setOf(8, 19, 22, 62, 133, 147)
                        if (retryable && writeGate.retryAllowed(attempt)) {
                            onLog(context.getString(R.string.retry_status_fmt, job.device.name, retryStatus, attempt + 1))
                            delayBle({ connectAndSend(job, attempt + 1, generation) }, BleRetryPolicy.delayMs(attempt))
                        } else {
                            onCommandStatus(job.device.address, job.id, if (completed) CommandStatus.UNVERIFIED else CommandStatus.FAILED)
                            busy = false
                            delayBle({ processNext() }, 250)
                        }
                    }

                    override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
                        dispatchBle {
                            if (done) return@dispatchBle
                            if (newState == BluetoothProfile.STATE_CONNECTED && status == BluetoothGatt.GATT_SUCCESS) {
                                if (!gatt.discoverServices()) finishGatt(gatt)
                                } else if (newState == BluetoothProfile.STATE_DISCONNECTED || status != BluetoothGatt.GATT_SUCCESS) {
                                if (pktIndex == 0 && status != BluetoothGatt.GATT_SUCCESS) {
                                    finishGatt(gatt, retryStatus = status)
                                } else {
                                    onLog(context.getString(R.string.disconnected_fmt, job.device.name, status))
                                    finishGatt(gatt)
                                }
                            }

                        }
                    }

                    override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
                        dispatchBle {
                            if (done) return@dispatchBle
                            if (status != BluetoothGatt.GATT_SUCCESS) {
                                onLog(context.getString(R.string.services_err_fmt, job.device.name, status))
                                finishGatt(gatt, retryStatus = status)
                                return@dispatchBle
                            }
                            diagnostics.record(job.device.address, "gatt", gatt.services.take(16).joinToString(";") { service ->
                                service.uuid.toString() + ":" + service.characteristics.take(32).joinToString(",") { "${it.uuid}/${it.properties}" }
                            })
                            fun find(service: String, characteristic: String) =
                                gatt.getService(UUID.fromString(service))?.getCharacteristic(UUID.fromString(characteristic))
                            val goveeSvc = gatt.getService(UUID.fromString(GoveePackets.GOVEE_SERVICE_UUID))
                            val ch = if (job.device.sku == "H6104") {
                                find(GoveePackets.FFE0_SERVICE_UUID, GoveePackets.FFE1_WRITE_UUID)
                                    ?: find(GoveePackets.GOVEE_SERVICE_UUID, GoveePackets.GOVEE_WRITE_UUID)
                            } else find(GoveePackets.GOVEE_SERVICE_UUID, GoveePackets.GOVEE_WRITE_UUID)

                            if (ch == null) {
                                val svcs = gatt.services.joinToString(",") { it.uuid.toString().substring(4, 8) }
                                onLog("${context.getString(R.string.char_not_found, job.device.name)} [$svcs]")
                                finishGatt(gatt)
                                return@dispatchBle
                            }
                            targetChar = ch
                            isGoveeChannel = ch.uuid == UUID.fromString(GoveePackets.GOVEE_WRITE_UUID)
                            if (job.device.advEncrypted && !isGoveeChannel) { failProtocol(gatt); return@dispatchBle }

                            notifyChar = goveeSvc?.getCharacteristic(UUID.fromString(GoveePackets.GOVEE_NOTIFY_UUID))

                            if (isGoveeChannel) {
                                encrypted = job.device.advEncrypted || (cachedEncryptedMap[job.device.address] == true)
                                val bgc = goveeSvc?.getCharacteristic(UUID.fromString(GoveeEncryptionPolicy.BGC_INFO_UUID))
                                if (bgc != null) {
                                    if (!gatt.readCharacteristic(bgc)) failProtocol(gatt)
                                    return@dispatchBle
                                }
                            }
                            enableNotify(gatt)

                        }
                    }

                    private fun handleBgc(gatt: BluetoothGatt, value: ByteArray?, status: Int) {
                        if (done || phase != 0 || bgcHandled) return
                        bgcHandled = true
                        if (status != BluetoothGatt.GATT_SUCCESS) { failProtocol(gatt); return }
                        if (encrypted || !GoveeEncryptionPolicy.permitsPlaintext(value)) { failProtocol(gatt); return }

                        delayBle({ enableNotify(gatt) }, 60)
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onCharacteristicRead(
                        gatt: BluetoothGatt,
                        characteristic: BluetoothGattCharacteristic,
                        status: Int
                    ) {
                        @Suppress("DEPRECATION")
                        val v = characteristic.value?.copyOf()
                        dispatchBle { handleBgc(gatt, v, status) }
                    }

                    override fun onCharacteristicRead(
                        gatt: BluetoothGatt,
                        characteristic: BluetoothGattCharacteristic,
                        value: ByteArray,
                        status: Int
                    ) {
                        val v = value.copyOf()
                        dispatchBle { handleBgc(gatt, v, status) }
                    }

                    private fun enableNotify(gatt: BluetoothGatt) {
                        if (done) return
                        val nc = notifyChar
                        val cccd = nc?.getDescriptor(UUID.fromString(GoveePackets.CCCD_UUID))
                        if (nc != null && cccd != null) {
                            if (!gatt.setCharacteristicNotification(nc, true)) { failProtocol(gatt); return }
                            @Suppress("DEPRECATION")
                            cccd.value = if (nc.properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY != 0)
                            BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                            else BluetoothGattDescriptor.ENABLE_INDICATION_VALUE
                            @Suppress("DEPRECATION")
                            if (gatt.writeDescriptor(cccd)) {
                                return
                            }
                        }
                        if (encrypted || Capability.READBACK in job.device.support.capabilities) { failProtocol(gatt); return }
                        delayBle({ afterNotifyReady(gatt) }, 120)
                    }

                    private fun afterNotifyReady(gatt: BluetoothGatt) {
                        if (done || phase != 0) return
                        if (encrypted) { failProtocol(gatt); return }
                        startSending(gatt)
                    }

                    private fun startSending(gatt: BluetoothGatt) {
                        if (done || phase == 3) return
                        phase = 3
                        scheduleSend(gatt, 150)
                    }

                    override fun onDescriptorWrite(
                        gatt: BluetoothGatt,
                        descriptor: BluetoothGattDescriptor,
                        status: Int
                    ) {
                        dispatchBle {
                            if (done) return@dispatchBle
                            if (status != BluetoothGatt.GATT_SUCCESS) { failProtocol(gatt); return@dispatchBle }
                            delayBle({ afterNotifyReady(gatt) }, 180)

                        }
                    }

                    private fun handleNotify(gatt: BluetoothGatt, value: ByteArray?) {
                        if (done || value == null) return
                        if (phase != 3) return
                        diagnostics.packet(job.device.address, "rx", value)
                        diagnostics.record(job.device.address, "checksum", if (GoveeReadback.validFrame(value)) "valid" else "invalid")
                        val observation = readbackSession.accept(value) ?: return
                        onObservation(job.device.address, observation)
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onCharacteristicChanged(
                        gatt: BluetoothGatt,
                        characteristic: BluetoothGattCharacteristic
                    ) {
                        @Suppress("DEPRECATION")
                        val v = characteristic.value?.copyOf()
                        dispatchBle { handleNotify(gatt, v) }
                    }

                    override fun onCharacteristicChanged(
                        gatt: BluetoothGatt,
                        characteristic: BluetoothGattCharacteristic,
                        value: ByteArray
                    ) {
                        val v = value.copyOf()
                        dispatchBle { handleNotify(gatt, v) }
                    }

                    private fun enqueueRawWrite(gatt: BluetoothGatt, data: ByteArray) {
                        if (done) return
                        rawWriteQueue.addLast(data)
                        drainRawWrite(gatt)
                    }

                    private fun drainRawWrite(gatt: BluetoothGatt) {
                        if (done || writeInFlight) return
                        val next = rawWriteQueue.pollFirst() ?: return
                        val ch = targetChar ?: return finishGatt(gatt)
                        val preferNoResp = false // Prefer response when the characteristic supports it.
                        ch.writeType = if (preferNoResp && (ch.properties and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) != 0) {
                            BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
                        } else if ((ch.properties and BluetoothGattCharacteristic.PROPERTY_WRITE) != 0) {
                            BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                        } else if ((ch.properties and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) != 0) {
                            BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
                        } else {
                            failProtocol(gatt); return
                        }
                        @Suppress("DEPRECATION")
                        ch.value = next
                        @Suppress("DEPRECATION")
                        if (!writeGate.begin()) return
                        writeStartedAt = SystemClock.elapsedRealtime()
                        val ok = try { gatt.writeCharacteristic(ch) } catch (_: SecurityException) {
                            onLog(context.getString(R.string.perm_required)); finishGatt(gatt); return
                        }
                        if (ok) {
                            writeGate.submitted(control = !job.queryOnly && pktIndex <= job.packets.size)
                            if (phase == 3) {
                                onCommandStatus(job.device.address, job.id, CommandStatus.SENT)
                            }
                        } else {
                            diagnostics.record(job.device.address, "write_rejected")
                            onLog(context.getString(R.string.write_err_pkt, job.device.name, pktIndex))
                            finishGatt(gatt)
                        }
                    }

                    private fun scheduleSend(gatt: BluetoothGatt, delay: Long) {
                        if (done || sendScheduled) return
                        sendScheduled = true
                        delayBle({
                            sendScheduled = false
                            sendNextPacket(gatt)
                        }, delay)
                    }

                    private fun sendNextPacket(gatt: BluetoothGatt) {
                        if (done || phase != 3 || writeInFlight || rawWriteQueue.isNotEmpty()) return
                        if (targetChar == null) return finishGatt(gatt)
                        val frames = (if (job.queryOnly) emptyList() else job.packets) + GoveeReadback.queries(job.device.sku)
                        if (pktIndex >= frames.size) {
                            if (completionScheduled) return
                            completionScheduled = true
                            delayBle({
                                if (done) return@delayBle
                                onLog(context.getString(R.string.sent_unverified, job.device.name, frames.size))
                                finishGatt(gatt, completed = true)
                            }, 550)
                            return
                        }
                        val plain = frames[pktIndex++]
                        diagnostics.packet(job.device.address, "tx", plain)
                        enqueueRawWrite(gatt, plain)
                    }

                    override fun onCharacteristicWrite(
                        gatt: BluetoothGatt,
                        characteristic: BluetoothGattCharacteristic,
                        status: Int
                    ) {
                        dispatchBle {
                            if (done) return@dispatchBle
                            if (!writeGate.complete()) return@dispatchBle
                            diagnostics.record(job.device.address, "write_complete", "status=$status; latencyMs=${SystemClock.elapsedRealtime() - writeStartedAt}")
                            if (status != BluetoothGatt.GATT_SUCCESS) {
                                onLog(context.getString(R.string.write_status_fmt, job.device.name, status))
                                finishGatt(gatt)
                                return@dispatchBle
                            }
                            if (rawWriteQueue.isNotEmpty()) {
                                delayBle({ drainRawWrite(gatt) }, 60)
                            } else if (phase == 3) {
                                scheduleSend(gatt, 220)
                            }
                        }
                    }
                }, transport)
                if (activeGatt == null) { cancelActive?.invoke(); cancelActive = null; busy = false; processNext() }
            } catch (_: SecurityException) {
                cancelActive?.invoke(); cancelActive = null; busy = false; cancelPending()
                onLog(context.getString(R.string.perm_required))
            }

        }
    }
}
