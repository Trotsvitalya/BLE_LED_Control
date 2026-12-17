import SwiftUI

struct ContentView: View {
    @StateObject private var ble = BleLedManager()
    @ObservedObject private var l10n = LocalizationManager.shared
    @State private var lastRgbMap: [UUID: RgbColor] = [:]
    @State private var lastModeMap: [UUID: Int] = [:]
    @State private var colorPickerDevice: LedDeviceItem?
    @State private var scenesDevice: LedDeviceItem?
    @State private var showLanguageSheet: Bool = false

    @Environment(\.scenePhase) private var scenePhase
    @State private var tab: Page = .scan
    @State private var saved = SavedLight.load()
    @State private var editing: SavedLight?
    @State private var showSegmentLimit = false

    private enum Page: CaseIterable, Hashable {
        case scan, saved, settings
        var icon: String {
            switch self { case .scan: return "magnifyingglass"; case .saved: return "bookmark.fill"; case .settings: return "gearshape.fill" }
        }
        var label: String {
            switch self { case .scan: return "tab_scan"; case .saved: return "tab_saved"; case .settings: return "tab_settings" }
        }
    }

    private var visibleDevices: [LedDeviceItem] {
        tab == .saved ? ble.devices.filter { device in saved.contains { $0.id == device.id } } : ble.devices
    }

    var body: some View {
        ZStack {
            AppColors.bg.ignoresSafeArea()
            VStack(spacing: 12) {
                headerView
                if tab == .settings {
                    settingsView
                } else {
                    quickControlCard
                    deviceList
                    logBoxView
                }
                bottomTabs
            }
            .padding(.horizontal, 16)
            .padding(.vertical, 10)
        }
        .onChange(of: scenePhase) { phase in
            if phase == .active { ble.resume() }
            if phase == .background { ble.suspend() }
        }
        .onDisappear { ble.suspend() }
        .onAppear { if scenePhase == .active { ble.resume() } }
        .onChange(of: l10n.selectedCode) { _ in
            ble.suspend()
            if scenePhase == .active { ble.resume() }
        }
        .sheet(item: $editing) { device in
            DeviceNameSheet(device: device, canSave: saved.count < 256 || saved.contains { $0.id == device.id },
                            canRemove: saved.contains { $0.id == device.id }) { result in
                if let result = result {
                    if let index = saved.firstIndex(where: { $0.id == result.id }) { saved[index] = result }
                    else { saved.append(result) }
                } else { saved.removeAll { $0.id == device.id } }
                SavedLight.store(saved)
            }
        }
        .alert(l10n.tr("segment_limit"), isPresented: $showSegmentLimit) { Button(l10n.tr("cancel"), role: .cancel) {} }
        .sheet(item: $colorPickerDevice) { device in
            ColorPickerSheet(
                device: device,
                initialRgb: lastRgbMap[device.id] ?? RgbColor(r: 255, g: 0, b: 0),
                onApply: { rgb in
                    sendColor(device: device, rgb: rgb)
                }
            )
        }
        .sheet(item: $scenesDevice) { device in
            ScenesSheet(
                device: device,
                lastRgb: lastRgbMap[device.id] ?? RgbColor(r: 255, g: 0, b: 0)
            ) { modeId, packets in
                if let modeId = modeId {
                    lastModeMap[device.id] = modeId
                }
                ble.enqueuePackets(device: device, packets: packets)
            }
        }
        .sheet(isPresented: $showLanguageSheet) {
            LanguagePickerSheet()
        }
    }

    private var bottomTabs: some View {
        HStack(spacing: 8) {
            ForEach(Page.allCases, id: \.self) { page in
                Button { tab = page } label: {
                    Image(systemName: page.icon)
                        .font(.system(size: 20, weight: .semibold))
                        .foregroundColor(tab == page ? AppColors.accent : AppColors.textSecondary)
                        .frame(maxWidth: .infinity, minHeight: 48)
                        .background(tab == page ? AppColors.cardElevated : Color.clear)
                        .cornerRadius(12)
                }
                .accessibilityLabel(Text(l10n.tr(page.label)))
                .accessibilityAddTraits(tab == page ? .isSelected : [])
            }
        }
        .buttonStyle(.plain)
        .padding(4)
        .background(AppColors.card)
        .cornerRadius(16)
    }

