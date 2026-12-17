import SwiftUI

struct SceneOption: Identifiable {
    let id = UUID()
    let title: String
    let modeId: Int?
    let packets: [Data]
}

struct ScenesSheet: View {
    let device: LedDeviceItem
    let lastRgb: RgbColor
    let onSelect: (_ modeId: Int?, _ packets: [Data]) -> Void

    @ObservedObject private var l10n = LocalizationManager.shared
    @Environment(\.presentationMode) private var presentationMode

    private var sheetTitle: String {
        switch device.spec.scheme {
        case "sp110e": return "\(device.name) — SP110E"
        case "triones": return "\(device.name) — Triones / LEDBlue"
        case "banlanx", "banlanx601", "banlanx60x", "banlanx630": return "\(device.name) — BanlanX"
        case "playbulb": return "\(device.name) — Playbulb"
        case "melk": return "\(device.name) — Symphony (MELK)"
        case "lotus", "lotus_wct": return "\(device.name) — LotusLamp X"
        case "mohuan", "mohuan_m": return "\(device.name) — MohuanLED"
        default:
            if device.spec.segments > 1 && ["h60a6", "h61a8", "h3010", "h6061"].contains(device.spec.scheme) {
                return String(format: l10n.tr("rgbic_title"), device.name, device.spec.segments)
            }
            return String(format: l10n.tr("scenes_title"), device.name)
        }
    }

    private var options: [SceneOption] {
        let spec = device.spec
        switch spec.scheme {
        case "sp110e":
            return LedPackets.SP110E_SCENES.map { name, modeId in
                SceneOption(
                    title: name,
                    modeId: modeId,
                    packets: [LedPackets.power(on: true, spec: spec), LedPackets.sp110eScene(modeId: modeId)]
                )
            }
        case "triones":
            return LedPackets.TRIONES_SCENES.map { name, modeId in
                SceneOption(
                    title: name,
                    modeId: modeId,
                    packets: [LedPackets.power(on: true, spec: spec), LedPackets.trionesScene(modeId: modeId, speed: 0x08)]
                )
            }
        case "banlanx", "banlanx601", "banlanx60x", "banlanx630":
            return LedPackets.BANLANX_SCENES.map { name, effectId in
                SceneOption(
                    title: name,
                    modeId: effectId,
                    packets: [LedPackets.power(on: true, spec: spec), LedPackets.banlanxScene(effectId: effectId, spec: spec)]
                )
            }
        case "playbulb":
            return LedPackets.PLAYBULB_SCENES.map { name, effectId in
                SceneOption(
                    title: name,
                    modeId: effectId,
                    packets: [LedPackets.playbulbEffect(r: lastRgb.r, g: lastRgb.g, b: lastRgb.b, effect: effectId, speed: 0x0A)]
                )
            }
        case "melk":
            var list: [SceneOption] = LedPackets.MELK_MODES.map { name, modeId in
                SceneOption(
                    title: name,
                    modeId: modeId,
                    packets: [LedPackets.power(on: true, spec: spec), LedPackets.melkMode(modeId: modeId)]
                )
            }
            list += LedPackets.MELK_SCENES.map { name, sceneId in
                SceneOption(
                    title: name,
                    modeId: nil,
                    packets: [LedPackets.power(on: true, spec: spec), LedPackets.melkScene(sceneId: sceneId)]
                )
            }
            if device.name.localizedCaseInsensitiveContains("TVLED") {
                list += tvCameraOptions(spec: spec)
            }
            return list
        case "lotus", "lotus_wct":
            var list: [SceneOption] = LedPackets.LOTUS_SCENES.map { name, modeId in
                SceneOption(
                    title: name,
                    modeId: modeId,
                    packets: [LedPackets.power(on: true, spec: spec), LedPackets.lotusScene(modeId: modeId)]
                )
            }
            if device.name.localizedCaseInsensitiveContains("TVLED") {
                list += tvCameraOptions(spec: spec)
            }
            return list
        case "mohuan", "mohuan_m":
            return LedPackets.MOHUAN_SCENES.map { name, modeId in
                SceneOption(
                    title: name,
                    modeId: modeId,
                    packets: [LedPackets.power(on: true, spec: spec), LedPackets.mohuanScene(modeId: modeId, speed: 0x04)]
                )
            }
        default:
            if spec.segments > 1 && ["h60a6", "h61a8", "h3010", "h6061"].contains(spec.scheme) {
                let n = spec.segments
                let maxBits = spec.scheme == "h61a8" ? 16 : 24
                let clampedN = min(n, maxBits)
                let half = clampedN / 2
                let mask1 = (1 << half) - 1
                let mask2 = ((1 << clampedN) - 1) ^ mask1
                return [
                    SceneOption(
                        title: "\(n)-seg Rainbow",
                        modeId: nil,
                        packets: [LedPackets.power(on: true, spec: spec)] + LedPackets.rainbowForSpec(spec)
                    ),
                    SceneOption(
                        title: "Half Red / Half Blue",
                        modeId: nil,
                        packets: [LedPackets.power(on: true, spec: spec)]
                            + LedPackets.colorFramesForSpec(r: 255, g: 0, b: 0, spec: spec, maskOverride: mask1)
                            + LedPackets.colorFramesForSpec(r: 0, g: 80, b: 255, spec: spec, maskOverride: mask2)
                    ),
                    SceneOption(
                        title: "Half Green / Half Purple",
                        modeId: nil,
                        packets: [LedPackets.power(on: true, spec: spec)]
                            + LedPackets.colorFramesForSpec(r: 0, g: 255, b: 80, spec: spec, maskOverride: mask1)
                            + LedPackets.colorFramesForSpec(r: 180, g: 0, b: 255, spec: spec, maskOverride: mask2)
                    ),
                    SceneOption(
                        title: "Warm Gold (All \(n) seg)",
                        modeId: nil,
                        packets: [LedPackets.power(on: true, spec: spec)]
                            + LedPackets.colorFramesForSpec(r: 255, g: 160, b: 20, spec: spec)
                    )
                ]
            }

            let isCam = ["H6104", "H6199", "H6054", "H605A", "H605B", "H605C", "H6099"]
                .contains { device.name.localizedCaseInsensitiveContains($0) }
            var list: [SceneOption] = []
            if isCam {
                list += [
                    SceneOption(title: "Camera: Video Movie (All)", modeId: nil, packets: [LedPackets.power(on: true, spec: spec), LedPackets.goveeVideoMode(game: false, part: false)]),
                    SceneOption(title: "Camera: Video Game (All)", modeId: nil, packets: [LedPackets.power(on: true, spec: spec), LedPackets.goveeVideoMode(game: true, part: false)]),
                    SceneOption(title: "Camera: Video Movie (Part)", modeId: nil, packets: [LedPackets.power(on: true, spec: spec), LedPackets.goveeVideoMode(game: false, part: true)]),
                    SceneOption(title: "Music: Classic Mic (0x01)", modeId: nil, packets: [LedPackets.power(on: true, spec: spec), LedPackets.goveeMusicClassic()]),
                    SceneOption(title: "Music: Mic (0x05)", modeId: nil, packets: [LedPackets.power(on: true, spec: spec), LedPackets.goveeMusicMic()]),
                    SceneOption(title: "Music: Spectrum (0x13)", modeId: nil, packets: [LedPackets.power(on: true, spec: spec), LedPackets.goveeMusicNew()])
                ]
            } else {
                list += [
                    SceneOption(title: "Music: Classic Mic (0x01)", modeId: nil, packets: [LedPackets.power(on: true, spec: spec), LedPackets.goveeMusicClassic()]),
                    SceneOption(title: "Music: Mic (0x05)", modeId: nil, packets: [LedPackets.power(on: true, spec: spec), LedPackets.goveeMusicMic()]),
                    SceneOption(title: "Music: Spectrum (0x13)", modeId: nil, packets: [LedPackets.power(on: true, spec: spec), LedPackets.goveeMusicNew()]),
                    SceneOption(title: "Video / Camera Mode", modeId: nil, packets: [LedPackets.power(on: true, spec: spec), LedPackets.goveeVideoMode(game: false, part: false)])
                ]
            }
            list += LedPackets.LEGACY_SCENES.map { name, sceneId in
                SceneOption(
                    title: name,
                    modeId: nil,
                    packets: [LedPackets.power(on: true, spec: spec), LedPackets.sceneLegacy(sceneId: sceneId)]
                )
            }
            return list
        }
    }

