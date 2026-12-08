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

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val dev = result.device ?: return
            val name = result.scanRecord?.deviceName ?: dev.name ?: ""
            val low = name.lowercase()
            val hasGoveeMfg = result.scanRecord?.getManufacturerSpecificData(0x8843) != null
            val hasGoveeUuid = result.scanRecord?.serviceUuids?.contains(goveeSvcUuid) == true
            val nameMatch = listOf("govee", "ihoment", "minger", "gbk_", "h70", "h61", "h60")
                .any { low.contains(it) }

            if (!hasGoveeMfg && !hasGoveeUuid && !nameMatch) return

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
            onLog("Увімкніть Bluetooth на телефоні!")
            return
        }
        if (scanning) return
        foundMap.clear()
        scanning = true
        onLog("Сканування BLE (${durationMs / 1000} с)...")
        sc.startScan(scanCallback)
        mainHandler.postDelayed({ stopScan() }, durationMs)
    }

    fun stopScan() {
        if (!scanning) return
        scanning = false
        try {
            scanner?.stopScan(scanCallback)
        } catch (_: Exception) {}
        onLog("Сканування завершено. Знайдено: ${foundMap.size}")
    }

    fun enqueuePackets(device: GoveeDeviceItem, packets: List<ByteArray>) {
        queue.add(WriteJob(device, packets))
        processNext()
    }

    private fun processNext() {
        if (busy) return
        val job = queue.poll() ?: return
        busy = true
        onLog("Підключення до ${job.device.name}...")

        job.device.device.connectGatt(context, false, object : BluetoothGattCallback() {
            private var pktIndex = 0
            private var targetChar: BluetoothGattCharacteristic? = null

            override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
                if (newState == BluetoothProfile.STATE_CONNECTED && status == BluetoothGatt.GATT_SUCCESS) {
                    gatt.discoverServices()
                } else if (newState == BluetoothProfile.STATE_DISCONNECTED || status != BluetoothGatt.GATT_SUCCESS) {
                    onLog("${job.device.name}: відключено (status=$status)")
                    finishGatt(gatt)
                }
            }

            override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    onLog("${job.device.name}: помилка сервісів ($status)")
                    finishGatt(gatt)
                    return
                }
                val goveeSvc = gatt.getService(UUID.fromString(GoveePackets.GOVEE_SERVICE_UUID))
                val ch = goveeSvc?.getCharacteristic(UUID.fromString(GoveePackets.GOVEE_WRITE_UUID))
                    ?: gatt.getService(UUID.fromString(GoveePackets.FFE0_SERVICE_UUID))
                        ?.getCharacteristic(UUID.fromString(GoveePackets.FFE1_WRITE_UUID))

                if (ch == null) {
                    onLog("${job.device.name}: характеристику керування не знайдено")
                    finishGatt(gatt)
                    return
                }
                targetChar = ch

                // Subscribe to 2b10 notifications (required by newer Govee controllers like H70D2)
                val notifyChar = goveeSvc?.getCharacteristic(UUID.fromString(GoveePackets.GOVEE_NOTIFY_UUID))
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
                mainHandler.postDelayed({ sendNextPacket(gatt) }, 120)
            }

            private fun sendNextPacket(gatt: BluetoothGatt) {
                val ch = targetChar ?: return finishGatt(gatt)
                if (pktIndex >= job.packets.size) {
                    onLog("${job.device.name}: OK (${job.packets.size} пак.)")
                    mainHandler.postDelayed({ finishGatt(gatt) }, 350)
                    return
                }
                val data = job.packets[pktIndex++]
                ch.writeType = if ((ch.properties and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) != 0) {
                    BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
                } else {
                    BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                }
                ch.value = data
                val ok = gatt.writeCharacteristic(ch)
                if (!ok) {
                    onLog("${job.device.name}: помилка запису пакета #$pktIndex")
                    finishGatt(gatt)
                }
            }

            override fun onCharacteristicWrite(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic,
                status: Int
            ) {
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    onLog("${job.device.name}: статус запису=$status")
                }
                mainHandler.postDelayed({ sendNextPacket(gatt) }, 120)
            }

            private fun finishGatt(gatt: BluetoothGatt) {
                try { gatt.disconnect() } catch (_: Exception) {}
                try { gatt.close() } catch (_: Exception) {}
                busy = false
                mainHandler.post { processNext() }
            }
        }, BluetoothDevice.TRANSPORT_LE)
    }
}