    private var settingsView: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                Button { showLanguageSheet = true } label: {
                    Label(l10n.tr("lang_dialog_title"), systemImage: "globe")
                }
                .tint(AppColors.accent)
                Text(l10n.tr("about_title")).font(.title2.bold())
                let version = Bundle.main.object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String ?? ""
                Text("\(l10n.tr("app_name")) · \(version)").foregroundColor(AppColors.accent)
                Text(l10n.tr("about_body"))
            }
            .foregroundColor(AppColors.textPrimary)
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(16)
        }
    }

    @ViewBuilder private var deviceList: some View {
        if tab == .saved ? saved.isEmpty : visibleDevices.isEmpty {
            emptyStateView
        } else {
            ScrollView {
                LazyVStack(spacing: 12) {
                    if tab == .saved {
                        ForEach(saved) { record in
                            if let device = ble.devices.first(where: { $0.id == record.id }) {
                                deviceCard(device, record: record)
                            } else {
                                VStack(alignment: .leading, spacing: 8) {
                                    Text(record.nickname).font(.headline)
                                    Text(l10n.tr("device_offline")).foregroundColor(AppColors.textSecondary)
                                    observationText(record.id)
                                    Button(l10n.tr("edit_device")) { editing = record }.tint(AppColors.accent)
                                }
                                .frame(maxWidth: .infinity, alignment: .leading)
                                .padding(14).background(AppColors.card).cornerRadius(16)
                                .foregroundColor(AppColors.textPrimary)
                            }
                        }
                    } else {
                        ForEach(visibleDevices) { device in deviceCard(device, record: saved.first { $0.id == device.id }) }
                    }
                }
                .padding(.vertical, 2)
            }
        }
    }

    private func deviceCard(_ device: LedDeviceItem, record: SavedLight?) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            DeviceCardView(device: device, nickname: record?.nickname,
                onPower: { ble.enqueuePackets(device: device, packets: [LedPackets.power(on: $0, spec: device.spec)]) },
                onScenes: {
                    if LedPackets.segmentWidth(device.spec.scheme) > 0 && device.spec.segments > 1 && !LedPackets.addressable(device.spec) {
                        showSegmentLimit = true
                    } else { scenesDevice = device }
                },
                onColorPicker: { colorPickerDevice = device },
                onQuickColor: { sendColor(device: device, rgb: $0) },
                onBrightness: { percent in
                    let rgb = lastRgbMap[device.id] ?? RgbColor(r: 255, g: 255, b: 255)
                    ble.enqueuePackets(device: device, packets: [LedPackets.brightness(percent: percent, spec: device.spec, lastRgb: rgb)], coalesceKey: "brightness")
                },
                onColorTemp: { kelvin in
                    let packets = [LedPackets.power(on: true, spec: device.spec)] + LedPackets.colorTempFramesForSpec(kelvin: kelvin, spec: device.spec)
                    ble.enqueuePackets(device: device, packets: packets)
                },
                onSpeed: { percent in
                    let rgb = lastRgbMap[device.id] ?? RgbColor(r: 255, g: 0, b: 0)
                    if let packet = LedPackets.speedForSpec(percent: percent, spec: device.spec, lastMode: lastModeMap[device.id], lastRgb: rgb) {
                        ble.enqueuePackets(device: device, packets: [packet])
                    }
                })
            VStack(alignment: .leading, spacing: 6) {
                if let result = ble.statuses[device.id] { Text(l10n.tr(result)).font(.footnote) }
                if let reason = ble.failureReasons[device.id] { Text(l10n.tr(reason)).font(.footnote) }
                if StateReadback.supports(device.sku) {
                    if ble.observations[device.id] == nil { Text(l10n.tr("state_unknown")).font(.footnote) }
                    observationText(device.id)
                    Button(l10n.tr("refresh_state")) { ble.refreshState(device) }
                }
                Button(l10n.tr(record == nil ? "save_device" : "edit_device")) {
                    editing = record ?? SavedLight(id: device.id, nickname: String(device.name.prefix(40)))
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.horizontal, 14).padding(.bottom, 10)
            .foregroundColor(AppColors.textSecondary).tint(AppColors.accent)
        }
        .background(AppColors.card).cornerRadius(16)
    }

    @ViewBuilder private func observationText(_ id: UUID) -> some View {
        if let record = ble.observations[id] {
            let power = record.power.map { l10n.tr($0 ? "btn_on" : "btn_off") } ?? "—"
            let brightness = record.brightness.map { String($0) } ?? "—"
            let rgb = record.rgb.map { "\($0.r), \($0.g), \($0.b)" } ?? "—"
            let mode = record.mode.map { String($0) } ?? "—"
            Text(String(format: l10n.tr("observed_at"), DateFormatter.localizedString(from: record.observedAt, dateStyle: .short, timeStyle: .medium)))
                .font(.footnote)
            Text(String(format: l10n.tr("observed_values"), power, brightness, rgb, mode, record.firmware ?? "—"))
                .font(.footnote)
        }
    }

    private var headerView: some View {
        HStack(alignment: .center, spacing: 8) {
            VStack(alignment: .leading, spacing: 2) {
                Text(l10n.tr("app_name"))
                    .font(.system(size: 22, weight: .bold))
                    .foregroundColor(AppColors.textPrimary)
                Text(l10n.tr("subtitle_models"))
                    .font(.system(size: 12))
                    .foregroundColor(AppColors.textSecondary)
                    .lineLimit(1)
            }
            Spacer()
            Text(ble.bluetoothReady ? "BLE" : "OFF")
                .font(.system(size: 11, weight: .bold))
                .foregroundColor(ble.bluetoothReady ? AppColors.accent : AppColors.danger)
                .padding(.horizontal, 10)
                .padding(.vertical, 5)
                .background(AppColors.cardElevated)
                .cornerRadius(12)
                .overlay(
                    RoundedRectangle(cornerRadius: 12)
                        .stroke(AppColors.border, lineWidth: 1)
                )
        }
    }

    private var quickControlCard: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text(l10n.tr(tab == .saved ? "saved_scope" : "quick_control_all"))
                .font(.system(size: 12, weight: .semibold))
                .foregroundColor(AppColors.textSecondary)

            HStack(spacing: 8) {
                quickChip(title: l10n.tr("btn_on"), fg: AppColors.textPrimary, bg: AppColors.cardElevated) {
                    for d in visibleDevices {
                        ble.enqueuePackets(device: d, packets: [LedPackets.power(on: true, spec: d.spec)])
                    }
                }
                quickChip(title: l10n.tr("btn_off"), fg: AppColors.textPrimary, bg: AppColors.cardElevated) {
                    for d in visibleDevices {
                        ble.enqueuePackets(device: d, packets: [LedPackets.power(on: false, spec: d.spec)])
                    }
                }
                quickChip(title: l10n.tr("btn_rainbow"), fg: AppColors.accent, bg: Color(hex: 0x1E2610)) {
                    for d in visibleDevices {
                        let frames = LedPackets.rainbowForSpec(d.spec)
                        if frames.isEmpty { showSegmentLimit = true; continue }
                        ble.enqueuePackets(device: d, packets: [LedPackets.power(on: true, spec: d.spec)] + frames)
                    }
                }
            }

            Button(action: {
                ble.startScan()
            }) {
                HStack(spacing: 8) {
                    if ble.isScanning {
                        ProgressView()
                            .progressViewStyle(CircularProgressViewStyle(tint: AppColors.bg))
                            .scaleEffect(0.85)
                    } else {
                        Image(systemName: "dot.radiowaves.left.and.right")
                            .font(.system(size: 14, weight: .bold))
                    }
                    Text(l10n.tr("btn_scan"))
                        .font(.system(size: 15, weight: .bold))
                }
                .foregroundColor(AppColors.bg)
                .frame(maxWidth: .infinity, minHeight: 46)
                .background(AppColors.accent)
                .cornerRadius(14)
            }
        }
        .padding(14)
        .background(AppColors.card)
        .cornerRadius(16)
        .overlay(
            RoundedRectangle(cornerRadius: 16)
                .stroke(AppColors.border, lineWidth: 1)
        )
    }

    private func quickChip(title: String, fg: Color, bg: Color, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title)
                .font(.system(size: 12, weight: .semibold))
                .lineLimit(1)
                .minimumScaleFactor(0.75)
                .foregroundColor(fg)
                .frame(maxWidth: .infinity, minHeight: 38)
                .background(bg)
                .cornerRadius(11)
                .overlay(
                    RoundedRectangle(cornerRadius: 11)
                        .stroke(AppColors.border, lineWidth: 1)
                )
        }
        .disabled(visibleDevices.isEmpty)
    }

    private var emptyStateView: some View {
        VStack(spacing: 10) {
            Spacer()
            Image(systemName: "sparkles")
                .font(.system(size: 32))
                .foregroundColor(AppColors.accent)
            Text(l10n.tr(tab == .saved ? "saved_empty" : "empty_hint"))
                .font(.system(size: 13))
                .foregroundColor(AppColors.textSecondary)
                .multilineTextAlignment(.center)
                .padding(.horizontal, 20)
            Spacer()
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }

    private var logBoxView: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 3) {
                ForEach(Array(ble.logs.enumerated()), id: \.offset) { _, line in
                    Text(line)
                        .font(.system(size: 11, design: .monospaced))
                        .foregroundColor(AppColors.textSecondary)
                        .frame(maxWidth: .infinity, alignment: .leading)
                }
            }
            .padding(10)
        }
        .frame(height: 68)
        .background(AppColors.card)
        .cornerRadius(12)
        .overlay(
            RoundedRectangle(cornerRadius: 12)
                .stroke(AppColors.border, lineWidth: 1)
        )
    }

    private func sendColor(device: LedDeviceItem, rgb: RgbColor) {
        lastRgbMap[device.id] = rgb
        let pkts = [LedPackets.power(on: true, spec: device.spec)]
            + LedPackets.colorFramesForSpec(r: rgb.r, g: rgb.g, b: rgb.b, spec: device.spec)
        ble.enqueuePackets(device: device, packets: pkts, coalesceKey: "color")
    }
}

