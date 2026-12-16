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
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var ble: GoveeBleManager
    private lateinit var txtLog: TextView
    private lateinit var txtEmpty: TextView
    private var devices: List<GoveeDeviceItem> = emptyList()
    private val lastRgbMap = HashMap<String, Triple<Int, Int, Int>>()
    private val lastModeMap = HashMap<String, Int>()
    private lateinit var adapter: DeviceAdapter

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
        if (granted.values.all { it }) {
            ble.startScan()
        } else {
            appendLog(getString(R.string.perm_required))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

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
            onDevicesUpdated = { list ->
                devices = list
                txtEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                adapter.notifyDataSetChanged()
            }
        )

        findViewById<TextView>(R.id.btnLang).apply {
            text = currentLanguageBadge()
            setOnClickListener { showLanguageDialog() }
        }
        findViewById<Button>(R.id.btnScan).setOnClickListener { ensurePermsAndScan() }
        findViewById<Button>(R.id.btnAllOn).setOnClickListener {
            devices.forEach { d -> ble.enqueuePackets(d, listOf(GoveePackets.power(true, d.spec))) }
        }
        findViewById<Button>(R.id.btnAllOff).setOnClickListener {
            devices.forEach { d -> ble.enqueuePackets(d, listOf(GoveePackets.power(false, d.spec))) }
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

    private fun currentLanguageBadge(): String {
        val appLocales = AppCompatDelegate.getApplicationLocales()
        val tag = if (!appLocales.isEmpty) {
            appLocales[0]?.language.orEmpty()
        } else {
            Locale.getDefault().language.orEmpty()
        }
        val code = when {
            tag.startsWith("uk") -> "UK"
            tag.startsWith("de") -> "DE"
            tag.startsWith("es") -> "ES"
            tag.startsWith("fr") -> "FR"
            tag.startsWith("pl") -> "PL"
            tag.startsWith("pt") -> "PT"
            tag.startsWith("zh") -> "ZH"
            else -> "EN"
        }
        return "🌐 $code"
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
                AppCompatDelegate.setApplicationLocales(targetLocales)
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun sendColor(d: GoveeDeviceItem, r: Int, g: Int, b: Int, maskOverride: Int? = null) {
        lastRgbMap[d.address] = Triple(r, g, b)
        val pkts = ArrayList<ByteArray>()
        pkts.add(GoveePackets.power(true, d.spec))
        pkts.addAll(GoveePackets.colorFramesForSpec(r, g, b, d.spec, maskOverride))
        ble.enqueuePackets(d, pkts)
    }

    private fun sendRainbowOrScene(d: GoveeDeviceItem) {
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
            val maxBits = if (d.spec.scheme == "h61a8") 16 else 24
            val clampedN = n.coerceAtMost(maxBits)
            val half = clampedN / 2
            val mask1 = (1 shl half) - 1
            val mask2 = ((1 shl clampedN) - 1) xor mask1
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

        override fun getItemCount(): Int = devices.size

        override fun onBindViewHolder(h: VH, pos: Int) {
            val d = devices[pos]
            val isIcicle = d.name.contains("H70D", ignoreCase = true)
            h.imgIcon.setImageResource(if (isIcicle) R.drawable.ic_icicle_lights else R.drawable.ic_led_strip)
            h.txtName.text = d.name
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

            h.seekBrightness.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    h.txtBriVal.text = getString(R.string.bri_value_fmt, p.coerceAtLeast(1))
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar) {
                    val lastRgb = lastRgbMap[d.address] ?: Triple(255, 255, 255)
                    ble.enqueuePackets(d, listOf(GoveePackets.brightness(sb.progress, d.spec, lastRgb)))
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
