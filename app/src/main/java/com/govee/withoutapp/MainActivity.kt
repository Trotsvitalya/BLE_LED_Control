package com.govee.withoutapp

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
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
        findViewById<Button>(R.id.btnAllRainbow).setOnClickListener {
            devices.forEach { d -> sendRainbowOrScene(d) }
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

    private fun sendColor(d: GoveeDeviceItem, r: Int, g: Int, b: Int, maskOverride: Int? = null) {
        val colorPkt = GoveePackets.colorForSpec(r, g, b, d.spec, maskOverride)
        ble.enqueuePackets(d, listOf(GoveePackets.power(true), colorPkt))
    }

    private fun sendRainbowOrScene(d: GoveeDeviceItem) {
        val pkts = ArrayList<ByteArray>()
        pkts.add(GoveePackets.power(true))
        pkts.addAll(GoveePackets.rainbowForSpec(d.spec))
        ble.enqueuePackets(d, pkts)
    }

    private fun showScenesDialog(d: GoveeDeviceItem) {
        if (d.spec.segments > 1 && d.spec.scheme in setOf("h60a6", "h61a8", "h3010", "h6061")) {
            val n = d.spec.segments
            val half = n / 2
            val mask1 = (1 shl half) - 1
            val mask2 = ((1 shl n) - 1) xor mask1
            val options = arrayOf(
                "$n-сегментна Веселка",
                "Перша половина Червона, друга Синя",
                "Перша половина Зелена, друга Фіолетова",
                "Тепле золото (Всі $n сегм.)"
            )
            AlertDialog.Builder(this)
                .setTitle("${d.name} — RGBIC ($n сегм.)")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> sendRainbowOrScene(d)
                        1 -> ble.enqueuePackets(
                            d,
                            listOf(
                                GoveePackets.power(true),
                                GoveePackets.colorForSpec(255, 0, 0, d.spec, mask1),
                                GoveePackets.colorForSpec(0, 80, 255, d.spec, mask2)
                            )
                        )
                        2 -> ble.enqueuePackets(
                            d,
                            listOf(
                                GoveePackets.power(true),
                                GoveePackets.colorForSpec(0, 255, 80, d.spec, mask1),
                                GoveePackets.colorForSpec(180, 0, 255, d.spec, mask2)
                            )
                        )
                        3 -> sendColor(d, 255, 160, 20)
                    }
                }
                .show()
        } else {
            val names = GoveePackets.LEGACY_SCENES.map { it.first }.toTypedArray()
            AlertDialog.Builder(this)
                .setTitle("${d.name} — Вбудовані сцени")
                .setItems(names) { _, which ->
                    val sceneId = GoveePackets.LEGACY_SCENES[which].second
                    ble.enqueuePackets(d, listOf(GoveePackets.power(true), GoveePackets.sceneLegacy(sceneId)))
                }
                .show()
        }
    }

    private fun showRgbDialog(d: GoveeDeviceItem) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 12)
        }
        val preview = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 90)
            setBackgroundColor(Color.rgb(255, 0, 0))
        }
        val txtHex = TextView(this).apply {
            text = "#FF0000 (255, 0, 0)"
            setPadding(0, 12, 0, 12)
        }
        var r = 255; var g = 0; var b = 0
        fun refresh() {
            preview.setBackgroundColor(Color.rgb(r, g, b))
            txtHex.text = String.format("#%02X%02X%02X (%d, %d, %d)", r, g, b, r, g, b)
        }
        fun makeSlider(label: String, init: Int, onChange: (Int) -> Unit): SeekBar {
            box.addView(TextView(this).apply { text = label })
            val sb = SeekBar(this).apply {
                max = 255
                progress = init
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                        onChange(p); refresh()
                    }
                    override fun onStartTrackingTouch(s: SeekBar?) {}
                    override fun onStopTrackingTouch(s: SeekBar?) {}
                })
            }
            box.addView(sb)
            return sb
        }
        box.addView(preview)
        box.addView(txtHex)
        makeSlider("Red (R)", r) { r = it }
        makeSlider("Green (G)", g) { g = it }
        makeSlider("Blue (B)", b) { b = it }

        AlertDialog.Builder(this)
            .setTitle("${d.name} — Кастомний RGB")
            .setView(box)
            .setPositiveButton("Застосувати") { _, _ -> sendColor(d, r, g, b) }
            .setNegativeButton("Скасувати", null)
            .show()
    }

    private fun appendLog(msg: String) {
        txtLog.text = "$msg\n${txtLog.text}".take(2500)
    }

    inner class DeviceAdapter : RecyclerView.Adapter<DeviceAdapter.VH>() {
        inner class VH(v: View) : RecyclerView.ViewHolder(v) {
            val imgIcon: ImageView = v.findViewById(R.id.imgIcon)
            val txtName: TextView = v.findViewById(R.id.txtName)
            val txtMeta: TextView = v.findViewById(R.id.txtMeta)
            val txtRssi: TextView = v.findViewById(R.id.txtRssi)
            val txtBriVal: TextView = v.findViewById(R.id.txtBriVal)
            val txtTempVal: TextView = v.findViewById(R.id.txtTempVal)
            val btnOn: Button = v.findViewById(R.id.btnOn)
            val btnOff: Button = v.findViewById(R.id.btnOff)
            val btnScenes: Button = v.findViewById(R.id.btnScenes)
            val btnRgbPicker: Button = v.findViewById(R.id.btnRgbPicker)
            val btnRed: Button = v.findViewById(R.id.btnRed)
            val btnGreen: Button = v.findViewById(R.id.btnGreen)
            val btnBlue: Button = v.findViewById(R.id.btnBlue)
            val btnYellow: Button = v.findViewById(R.id.btnYellow)
            val btnCyan: Button = v.findViewById(R.id.btnCyan)
            val btnPurple: Button = v.findViewById(R.id.btnPurple)
            val btnWhite: Button = v.findViewById(R.id.btnWhite)
            val seekBrightness: SeekBar = v.findViewById(R.id.seekBrightness)
            val seekTemp: SeekBar = v.findViewById(R.id.seekTemp)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_device, parent, false)
            return VH(v)
        }

        override fun getItemCount(): Int = devices.size

        override fun onBindViewHolder(h: VH, pos: Int) {
            val d = devices[pos]
            val isIcicle = d.name.contains("H70D", ignoreCase = true)
            h.imgIcon.setImageResource(if (isIcicle) R.drawable.ic_icicle_lights else R.drawable.ic_led_strip)
            h.txtName.text = d.name
            val segInfo = if (d.spec.segments > 0) " | ${d.spec.segments} seg" else ""
            h.txtMeta.text = "${d.address} | ${d.sku ?: "Govee"} (${d.spec.scheme}$segInfo)"
            h.txtRssi.text = "${d.rssi} dBm"

            h.btnOn.setOnClickListener { ble.enqueuePackets(d, listOf(GoveePackets.power(true))) }
            h.btnOff.setOnClickListener { ble.enqueuePackets(d, listOf(GoveePackets.power(false))) }
            h.btnScenes.setOnClickListener { showScenesDialog(d) }
            h.btnRgbPicker.setOnClickListener { showRgbDialog(d) }

            h.btnRed.setOnClickListener { sendColor(d, 255, 0, 0) }
            h.btnGreen.setOnClickListener { sendColor(d, 0, 255, 0) }
            h.btnBlue.setOnClickListener { sendColor(d, 0, 0, 255) }
            h.btnYellow.setOnClickListener { sendColor(d, 255, 200, 0) }
            h.btnCyan.setOnClickListener { sendColor(d, 0, 255, 255) }
            h.btnPurple.setOnClickListener { sendColor(d, 180, 0, 255) }
            h.btnWhite.setOnClickListener { sendColor(d, 255, 255, 255) }

            h.seekBrightness.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    h.txtBriVal.text = "Яскр: ${p.coerceAtLeast(1)}%"
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar) {
                    ble.enqueuePackets(d, listOf(GoveePackets.brightness(sb.progress, d.spec)))
                }
            })

            h.seekTemp.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    val k = 2000 + p * 100
                    h.txtTempVal.text = "Білий: ${k}K"
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar) {
                    val k = 2000 + sb.progress * 100
                    ble.enqueuePackets(d, listOf(GoveePackets.power(true), GoveePackets.colorTempForSpec(k, d.spec)))
                }
            })
        }
    }
}
