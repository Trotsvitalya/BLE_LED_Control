import SwiftUI

enum AppColors {
    static let bg = Color(hex: 0x0B0D10)
    static let card = Color(hex: 0x16181D)
    static let cardElevated = Color(hex: 0x1E222A)
    static let border = Color(hex: 0x242830)
    static let accent = Color(hex: 0xB7F300)
    static let accentDark = Color(hex: 0x8DBA00)
    static let danger = Color(hex: 0xFF4D6D)
    static let textPrimary = Color(hex: 0xF8FAFC)
    static let textSecondary = Color(hex: 0x8E95A2)
}

extension Color {
    init(hex: UInt32, alpha: Double = 1.0) {
        let r = Double((hex >> 16) & 0xFF) / 255.0
        let g = Double((hex >> 8) & 0xFF) / 255.0
        let b = Double(hex & 0xFF) / 255.0
        self.init(.sRGB, red: r, green: g, blue: b, opacity: alpha)
    }

    init(rgb: RgbColor) {
        self.init(
            .sRGB,
            red: Double(rgb.r) / 255.0,
            green: Double(rgb.g) / 255.0,
            blue: Double(rgb.b) / 255.0,
            opacity: 1.0
        )
    }
}

struct GradientSlider: View {
    @Binding var value: Double
    let range: ClosedRange<Double>
    let gradientColors: [Color]
    var onEditingEnded: (() -> Void)? = nil

    var body: some View {
        GeometryReader { geo in
            let width = max(geo.size.width, 1)
            let progress = CGFloat((value - range.lowerBound) / max(range.upperBound - range.lowerBound, 0.0001))
            let clamped = min(max(progress, 0), 1)
            let thumbX = clamped * (width - 4) + 2

            ZStack(alignment: .leading) {
                LinearGradient(
                    gradient: Gradient(colors: gradientColors),
                    startPoint: .leading,
                    endPoint: .trailing
                )
                .frame(height: 22)
                .cornerRadius(4)
                .overlay(
                    RoundedRectangle(cornerRadius: 4)
                        .stroke(AppColors.border, lineWidth: 1)
                )

                RoundedRectangle(cornerRadius: 1.5)
                    .fill(Color(hex: 0xE5E7EB))
                    .frame(width: 4, height: 28)
                    .overlay(
                        RoundedRectangle(cornerRadius: 1.5)
                            .stroke(Color(hex: 0x4B5563), lineWidth: 0.75)
                    )
                    .position(x: thumbX, y: geo.size.height / 2)
            }
            .contentShape(Rectangle())
            .gesture(
                DragGesture(minimumDistance: 0)
                    .onChanged { drag in
                        let pct = min(max(drag.location.x / width, 0), 1)
                        value = range.lowerBound + Double(pct) * (range.upperBound - range.lowerBound)
                    }
                    .onEnded { _ in
                        onEditingEnded?()
                    }
            )
        }
        .frame(height: 28)
    }
}
