import SwiftUI

struct ContentView: View {
    @StateObject private var ble = BleLedManager()
    @State private var lastRgbMap: [UUID: RgbColor] = [:]
    @State private var lastModeMap: [UUID: Int] = [:]
    @State private var colorPickerDevice: LedDeviceItem?
    @State private var scenesDevice: LedDeviceItem?

    var body: some View {
        ZStack {
            AppColors.bg.ignoresSafeArea()

            VStack(spacing: 12) {
                headerView

                quickControlCard

                if ble.devices.isEmpty {
                    emptyStateView
                } else {
                    ScrollView {
                        LazyVStack(spacing: 12) {
                            ForEach(ble.devices) { device in
                                DeviceCardView(
                                    device: device,
                                    onPower: { on in
                                        ble.enqueuePackets(device: device, packets: [LedPackets.power(on: on, spec: device.spec)])
                                    },
                                    onScenes: {
                                        scenesDevice = device
                                    },
                                    onColorPicker: {
                                        colorPickerDevice = device
                                    },
                                    onQuickColor: { rgb in
                                        sendColor(device: device, rgb: rgb)
                                    },
                                    onBrightness: { pct in
                                        let lastRgb = lastRgbMap[device.id] ?? RgbColor(r: 255, g: 255, b: 255)
                                        ble.enqueuePackets(device: device, packets: [LedPackets.brightness(percent: pct, spec: device.spec, lastRgb: lastRgb)])
                                    },
                                    onColorTemp: { kelvin in
                                        ble.enqueuePackets(device: device, packets: [
                                            LedPackets.power(on: true, spec: device.spec),
                                            LedPackets.colorTempForSpec(kelvin: kelvin, spec: device.spec)
                                        ])
                                    },
                                    onSpeed: { speedPct in
                                        let lastRgb = lastRgbMap[device.id] ?? RgbColor(r: 255, g: 0, b: 0)
                                        if let pkt = LedPackets.speedForSpec(percent: speedPct, spec: device.spec, lastMode: lastModeMap[device.id], lastRgb: lastRgb) {
                                            ble.enqueuePackets(device: device, packets: [pkt])
                                        }
                                    }
                                )
                            }
                        }
                        .padding(.vertical, 2)
                    }
                }

                logBoxView
            }
            .padding(.horizontal, 16)
            .padding(.top, 10)
            .padding(.bottom, 10)
        }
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
            ScenesSheet(device: device) { modeId, packets in
                if let modeId = modeId {
                    lastModeMap[device.id] = modeId
                }
                ble.enqueuePackets(device: device, packets: packets)
            }
        }
    }

    private var headerView: some View {
        HStack(alignment: .center) {
            VStack(alignment: .leading, spacing: 2) {
                Text(NSLocalizedString("app_name", comment: ""))
                    .font(.system(size: 22, weight: .bold))
                    .foregroundColor(AppColors.textPrimary)
                Text(NSLocalizedString("subtitle_models", comment: ""))
                    .font(.system(size: 12))
                    .foregroundColor(AppColors.textSecondary)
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
            Text(NSLocalizedString("quick_control_all", comment: ""))
                .font(.system(size: 12, weight: .semibold))
                .foregroundColor(AppColors.textSecondary)

            HStack(spacing: 8) {
                quickChip(title: NSLocalizedString("btn_on", comment: ""), fg: AppColors.textPrimary, bg: AppColors.cardElevated) {
                    for d in ble.devices {
                        ble.enqueuePackets(device: d, packets: [LedPackets.power(on: true, spec: d.spec)])
                    }
                }
                quickChip(title: NSLocalizedString("btn_off", comment: ""), fg: AppColors.textPrimary, bg: AppColors.cardElevated) {
                    for d in ble.devices {
                        ble.enqueuePackets(device: d, packets: [LedPackets.power(on: false, spec: d.spec)])
                    }
                }
                quickChip(title: NSLocalizedString("btn_red", comment: ""), fg: AppColors.danger, bg: Color(hex: 0x261419)) {
                    for d in ble.devices {
                        sendColor(device: d, rgb: RgbColor(r: 255, g: 0, b: 0))
                    }
                }
                quickChip(title: NSLocalizedString("btn_rainbow", comment: ""), fg: AppColors.accent, bg: Color(hex: 0x1E2610)) {
                    for d in ble.devices {
                        let pkts = [LedPackets.power(on: true, spec: d.spec)] + LedPackets.rainbowForSpec(d.spec)
                        ble.enqueuePackets(device: d, packets: pkts)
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
                    Text(NSLocalizedString("btn_scan", comment: ""))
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
    }

    private var emptyStateView: some View {
        VStack(spacing: 10) {
            Spacer()
            Image(systemName: "sparkles")
                .font(.system(size: 32))
                .foregroundColor(AppColors.accent)
            Text(NSLocalizedString("empty_hint", comment: ""))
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
        let colorPkt = LedPackets.colorForSpec(r: rgb.r, g: rgb.g, b: rgb.b, spec: device.spec)
        ble.enqueuePackets(device: device, packets: [LedPackets.power(on: true, spec: device.spec), colorPkt])
    }
}

private struct DeviceCardView: View {
    let device: LedDeviceItem
    let onPower: (Bool) -> Void
    let onScenes: () -> Void
    let onColorPicker: () -> Void
    let onQuickColor: (RgbColor) -> Void
    let onBrightness: (Int) -> Void
    let onColorTemp: (Int) -> Void
    let onSpeed: (Int) -> Void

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
                    Text(device.name)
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
                actionBtn(title: NSLocalizedString("btn_on", comment: ""), fg: AppColors.bg, bg: AppColors.accent) {
                    onPower(true)
                }
                actionBtn(title: NSLocalizedString("btn_off", comment: ""), fg: AppColors.textPrimary, bg: AppColors.cardElevated) {
                    onPower(false)
                }
                actionBtn(title: NSLocalizedString("btn_scenes", comment: ""), fg: AppColors.textPrimary, bg: AppColors.cardElevated) {
                    onScenes()
                }
                actionBtn(title: NSLocalizedString("btn_color", comment: ""), fg: AppColors.accent, bg: Color(hex: 0x1E2610)) {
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
                    Text(NSLocalizedString("brightness_label", comment: ""))
                        .font(.system(size: 12))
                        .foregroundColor(AppColors.textSecondary)
                    Spacer()
                    Text(String(format: NSLocalizedString("bri_value_fmt", comment: ""), max(1, Int(round(brightness)))))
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
                    Text(NSLocalizedString("temp_label", comment: ""))
                        .font(.system(size: 12))
                        .foregroundColor(AppColors.textSecondary)
                    Spacer()
                    let snappedK = Int(round(kelvin / 100.0)) * 100
                    Text(String(format: NSLocalizedString("temp_value_fmt", comment: ""), snappedK))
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
                        Text(NSLocalizedString("speed_label", comment: ""))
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