private struct LanguagePickerSheet: View {
    @ObservedObject private var l10n = LocalizationManager.shared
    @Environment(\.presentationMode) private var presentationMode

    var body: some View {
        NavigationView {
            List(LocalizationManager.options) { opt in
                Button(action: {
                    l10n.selectedCode = opt.code
                    presentationMode.wrappedValue.dismiss()
                }) {
                    HStack {
                        Text(l10n.displayName(for: opt))
                            .font(.system(size: 15, weight: opt.code == l10n.selectedCode ? .bold : .medium))
                            .foregroundColor(AppColors.textPrimary)
                        Spacer()
                        if opt.code == l10n.selectedCode {
                            Image(systemName: "checkmark.circle.fill")
                                .font(.system(size: 16))
                                .foregroundColor(AppColors.accent)
                        }
                    }
                    .padding(.vertical, 4)
                }
                .listRowBackground(AppColors.card)
            }
            .listStyle(.plain)
            .background(AppColors.bg.ignoresSafeArea())
            .navigationTitle(l10n.tr("lang_dialog_title"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(l10n.tr("cancel")) {
                        presentationMode.wrappedValue.dismiss()
                    }
                    .foregroundColor(AppColors.textSecondary)
                }
            }
        }
    }
}

private struct DeviceCardView: View {
    let device: LedDeviceItem
    let nickname: String?
    let onPower: (Bool) -> Void
    let onScenes: () -> Void
    let onColorPicker: () -> Void
    let onQuickColor: (RgbColor) -> Void
    let onBrightness: (Int) -> Void
    let onColorTemp: (Int) -> Void
    let onSpeed: (Int) -> Void

