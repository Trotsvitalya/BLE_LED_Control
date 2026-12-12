package com.govee.withoutapp

import android.annotation.SuppressLint
import android.bluetooth.*
import android.bluetooth.le.*
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.ParcelUuid
import java.util.UUID
import java.util.concurrent.ConcurrentLinkedQueue

data class GoveeDeviceItem(
    val address: String,
    val name: String,
    val rssi: Int,
    val device: BluetoothDevice,
    val sku: String?,
    val spec: GoveeModelSpec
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
    private var scanning = false

    private data class WriteJob(val device: GoveeDeviceItem, val packets: List<ByteArray>)
    private val queue = ConcurrentLinkedQueue<WriteJob>()
    private var busy = false

    private val goveeSvcUuid = ParcelUuid.fromString(GoveePackets.GOVEE_SERVICE_UUID)
    private val mohuanSvcUuid = ParcelUuid.fromString(GoveePackets.MOHUAN_SERVICE_UUID)
    private val lotusSvcUuid = ParcelUuid.fromString(GoveePackets.LOTUS_SERVICE_UUID)

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val dev = result.device ?: return
            val name = result.scanRecord?.deviceName ?: dev.name ?: ""
            val low = name.lowercase()
            val hasGoveeMfg = result.scanRecord?.getManufacturerSpecificData(0x8843) != null
            val hasGoveeUuid = result.scanRecord?.serviceUuids?.contains(goveeSvcUuid) == true
            val hasMohuanUuid = result.scanRecord?.serviceUuids?.contains(mohuanSvcUuid) == true
            val hasLotusUuid = result.scanRecord?.serviceUuids?.contains(lotusSvcUuid) == true
            val nameMatch = listOf(
                "govee", "ihoment", "minger", "gbk_", "h70", "h61", "h60", "h1a",
                "bj_led", "mohuan",
                "elk-", "elk~", "elk_", "melk", "elbu", "led light strip",
                "shy-lampl", "byc-", "cs-fanled", "helk", "glx-", "mhrs-",
                "sxy-", "yd-bledw", "oy-rgbw", "el#", "jackyled",
                "ks03", "bledom", "hilight", "duoco", "lotus",
                "triones", "ledblue", "ledble", "dream~", "qhm-", "lednet", "happylighting",
                "zengge", "surplife", "magichue", "led_dmx", "dmx-", "idl-", "isp-", "ideal",
                "sp110e", "sp105e", "sp107e", "sp108e",
                "sp611e", "sp601e", "sp630e", "sp511e", "sp621e", "banlanx",
                "playbulb"
            ).any { low.contains(it) }

            if (!hasGoveeMfg && !hasGoveeUuid && !hasMohuanUuid && !hasLotusUuid && !nameMatch) return

            val sku = GoveeDeviceCatalog.extractSku(name)
            val spec = GoveeDeviceCatalog.specFor(name)
            val item = GoveeDeviceItem(
                address = dev.address,
                name = name.ifEmpty { "Govee (${dev.address})" },
                rssi = result.rssi,
                device = dev,
                sku = sku,
                spec = spec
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
        if (scanning) {
            stopScan()
            mainHandler.postDelayed({ connectAndSend(job, 1) }, 180)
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
                if (attempt < 3) {
                    onLog(context.getString(R.string.timeout_retry, job.device.name))
                    mainHandler.postDelayed({ connectAndSend(job, attempt + 1) }, 450)
                } else {
                    onLog(context.getString(R.string.timeout_failed, job.device.name))
                    busy = false
                    mainHandler.postDelayed({ processNext() }, 250)
                }
            }
        }
        mainHandler.postDelayed(timeoutRunnable, 10000)

        val transport = if (attempt >= 3) BluetoothDevice.TRANSPORT_AUTO else BluetoothDevice.TRANSPORT_LE
        activeGatt = remote.connectGatt(context, false, object : BluetoothGattCallback() {
            private var pktIndex = 0
            private var targetChar: BluetoothGattCharacteristic? = null

            private fun finishGatt(gatt: BluetoothGatt, retryStatus: Int? = null) {
                if (done) return
                done = true
                mainHandler.removeCallbacks(timeoutRunnable)
                try { gatt.disconnect() } catch (_: Exception) {}
                try { gatt.close() } catch (_: Exception) {}

                val retryable = retryStatus != null && retryStatus in setOf(8, 19, 22, 62, 133, 147)
                if (retryable && attempt < 3) {
                    onLog(context.getString(R.string.retry_status_fmt, job.device.name, retryStatus, attempt + 1))
                    mainHandler.postDelayed({ connectAndSend(job, attempt + 1) }, 450)
                } else {
                    busy = false
                    mainHandler.postDelayed({ processNext() }, 250)
                }
            }

            override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
                if (done) return
                if (newState == BluetoothProfile.STATE_CONNECTED && status == BluetoothGatt.GATT_SUCCESS) {
                    gatt.discoverServices()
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
                val goveeSvc = gatt.getService(UUID.fromString(GoveePackets.GOVEE_SERVICE_UUID))
                val lotusSvc = gatt.getService(UUID.fromString(GoveePackets.LOTUS_SERVICE_UUID))
                var ch: BluetoothGattCharacteristic? = null
                if (job.device.spec.scheme == "playbulb") {
                    val pbUuid = UUID.fromString(GoveePackets.PLAYBULB_WRITE_UUID)
                    ch = gatt.services.firstNotNullOfOrNull { it.getCharacteristic(pbUuid) }
                }
                if (ch == null && job.device.spec.scheme == "triones") {
                    for (u in GoveePackets.TRIONES_WRITE_UUIDS) {
                        val targetUuid = UUID.fromString(u)
                        ch = gatt.services.firstNotNullOfOrNull { it.getCharacteristic(targetUuid) }
                        if (ch != null) break
                    }
                }
                if (ch == null && job.device.spec.scheme == "mohuan") {
                    val ee01 = UUID.fromString(GoveePackets.MOHUAN_WRITE_UUID)
                    ch = gatt.services.firstNotNullOfOrNull { it.getCharacteristic(ee01) }
                        ?: gatt.getService(UUID.fromString(GoveePackets.MOHUAN_SERVICE_UUID))
                            ?.characteristics
                            ?.firstOrNull {
                                (it.properties and (BluetoothGattCharacteristic.PROPERTY_WRITE or BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE)) != 0
                            }
                }
                if (ch == null) {
                    ch = goveeSvc?.getCharacteristic(UUID.fromString(GoveePackets.GOVEE_WRITE_UUID))
                        ?: gatt.getService(UUID.fromString(GoveePackets.FFE0_SERVICE_UUID))
                            ?.getCharacteristic(UUID.fromString(GoveePackets.FFE1_WRITE_UUID))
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

                // Subscribe to 2b10 (Govee) or fff4 (LotusLamp) notifications when available
                val notifyChar = goveeSvc?.getCharacteristic(UUID.fromString(GoveePackets.GOVEE_NOTIFY_UUID))
                    ?: lotusSvc?.getCharacteristic(UUID.fromString(GoveePackets.LOTUS_NOTIFY_UUID))
                val cccd = notifyChar?.getDescriptor(UUID.fromString(GoveePackets.CCCD_UUID))
                if (notifyChar != null && cccd != null) {
                    gatt.setCharacteristicNotification(notifyChar, true)
                    cccd.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                    if (gatt.writeDescriptor(cccd)) {
                        return
                    }
                }
                mainHandler.postDelayed({ sendNextPacket(gatt) }, 120)
            }

            override fun onDescriptorWrite(
                gatt: BluetoothGatt,
                descriptor: BluetoothGattDescriptor,
                status: Int
            ) {
                if (done) return
                mainHandler.postDelayed({ sendNextPacket(gatt) }, 200)
            }

            override fun onCharacteristicChanged(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic
            ) {
                // Consume incoming 2b10/fff4 notifications cleanly
            }

            private fun sendNextPacket(gatt: BluetoothGatt) {
                if (done) return
                val ch = targetChar ?: return finishGatt(gatt)
                if (pktIndex >= job.packets.size) {
                    onLog(context.getString(R.string.ok_packets, job.device.name, job.packets.size))
                    mainHandler.postDelayed({ finishGatt(gatt) }, 550)
                    return
                }
                val data = job.packets[pktIndex++]
                ch.writeType = if ((ch.properties and BluetoothGattCharacteristic.PROPERTY_WRITE) != 0) {
                    BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                } else {
                    BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
                }
                ch.value = data
                val ok = gatt.writeCharacteristic(ch)
                if (!ok) {
                    onLog(context.getString(R.string.write_err_pkt, job.device.name, pktIndex))
                    finishGatt(gatt)
                }
            }

            override fun onCharacteristicWrite(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic,
                status: Int
            ) {
                if (done) return
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    onLog(context.getString(R.string.write_status_fmt, job.device.name, status))
                }
                mainHandler.postDelayed({ sendNextPacket(gatt) }, 220)
            }
        }, transport)
    }
}
