import SwiftUI

struct ColorPickerSheet: View {
    let device: LedDeviceItem
    let initialRgb: RgbColor
    let onApply: (RgbColor) -> Void

    @Environment(\.presentationMode) private var presentationMode
    @State private var isHsv: Bool = true
    @State private var r: Double
    @State private var g: Double
    @State private var b: Double
    @State private var h: Double
    @State private var s: Double
    @State private var v: Double

    init(device: LedDeviceItem, initialRgb: RgbColor, onApply: @escaping (RgbColor) -> Void) {
        self.device = device
        self.initialRgb = initialRgb
        self.onApply = onApply
        _r = State(initialValue: Double(initialRgb.r))
        _g = State(initialValue: Double(initialRgb.g))
        _b = State(initialValue: Double(initialRgb.b))
        let hsv = LedPackets.rgbToHsv(r: initialRgb.r, g: initialRgb.g, b: initialRgb.b)
        _h = State(initialValue: hsv.h)
        _s = State(initialValue: hsv.s * 100.0)
        _v = State(initialValue: hsv.v * 100.0)
    }

    private var currentRgb: RgbColor {
        RgbColor(r: Int(round(r)), g: Int(round(g)), b: Int(round(b)))
    }

    private func syncFromRgb() {
        let hsv = LedPackets.rgbToHsv(r: Int(round(r)), g: Int(round(g)), b: Int(round(b)))
        h = hsv.h
        s = hsv.s * 100.0
        v = hsv.v * 100.0
    }

    private func syncFromHsv() {
        let rgb = LedPackets.hsvToRgb(h: h, s: s / 100.0, v: v / 100.0)
        r = Double(rgb.r)
        g = Double(rgb.g)
        b = Double(rgb.b)
    }

    var body: some View {
        NavigationView {
            ScrollView {
                VStack(alignment: .leading, spacing: 14) {
                    HStack(spacing: 8) {
                        Button(action: { isHsv = false }) {
                            Text("RGB")
                                .font(.system(size: 13, weight: .bold))
                                .frame(maxWidth: .infinity, minHeight: 40)
                                .background(isHsv ? AppColors.cardElevated : AppColors.accent)
                                .foregroundColor(isHsv ? AppColors.textPrimary : AppColors.bg)
                                .cornerRadius(12)
                        }
                        Button(action: { isHsv = true }) {
                            Text("HSV")
                                .font(.system(size: 13, weight: .bold))
                                .frame(maxWidth: .infinity, minHeight: 40)
                                .background(isHsv ? AppColors.accent : AppColors.cardElevated)
                                .foregroundColor(isHsv ? AppColors.bg : AppColors.textPrimary)
                                .cornerRadius(12)
                        }
                    }

                    RoundedRectangle(cornerRadius: 10)
                        .fill(Color(rgb: currentRgb))
                        .frame(height: 48)
                        .overlay(
                            RoundedRectangle(cornerRadius: 10)
                                .stroke(AppColors.border, lineWidth: 1)
                        )

                    Text(String(
                        format: "#%02X%02X%02X • RGB(%d,%d,%d) • HSV(%d°,%d%%,%d%%)",
                        currentRgb.r, currentRgb.g, currentRgb.b,
                        currentRgb.r, currentRgb.g, currentRgb.b,
                        Int(round(h)), Int(round(s)), Int(round(v))
                    ))
                    .font(.system(size: 12, weight: .medium, design: .monospaced))
                    .foregroundColor(AppColors.textPrimary)

                    if isHsv {
                        sliderBlock(
                            label: NSLocalizedString("hue_label", comment: ""),
                            valueText: "\(Int(round(h)))°",
                            value: Binding(
                                get: { h },
                                set: { h = $0; syncFromHsv() }
                            ),
                            range: 0...360,
                            colors: [.red, .yellow, .green, .cyan, .blue, .purple, .red]
                        )

                        let satStart = Color(rgb: LedPackets.hsvToRgb(h: h, s: 0, v: v / 100.0))
                        let satEnd = Color(rgb: LedPackets.hsvToRgb(h: h, s: 1, v: v / 100.0))
                        sliderBlock(
                            label: NSLocalizedString("sat_label", comment: ""),
                            valueText: "\(Int(round(s)))%",
                            value: Binding(
                                get: { s },
                                set: { s = $0; syncFromHsv() }
                            ),
                            range: 0...100,
                            colors: [satStart, satEnd]
                        )

                        let valEnd = Color(rgb: LedPackets.hsvToRgb(h: h, s: s / 100.0, v: 1))
                        sliderBlock(
                            label: NSLocalizedString("val_label", comment: ""),
                            valueText: "\(Int(round(v)))%",
                            value: Binding(
                                get: { v },
                                set: { v = $0; syncFromHsv() }
                            ),
                            range: 0...100,
                            colors: [.black, valEnd]
                        )
                    } else {
                        sliderBlock(
                            label: "Red (R)",
                            valueText: "\(Int(round(r)))",
                            value: Binding(
                                get: { r },
                                set: { r = $0; syncFromRgb() }
                            ),
                            range: 0...255,
                            colors: [.black, .red]
                        )
                        sliderBlock(
                            label: "Green (G)",
                            valueText: "\(Int(round(g)))",
                            value: Binding(
                                get: { g },
                                set: { g = $0; syncFromRgb() }
                            ),
                            range: 0...255,
                            colors: [.black, .green]
                        )
                        sliderBlock(
                            label: "Blue (B)",
                            valueText: "\(Int(round(b)))",
                            value: Binding(
                                get: { b },
                                set: { b = $0; syncFromRgb() }
                            ),
                            range: 0...255,
                            colors: [.black, .blue]
                        )
                    }
                }
                .padding(20)
            }
            .background(AppColors.card.ignoresSafeArea())
            .navigationTitle(String(format: NSLocalizedString("color_dialog_title", comment: ""), device.name))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(NSLocalizedString("cancel", comment: "")) {
                        presentationMode.wrappedValue.dismiss()
                    }
                    .foregroundColor(AppColors.textSecondary)
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button(NSLocalizedString("apply", comment: "")) {
                        onApply(currentRgb)
                        presentationMode.wrappedValue.dismiss()
                    }
                    .foregroundColor(AppColors.accent)
                }
            }
        }
    }

    private func sliderBlock(
        label: String,
        valueText: String,
        value: Binding<Double>,
        range: ClosedRange<Double>,
        colors: [Color]
    ) -> some View {
        VStack(alignment: .leading, spacing: 4) {
            HStack {
                Text(label)
                    .font(.system(size: 12))
                    .foregroundColor(AppColors.textSecondary)
                Spacer()
                Text(valueText)
                    .font(.system(size: 12, weight: .semibold))
                    .foregroundColor(AppColors.accent)
            }
            GradientSlider(value: value, range: range, gradientColors: colors)
        }
    }
}
