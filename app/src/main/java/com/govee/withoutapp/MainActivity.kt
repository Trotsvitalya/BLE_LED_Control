package com.govee.withoutapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var ble: GoveeBleManager
    private lateinit var txtLog: TextView
    private var devices: List<GoveeDeviceItem> = emptyList()
    private lateinit var adapter: DeviceAdapter

    private val permLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.values.all { it }) {
            ble.startScan()
        } else {
            appendLog("Потрібні дозволи Bluetooth/Location для сканування BLE.")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        txtLog = findViewById(R.id.txtLog)
        txtLog.movementMethod = ScrollingMovementMethod()

        val recycler = findViewById<RecyclerView>(R.id.recyclerDevices)
        recycler.layoutManager = LinearLayoutManager(this)
        adapter = DeviceAdapter()
        recycler.adapter = adapter

        ble = GoveeBleManager(
            context = this,
            onLog = { msg -> runOnUiThread { appendLog(msg) } },
            onDevicesUpdated = { list ->
                devices = list
                adapter.notifyDataSetChanged()
            }
        )

        findViewById<Button>(R.id.btnScan).setOnClickListener { ensurePermsAndScan() }
        findViewById<Button>(R.id.btnAllOn).setOnClickListener {
            devices.forEach { d -> ble.enqueuePackets(d, listOf(GoveePackets.power(true))) }
        }
        findViewById<Button>(R.id.btnAllOff).setOnClickListener {
            devices.forEach { d -> ble.enqueuePackets(d, listOf(GoveePackets.power(false))) }
        }
        findViewById<Button>(R.id.btnAllRed).setOnClickListener {
            devices.forEach { d -> sendColor(d, 255, 0, 0) }
        }

        ensurePermsAndScan()
    }

    private fun ensurePermsAndScan() {
        val needed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        val missing = needed.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isEmpty()) {
            ble.startScan()
        } else {
            permLauncher.launch(needed)
        }
    }

    private fun sendColor(d: GoveeDeviceItem, r: Int, g: Int, b: Int) {
        val colorPkt = if (d.isH70D2) {
            GoveePackets.colorRgbic10(r, g, b)
        } else {
            GoveePackets.colorStandard(r, g, b)
        }
        ble.enqueuePackets(d, listOf(GoveePackets.power(true), colorPkt))
    }

    private fun appendLog(msg: String) {
        txtLog.text = "$msg\n${txtLog.text}".take(2000)
    }

    inner class DeviceAdapter : RecyclerView.Adapter<DeviceAdapter.VH>() {
        inner class VH(v: View) : RecyclerView.ViewHolder(v) {
            val txtName: TextView = v.findViewById(R.id.txtName)
            val txtMeta: TextView = v.findViewById(R.id.txtMeta)
            val txtRssi: TextView = v.findViewById(R.id.txtRssi)
            val btnOn: Button = v.findViewById(R.id.btnOn)
            val btnOff: Button = v.findViewById(R.id.btnOff)
            val btnRed: Button = v.findViewById(R.id.btnRed)
            val btnGreen: Button = v.findViewById(R.id.btnGreen)
            val btnBlue: Button = v.findViewById(R.id.btnBlue)
            val btnYellow: Button = v.findViewById(R.id.btnYellow)
            val btnPurple: Button = v.findViewById(R.id.btnPurple)
            val btnWhite: Button = v.findViewById(R.id.btnWhite)
            val seekBrightness: SeekBar = v.findViewById(R.id.seekBrightness)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_device, parent, false)
            return VH(v)
        }

        override fun getItemCount(): Int = devices.size

        override fun onBindViewHolder(h: VH, pos: Int) {
            val d = devices[pos]
            h.txtName.text = d.name
            h.txtMeta.text = "${d.address} | ${if (d.isH70D2) "RGBIC 10-seg (FF03)" else "Standard (0x02)"}"
            h.txtRssi.text = "${d.rssi} dBm"

            h.btnOn.setOnClickListener { ble.enqueuePackets(d, listOf(GoveePackets.power(true))) }
            h.btnOff.setOnClickListener { ble.enqueuePackets(d, listOf(GoveePackets.power(false))) }
            h.btnRed.setOnClickListener { sendColor(d, 255, 0, 0) }
            h.btnGreen.setOnClickListener { sendColor(d, 0, 255, 0) }
            h.btnBlue.setOnClickListener { sendColor(d, 0, 0, 255) }
            h.btnYellow.setOnClickListener { sendColor(d, 255, 200, 0) }
            h.btnPurple.setOnClickListener { sendColor(d, 180, 0, 255) }
            h.btnWhite.setOnClickListener { sendColor(d, 255, 255, 255) }

            h.seekBrightness.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {}
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar) {
                    ble.enqueuePackets(d, listOf(GoveePackets.brightness(sb.progress, d.isH70D2)))
                }
            })
        }
    }
}
