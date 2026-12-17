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
import java.util.concurrent.ConcurrentLinkedQueue

data class GoveeDeviceItem(
    val address: String,
    val name: String,
    val rssi: Int,
    val device: BluetoothDevice,
    val sku: String?,
    val spec: GoveeModelSpec,
    val advEncrypted: Boolean = false
)

@SuppressLint("MissingPermission")
class GoveeBleManager(
    private val context: Context,
    private val onLog: (String) -> Unit,
    private val onDevicesUpdated: (List<GoveeDeviceItem>) -> Unit
) {
    private val adapter: BluetoothAdapter? =
        (context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager).adapter
    private val scanner: BluetoothLeScanner? get() = adapter?.bluetoothLeScanner
    private val mainHandler = Handler(Looper.getMainLooper())
    private val foundMap = LinkedHashMap<String, GoveeDeviceItem>()
    private val lastDisconnectMs = ConcurrentHashMap<String, Long>()
    private val cachedEncryptedMap = ConcurrentHashMap<String, Boolean>()
    private var scanning = false

    private data class WriteJob(val device: GoveeDeviceItem, val packets: List<ByteArray>)
    private val queue = ConcurrentLinkedQueue<WriteJob>()
    private var busy = false

    private val goveeSvcUuid = ParcelUuid.fromString(GoveePackets.GOVEE_SERVICE_UUID)
    private val mohuanSvcUuid = ParcelUuid.fromString(GoveePackets.MOHUAN_SERVICE_UUID)
    private val lotusSvcUuid = ParcelUuid.fromString(GoveePackets.LOTUS_SERVICE_UUID)
    private val ffe0SvcUuid = ParcelUuid.fromString(GoveePackets.FFE0_SERVICE_UUID)
    private val e0ffSvcUuid = ParcelUuid.fromString(GoveePackets.E0FF_SERVICE_UUID)
    private val playbulbSvcUuid = ParcelUuid.fromString(GoveePackets.PLAYBULB_SERVICE_UUID)
    private val trionesSvcUuids = GoveePackets.TRIONES_SERVICE_UUIDS.map { ParcelUuid.fromString(it) }

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val dev = result.device ?: return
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
            val hasKnownUuid = advUuids.any {
                it == goveeSvcUuid ||
                    it == mohuanSvcUuid ||
                    it == lotusSvcUuid ||
                    it == ffe0SvcUuid ||
                    it == e0ffSvcUuid ||
                    it == playbulbSvcUuid ||
                    it in trionesSvcUuids
            }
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

            if (!hasGoveeMfg && !hasKnownUuid && !nameMatch) return

            val sku = GoveeDeviceCatalog.extractSku(name)
            val spec = GoveeDeviceCatalog.specFor(name)
            val isEnc = advEncrypted
                || (foundMap[dev.address]?.advEncrypted == true)
                || (cachedEncryptedMap[dev.address] == true)
            val item = GoveeDeviceItem(
                address = dev.address,
                name = name.ifEmpty { "Govee (${dev.address})" },
                rssi = result.rssi,
                device = dev,
                sku = sku,
                spec = spec,
                advEncrypted = isEnc
            )
            foundMap[dev.address] = item
            mainHandler.post {
                onDevicesUpdated(foundMap.values.sortedByDescending { it.rssi })
            }
        }
    }

    fun startScan(durationMs: Long = 6000L) {
        val sc = scanner
        if (sc == null || adapter?.isEnabled != true) {
            onLog(context.getString(R.string.enable_bt))
            return
        }
        if (scanning) return
        foundMap.clear()
        scanning = true
        onLog(context.getString(R.string.scanning_start, (durationMs / 1000).toInt()))
        sc.startScan(scanCallback)
        mainHandler.postDelayed({ stopScan() }, durationMs)
    }

    fun stopScan() {
        if (!scanning) return
        scanning = false
        try {
            scanner?.stopScan(scanCallback)
        } catch (_: Exception) {}
        onLog(context.getString(R.string.scanning_done, foundMap.size))
    }

    fun enqueuePackets(device: GoveeDeviceItem, packets: List<ByteArray>) {
        queue.add(WriteJob(device, packets))
        processNext()
    }

    private fun processNext() {
        if (busy) return
        val job = queue.poll() ?: return
        busy = true
        val minGapMs = 1150L
        val lastDisc = lastDisconnectMs[job.device.address] ?: 0L
        val elapsed = SystemClock.elapsedRealtime() - lastDisc
        val gapDelay = if (lastDisc > 0L && elapsed < minGapMs) (minGapMs - elapsed) else 0L

        if (scanning) {
            stopScan()
            mainHandler.postDelayed({ connectAndSend(job, 1) }, maxOf(180L, gapDelay))
        } else if (gapDelay > 0L) {
            mainHandler.postDelayed({ connectAndSend(job, 1) }, gapDelay)
        } else {
            connectAndSend(job, 1)
        }
    }

    private fun connectAndSend(job: WriteJob, attempt: Int) {
        val label = if (attempt == 1) "" else context.getString(R.string.attempt_fmt, attempt)
        onLog(context.getString(R.string.connecting_fmt, job.device.name, label))

        val remote = job.device.device

        var done = false
        var activeGatt: BluetoothGatt? = null
        val timeoutRunnable = Runnable {
            if (!done) {
                done = true
                try { activeGatt?.disconnect() } catch (_: Exception) {}
                try { activeGatt?.close() } catch (_: Exception) {}
                lastDisconnectMs[job.device.address] = SystemClock.elapsedRealtime()
                if (attempt < 3) {
                    onLog(context.getString(R.string.timeout_retry, job.device.name))
                    mainHandler.postDelayed({ connectAndSend(job, attempt + 1) }, 1150)
                } else {
                    onLog(context.getString(R.string.timeout_failed, job.device.name))
                    busy = false
                    mainHandler.postDelayed({ processNext() }, 250)
                }
            }
        }
        mainHandler.postDelayed(timeoutRunnable, 15000)

        val transport = if (attempt >= 3) BluetoothDevice.TRANSPORT_AUTO else BluetoothDevice.TRANSPORT_LE
        activeGatt = remote.connectGatt(context, false, object : BluetoothGattCallback() {
            private var pktIndex = 0
            private var targetChar: BluetoothGattCharacteristic? = null
            private var playbulbEffectChar: BluetoothGattCharacteristic? = null
            private var notifyChar: BluetoothGattCharacteristic? = null
            private var isGoveeChannel = false
            private var encrypted = false
            private var bgcHandled = false
            private var sessionKey: ByteArray? = null
            private var ackReceived = false
            // 0 = setup, 1 = waiting e7 01 reply, 2 = waiting e7 02 ack, 3 = sending app frames
            private var phase = 0

            // Serialize GATT characteristic writes so e7 step2 never collides with step1 in-flight write
            private var writeInFlight = false
            private val rawWriteQueue = ArrayDeque<ByteArray>()

            private val step2Fallback = Runnable { activeGatt?.let { startSending(it) } }
            private val step1Fallback = Runnable {
                activeGatt?.let {
                    if (phase == 1) {
                        onLog("${job.device.name}: no e7 handshake reply, sending plaintext")
                        encrypted = false
                        startSending(it)
                    }
                }
            }

            private fun finishGatt(gatt: BluetoothGatt, retryStatus: Int? = null) {
                if (done) return
                done = true
                mainHandler.removeCallbacks(timeoutRunnable)
                mainHandler.removeCallbacks(step1Fallback)
                mainHandler.removeCallbacks(step2Fallback)
                rawWriteQueue.clear()
                try { gatt.disconnect() } catch (_: Exception) {}
                try { gatt.close() } catch (_: Exception) {}
                lastDisconnectMs[job.device.address] = SystemClock.elapsedRealtime()

                val retryable = retryStatus != null && retryStatus in setOf(8, 19, 22, 62, 133, 147)
                if (retryable && attempt < 3) {
                    onLog(context.getString(R.string.retry_status_fmt, job.device.name, retryStatus, attempt + 1))
                    mainHandler.postDelayed({ connectAndSend(job, attempt + 1) }, 1150)
                } else {
                    busy = false
                    mainHandler.postDelayed({ processNext() }, 250)
                }
            }

            override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
                if (done) return
                if (newState == BluetoothProfile.STATE_CONNECTED && status == BluetoothGatt.GATT_SUCCESS) {
                    mainHandler.post { gatt.discoverServices() }
                } else if (newState == BluetoothProfile.STATE_DISCONNECTED || status != BluetoothGatt.GATT_SUCCESS) {
                    if (pktIndex == 0 && status != BluetoothGatt.GATT_SUCCESS) {
                        finishGatt(gatt, retryStatus = status)
                    } else {
                        onLog(context.getString(R.string.disconnected_fmt, job.device.name, status))
                        finishGatt(gatt)
                    }
                }
            }

            override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
                if (done) return
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    onLog(context.getString(R.string.services_err_fmt, job.device.name, status))
                    finishGatt(gatt, retryStatus = status)
                    return
                }
                val goveeSvcUuidObj = UUID.fromString(GoveePackets.GOVEE_SERVICE_UUID)
                val goveeSvc = gatt.services.firstOrNull { it.uuid == goveeSvcUuidObj }
                val lotusSvc = gatt.getService(UUID.fromString(GoveePackets.LOTUS_SERVICE_UUID))
                var ch: BluetoothGattCharacteristic? = null
                if (job.device.spec.scheme == "playbulb") {
                    val pbUuid = UUID.fromString(GoveePackets.PLAYBULB_WRITE_UUID)
                    val pbFxUuid = UUID.fromString(GoveePackets.PLAYBULB_EFFECT_UUID)
                    ch = gatt.services.firstNotNullOfOrNull { it.getCharacteristic(pbUuid) }
                    playbulbEffectChar = gatt.services.firstNotNullOfOrNull { it.getCharacteristic(pbFxUuid) }
                }
                if (ch == null && job.device.spec.scheme == "triones") {
                    for (u in GoveePackets.TRIONES_WRITE_UUIDS) {
                        val targetUuid = UUID.fromString(u)
                        ch = gatt.services.firstNotNullOfOrNull { it.getCharacteristic(targetUuid) }
                        if (ch != null) break
                    }
                }
                if (ch == null && job.device.spec.scheme in setOf("mohuan", "mohuan_m")) {
                    val ee01 = UUID.fromString(GoveePackets.MOHUAN_WRITE_UUID)
                    ch = gatt.services.firstNotNullOfOrNull { it.getCharacteristic(ee01) }
                        ?: gatt.getService(UUID.fromString(GoveePackets.MOHUAN_SERVICE_UUID))
                            ?.characteristics
                            ?.firstOrNull {
                                (it.properties and (BluetoothGattCharacteristic.PROPERTY_WRITE or BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE)) != 0
                            }
                }
                if (ch == null) {
                    val ffe1Uuid = UUID.fromString(GoveePackets.FFE1_WRITE_UUID)
                    ch = goveeSvc?.getCharacteristic(UUID.fromString(GoveePackets.GOVEE_WRITE_UUID))
                        ?: gatt.getService(UUID.fromString(GoveePackets.FFE0_SERVICE_UUID))
                            ?.getCharacteristic(ffe1Uuid)
                        ?: gatt.getService(UUID.fromString(GoveePackets.E0FF_SERVICE_UUID))
                            ?.getCharacteristic(ffe1Uuid)
                        ?: gatt.services.firstNotNullOfOrNull { it.getCharacteristic(ffe1Uuid) }
                        ?: gatt.getService(UUID.fromString(GoveePackets.MOHUAN_SERVICE_UUID))
                            ?.getCharacteristic(UUID.fromString(GoveePackets.MOHUAN_WRITE_UUID))
                        ?: lotusSvc?.getCharacteristic(UUID.fromString(GoveePackets.LOTUS_WRITE_UUID))
                }

                if (ch == null) {
                    val svcs = gatt.services.joinToString(",") { it.uuid.toString().substring(4, 8) }
                    onLog("${context.getString(R.string.char_not_found, job.device.name)} [$svcs]")
                    finishGatt(gatt)
                    return
                }
                targetChar = ch
                isGoveeChannel = ch.uuid == UUID.fromString(GoveePackets.GOVEE_WRITE_UUID)

                notifyChar = goveeSvc?.getCharacteristic(UUID.fromString(GoveePackets.GOVEE_NOTIFY_UUID))
                    ?: lotusSvc?.getCharacteristic(UUID.fromString(GoveePackets.LOTUS_NOTIFY_UUID))

                if (isGoveeChannel) {
                    encrypted = job.device.advEncrypted || (cachedEncryptedMap[job.device.address] == true)
                    val bgc = goveeSvc?.getCharacteristic(UUID.fromString(GoveeCrypto.BGC_INFO_UUID))
                    if (bgc != null && gatt.readCharacteristic(bgc)) {
                        return
                    }
                }
                enableNotify(gatt)
            }

            private fun handleBgc(gatt: BluetoothGatt, value: ByteArray?, status: Int) {
                if (done || phase != 0 || bgcHandled) return
                bgcHandled = true
                if (status == BluetoothGatt.GATT_SUCCESS) {
                    when (GoveeCrypto.bgcEncryptVersion(value)) {
                        1 -> {
                            encrypted = true
                            cachedEncryptedMap[job.device.address] = true
                        }
                        2 -> {
                            onLog("${job.device.name}: AES-GCM (v2) not supported, trying plaintext")
                            encrypted = false
                        }
                        else -> {}
                    }
                }
                mainHandler.postDelayed({ enableNotify(gatt) }, 60)
            }

            @Deprecated("Deprecated in Java")
            override fun onCharacteristicRead(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic,
                status: Int
            ) {
                @Suppress("DEPRECATION")
                val v = characteristic.value?.copyOf()
                mainHandler.post { handleBgc(gatt, v, status) }
            }

            override fun onCharacteristicRead(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic,
                value: ByteArray,
                status: Int
            ) {
                val v = value.copyOf()
                mainHandler.post { handleBgc(gatt, v, status) }
            }

            private fun enableNotify(gatt: BluetoothGatt) {
                if (done) return
                val nc = notifyChar
                val cccd = nc?.getDescriptor(UUID.fromString(GoveePackets.CCCD_UUID))
                if (nc != null && cccd != null) {
                    gatt.setCharacteristicNotification(nc, true)
                    @Suppress("DEPRECATION")
                    cccd.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                    @Suppress("DEPRECATION")
                    if (gatt.writeDescriptor(cccd)) {
                        return
                    }
                }
                mainHandler.postDelayed({ afterNotifyReady(gatt) }, 120)
            }

            private fun afterNotifyReady(gatt: BluetoothGatt) {
                if (done || phase != 0) return
                if (isGoveeChannel && encrypted) {
                    phase = 1
                    enqueueRawWrite(gatt, GoveeCrypto.handshakeStep1())
                    mainHandler.postDelayed(step1Fallback, 4000)
                } else {
                    startSending(gatt)
                }
            }

            private fun startSending(gatt: BluetoothGatt) {
                if (done || phase == 3) return
                mainHandler.removeCallbacks(step1Fallback)
                mainHandler.removeCallbacks(step2Fallback)
                phase = 3
                mainHandler.postDelayed({ sendNextPacket(gatt) }, 150)
            }

            override fun onDescriptorWrite(
                gatt: BluetoothGatt,
                descriptor: BluetoothGattDescriptor,
                status: Int
            ) {
                if (done) return
                mainHandler.postDelayed({ afterNotifyReady(gatt) }, 180)
            }

            private fun handleNotify(gatt: BluetoothGatt, value: ByteArray?) {
                if (done || value == null) return
                when (phase) {
                    1 -> {
                        val key = GoveeCrypto.parseSessionKey(value) ?: return
                        sessionKey = key
                        mainHandler.removeCallbacks(step1Fallback)
                        phase = 2
                        enqueueRawWrite(gatt, GoveeCrypto.handshakeStep2())
                        mainHandler.postDelayed(step2Fallback, 1000)
                    }
                    2 -> {
                        if (GoveeCrypto.isStep2Ack(value)) {
                            startSending(gatt)
                        }
                    }
                    3 -> {
                        val key = sessionKey
                        if (key != null && value.size >= 20) {
                            val plain = GoveeCrypto.decrypt(value, key)
                            if ((plain[0].toInt() and 0xFF) in setOf(0x33, 0xA3)) {
                                ackReceived = true
                            }
                        }
                    }
                    else -> {}
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onCharacteristicChanged(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic
            ) {
                @Suppress("DEPRECATION")
                val v = characteristic.value?.copyOf()
                mainHandler.post { handleNotify(gatt, v) }
            }

            override fun onCharacteristicChanged(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic,
                value: ByteArray
            ) {
                val v = value.copyOf()
                mainHandler.post { handleNotify(gatt, v) }
            }

            private fun enqueueRawWrite(gatt: BluetoothGatt, data: ByteArray) {
                rawWriteQueue.addLast(data)
                drainRawWrite(gatt)
            }

            private fun drainRawWrite(gatt: BluetoothGatt) {
                if (done || writeInFlight) return
                val next = rawWriteQueue.pollFirst() ?: return
                val ch = if (job.device.spec.scheme == "playbulb" && next.size == 8 && playbulbEffectChar != null) {
                    playbulbEffectChar!!
                } else {
                    targetChar ?: return finishGatt(gatt)
                }
                val preferNoResp = isGoveeChannel || job.device.spec.scheme in setOf(
                    "mohuan", "mohuan_m", "banlanx", "banlanx601", "banlanx60x", "banlanx630", "sp110e"
                )
                ch.writeType = if (preferNoResp && (ch.properties and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) != 0) {
                    BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
                } else if ((ch.properties and BluetoothGattCharacteristic.PROPERTY_WRITE) != 0) {
                    BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                } else {
                    BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
                }
                @Suppress("DEPRECATION")
                ch.value = next
                @Suppress("DEPRECATION")
                val ok = gatt.writeCharacteristic(ch)
                if (ok) {
                    writeInFlight = true
                } else {
                    onLog(context.getString(R.string.write_err_pkt, job.device.name, pktIndex))
                    finishGatt(gatt)
                }
            }

            private fun sendNextPacket(gatt: BluetoothGatt) {
                if (done || phase != 3) return
                if (targetChar == null) return finishGatt(gatt)
                if (pktIndex >= job.packets.size) {
                    mainHandler.postDelayed({
                        val tag = when {
                            sessionKey != null && ackReceived -> " [AES✓]"
                            sessionKey != null -> " [AES]"
                            else -> ""
                        }
                        onLog(context.getString(R.string.ok_packets, job.device.name, job.packets.size) + tag)
                        finishGatt(gatt)
                    }, 550)
                    return
                }
                val plain = job.packets[pktIndex++]
                val key = sessionKey
                val data = if (isGoveeChannel && key != null && plain.size == 20) {
                    GoveeCrypto.encrypt(plain, key)
                } else {
                    plain
                }
                enqueueRawWrite(gatt, data)
            }

            override fun onCharacteristicWrite(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic,
                status: Int
            ) {
                mainHandler.post {
                    if (done) return@post
                    writeInFlight = false
                    if (status != BluetoothGatt.GATT_SUCCESS) {
                        onLog(context.getString(R.string.write_status_fmt, job.device.name, status))
                    }
                    if (rawWriteQueue.isNotEmpty()) {
                        mainHandler.postDelayed({ drainRawWrite(gatt) }, 60)
                    } else if (phase == 3) {
                        mainHandler.postDelayed({ sendNextPacket(gatt) }, 220)
                    }
                }
            }
        }, transport)
    }
}
