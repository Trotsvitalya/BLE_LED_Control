package com.govee.withoutapp

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.view.Gravity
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
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.DiffUtil
import com.google.android.material.bottomnavigation.BottomNavigationView
import android.widget.EditText
import android.text.InputFilter

class MainActivity : AppCompatActivity() {

    private lateinit var ble: GoveeBleManager
    private lateinit var txtLog: TextView
    private lateinit var txtEmpty: TextView
    private var devices: List<GoveeDeviceItem> = emptyList()
    private val lastRgbMap = HashMap<String, Triple<Int, Int, Int>>()
    private val lastModeMap = HashMap<String, Int>()
    private val lastBrightness = HashMap<String, Int>()
    private lateinit var adapter: DeviceAdapter
    private lateinit var savedDevices: SavedDevices
    private var selectedTab = R.id.tabScan
    private val statuses = mutableMapOf<String, DeviceStatus>()
    private data class DeviceStatus(val label: Int, val reason: Int?)
    private val observations = mutableMapOf<String, LightObservation>()
    private data class DeviceRow(val address: String, val live: GoveeDeviceItem?, val saved: SavedDevice?,
        val status: DeviceStatus?, val observation: LightObservation?)


    private val languageOptions = listOf(
        "" to "AUTO",
        "en" to "English",
        "uk" to "Українська",
        "de" to "Deutsch",
        "es" to "Español",
        "fr" to "Français",
        "pl" to "Polski",
        "pt" to "Português",
        "zh" to "中文"
    )

