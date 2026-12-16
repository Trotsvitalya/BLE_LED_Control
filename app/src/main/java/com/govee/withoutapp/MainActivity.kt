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
import android.widget.CheckBox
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
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var ble: GoveeBleManager
    private lateinit var txtLog: TextView
    private lateinit var txtEmpty: TextView
    private var devices: List<GoveeDeviceItem> = emptyList()
    private val lastRgbMap = HashMap<String, Triple<Int, Int, Int>>()
    private data class DeviceRow(val device: GoveeDeviceItem, val selected: Boolean, val command: UiCommand?, val observation: GoveeObservation?, val favorite: Boolean)
    private fun renderRows() {
        if (!::ble.isInitialized) return
        adapter.submitList(devices.map { DeviceRow(it, ble.isAuthorized(it.address), commandStates[it.address], observations[it.address], it.address in profiles.favorites) })
    }
    private data class UiCommand(val id: Long, val status: CommandStatus)
    private val commandStates = HashMap<String, UiCommand>()
    private val requestedBrightness = HashMap<String, Int>()
    private val observations = HashMap<String, GoveeObservation>()
    private lateinit var adapter: DeviceAdapter
    private val fileResultHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private val fileExecutor = java.util.concurrent.ThreadPoolExecutor(
        1, 1, 0L, java.util.concurrent.TimeUnit.MILLISECONDS,
        java.util.concurrent.ArrayBlockingQueue<Runnable>(1),
        { task -> Thread(task, "local-files").apply { isDaemon = true } }
    )
    private fun <T> localFileTask(errorMessage: Int, action: () -> T, accept: (T) -> Unit = {}) {
        fun report() = fileResultHandler.post { if (!isDestroyed) appendLog(getString(errorMessage)) }
        try {
            fileExecutor.execute {
                try {
                    val result = action()
                    fileResultHandler.post { if (!isDestroyed) accept(result) }
                } catch (_: java.io.IOException) { report() }
                  catch (_: SecurityException) { report() }
                  catch (_: IllegalArgumentException) { report() }
            }
        } catch (_: java.util.concurrent.RejectedExecutionException) { report() }
    }
    private var profiles = LocalProfiles()
    private var activeGroup: Set<String>? = null

    private fun selectedDevices() = devices.filter { ble.isAuthorized(it.address) && (activeGroup == null || it.address in activeGroup!!) }
    private fun updateBulkControls() {
        val selected = selectedDevices()
        findViewById<Button>(R.id.btnAllOn).isEnabled = selected.any { Capability.POWER in it.support.capabilities }
        findViewById<Button>(R.id.btnAllOff).isEnabled = selected.any { Capability.POWER in it.support.capabilities }
        findViewById<Button>(R.id.btnAllRed).isEnabled = selected.any { Capability.RGB in it.support.capabilities }
    }
    private fun saveProfiles(config: LocalProfiles) {
        val encoded = try { config.encode().toString(Charsets.UTF_8) }
        catch (_: IllegalArgumentException) { appendLog(getString(R.string.configuration_invalid)); return }
        getSharedPreferences("local_profiles", MODE_PRIVATE).edit().putString("configuration", encoded).apply()
        profiles = config
        renderRows()
    }
    private fun askName(action: (String) -> Unit) {
        val input = android.widget.EditText(this).apply {
            isSingleLine = true
            filters = arrayOf(android.text.InputFilter.LengthFilter(40))
        }
        AlertDialog.Builder(this).setTitle(R.string.profile_name).setView(input)
            .setPositiveButton(R.string.apply) { _, _ ->
                try { action(input.text.toString().trim()) }
                catch (_: IllegalArgumentException) { appendLog(getString(R.string.configuration_invalid)) }
            }.setNegativeButton(R.string.cancel, null).show()
    }
    private fun showProfiles() {
        val labels = arrayOf(getString(R.string.apply_preset), getString(R.string.save_group),
            getString(R.string.choose_group), getString(R.string.all_selected),
            getString(R.string.backup_export), getString(R.string.backup_import))
        appendLog(getString(R.string.profiles_hint))
        AlertDialog.Builder(this).setTitle(R.string.local_profiles).setItems(labels) { _, which ->
            when (which) {
                0 -> AlertDialog.Builder(this).setTitle(R.string.apply_preset)
                    .setItems(profiles.presets.map { it.name }.toTypedArray()) { _, index ->
                        val preset = profiles.presets[index]
                        selectedDevices().filter { Capability.RGB in it.support.capabilities }.forEach { sendColor(it, preset.r, preset.g, preset.b) }
                    }.show()
                1 -> askName { name -> saveProfiles(profiles.copy(groups = profiles.groups + (name to selectedDevices().map { it.address }.toSet()))) }
                2 -> AlertDialog.Builder(this).setTitle(R.string.choose_group)
                    .setItems(profiles.groups.keys.toTypedArray()) { _, index ->
                        val name = profiles.groups.keys.elementAt(index)
                        activeGroup = profiles.groups.getValue(name)
                        updateBulkControls()
                        appendLog(getString(R.string.active_group, name))
                    }.show()
                3 -> { activeGroup = null; updateBulkControls(); appendLog(getString(R.string.all_selected)) }
                4 -> exportProfiles.launch("ble-led-configuration.properties")
                5 -> importProfiles.launch(arrayOf("text/plain", "application/octet-stream"))
            }
        }.show()
    }
    private val exportProfiles = registerForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) {
            val snapshot = profiles
            localFileTask(R.string.export_failed, action = {
                val stream = contentResolver.openOutputStream(uri) ?: throw java.io.IOException()
                stream.use { it.write(snapshot.encode()) }
            })
        }
    }
    private val importProfiles = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) localFileTask(R.string.configuration_invalid, action = {
            val stream = contentResolver.openInputStream(uri) ?: throw java.io.IOException()
            stream.use { LocalProfiles.decode(LocalProfiles.readBounded(it)) }
        }, accept = { parsed ->
            saveProfiles(parsed)
            activeGroup = null
            updateBulkControls()
            // Importing never selects a device, sends a command or restores a permission grant.
        })
    }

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

    private val exportDiagnostics = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            try {
                val data = org.json.JSONObject().apply {
                    put("schemaVersion", 1)
                    put("negotiatedMtu", org.json.JSONObject.NULL)
                    put("defaultMtu", 23)
                    put("firmware", org.json.JSONObject.NULL)
                    put("counters", org.json.JSONObject(ble.diagnostics.counters()))
                    put("events", org.json.JSONArray().apply {
                        ble.diagnostics.snapshot().forEach { event -> put(org.json.JSONObject().apply {
                            put("timeMs", event.timestampMs); put("device", event.device)
                            put("kind", event.kind); put("detail", event.detail)
                        }) }
                    })
                }
                val snapshot = data.toString(2)
                localFileTask(R.string.export_failed, action = {
                    val stream = contentResolver.openOutputStream(uri) ?: throw java.io.IOException()
                    stream.bufferedWriter(Charsets.UTF_8).use { it.write(snapshot) }
                })
            } catch (_: java.io.IOException) { appendLog(getString(R.string.export_failed)) }
              catch (_: SecurityException) { appendLog(getString(R.string.export_failed)) }
        }
    }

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

        txtLog = findViewById(R.id.txtLog)
        txtLog.movementMethod = ScrollingMovementMethod()
        txtLog.setOnLongClickListener {
            AlertDialog.Builder(this).setTitle(R.string.diagnostics_title)
                .setMessage(getString(R.string.diagnostics_hint))
                .setPositiveButton(R.string.export_diagnostics) { _, _ -> exportDiagnostics.launch("ble-diagnostics.json") }
                .setNegativeButton(R.string.cancel, null).show()
            true
        }
        txtEmpty = findViewById(R.id.txtEmpty)

        val recycler = findViewById<RecyclerView>(R.id.recyclerDevices)
        recycler.layoutManager = LinearLayoutManager(this)
        adapter = DeviceAdapter()
        recycler.adapter = adapter

        try {
            getSharedPreferences("local_profiles", MODE_PRIVATE).getString("configuration", null)?.let {
                profiles = LocalProfiles.decode(it.toByteArray(Charsets.UTF_8))
            }
        } catch (_: IllegalArgumentException) { appendLog(getString(R.string.configuration_invalid)) }
          catch (_: java.io.IOException) { appendLog(getString(R.string.configuration_invalid)) }

        ble = GoveeBleManager(
            context = this,
            onLog = { msg -> runOnUiThread { appendLog(msg) } },
            onDevicesUpdated = { list ->
                devices = list.sortedWith(compareByDescending<GoveeDeviceItem> { it.address in profiles.favorites }.thenByDescending { it.rssi })
                updateBulkControls()
                txtEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                renderRows()
            },
            onCommandStatus = { address, id, state ->
                if (id >= (commandStates[address]?.id ?: 0L)) {
                    commandStates[address] = UiCommand(id, state)
                    renderRows()
                }
            },
            onObservation = { address, partial ->
                val old = observations[address]
                observations[address] = (old ?: GoveeObservation()).merge(partial)
                renderRows()
            }
        )

        findViewById<TextView>(R.id.btnLang).apply {
            text = currentLanguageBadge()
            setOnClickListener { showLanguageDialog() }
        }
        findViewById<Button>(R.id.btnProfiles).setOnClickListener { showProfiles() }
        findViewById<Button>(R.id.btnScan).setOnClickListener { ensurePermsAndScan() }
        findViewById<Button>(R.id.btnAllOn).setOnClickListener {
            selectedDevices().forEach { d -> ble.enqueuePackets(d, listOf(GoveePackets.power(true, d.spec))) }
        }
        findViewById<Button>(R.id.btnAllOff).setOnClickListener {
            selectedDevices().forEach { d -> ble.enqueuePackets(d, listOf(GoveePackets.power(false, d.spec))) }
        }
        findViewById<Button>(R.id.btnAllRed).setOnClickListener {
            selectedDevices().forEach { d -> sendColor(d, 255, 0, 0) }
        }

        updateBulkControls()
        ensurePermsAndScan()
    }

    override fun onStop() {
        if (::ble.isInitialized) ble.pause()
        commandStates.clear()
        super.onStop()
    }

    override fun onDestroy() {
        fileExecutor.shutdownNow()
        fileResultHandler.removeCallbacksAndMessages(null)
        if (::ble.isInitialized) ble.close()
        super.onDestroy()
    }

    private fun ensurePermsAndScan() {
        val needed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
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

    private fun sendColor(d: GoveeDeviceItem, r: Int, g: Int, b: Int) {
        lastRgbMap[d.address] = Triple(r, g, b)
        val pkts = ArrayList<ByteArray>()
        pkts.add(GoveePackets.power(true, d.spec))
        pkts.addAll(GoveePackets.colorFramesForSpec(r, g, b, d.spec))
        ble.enqueuePackets(d, pkts, "color")
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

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
            text = getString(R.string.rgb_mode)
            gravity = Gravity.CENTER
            textSize = 13f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, dp(40), 1f).apply { marginEnd = dp(8) }
        }
        val btnModeHsv = TextView(this).apply {
            text = getString(R.string.hsv_mode)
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
            txtHex.text = getString(R.string.color_readout, r, g, b)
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
            txtH.text = getString(R.string.angle_value, hsv[0].toInt())
            txtS.text = getString(R.string.percent_value, (hsv[1] * 100).toInt())
            txtV.text = getString(R.string.percent_value, (hsv[2] * 100).toInt())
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
            txtH.text = getString(R.string.angle_value, hsv[0].toInt())
            txtS.text = getString(R.string.percent_value, (hsv[1] * 100).toInt())
            txtV.text = getString(R.string.percent_value, (hsv[2] * 100).toInt())
            updating = false
            refreshReadout()
        }

        makeGradientSlider(rgbContainer, getString(R.string.red_channel), 255, r, rBar) { r = it; syncFromRgb() }.also { sbR = it.first; txtR = it.second }
        makeGradientSlider(rgbContainer, getString(R.string.green_channel), 255, g, gBar) { g = it; syncFromRgb() }.also { sbG = it.first; txtG = it.second }
        makeGradientSlider(rgbContainer, getString(R.string.blue_channel), 255, b, bBar) { b = it; syncFromRgb() }.also { sbB = it.first; txtB = it.second }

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
        txtLog.text = getString(R.string.log_entry, msg, txtLog.text).take(2500)
    }

    private inner class DeviceAdapter : ListAdapter<DeviceRow, DeviceAdapter.VH>(object : DiffUtil.ItemCallback<DeviceRow>() {
        override fun areItemsTheSame(old: DeviceRow, new: DeviceRow) = old.device.address == new.device.address
        override fun areContentsTheSame(old: DeviceRow, new: DeviceRow) = old == new
    }) {
        inner class VH(v: View) : RecyclerView.ViewHolder(v) {
            val chkSelected: CheckBox = v.findViewById(R.id.chkSelected)
            val txtCommandState: TextView = v.findViewById(R.id.txtCommandState)
            val txtObservation: TextView = v.findViewById(R.id.txtObservation)
            val imgIcon: ImageView = v.findViewById(R.id.imgIcon)
            val txtName: TextView = v.findViewById(R.id.txtName)
            val txtMeta: TextView = v.findViewById(R.id.txtMeta)
            val txtRssi: TextView = v.findViewById(R.id.txtRssi)
            val txtBriVal: TextView = v.findViewById(R.id.txtBriVal)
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
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_device, parent, false)
            return VH(v)
        }


        override fun onBindViewHolder(h: VH, pos: Int) {
            val d = getItem(pos).device
            val caps = d.support.capabilities
            val selected = ble.isAuthorized(d.address)
            h.chkSelected.setOnCheckedChangeListener(null)
            h.chkSelected.isChecked = selected
            h.chkSelected.isEnabled = d.support.controllable
            h.chkSelected.text = getString(if (d.support.controllable) R.string.select_owned_device else R.string.unsupported_protocol)
            h.chkSelected.setOnCheckedChangeListener { _, checked -> ble.authorize(d, checked) }
            h.btnOn.isEnabled = selected && Capability.POWER in caps
            h.btnOff.isEnabled = selected && Capability.POWER in caps
            h.btnRgbPicker.isEnabled = selected && Capability.RGB in caps
            h.btnScenes.text = getString(R.string.refresh_state)
            h.btnScenes.visibility = if (Capability.READBACK in caps) View.VISIBLE else View.GONE
            h.btnScenes.isEnabled = selected
            h.btnScenes.setOnClickListener { ble.refreshState(d) }
            h.seekBrightness.isEnabled = selected && Capability.BRIGHTNESS in caps
            h.txtCommandState.text = getString(when (commandStates[d.address]?.status) {
                CommandStatus.REQUESTED -> R.string.command_requested
                CommandStatus.PENDING -> R.string.command_pending
                CommandStatus.SENT -> R.string.command_sent
                CommandStatus.UNVERIFIED -> R.string.command_unverified
                CommandStatus.FAILED -> R.string.command_failed
                else -> R.string.state_unknown
            })
            h.txtObservation.text = observations[d.address]?.let { obs ->
                getString(R.string.observed_state, obs.power?.let { getString(if (it) R.string.btn_on else R.string.btn_off) } ?: "?", obs.brightnessRaw?.toString() ?: "?", obs.rgb?.let { "${it.first},${it.second},${it.third}" } ?: "?", obs.mode?.toString() ?: "?", obs.firmware ?: "?")
            } ?: getString(R.string.state_unknown)
            val isIcicle = d.name.contains("H70D", ignoreCase = true)
            h.imgIcon.setImageResource(if (isIcicle) R.drawable.ic_icicle_lights else R.drawable.ic_led_strip)
            h.txtName.text = if (d.address in profiles.favorites) getString(R.string.favorite_name, d.name) else d.name
            h.txtName.setOnLongClickListener {
                AlertDialog.Builder(this@MainActivity).setTitle(d.name)
                    .setItems(arrayOf(getString(R.string.toggle_favorite), getString(R.string.save_color_preset))) { _, choice ->
                        if (choice == 0) {
                            val favorites = profiles.favorites.toMutableSet()
                            if (!favorites.add(d.address)) favorites.remove(d.address)
                            saveProfiles(profiles.copy(favorites = favorites))
                        } else askName { name ->
                            val rgb = lastRgbMap[d.address] ?: Triple(255, 0, 0)
                            saveProfiles(profiles.copy(presets = profiles.presets.filter { it.name != name } + ColorPreset(name, rgb.first, rgb.second, rgb.third)))
                        }
                    }.show()
                true
            }
            h.txtMeta.text = getString(R.string.device_meta, d.address, d.sku ?: "LED", d.spec.scheme)
            h.txtRssi.text = getString(R.string.signal_strength, d.rssi)

            h.btnOn.setOnClickListener { ble.enqueuePackets(d, listOf(GoveePackets.power(true, d.spec))) }
            h.btnOff.setOnClickListener { ble.enqueuePackets(d, listOf(GoveePackets.power(false, d.spec))) }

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
                view.isEnabled = selected && Capability.RGB in caps
                view.contentDescription = getString(R.string.color_swatch, r, g, b)
                view.setOnClickListener { sendColor(d, r, g, b) }
            }

            h.seekBrightness.setOnSeekBarChangeListener(null)
            if (!h.seekBrightness.isPressed) h.seekBrightness.progress = requestedBrightness[d.address] ?: 100
            h.txtBriVal.text = getString(R.string.bri_value_fmt, h.seekBrightness.progress.coerceAtLeast(1))
            h.seekBrightness.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    h.txtBriVal.text = getString(R.string.bri_value_fmt, p.coerceAtLeast(1))
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar) {
                    requestedBrightness[d.address] = sb.progress.coerceAtLeast(1)
                    ble.enqueuePackets(d, listOf(GoveePackets.brightness(sb.progress, d.spec)), "brightness")
                }
            })

        }
    }
}
