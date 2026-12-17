package com.govee.withoutapp

import android.annotation.SuppressLint
import android.bluetooth.*
import android.bluetooth.le.*
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.ParcelUuid
import android.os.SystemClock
import java.util.UUID

data class GoveeDeviceItem(
    val address: String,
    val name: String,
    val rssi: Int,
    val device: BluetoothDevice,
    val sku: String?,
    val spec: GoveeModelSpec,
    val advEncrypted: Boolean = false,
)

@SuppressLint("MissingPermission")
class GoveeBleManager(
    private val context: Context,
    private val onLog: (String) -> Unit,
    private val onDevicesUpdated: (List<GoveeDeviceItem>) -> Unit,
    private val onStatus: (String, Int, Int?) -> Unit = { _, _, _ -> },
    private val onObservation: (String, LightObservation) -> Unit = { _, _ -> },
) {
    private val adapter =
        (context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager).adapter
    private val scanner
        get() = adapter?.bluetoothLeScanner

    private val mainHandler = Handler(Looper.getMainLooper())
    private val foundMap = linkedMapOf<String, GoveeDeviceItem>()
    private val lastDisconnectMs = mutableMapOf<String, Long>()
    private val cachedEncryptedMap = mutableMapOf<String, Boolean>()
    private var scanning = false
    private var scanEpoch = 0
    private var operationEpoch = 0
    private var active = true
    private var closed = false
    private var busy = false
    private var nextId = 0L
    private val latest = mutableMapOf<String, Long>()

    private data class WriteJob(
        val device: GoveeDeviceItem,
        val packets: List<ByteArray>,
        val id: Long,
        val queryOnly: Boolean,
    )

    private val queue = CommandQueue<WriteJob>()
    private var current: Session? = null
    private var scheduled: WriteJob? = null
    private val goveeSvcUuid = ParcelUuid.fromString(GoveePackets.GOVEE_SERVICE_UUID)
    private val mohuanSvcUuid = ParcelUuid.fromString(GoveePackets.MOHUAN_SERVICE_UUID)
    private val lotusSvcUuid = ParcelUuid.fromString(GoveePackets.LOTUS_SERVICE_UUID)
    private val ffe0SvcUuid = ParcelUuid.fromString(GoveePackets.FFE0_SERVICE_UUID)
    private val e0ffSvcUuid = ParcelUuid.fromString(GoveePackets.E0FF_SERVICE_UUID)
    private val playbulbSvcUuid = ParcelUuid.fromString(GoveePackets.PLAYBULB_SERVICE_UUID)
    private val trionesSvcUuids =
        GoveePackets.TRIONES_SERVICE_UUIDS.map { ParcelUuid.fromString(it) }

    private fun text(resource: Int) = context.getString(resource)

    private fun status(job: WriteJob, resource: Int, reason: Int? = null) {
        if (latest[job.device.address] == job.id) onStatus(job.device.address, resource, reason)
    }

    private fun dispatch(block: () -> Unit) {
        mainHandler.post {
            if (!closed)
                try {
                    block()
                } catch (_: SecurityException) {
                    onLog(text(R.string.perm_required))
                    pause()
                } catch (_: IllegalStateException) {
                    onLog(text(R.string.enable_bt))
                    pause()
                }
        }
    }

    private fun permissions(): Boolean {
        val required =
            if (android.os.Build.VERSION.SDK_INT >= 31) {
                listOf(
                    android.Manifest.permission.BLUETOOTH_SCAN,
                    android.Manifest.permission.BLUETOOTH_CONNECT,
                )
            } else listOf(android.Manifest.permission.ACCESS_FINE_LOCATION)
        return required.all {
            context.checkSelfPermission(it) == android.content.pm.PackageManager.PERMISSION_GRANTED
        }
    }

    fun resume() {
        if (!closed) active = true
    }

    fun pause() {
        active = false
        operationEpoch++
        stopScan()
        queue.drain().forEach { status(it, R.string.state_cancelled) }
        scheduled?.let { status(it, R.string.state_cancelled) }
        scheduled = null
        current?.finish(R.string.reason_cancelled)
        current = null
        busy = false
        mainHandler.removeCallbacksAndMessages(null)
    }

    fun close() {
        pause()
        closed = true
    }

    private var scanCallback: ScanCallback? = null

    private fun scanCallbackFor(epoch: Int) =
        object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                dispatch {
                    if (!active || !scanning || epoch != scanEpoch || !permissions())
                        return@dispatch
                    val dev = result.device ?: return@dispatch
                    val name = result.scanRecord?.deviceName ?: dev.name ?: ""
                    val low = name.lowercase()
                    var hasGoveeMfg = false
                    var advEncrypted = false
                    result.scanRecord?.manufacturerSpecificData?.let { arr ->
                        for (i in 0 until arr.size()) {
                            val id = arr.keyAt(i)
                            if ((id shr 8) == 0x88) {
                                hasGoveeMfg = true
                                if (GoveeCrypto.isEncryptedManufacturerId(id)) advEncrypted = true
                            }
                        }
                    }
                    if (advEncrypted) {
                        cachedEncryptedMap[dev.address] = true
                    }
                    val advUuids = result.scanRecord?.serviceUuids.orEmpty()
                    val hasKnownUuid =
                        advUuids.any {
                            it == goveeSvcUuid ||
                                it == mohuanSvcUuid ||
                                it == lotusSvcUuid ||
                                it == ffe0SvcUuid ||
                                it == e0ffSvcUuid ||
                                it == playbulbSvcUuid ||
                                it in trionesSvcUuids
                        }
                    val nameMatch =
                        listOf(
                                "govee",
                                "ihoment",
                                "minger",
                                "gbk_",
                                "h70",
                                "h61",
                                "h60",
                                "h1a",
                                "b708",
                                "r14",
                                "r16",
                                "r17",
                                "r2a",
                                "r61",
                                "r68",
                                "r70",
                                "bj_led",
                                "mohuan",
                                "elk-",
                                "elk~",
                                "elk_",
                                "melk",
                                "elbu",
                                "led light strip",
                                "shy-lampl",
                                "byc-",
                                "cs-fanled",
                                "helk",
                                "glx-",
                                "mhrs-",
                                "sxy-",
                                "yd-bledw",
                                "oy-rgbw",
                                "el#",
                                "jackyled",
                                "ks03",
                                "bledom",
                                "hilight",
                                "duoco",
                                "lotus",
                                "hx6-",
                                "hcw-",
                                "jsy-bt5v",
                                "azumi",
                                "merkury",
                                "thunderobot",
                                "led constellation",
                                "triones",
                                "ledblue",
                                "ledble",
                                "dream~",
                                "qhm-",
                                "lednet",
                                "happylighting",
                                "zengge",
                                "surplife",
                                "magichue",
                                "led_dmx",
                                "dmx-",
                                "idl-",
                                "isp-",
                                "ideal",
                                "sp110e",
                                "sp105e",
                                "sp107e",
                                "sp108e",
                                "sp611e",
                                "sp601e",
                                "sp602e",
                                "sp608e",
                                "sp617e",
                                "sp620e",
                                "sp630e",
                                "sp511e",
                                "sp621e",
                                "banlanx",
                                "playbulb",
                                "mipow",
                            )
                            .any { low.contains(it) }

                    if (!hasGoveeMfg && !hasKnownUuid && !nameMatch) return@dispatch

                    val sku = GoveeDeviceCatalog.extractSku(name)
                    val spec = GoveeDeviceCatalog.specFor(name)
                    val isEnc =
                        advEncrypted ||
                            (foundMap[dev.address]?.advEncrypted == true) ||
                            (cachedEncryptedMap[dev.address] == true)
                    val item =
                        GoveeDeviceItem(
                            address = dev.address,
                            name = name.ifEmpty { "Govee (${dev.address})" },
                            rssi = result.rssi,
                            device = dev,
                            sku = sku,
                            spec = spec,
                            advEncrypted = isEnc,
                        )
                    if (foundMap.size >= 256 && dev.address !in foundMap) return@dispatch
                    foundMap[dev.address] = item
                    onDevicesUpdated(foundMap.values.sortedByDescending { it.rssi })
                }
            }

            override fun onScanFailed(errorCode: Int) {
                dispatch {
                    if (epoch == scanEpoch) {
                        stopScan()
                        onLog(text(R.string.reason_scan) + " ($errorCode)")
                    }
                }
            }
        }

    fun startScan(durationMs: Long = 6000) {
        if (!active || closed || busy || scanning) return
        if (!permissions()) {
            onLog(text(R.string.perm_required))
            return
        }
        val bleScanner =
            try {
                scanner
            } catch (_: SecurityException) {
                onLog(text(R.string.perm_required))
                return
            }
        if (bleScanner == null) {
            onLog(text(R.string.enable_bt))
            return
        }
        foundMap.clear()
        onDevicesUpdated(emptyList())
        cachedEncryptedMap.clear()
        lastDisconnectMs.clear()
        scanning = true
        val epoch = ++scanEpoch
        val callback = scanCallbackFor(epoch)
        scanCallback = callback
        try {
            bleScanner.startScan(callback)
        } catch (_: SecurityException) {
            scanning = false
            onLog(text(R.string.perm_required))
            return
        } catch (_: IllegalStateException) {
            scanning = false
            onLog(text(R.string.enable_bt))
            return
        }
        onLog(context.getString(R.string.scanning_start, (durationMs / 1000).toInt()))
        mainHandler.postDelayed(
            { if (epoch == scanEpoch) stopScan() },
            durationMs.coerceIn(1000, 30000),
        )
    }

    fun stopScan() {
        scanEpoch++
        if (!scanning) return
        scanning = false
        val callback = scanCallback
        scanCallback = null
        try {
            if (callback != null) scanner?.stopScan(callback)
        } catch (_: SecurityException) {} catch (_: IllegalStateException) {}
        onLog(context.getString(R.string.scanning_done, foundMap.size))
    }

    fun refreshState(device: GoveeDeviceItem) {
        if (StateReadback.supports(device.sku)) enqueue(device, emptyList(), "readback", true)
    }

    fun enqueuePackets(
        device: GoveeDeviceItem,
        packets: List<ByteArray>,
        coalesceKey: String? = null,
    ) = enqueue(device, packets, coalesceKey, false)

    private fun enqueue(
        device: GoveeDeviceItem,
        packets: List<ByteArray>,
        key: String?,
        query: Boolean,
    ) {
        if (!active || closed || (!query && packets.isEmpty())) return
        if (foundMap[device.address]?.sku != device.sku || device.address !in foundMap) {
            onLog(text(R.string.device_offline))
            return
        }
        if (!permissions()) {
            onLog(text(R.string.perm_required))
            return
        }
        if (packets.size > 96 || packets.any { it.isEmpty() || it.size > 20 }) {
            onLog(text(R.string.reason_packet))
            return
        }
        val job = WriteJob(device, packets.map { it.copyOf() }, ++nextId, query)
        latest[device.address] = job.id
        if (!queue.offer(device.address, key, job)) {
            status(job, R.string.state_failed, R.string.reason_queue)
            onLog(text(R.string.reason_queue))
            return
        }
        status(job, R.string.state_pending)
        processNext()
    }

    private fun processNext() {
        if (!active || closed || busy) return
        val job = queue.poll() ?: return
        busy = true
        scheduled = job
        val epoch = ++operationEpoch
        stopScan()
        val gap =
            (1150 - (SystemClock.elapsedRealtime() - (lastDisconnectMs[job.device.address] ?: 0L)))
                .coerceAtLeast(180)
        mainHandler.postDelayed(
            { if (active && operationEpoch == epoch) connect(job, 1, epoch) },
            gap,
        )
    }

    private fun connect(job: WriteJob, attempt: Int, epoch: Int) {
        if (!active || epoch != operationEpoch) return
        scheduled = null
        val unavailable =
            try {
                when {
                    !permissions() -> R.string.perm_required
                    adapter?.isEnabled != true -> R.string.enable_bt
                    else -> null
                }
            } catch (_: SecurityException) {
                R.string.perm_required
            }
        if (unavailable != null) {
            status(job, R.string.state_failed, unavailable)
            onLog(text(unavailable))
            pause()
            return
        }
        val session = Session(job, attempt, epoch)
        current = session
        session.connect()
    }

    private inner class Session(val job: WriteJob, val attempt: Int, val epoch: Int) :
        BluetoothGattCallback() {
        var gatt: BluetoothGatt? = null
        private var done = false
        private val gate = WriteSession()
        private var targetChar: BluetoothGattCharacteristic? = null
        private var playbulbEffectChar: BluetoothGattCharacteristic? = null
        private var notifyChar: BluetoothGattCharacteristic? = null
        private var isGoveeChannel = false
        private var encrypted = job.device.advEncrypted
        private var key: ByteArray? = null
        private var phase = 0
        private var index = 0
        private var sendScheduled = false
        private var completionScheduled = false
        private var writeChar: BluetoothGattCharacteristic? = null
        private var bgcHandled = false
        private var timer = 0
        private val parser = StateReadback(job.device.sku)
        private var observation: LightObservation? = null
        private val frames =
            if (job.queryOnly) StateReadback.queries(job.device.sku) else job.packets

        private fun valid() = !done && current === this && epoch == operationEpoch

        private fun later(ms: Long, block: () -> Unit) {
            mainHandler.postDelayed(
                {
                    if (valid())
                        try {
                            block()
                        } catch (_: SecurityException) {
                            finish(R.string.perm_required)
                        } catch (_: IllegalStateException) {
                            finish(R.string.enable_bt)
                        }
                },
                ms,
            )
        }

        private fun deadline() {
            val token = ++timer
            later(15000) { if (token == timer) finish(R.string.reason_timeout, retry = true) }
        }

        fun connect() {
            status(job, R.string.state_connecting)
            onLog(
                context.getString(
                    R.string.connecting_fmt,
                    job.device.name,
                    if (attempt == 1) "" else context.getString(R.string.attempt_fmt, attempt),
                )
            )
            deadline()
            try {
                gatt =
                    job.device.device.connectGatt(
                        context,
                        false,
                        this,
                        BluetoothDevice.TRANSPORT_LE,
                    )
                if (gatt == null) finish(R.string.reason_connection, true)
            } catch (_: SecurityException) {
                finish(R.string.perm_required)
            } catch (_: IllegalStateException) {
                finish(R.string.enable_bt)
            }
        }

        fun finish(reason: Int? = null, retry: Boolean = false, completed: Boolean = false) {
            if (done) return
            done = true
            timer++
            gate.close()
            try {
                gatt?.disconnect()
            } catch (_: SecurityException) {}
            try {
                gatt?.close()
            } catch (_: SecurityException) {}
            key = null
            lastDisconnectMs[job.device.address] = SystemClock.elapsedRealtime()
            if (current === this) current = null
            if (reason != null) onLog(job.device.name + ": " + text(reason))
            if (active && retry && gate.canRetry(attempt)) {
                status(job, R.string.state_retrying)
                scheduled = job
                mainHandler.postDelayed(
                    { if (active && epoch == operationEpoch) connect(job, attempt + 1, epoch) },
                    1150L * attempt,
                )
            } else {
                val result =
                    when {
                        completed && job.queryOnly ->
                            if (observation == null) R.string.state_no_reply
                            else R.string.state_queried
                        completed -> R.string.state_sent
                        reason == R.string.reason_cancelled && gate.submittedControls == 0 ->
                            R.string.state_cancelled
                        else -> gate.failureStatus()
                    }
                status(job, result, reason)
                if (result == R.string.state_uncertain) onLog(job.device.name + ": " + text(result))
                busy = false
                if (active) mainHandler.post { if (epoch == operationEpoch) processNext() }
            }
        }

        override fun onConnectionStateChange(g: BluetoothGatt, status: Int, newState: Int) {
            dispatch {
                if (!valid() || g !== gatt) return@dispatch
                if (
                    status == BluetoothGatt.GATT_SUCCESS &&
                        newState == BluetoothProfile.STATE_CONNECTED
                ) {
                    deadline()
                    if (!g.discoverServices()) finish(R.string.reason_services, true)
                } else if (
                    status != BluetoothGatt.GATT_SUCCESS ||
                        newState == BluetoothProfile.STATE_DISCONNECTED
                )
                    finish(R.string.reason_connection, true)
            }
        }

        override fun onServicesDiscovered(g: BluetoothGatt, status: Int) {
            dispatch {
                if (!valid() || g !== gatt || targetChar != null) return@dispatch
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    finish(R.string.reason_services, true)
                    return@dispatch
                }
                val goveeSvcUuidObj = UUID.fromString(GoveePackets.GOVEE_SERVICE_UUID)
                val goveeSvc = g.services.firstOrNull { it.uuid == goveeSvcUuidObj }
                val lotusSvc = g.getService(UUID.fromString(GoveePackets.LOTUS_SERVICE_UUID))
                var ch: BluetoothGattCharacteristic? = null
                if (job.device.spec.scheme == "playbulb") {
                    val pbUuid = UUID.fromString(GoveePackets.PLAYBULB_WRITE_UUID)
                    val pbFxUuid = UUID.fromString(GoveePackets.PLAYBULB_EFFECT_UUID)
                    ch = g.services.firstNotNullOfOrNull { it.getCharacteristic(pbUuid) }
                    playbulbEffectChar =
                        g.services.firstNotNullOfOrNull { it.getCharacteristic(pbFxUuid) }
                }
                if (ch == null && job.device.spec.scheme == "triones") {
                    for (u in GoveePackets.TRIONES_WRITE_UUIDS) {
                        val targetUuid = UUID.fromString(u)
                        ch = g.services.firstNotNullOfOrNull { it.getCharacteristic(targetUuid) }
                        if (ch != null) break
                    }
                }
                if (ch == null && job.device.spec.scheme in setOf("mohuan", "mohuan_m")) {
                    val ee01 = UUID.fromString(GoveePackets.MOHUAN_WRITE_UUID)
                    ch =
                        g.services.firstNotNullOfOrNull { it.getCharacteristic(ee01) }
                            ?: g.getService(UUID.fromString(GoveePackets.MOHUAN_SERVICE_UUID))
                                ?.characteristics
                                ?.firstOrNull {
                                    (it.properties and
                                        (BluetoothGattCharacteristic.PROPERTY_WRITE or
                                            BluetoothGattCharacteristic
                                                .PROPERTY_WRITE_NO_RESPONSE)) != 0
                                }
                }
                if (ch == null) {
                    val ffe1Uuid = UUID.fromString(GoveePackets.FFE1_WRITE_UUID)
                    ch =
                        goveeSvc?.getCharacteristic(UUID.fromString(GoveePackets.GOVEE_WRITE_UUID))
                            ?: g.getService(UUID.fromString(GoveePackets.FFE0_SERVICE_UUID))
                                ?.getCharacteristic(ffe1Uuid)
                            ?: g.getService(UUID.fromString(GoveePackets.E0FF_SERVICE_UUID))
                                ?.getCharacteristic(ffe1Uuid)
                            ?: g.services.firstNotNullOfOrNull { it.getCharacteristic(ffe1Uuid) }
                            ?: g.getService(UUID.fromString(GoveePackets.MOHUAN_SERVICE_UUID))
                                ?.getCharacteristic(UUID.fromString(GoveePackets.MOHUAN_WRITE_UUID))
                            ?: lotusSvc?.getCharacteristic(
                                UUID.fromString(GoveePackets.LOTUS_WRITE_UUID)
                            )
                }

                if (ch == null) {
                    finish(R.string.reason_characteristic)
                    return@dispatch
                }
                targetChar = ch
                isGoveeChannel = ch.uuid == UUID.fromString(GoveePackets.GOVEE_WRITE_UUID)
                if (job.queryOnly && !isGoveeChannel) {
                    finish(R.string.reason_characteristic)
                    return@dispatch
                }
                if (encrypted && !isGoveeChannel) {
                    finish(R.string.reason_encryption)
                    return@dispatch
                }
                notifyChar =
                    ch.service?.getCharacteristic(
                        UUID.fromString(
                            if (isGoveeChannel) GoveePackets.GOVEE_NOTIFY_UUID
                            else GoveePackets.LOTUS_NOTIFY_UUID
                        )
                    )
                if (isGoveeChannel) {
                    val bgc =
                        goveeSvc?.getCharacteristic(UUID.fromString(GoveeCrypto.BGC_INFO_UUID))
                    if (bgc != null) {
                        if (
                            bgc.properties and BluetoothGattCharacteristic.PROPERTY_READ == 0 ||
                                !g.readCharacteristic(bgc)
                        )
                            finish(R.string.reason_metadata)
                        return@dispatch
                    }
                }
                enableNotify()
            }
        }

        private fun handleBgc(data: ByteArray?, status: Int) {
            if (!valid() || phase != 0 || bgcHandled) return
            bgcHandled = true
            if (
                status != BluetoothGatt.GATT_SUCCESS ||
                    data == null ||
                    data.size < 2 ||
                    data[0].toInt() !in 1..2
            ) {
                finish(R.string.reason_metadata)
                return
            }
            when (data[1].toInt() and 255) {
                0 -> {
                    if (encrypted) {
                        finish(R.string.reason_metadata)
                        return
                    }
                }
                1 -> encrypted = true
                2 -> {
                    finish(R.string.reason_encryption_v2)
                    return
                }
                else -> {
                    finish(R.string.reason_encryption)
                    return
                }
            }
            enableNotify()
        }

        @Deprecated("Deprecated in Java")
        override fun onCharacteristicRead(
            g: BluetoothGatt,
            c: BluetoothGattCharacteristic,
            status: Int,
        ) {
            val data = c.value?.copyOf()
            dispatch {
                if (c.uuid == UUID.fromString(GoveeCrypto.BGC_INFO_UUID)) handleBgc(data, status)
            }
        }

        override fun onCharacteristicRead(
            g: BluetoothGatt,
            c: BluetoothGattCharacteristic,
            value: ByteArray,
            status: Int,
        ) {
            val data = value.copyOf()
            dispatch {
                if (c.uuid == UUID.fromString(GoveeCrypto.BGC_INFO_UUID)) handleBgc(data, status)
            }
        }

        private fun enableNotify() {
            val g = gatt ?: return
            val c = notifyChar
            val descriptor = c?.getDescriptor(UUID.fromString(GoveePackets.CCCD_UUID))
            if (c == null || descriptor == null) {
                if (encrypted || job.queryOnly) finish(R.string.reason_notify) else startSending()
                return
            }
            val notify = c.properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY != 0
            val indicate = c.properties and BluetoothGattCharacteristic.PROPERTY_INDICATE != 0
            if (!notify && !indicate || !g.setCharacteristicNotification(c, true)) {
                finish(R.string.reason_notify)
                return
            }
            descriptor.value =
                if (notify) BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                else BluetoothGattDescriptor.ENABLE_INDICATION_VALUE
            if (!g.writeDescriptor(descriptor)) finish(R.string.reason_cccd)
        }

        override fun onDescriptorWrite(g: BluetoothGatt, d: BluetoothGattDescriptor, status: Int) {
            dispatch {
                if (
                    !valid() ||
                        d.characteristic !== notifyChar ||
                        d.uuid != UUID.fromString(GoveePackets.CCCD_UUID)
                )
                    return@dispatch
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    finish(R.string.reason_cccd)
                    return@dispatch
                }
                if (phase != 0) return@dispatch
                if (job.queryOnly && encrypted) {
                    finish(R.string.reason_encryption)
                    return@dispatch
                }
                if (encrypted) {
                    phase = 1
                    write(GoveeCrypto.handshakeStep1(), false)
                    later(4000) { if (phase == 1) finish(R.string.reason_handshake) }
                } else startSending()
            }
        }

        private fun scheduleSend(delay: Long) {
            if (sendScheduled) return
            sendScheduled = true
            later(delay) {
                sendScheduled = false
                sendNext()
            }
        }

        private fun startSending() {
            if (!valid() || phase == 3) return
            phase = 3
            scheduleSend(150)
        }

        private fun handleNotify(data: ByteArray) {
            if (!valid()) return
            when (phase) {
                1 -> {
                    if (data.size != 20) return
                    val session = GoveeCrypto.parseSessionKey(data) ?: return
                    key = session
                    phase = 2
                    // Handshake response may arrive before the write callback. Serialize step two.
                    later(60) { sendHandshakeAck() }
                    later(4000) { if (phase == 2) finish(R.string.reason_handshake) }
                }
                2 -> {
                    if (data.size == 20 && GoveeCrypto.isStep2Ack(data)) startSending()
                }
                3 -> {
                    if (job.queryOnly && key == null) {
                        parser.accept(data)?.let { update ->
                            val snapshot = observation?.merge(update) ?: update
                            observation = snapshot
                            onObservation(job.device.address, snapshot)
                        }
                    }
                }
            }
        }

        private var ackSent = false

        private fun sendHandshakeAck() {
            if (phase != 2 || ackSent || gate.inFlight) return
            ackSent = true
            write(GoveeCrypto.handshakeStep2(), false)
        }

        @Deprecated("Deprecated in Java")
        override fun onCharacteristicChanged(g: BluetoothGatt, c: BluetoothGattCharacteristic) {
            val data = c.value?.copyOf() ?: return
            dispatch { if (c === notifyChar) handleNotify(data) }
        }

        override fun onCharacteristicChanged(
            g: BluetoothGatt,
            c: BluetoothGattCharacteristic,
            value: ByteArray,
        ) {
            val data = value.copyOf()
            dispatch { if (c === notifyChar) handleNotify(data) }
        }

        private fun write(data: ByteArray, control: Boolean) {
            if (!valid()) return
            val c =
                if (job.device.spec.scheme == "playbulb" && data.size == 8) playbulbEffectChar
                else targetChar
            if (c == null) {
                finish(R.string.reason_characteristic)
                return
            }
            val preferNoResponse =
                !job.queryOnly &&
                    (isGoveeChannel ||
                        job.device.spec.scheme in
                            setOf(
                                "mohuan",
                                "mohuan_m",
                                "banlanx",
                                "banlanx601",
                                "banlanx60x",
                                "banlanx630",
                                "sp110e",
                            ))
            c.writeType =
                when {
                    preferNoResponse &&
                        c.properties and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE !=
                            0 -> BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
                    c.properties and BluetoothGattCharacteristic.PROPERTY_WRITE != 0 ->
                        BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                    c.properties and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE != 0 ->
                        BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
                    else -> {
                        finish(R.string.reason_characteristic)
                        return
                    }
                }
            if (!gate.begin()) return
            c.value = data
            writeChar = c
            if (gatt?.writeCharacteristic(c) == true) {
                gate.accepted(control)
                deadline()
            } else finish(R.string.reason_write)
        }

        private fun sendNext() {
            if (!valid() || phase != 3 || gate.inFlight) return
            if (index >= frames.size) {
                if (!completionScheduled) {
                    completionScheduled = true
                    later(if (job.queryOnly) 1200 else 550) { finish(completed = true) }
                }
                return
            }
            val control = index < job.packets.size && !job.queryOnly
            val plain = frames[index++]
            write(
                if (isGoveeChannel && key != null && plain.size == 20)
                    GoveeCrypto.encrypt(plain, key!!)
                else plain,
                control,
            )
        }

        override fun onCharacteristicWrite(
            g: BluetoothGatt,
            c: BluetoothGattCharacteristic,
            status: Int,
        ) {
            dispatch {
                if (!valid() || c !== writeChar || !gate.complete()) return@dispatch
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    finish(R.string.reason_write)
                    return@dispatch
                }
                if (phase == 2) sendHandshakeAck()
                if (phase == 3) scheduleSend(220)
            }
        }
    }
}