    private val permLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.isNotEmpty() && granted.values.all { it }) {
            ble.startScan()
        } else {
            appendLog(getString(R.string.perm_required))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        savedDevices = SavedDevices(this)
        selectedTab = savedInstanceState?.getInt("device_tab", R.id.tabScan) ?: R.id.tabScan

        txtLog = findViewById(R.id.txtLog)
        txtLog.movementMethod = ScrollingMovementMethod()
        txtEmpty = findViewById(R.id.txtEmpty)

        val recycler = findViewById<RecyclerView>(R.id.recyclerDevices)
        recycler.layoutManager = LinearLayoutManager(this)
        adapter = DeviceAdapter()
        recycler.adapter = adapter

        ble = GoveeBleManager(
            context = this,
            onLog = { msg -> runOnUiThread { appendLog(msg) } },
            onDevicesUpdated = { devices = it; renderPage() },
            onStatus = { address, status, reason -> statuses[address] = DeviceStatus(status, reason); renderPage() },
            onObservation = { address, update ->
                observations[address] = update
                renderPage()
            }
        )

        findViewById<Button>(R.id.btnLang).setOnClickListener { showLanguageDialog() }
        val version = packageManager.getPackageInfo(packageName, 0).versionName
        findViewById<TextView>(R.id.aboutVersion).text = getString(R.string.about_version, getString(R.string.app_name), version)
        findViewById<Button>(R.id.btnScan).setOnClickListener { ensurePermsAndScan() }
        findViewById<Button>(R.id.btnAllOn).setOnClickListener {
            visibleDevices().forEach { ble.enqueuePackets(it, listOf(GoveePackets.power(true, it.spec))) }
        }
        findViewById<Button>(R.id.btnAllOff).setOnClickListener {
            visibleDevices().forEach { ble.enqueuePackets(it, listOf(GoveePackets.power(false, it.spec))) }
        }
        findViewById<Button>(R.id.btnAllRainbow).setOnClickListener {
            visibleDevices().forEach { sendRainbowOrScene(it) }
        }
        findViewById<BottomNavigationView>(R.id.bottomTabs).apply {
            selectedItemId = selectedTab
            setOnItemSelectedListener { selectedTab = it.itemId; renderPage(); true }
        }
        renderPage()
        if (selectedTab != R.id.tabSettings) ensurePermsAndScan()
    }

    override fun onStart() {
        super.onStart()
        if (::ble.isInitialized) ble.resume()
    }

    override fun onStop() {
        if (::ble.isInitialized) ble.pause()
        super.onStop()
    }

    override fun onDestroy() {
        if (::ble.isInitialized) ble.close()
        super.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("device_tab", selectedTab)
        super.onSaveInstanceState(outState)
    }

    private fun visibleDevices() = if (selectedTab == R.id.tabSaved) devices.filter { savedDevices.get(it.address) != null } else devices

    private fun renderPage() {
        val settings = selectedTab == R.id.tabSettings
        val saved = selectedTab == R.id.tabSaved
        val live = devices.associateBy { it.address }
        val rows = if (saved) savedDevices.all().map { DeviceRow(it.address, live[it.address], it, statuses[it.address], observations[it.address]) }
            else devices.map { DeviceRow(it.address, it, savedDevices.get(it.address), statuses[it.address], observations[it.address]) }
        val visible = visibleDevices()
        findViewById<View>(R.id.quickPanel).visibility = if (settings) View.GONE else View.VISIBLE
        findViewById<View>(R.id.settingsPage).visibility = if (settings) View.VISIBLE else View.GONE
        findViewById<View>(R.id.recyclerDevices).visibility = if (settings) View.GONE else View.VISIBLE
        txtLog.visibility = if (settings) View.GONE else View.VISIBLE
        txtEmpty.visibility = if (!settings && rows.isEmpty()) View.VISIBLE else View.GONE
        txtEmpty.setText(if (saved) R.string.saved_empty else R.string.empty_hint)
        findViewById<TextView>(R.id.scopeLabel).setText(if (saved) R.string.saved_scope else R.string.quick_control_all)
        listOf(R.id.btnAllOn, R.id.btnAllOff).forEach { findViewById<Button>(it).isEnabled = visible.isNotEmpty() }
        findViewById<Button>(R.id.btnAllRainbow).isEnabled = visible.any { canUseRainbow(it.spec) }
        adapter.submitList(if (settings) emptyList() else rows)
    }

    private fun editSavedDevice(row: DeviceRow) {
        val advertised = row.live?.name ?: row.saved?.advertisedName ?: return
        val input = EditText(this).apply {
            isSingleLine = true
            filters = arrayOf(InputFilter.LengthFilter(40))
            setText(row.saved?.nickname ?: advertised.take(40)); selectAll()
        }
        val builder = AlertDialog.Builder(this).setTitle(R.string.device_name).setView(input)
            .setPositiveButton(R.string.apply, null).setNegativeButton(R.string.cancel, null)
        if (row.saved != null) builder.setNeutralButton(R.string.remove_device) { _, _ -> savedDevices.remove(row.address); renderPage() }
        val dialog = builder.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            try {
                savedDevices.save(SavedDevice(row.address, advertised.take(248), input.text.toString().trim()))
                dialog.dismiss(); renderPage()
            } catch (_: IllegalArgumentException) { input.error = getString(R.string.name_invalid) }
        }
    }

    private fun ensurePermsAndScan() {
        val needed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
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

    private fun showLanguageDialog() {
        val appLocales = AppCompatDelegate.getApplicationLocales()
        val activeTag = if (appLocales.isEmpty) "" else appLocales[0]?.language.orEmpty()
        val checkedIdx = languageOptions.indexOfFirst { (tag, _) ->
            if (tag.isEmpty()) activeTag.isEmpty() else activeTag.startsWith(tag)
        }.let { if (it >= 0) it else 0 }

        val labels = languageOptions.map { (tag, nativeName) ->
            if (tag.isEmpty()) getString(R.string.lang_system) else nativeName
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.lang_dialog_title))
            .setSingleChoiceItems(labels, checkedIdx) { dialog, which ->
                dialog.dismiss()
                val chosenTag = languageOptions[which].first
                val targetLocales = if (chosenTag.isEmpty()) {
                    LocaleListCompat.getEmptyLocaleList()
                } else {
                    LocaleListCompat.forLanguageTags(chosenTag)
                }
                if (targetLocales != appLocales) { ble.pause(); AppCompatDelegate.setApplicationLocales(targetLocales) }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun sendColor(d: GoveeDeviceItem, r: Int, g: Int, b: Int, maskOverride: Int? = null) {
        lastRgbMap[d.address] = Triple(r, g, b)
        val pkts = ArrayList<ByteArray>()
        pkts.add(GoveePackets.power(true, d.spec))
        pkts.addAll(GoveePackets.colorFramesForSpec(r, g, b, d.spec, maskOverride))
        ble.enqueuePackets(d, pkts, if (maskOverride == null) "color" else null)
    }

    private fun canUseRainbow(spec: GoveeModelSpec) = SegmentPolicy.width(spec.scheme) == 0 || spec.segments <= 1 || SegmentPolicy.addressable(spec)

    private fun sendRainbowOrScene(d: GoveeDeviceItem) {
        if (!canUseRainbow(d.spec)) { appendLog(getString(R.string.segment_limit)); return }
        val pkts = ArrayList<ByteArray>()
        pkts.add(GoveePackets.power(true, d.spec))
        pkts.addAll(GoveePackets.rainbowForSpec(d.spec))
        ble.enqueuePackets(d, pkts)
    }

    private fun showScenesDialog(d: GoveeDeviceItem) {
        if (d.spec.scheme == "sp110e") {
            val names = GoveePackets.SP110E_SCENES.map { it.first }.toTypedArray()
            AlertDialog.Builder(this)
                .setTitle("${d.name} — SP110E")
                .setItems(names) { _, which ->
                    val modeId = GoveePackets.SP110E_SCENES[which].second
                    lastModeMap[d.address] = modeId
                    ble.enqueuePackets(
                        d,
                        listOf(
                            GoveePackets.power(true, d.spec),
                            GoveePackets.sp110eScene(modeId)
                        )
                    )
                }
                .show()
            return
        }
        if (d.spec.scheme == "triones") {
            val names = GoveePackets.TRIONES_SCENES.map { it.first }.toTypedArray()
            AlertDialog.Builder(this)
                .setTitle("${d.name} — Triones / LEDBlue")
                .setItems(names) { _, which ->
                    val modeId = GoveePackets.TRIONES_SCENES[which].second
                    lastModeMap[d.address] = modeId
                    ble.enqueuePackets(
                        d,
                        listOf(
                            GoveePackets.power(true, d.spec),
                            GoveePackets.trionesScene(modeId, 0x08)
                        )
                    )
                }
                .show()
            return
        }
        if (d.spec.scheme in setOf("banlanx", "banlanx601", "banlanx60x", "banlanx630")) {
            val names = GoveePackets.BANLANX_SCENES.map { it.first }.toTypedArray()
            AlertDialog.Builder(this)
                .setTitle("${d.name} — BanlanX")
                .setItems(names) { _, which ->
                    val fxId = GoveePackets.BANLANX_SCENES[which].second
                    lastModeMap[d.address] = fxId
                    ble.enqueuePackets(
                        d,
                        listOf(
                            GoveePackets.power(true, d.spec),
                            GoveePackets.banlanxScene(fxId, d.spec)
                        )
                    )
                }
                .show()
            return
        }
        if (d.spec.scheme == "playbulb") {
            val names = GoveePackets.PLAYBULB_SCENES.map { it.first }.toTypedArray()
            AlertDialog.Builder(this)
                .setTitle("${d.name} — Playbulb")
                .setItems(names) { _, which ->
                    val fxId = GoveePackets.PLAYBULB_SCENES[which].second
                    lastModeMap[d.address] = fxId
                    val (lr, lg, lb) = lastRgbMap[d.address] ?: Triple(255, 0, 0)
                    ble.enqueuePackets(
                        d,
                        listOf(GoveePackets.playbulbEffect(lr, lg, lb, fxId, 0x0A))
                    )
                }
                .show()
            return
        }
        if (d.spec.scheme == "melk") {
            val isTvCamera = d.name.contains("TVLED", ignoreCase = true)
            val modesCount = GoveePackets.MELK_MODES.size
            val scenesCount = GoveePackets.MELK_SCENES.size
            val allLabels = ArrayList<String>(modesCount + scenesCount + 4)
            allLabels.addAll(GoveePackets.MELK_MODES.map { it.first })
            allLabels.addAll(GoveePackets.MELK_SCENES.map { it.first })
            if (isTvCamera) {
                allLabels.addAll(listOf(
                    "TV Camera Ambilight (Picker)",
                    "TV Camera Sync Request",
                    "TV LED Direction: CW",
                    "TV LED Direction: CCW"
                ))
            }
            AlertDialog.Builder(this)
                .setTitle("${d.name} — Symphony (MELK)")
                .setItems(allLabels.toTypedArray()) { _, which ->
                    when {
                        which < modesCount -> {
                            val modeId = GoveePackets.MELK_MODES[which].second
                            lastModeMap[d.address] = modeId
                            ble.enqueuePackets(d, listOf(GoveePackets.power(true, d.spec), GoveePackets.melkMode(modeId)))
                        }
                        which < modesCount + scenesCount -> {
                            val sceneId = GoveePackets.MELK_SCENES[which - modesCount].second
                            ble.enqueuePackets(d, listOf(GoveePackets.power(true, d.spec), GoveePackets.melkScene(sceneId)))
                        }
                        else -> {
                            val extraIdx = which - modesCount - scenesCount
                            val pkt = when (extraIdx) {
                                0 -> GoveePackets.tvCameraPickerMode()
                                1 -> GoveePackets.tvCameraRequestSync()
                                2 -> GoveePackets.tvLedDirection(true)
                                else -> GoveePackets.tvLedDirection(false)
                            }
                            ble.enqueuePackets(d, listOf(GoveePackets.power(true, d.spec), pkt))
                        }
                    }
                }
                .show()
            return
        }
        if (d.spec.scheme in setOf("lotus", "lotus_wct")) {
            val isTvCamera = d.name.contains("TVLED", ignoreCase = true)
            val baseScenes = GoveePackets.LOTUS_SCENES
            val names = if (isTvCamera) {
                (baseScenes.map { it.first } + listOf(
                    "TV Camera Ambilight (Picker)",
                    "TV Camera Sync Request",
                    "TV LED Direction: CW",
                    "TV LED Direction: CCW"
                )).toTypedArray()
            } else {
                baseScenes.map { it.first }.toTypedArray()
            }
            AlertDialog.Builder(this)
                .setTitle("${d.name} — LotusLamp X")
                .setItems(names) { _, which ->
                    if (which < baseScenes.size) {
                        val modeId = baseScenes[which].second
                        lastModeMap[d.address] = modeId
                        ble.enqueuePackets(
                            d,
                            listOf(
                                GoveePackets.power(true, d.spec),
                                GoveePackets.lotusScene(modeId)
                            )
                        )
                    } else {
                        val extraIdx = which - baseScenes.size
                        val pkt = when (extraIdx) {
                            0 -> GoveePackets.tvCameraPickerMode()
                            1 -> GoveePackets.tvCameraRequestSync()
                            2 -> GoveePackets.tvLedDirection(true)
                            else -> GoveePackets.tvLedDirection(false)
                        }
                        ble.enqueuePackets(d, listOf(GoveePackets.power(true, d.spec), pkt))
                    }
                }
                .show()
            return
        }
        if (d.spec.scheme in setOf("mohuan", "mohuan_m")) {
            val names = GoveePackets.MOHUAN_SCENES.map { it.first }.toTypedArray()
            AlertDialog.Builder(this)
                .setTitle("${d.name} — MohuanLED")
                .setItems(names) { _, which ->
                    val modeId = GoveePackets.MOHUAN_SCENES[which].second
                    lastModeMap[d.address] = modeId
                    ble.enqueuePackets(
                        d,
                        listOf(
                            GoveePackets.power(true, d.spec),
                            GoveePackets.mohuanScene(modeId, 0x04)
                        )
                    )
                }
                .show()
            return
        }
        if (d.spec.segments > 1 && d.spec.scheme in setOf("h60a6", "h61a8", "h3010", "h6061")) {
            val n = d.spec.segments
            if (!SegmentPolicy.addressable(d.spec)) {
                AlertDialog.Builder(this).setTitle(d.name).setMessage(R.string.segment_limit)
                    .setPositiveButton(android.R.string.ok, null).show()
                return
            }
            val mask1 = SegmentPolicy.full(n / 2).toInt()
            val mask2 = SegmentPolicy.full(n).toInt() xor mask1
            val options = arrayOf(
                "$n-seg Rainbow",
                "Half Red / Half Blue",
                "Half Green / Half Purple",
                "Warm Gold (All $n seg)"
            )
            AlertDialog.Builder(this)
                .setTitle(getString(R.string.rgbic_title, d.name, n))
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> sendRainbowOrScene(d)
                        1 -> ble.enqueuePackets(
                            d,
                            listOf(GoveePackets.power(true, d.spec))
                                + GoveePackets.colorFramesForSpec(255, 0, 0, d.spec, mask1)
                                + GoveePackets.colorFramesForSpec(0, 80, 255, d.spec, mask2)
                        )
                        2 -> ble.enqueuePackets(
                            d,
                            listOf(GoveePackets.power(true, d.spec))
                                + GoveePackets.colorFramesForSpec(0, 255, 80, d.spec, mask1)
                                + GoveePackets.colorFramesForSpec(180, 0, 255, d.spec, mask2)
                        )
                        3 -> sendColor(d, 255, 160, 20)
                    }
                }
                .show()
        } else {
            val isCam = listOf("H6104", "H6199", "H6054", "H605A", "H605B", "H605C", "H6099")
                .any { d.name.contains(it, ignoreCase = true) }
            val extraList = if (isCam) {
                listOf(
                    "Camera: Video Movie (All)" to GoveePackets.goveeVideoMode(game = false, part = false),
                    "Camera: Video Game (All)" to GoveePackets.goveeVideoMode(game = true, part = false),
                    "Camera: Video Movie (Part)" to GoveePackets.goveeVideoMode(game = false, part = true),
                    "Music: Classic Mic (0x01)" to GoveePackets.goveeMusicClassic(),
                    "Music: Mic (0x05)" to GoveePackets.goveeMusicMic(),
                    "Music: Spectrum (0x13)" to GoveePackets.goveeMusicNew()
                )
            } else {
                listOf(
                    "Music: Classic Mic (0x01)" to GoveePackets.goveeMusicClassic(),
                    "Music: Mic (0x05)" to GoveePackets.goveeMusicMic(),
                    "Music: Spectrum (0x13)" to GoveePackets.goveeMusicNew(),
                    "Video / Camera Mode" to GoveePackets.goveeVideoMode(game = false, part = false)
                )
            }
            val sceneNames = GoveePackets.LEGACY_SCENES.map { it.first }
            val allNames = (extraList.map { it.first } + sceneNames).toTypedArray()
            AlertDialog.Builder(this)
                .setTitle(getString(R.string.scenes_title, d.name))
                .setItems(allNames) { _, which ->
                    val pkt = if (which < extraList.size) {
                        extraList[which].second
                    } else {
                        val sceneId = GoveePackets.LEGACY_SCENES[which - extraList.size].second
                        GoveePackets.sceneLegacy(sceneId)
                    }
                    ble.enqueuePackets(d, listOf(GoveePackets.power(true, d.spec), pkt))
                }
                .show()
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun showRgbDialog(d: GoveeDeviceItem) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#16181D"))
            setPadding(dp(20), dp(16), dp(20), dp(8))
        }

        val modeRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(12) }
        }
        val btnModeRgb = TextView(this).apply {
            text = "RGB"
            gravity = Gravity.CENTER
            textSize = 13f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, dp(40), 1f).apply { marginEnd = dp(8) }
        }
        val btnModeHsv = TextView(this).apply {
            text = "HSV"
            gravity = Gravity.CENTER
            textSize = 13f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, dp(40), 1f)
        }
        modeRow.addView(btnModeRgb)
        modeRow.addView(btnModeHsv)

        val previewDrawable = GradientDrawable().apply {
            cornerRadius = dp(10).toFloat()
            setColor(Color.rgb(255, 0, 0))
            setStroke(dp(1), Color.parseColor("#242830"))
        }
        val preview = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(44))
            background = previewDrawable
        }
        val txtHex = TextView(this).apply {
            setTextColor(Color.parseColor("#F8FAFC"))
            textSize = 12f
            setPadding(0, dp(10), 0, dp(10))
        }

        val rgbContainer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val hsvContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
        }

        var r = 255
        var g = 0
        var b = 0
        val hsv = floatArrayOf(0f, 1f, 1f)
        var updating = false

        fun styleModeButtons(isHsv: Boolean) {
            val activeBg = GradientDrawable().apply {
                cornerRadius = dp(12).toFloat()
                setColor(Color.parseColor("#B7F300"))
            }
            val inactiveBg = GradientDrawable().apply {
                cornerRadius = dp(12).toFloat()
                setColor(Color.parseColor("#22262E"))
            }
            if (isHsv) {
                btnModeHsv.background = activeBg
                btnModeHsv.setTextColor(Color.parseColor("#0B0D10"))
                btnModeRgb.background = inactiveBg
                btnModeRgb.setTextColor(Color.parseColor("#F8FAFC"))
                rgbContainer.visibility = View.GONE
                hsvContainer.visibility = View.VISIBLE
            } else {
                btnModeRgb.background = activeBg
                btnModeRgb.setTextColor(Color.parseColor("#0B0D10"))
                btnModeHsv.background = inactiveBg
                btnModeHsv.setTextColor(Color.parseColor("#F8FAFC"))
                hsvContainer.visibility = View.GONE
                rgbContainer.visibility = View.VISIBLE
            }
        }

        fun makeGradientBar(colors: IntArray): GradientDrawable {
            return GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, colors).apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(2).toFloat()
            }
        }

        fun makeBarThumb(): GradientDrawable {
            return GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setSize(dp(3), dp(32))
                setColor(Color.parseColor("#E5E7EB"))
                setStroke(1, Color.parseColor("#4B5563"))
            }
        }

        val hueColors = intArrayOf(
            Color.RED, Color.YELLOW, Color.GREEN, Color.CYAN, Color.BLUE, Color.MAGENTA, Color.RED
        )
        val hueBar = makeGradientBar(hueColors)
        val satBar = makeGradientBar(intArrayOf(Color.WHITE, Color.RED))
        val valBar = makeGradientBar(intArrayOf(Color.BLACK, Color.RED))
        val rBar = makeGradientBar(intArrayOf(Color.BLACK, Color.RED))
        val gBar = makeGradientBar(intArrayOf(Color.BLACK, Color.GREEN))
        val bBar = makeGradientBar(intArrayOf(Color.BLACK, Color.BLUE))

        fun refreshReadout() {
            previewDrawable.setColor(Color.rgb(r, g, b))
            txtHex.text = String.format(
                "#%02X%02X%02X • RGB(%d,%d,%d) • HSV(%d°,%d%%,%d%%)",
                r, g, b, r, g, b,
                hsv[0].toInt(), (hsv[1] * 100).toInt(), (hsv[2] * 100).toInt()
            )
            val satStart = Color.HSVToColor(floatArrayOf(hsv[0], 0f, hsv[2]))
            val satEnd = Color.HSVToColor(floatArrayOf(hsv[0], 1f, hsv[2]))
            satBar.colors = intArrayOf(satStart, satEnd)

            val valEnd = Color.HSVToColor(floatArrayOf(hsv[0], hsv[1], 1f))
            valBar.colors = intArrayOf(Color.BLACK, valEnd)
        }

        fun makeGradientSlider(
            parent: LinearLayout,
            label: String,
            maxVal: Int,
            init: Int,
            barDrawable: GradientDrawable,
            onChange: (Int) -> Unit
        ): Pair<SeekBar, TextView> {
            val header = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, dp(6), 0, dp(2))
            }
            val lbl = TextView(this).apply {
                text = label
                setTextColor(Color.parseColor("#8E95A2"))
                textSize = 12f
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val valView = TextView(this).apply {
                text = init.toString()
                setTextColor(Color.parseColor("#B7F300"))
                textSize = 12f
            }
            header.addView(lbl)
            header.addView(valView)
            parent.addView(header)

            val emptyProgress = GradientDrawable().apply { setColor(Color.TRANSPARENT) }
            val sb = SeekBar(this).apply {
                max = maxVal
                progress = init
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(32)
                ).apply { bottomMargin = dp(4) }
                setPadding(dp(2), 0, dp(2), 0)
                background = barDrawable
                progressDrawable = emptyProgress
                thumb = makeBarThumb()
                thumbOffset = dp(1)
                splitTrack = false
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                        if (!updating) onChange(p)
                    }
                    override fun onStartTrackingTouch(s: SeekBar?) {}
                    override fun onStopTrackingTouch(s: SeekBar?) {}
                })
            }
            parent.addView(sb)
            return sb to valView
        }

        lateinit var sbR: SeekBar; lateinit var txtR: TextView
        lateinit var sbG: SeekBar; lateinit var txtG: TextView
        lateinit var sbB: SeekBar; lateinit var txtB: TextView
        lateinit var sbH: SeekBar; lateinit var txtH: TextView
        lateinit var sbS: SeekBar; lateinit var txtS: TextView
        lateinit var sbV: SeekBar; lateinit var txtV: TextView

        fun syncFromRgb() {
            updating = true
            Color.RGBToHSV(r, g, b, hsv)
            sbH.progress = hsv[0].toInt()
            sbS.progress = (hsv[1] * 100).toInt()
            sbV.progress = (hsv[2] * 100).toInt()
            txtR.text = r.toString()
            txtG.text = g.toString()
            txtB.text = b.toString()
            txtH.text = "${hsv[0].toInt()}°"
            txtS.text = "${(hsv[1] * 100).toInt()}%"
            txtV.text = "${(hsv[2] * 100).toInt()}%"
            updating = false
            refreshReadout()
        }

        fun syncFromHsv() {
            updating = true
            val c = Color.HSVToColor(hsv)
            r = Color.red(c)
            g = Color.green(c)
            b = Color.blue(c)
            sbR.progress = r
            sbG.progress = g
            sbB.progress = b
            txtR.text = r.toString()
            txtG.text = g.toString()
            txtB.text = b.toString()
            txtH.text = "${hsv[0].toInt()}°"
            txtS.text = "${(hsv[1] * 100).toInt()}%"
            txtV.text = "${(hsv[2] * 100).toInt()}%"
            updating = false
            refreshReadout()
        }

        makeGradientSlider(rgbContainer, "Red (R)", 255, r, rBar) { r = it; syncFromRgb() }.also { sbR = it.first; txtR = it.second }
        makeGradientSlider(rgbContainer, "Green (G)", 255, g, gBar) { g = it; syncFromRgb() }.also { sbG = it.first; txtG = it.second }
        makeGradientSlider(rgbContainer, "Blue (B)", 255, b, bBar) { b = it; syncFromRgb() }.also { sbB = it.first; txtB = it.second }

        makeGradientSlider(hsvContainer, getString(R.string.hue_label), 360, 0, hueBar) {
            hsv[0] = it.toFloat(); syncFromHsv()
        }.also { sbH = it.first; txtH = it.second }
        makeGradientSlider(hsvContainer, getString(R.string.sat_label), 100, 100, satBar) {
            hsv[1] = it / 100f; syncFromHsv()
        }.also { sbS = it.first; txtS = it.second }
        makeGradientSlider(hsvContainer, getString(R.string.val_label), 100, 100, valBar) {
            hsv[2] = it / 100f; syncFromHsv()
        }.also { sbV = it.first; txtV = it.second }

        btnModeRgb.setOnClickListener { styleModeButtons(false) }
        btnModeHsv.setOnClickListener { styleModeButtons(true) }

        box.addView(modeRow)
        box.addView(preview)
        box.addView(txtHex)
        box.addView(rgbContainer)
        box.addView(hsvContainer)

        styleModeButtons(true)
        syncFromRgb()

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.color_dialog_title, d.name))
            .setView(box)
            .setPositiveButton(getString(R.string.apply)) { _, _ -> sendColor(d, r, g, b) }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun appendLog(msg: String) {
        txtLog.text = "$msg\n${txtLog.text}".take(2500)
    }

    private inner class DeviceAdapter : ListAdapter<DeviceRow, DeviceAdapter.VH>(object : DiffUtil.ItemCallback<DeviceRow>() {
        override fun areItemsTheSame(old: DeviceRow, new: DeviceRow) = old.address == new.address
        override fun areContentsTheSame(old: DeviceRow, new: DeviceRow) = old == new
    }) {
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
            val swatchRed: View = v.findViewById(R.id.swatchRed)
            val swatchOrange: View = v.findViewById(R.id.swatchOrange)
            val swatchYellow: View = v.findViewById(R.id.swatchYellow)
            val swatchGreen: View = v.findViewById(R.id.swatchGreen)
            val swatchCyan: View = v.findViewById(R.id.swatchCyan)
            val swatchBlue: View = v.findViewById(R.id.swatchBlue)
            val swatchPurple: View = v.findViewById(R.id.swatchPurple)
            val swatchWhite: View = v.findViewById(R.id.swatchWhite)
            val seekBrightness: SeekBar = v.findViewById(R.id.seekBrightness)
            val seekTemp: SeekBar = v.findViewById(R.id.seekTemp)
            val layoutSpeed: View = v.findViewById(R.id.layoutSpeed)
            val txtSpeedVal: TextView = v.findViewById(R.id.txtSpeedVal)
            val seekSpeed: SeekBar = v.findViewById(R.id.seekSpeed)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_device, parent, false)
            return VH(v)
        }

        override fun onBindViewHolder(h: VH, pos: Int) {
            val row = getItem(pos)
            val d = row.live
            h.itemView.findViewById<Button>(R.id.btnSaveDevice).apply {
                setText(if (row.saved == null) R.string.save_device else R.string.edit_device)
                setOnClickListener { editSavedDevice(row) }
            }
            val status = h.itemView.findViewById<TextView>(R.id.deviceStatus)
            status.text = if (d == null) getString(R.string.device_offline) else row.status?.let {
                listOfNotNull(getString(it.label), it.reason?.let(::getString)).joinToString("\n")
            }.orEmpty()
            status.visibility = if (status.text.isEmpty()) View.GONE else View.VISIBLE
            val observation = h.itemView.findViewById<TextView>(R.id.deviceObservation)
            val supportsState = StateReadback.supports(d?.sku ?: GoveeDeviceCatalog.extractSku(row.saved?.advertisedName.orEmpty()))
            observation.visibility = if (supportsState) View.VISIBLE else View.GONE
            observation.text = row.observation?.let { record ->
                val whenObserved = java.text.DateFormat.getDateTimeInstance().format(java.util.Date(record.observedAt))
                val values = getString(R.string.observed_values,
                    record.power?.let { getString(if (it) R.string.btn_on else R.string.btn_off) } ?: "—",
                    record.brightness?.toString() ?: "—", record.rgb?.let { "${it.first}, ${it.second}, ${it.third}" } ?: "—",
                    record.mode?.toString() ?: "—", record.firmware ?: "—")
                getString(R.string.status_lines, getString(R.string.observed_at, whenObserved), values)
            } ?: getString(R.string.state_unknown)
            h.itemView.findViewById<Button>(R.id.btnRefreshState).apply {
                visibility = if (d != null && supportsState) View.VISIBLE else View.GONE
                setOnClickListener { d?.let(ble::refreshState) }
            }
            h.itemView.findViewById<View>(R.id.deviceControls).visibility = if (d == null) View.GONE else View.VISIBLE
            h.txtRssi.visibility = if (d == null) View.GONE else View.VISIBLE
            if (d == null) {
                h.txtName.text = row.saved?.nickname
                h.txtMeta.text = row.saved?.advertisedName
                return
            }
            val isIcicle = d.name.contains("H70D", ignoreCase = true)
            h.imgIcon.setImageResource(if (isIcicle) R.drawable.ic_icicle_lights else R.drawable.ic_led_strip)
            h.txtName.text = row.saved?.nickname ?: d.name
            val segInfo = if (d.spec.segments > 0) " • ${d.spec.segments} seg" else ""
            h.txtMeta.text = "${d.address} • ${d.sku ?: "LED"} (${d.spec.scheme}$segInfo)"
            h.txtRssi.text = "${d.rssi} dBm"

            h.btnOn.setOnClickListener { ble.enqueuePackets(d, listOf(GoveePackets.power(true, d.spec))) }
            h.btnOff.setOnClickListener { ble.enqueuePackets(d, listOf(GoveePackets.power(false, d.spec))) }
            h.btnScenes.setOnClickListener { showScenesDialog(d) }
            h.btnRgbPicker.setOnClickListener { showRgbDialog(d) }

            val swatches = listOf(
                Triple(h.swatchRed, 255, Pair(0, 0)),
                Triple(h.swatchOrange, 255, Pair(110, 0)),
                Triple(h.swatchYellow, 255, Pair(210, 0)),
                Triple(h.swatchGreen, 0, Pair(255, 0)),
                Triple(h.swatchCyan, 0, Pair(255, 255)),
                Triple(h.swatchBlue, 0, Pair(80, 255)),
                Triple(h.swatchPurple, 180, Pair(0, 255)),
                Triple(h.swatchWhite, 255, Pair(255, 255))
            )
            for ((view, r, gb) in swatches) {
                val (g, b) = gb
                view.backgroundTintList = ColorStateList.valueOf(Color.rgb(r, g, b))
                view.setOnClickListener { sendColor(d, r, g, b) }
            }

            h.seekBrightness.setOnSeekBarChangeListener(null)
            if (!h.seekBrightness.isPressed) h.seekBrightness.progress = lastBrightness[d.address] ?: 100
            h.txtBriVal.text = getString(R.string.bri_value_fmt, h.seekBrightness.progress.coerceAtLeast(1))
            h.seekBrightness.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    h.txtBriVal.text = getString(R.string.bri_value_fmt, p.coerceAtLeast(1))
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar) {
                    lastBrightness[d.address] = sb.progress
                    val lastRgb = lastRgbMap[d.address] ?: Triple(255, 255, 255)
                    ble.enqueuePackets(d, listOf(GoveePackets.brightness(sb.progress, d.spec, lastRgb)), "brightness")
                }
            })

            h.seekTemp.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    val k = 2000 + p * 100
                    h.txtTempVal.text = getString(R.string.temp_value_fmt, k)
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar) {
                    val k = 2000 + sb.progress * 100
                    ble.enqueuePackets(
                        d,
                        listOf(GoveePackets.power(true, d.spec)) + GoveePackets.colorTempFramesForSpec(k, d.spec)
                    )
                }
            })

            if (GoveePackets.supportsSpeed(d.spec)) {
                h.layoutSpeed.visibility = View.VISIBLE
                h.seekSpeed.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                        h.txtSpeedVal.text = "${p + 1}%"
                    }
                    override fun onStartTrackingTouch(sb: SeekBar?) {}
                    override fun onStopTrackingTouch(sb: SeekBar) {
                        val sp = sb.progress + 1
                        val lastRgb = lastRgbMap[d.address] ?: Triple(255, 0, 0)
                        val pkt = GoveePackets.speedForSpec(sp, d.spec, lastModeMap[d.address], lastRgb)
                        if (pkt != null) {
                            ble.enqueuePackets(d, listOf(pkt))
                        }
                    }
                })
            } else {
                h.layoutSpeed.visibility = View.GONE
            }
        }
    }
}
