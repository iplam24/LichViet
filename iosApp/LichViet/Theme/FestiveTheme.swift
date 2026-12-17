import SwiftUI

enum FestiveKind: Equatable {
    case normal
    case tet
    case gioTo
    case liberation304
    case nationalDay29
    case midAutumn
}

struct FestivePalette: Equatable {
    let kind: FestiveKind
    let accent: Color
    let accentDark: Color
    let accentSoft: Color
    let background: Color
    let heroTop: Color
    let heroBottom: Color
    let bannerTitle: String?
}

extension Color {
    init(hex: UInt32, opacity: Double = 1.0) {
        let r = Double((hex >> 16) & 0xFF) / 255.0
        let g = Double((hex >> 8) & 0xFF) / 255.0
        let b = Double(hex & 0xFF) / 255.0
        self.init(.sRGB, red: r, green: g, blue: b, opacity: opacity)
    }

    static let iosInkPrimary = Color(hex: 0x1C1C1E)
    static let iosInkSecondary = Color(hex: 0x6E6E73)
    static let iosInkTertiary = Color(hex: 0x8E8E93)
    static let iosBackground = Color(hex: 0xF5F5F7)
    static let iosCard = Color.white
    static let iosGreen = Color(hex: 0x2E9E5B)
    static let iosGreenSoft = Color(hex: 0xE6F6EC)
    static let iosBlue = Color(hex: 0x0A84FF)
    static let iosWarmGold = Color(hex: 0xD97706)
    static let iosWarmGoldSoft = Color(hex: 0xFEF3C7)
    static let iosHairline = Color(hex: 0xE5E5EA)
}

enum FestiveThemeResolver {
    static func resolve(
        solar: SwiftSolarDate,
        lunar: SwiftLunarDate,
        yearCanChi: String
    ) -> FestivePalette {
        // Lunar Tết strictly Mùng 1–3
        if !lunar.isLeapMonth && lunar.month == 1 && (1...3).contains(lunar.day) {
            return FestivePalette(
                kind: .tet,
                accent: Color(hex: 0xE11D48),
                accentDark: Color(hex: 0x9F1239),
                accentSoft: Color(hex: 0xFFE4E6),
                background: Color(hex: 0xFFF7F2),
                heroTop: Color(hex: 0xFFFDF7),
                heroBottom: Color(hex: 0xFFEAD7),
                bannerTitle: "Mùng \(lunar.day) Tết • \(yearCanChi)"
            )
        }

        // Giỗ Tổ Hùng Vương 10/3 Âm lịch
        if !lunar.isLeapMonth && lunar.month == 3 && lunar.day == 10 {
            return FestivePalette(
                kind: .gioTo,
                accent: Color(hex: 0xD97706),
                accentDark: Color(hex: 0x92400E),
                accentSoft: Color(hex: 0xFEF3C7),
                background: Color(hex: 0xFCF8F1),
                heroTop: Color(hex: 0xFFFCF5),
                heroBottom: Color(hex: 0xFBE8C8),
                bannerTitle: "Giỗ Tổ Hùng Vương • 10/3 Âm"
            )
        }

        // Giải phóng miền Nam 30/4
        if solar.month == 4 && solar.day == 30 {
            return FestivePalette(
                kind: .liberation304,
                accent: Color(hex: 0xDC2626),
                accentDark: Color(hex: 0x991B1B),
                accentSoft: Color(hex: 0xFEE2E2),
                background: Color(hex: 0xFDF6F5),
                heroTop: Color(hex: 0xFFFAFA),
                heroBottom: Color(hex: 0xFCE0DD),
                bannerTitle: "Kỷ niệm 30/4 • Giải phóng miền Nam"
            )
        }

        // Quốc khánh 2/9
        if solar.month == 9 && solar.day == 2 {
            return FestivePalette(
                kind: .nationalDay29,
                accent: Color(hex: 0xD92D20),
                accentDark: Color(hex: 0x912018),
                accentSoft: Color(hex: 0xFEE4E2),
                background: Color(hex: 0xFDF5F5),
                heroTop: Color(hex: 0xFFFDFB),
                heroBottom: Color(hex: 0xFCDEDB),
                bannerTitle: "Quốc khánh 2/9 • Việt Nam"
            )
        }

        // Tết Trung Thu 15/8 Âm lịch
        if !lunar.isLeapMonth && lunar.month == 8 && lunar.day == 15 {
            return FestivePalette(
                kind: .midAutumn,
                accent: Color(hex: 0x6D28D9),
                accentDark: Color(hex: 0x4C1D95),
                accentSoft: Color(hex: 0xEDE9FE),
                background: Color(hex: 0xF7F5FC),
                heroTop: Color(hex: 0xFCFBFF),
                heroBottom: Color(hex: 0xE7DFFF),
                bannerTitle: "Tết Trung Thu • Rằm tháng Tám"
            )
        }

        return FestivePalette(
            kind: .normal,
            accent: Color(hex: 0xFF3B30),
            accentDark: Color(hex: 0xC62828),
            accentSoft: Color(hex: 0xFFE8E6),
            background: Color.iosBackground,
            heroTop: Color(hex: 0xFFFFFF),
            heroBottom: Color(hex: 0xFBE9E5),
            bannerTitle: nil
        )
    }
}