    @ObservedObject private var l10n = LocalizationManager.shared
    @State private var brightness: Double = 100
    @State private var kelvin: Double = 4000
    @State private var speed: Double = 50

    private let swatches: [RgbColor] = [
        RgbColor(r: 255, g: 0, b: 0),
        RgbColor(r: 255, g: 110, b: 0),
        RgbColor(r: 255, g: 210, b: 0),
        RgbColor(r: 0, g: 255, b: 0),
        RgbColor(r: 0, g: 255, b: 255),
        RgbColor(r: 0, g: 80, b: 255),
        RgbColor(r: 180, g: 0, b: 255),
        RgbColor(r: 255, g: 255, b: 255)
    ]

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack(spacing: 10) {
                ZStack {
                    Circle()
                        .fill(Color(hex: 0x1E2610))
                        .frame(width: 40, height: 40)
                    Image(systemName: device.name.localizedCaseInsensitiveContains("H70D") ? "sparkles" : "lightbulb.fill")
                        .font(.system(size: 18))
                        .foregroundColor(AppColors.accent)
                }

                VStack(alignment: .leading, spacing: 2) {
                    Text(nickname ?? device.name)
                        .font(.system(size: 15, weight: .bold))
                        .foregroundColor(AppColors.textPrimary)
                        .lineLimit(1)

                    let segInfo = device.spec.segments > 0 ? " • \(device.spec.segments) seg" : ""
                    let shortId = String(device.id.uuidString.prefix(8))
                    Text("\(shortId) • \(device.sku ?? "LED") (\(device.spec.scheme)\(segInfo))")
                        .font(.system(size: 11))
                        .foregroundColor(AppColors.textSecondary)
                        .lineLimit(1)
                }

                Spacer()

                Text("\(device.rssi) dBm")
                    .font(.system(size: 11, weight: .semibold))
                    .foregroundColor(AppColors.textSecondary)
                    .padding(.horizontal, 8)
                    .padding(.vertical, 4)
                    .background(AppColors.cardElevated)
                    .cornerRadius(8)
            }