    private func tvCameraOptions(spec: LedModelSpec) -> [SceneOption] {
        [
            SceneOption(title: "TV Camera Ambilight (Picker)", modeId: nil, packets: [LedPackets.power(on: true, spec: spec), LedPackets.tvCameraPickerMode()]),
            SceneOption(title: "TV Camera Sync Request", modeId: nil, packets: [LedPackets.power(on: true, spec: spec), LedPackets.tvCameraRequestSync()]),
            SceneOption(title: "TV LED Direction: CW", modeId: nil, packets: [LedPackets.power(on: true, spec: spec), LedPackets.tvLedDirection(clockwise: true)]),
            SceneOption(title: "TV LED Direction: CCW", modeId: nil, packets: [LedPackets.power(on: true, spec: spec), LedPackets.tvLedDirection(clockwise: false)])
        ]
    }

    var body: some View {
        NavigationView {
            List(options) { item in
                Button(action: {
                    onSelect(item.modeId, item.packets)
                    presentationMode.wrappedValue.dismiss()
                }) {
                    HStack {
                        Text(item.title)
                            .font(.system(size: 14, weight: .medium))
                            .foregroundColor(AppColors.textPrimary)
                        Spacer()
                        Image(systemName: "chevron.right")
                            .font(.system(size: 12))
                            .foregroundColor(AppColors.textSecondary)
                    }
                    .padding(.vertical, 4)
                }
                .listRowBackground(AppColors.card)
            }
            .listStyle(.plain)
            .background(AppColors.bg.ignoresSafeArea())
            .navigationTitle(sheetTitle)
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