            HStack(spacing: 6) {
                actionBtn(title: l10n.tr("btn_on"), fg: AppColors.bg, bg: AppColors.accent) {
                    onPower(true)
                }
                actionBtn(title: l10n.tr("btn_off"), fg: AppColors.textPrimary, bg: AppColors.cardElevated) {
                    onPower(false)
                }
                actionBtn(title: l10n.tr("btn_scenes"), fg: AppColors.textPrimary, bg: AppColors.cardElevated) {
                    onScenes()
                }
                actionBtn(title: l10n.tr("btn_color"), fg: AppColors.accent, bg: Color(hex: 0x1E2610)) {
                    onColorPicker()
                }
            }

            HStack(spacing: 8) {
                ForEach(0..<swatches.count, id: \.self) { idx in
                    let rgb = swatches[idx]
                    Button(action: { onQuickColor(rgb) }) {
                        Circle()
                            .fill(Color(rgb: rgb))
                            .frame(maxWidth: .infinity, minHeight: 28, maxHeight: 28)
                            .overlay(
                                Circle()
                                    .stroke(AppColors.border, lineWidth: 1)
                            )
                    }
                }
            }

            VStack(alignment: .leading, spacing: 4) {
                HStack {
                    Text(l10n.tr("brightness_label"))
                        .font(.system(size: 12))
                        .foregroundColor(AppColors.textSecondary)
                    Spacer()
                    Text(String(format: l10n.tr("bri_value_fmt"), max(1, Int(round(brightness)))))
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundColor(AppColors.accent)
                }
                GradientSlider(
                    value: $brightness,
                    range: 1...100,
                    gradientColors: [Color(hex: 0x1F242D), AppColors.accent],
                    onEditingEnded: {
                        onBrightness(max(1, Int(round(brightness))))
                    }
                )
            }

            VStack(alignment: .leading, spacing: 4) {
                HStack {
                    Text(l10n.tr("temp_label"))
                        .font(.system(size: 12))
                        .foregroundColor(AppColors.textSecondary)
                    Spacer()
                    let snappedK = Int(round(kelvin / 100.0)) * 100
                    Text(String(format: l10n.tr("temp_value_fmt"), snappedK))
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundColor(AppColors.textPrimary)
                }
                GradientSlider(
                    value: $kelvin,
                    range: 2000...9000,
                    gradientColors: [Color(hex: 0xFF9E3D), Color(hex: 0xFFF5E4), Color(hex: 0xA8D8FF)],
                    onEditingEnded: {
                        let snappedK = Int(round(kelvin / 100.0)) * 100
                        onColorTemp(snappedK)
                    }
                )
            }

            if LedPackets.supportsSpeed(device.spec) {
                VStack(alignment: .leading, spacing: 4) {
                    HStack {
                        Text(l10n.tr("speed_label"))
                            .font(.system(size: 12))
                            .foregroundColor(AppColors.textSecondary)
                        Spacer()
                        Text("\(max(1, Int(round(speed))))%")
                            .font(.system(size: 12, weight: .semibold))
                            .foregroundColor(AppColors.accent)
                    }
                    GradientSlider(
                        value: $speed,
                        range: 1...100,
                        gradientColors: [Color(hex: 0x1F242D), Color(hex: 0x38BDF8)],
                        onEditingEnded: {
                            onSpeed(max(1, Int(round(speed))))
                        }
                    )
                }
            }
        }
        .padding(14)
        .background(AppColors.card)
        .cornerRadius(16)
        .overlay(
            RoundedRectangle(cornerRadius: 16)
                .stroke(AppColors.border, lineWidth: 1)
        )
    }

    private func actionBtn(title: String, fg: Color, bg: Color, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title)
                .font(.system(size: 12, weight: .bold))
                .lineLimit(1)
                .minimumScaleFactor(0.75)
                .foregroundColor(fg)
                .frame(maxWidth: .infinity, minHeight: 36)
                .background(bg)
                .cornerRadius(10)
                .overlay(
                    RoundedRectangle(cornerRadius: 10)
                        .stroke(AppColors.border, lineWidth: 1)
                )
        }
    }
}
