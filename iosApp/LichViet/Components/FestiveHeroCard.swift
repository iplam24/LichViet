import SwiftUI

struct FestiveHeroCard: View {
    let detail: SwiftDayDetail
    let palette: FestivePalette

    var body: some View {
        ZStack(alignment: .topLeading) {
            LinearGradient(
                colors: [palette.heroTop, palette.heroBottom],
                startPoint: .top,
                endPoint: .bottom
            )

            TimelineView(.animation(minimumInterval: 1.0 / 30.0)) { timeline in
                let t = timeline.date.timeIntervalSinceReferenceDate
                Canvas { context, size in
                    drawFestiveBackdrop(context: &context, size: size, time: t, palette: palette)
                }
            }

            VStack(alignment: .leading, spacing: 10) {
                HStack(spacing: 10) {
                    Text(detail.dayOfWeekName.uppercased())
                        .font(.system(size: 11, weight: .bold))
                        .foregroundStyle(palette.accentDark)
                        .padding(.horizontal, 10)
                        .padding(.vertical, 5)
                        .background(Capsule().fill(palette.accentSoft))

                    Text("Thg \(detail.solar.month), \(detail.solar.year)")
                        .font(.system(size: 15, weight: .medium))
                        .foregroundStyle(Color.iosInkSecondary)

                    Spacer()
                }

                Text("\(detail.solar.day)")
                    .font(.system(size: 64, weight: .bold, design: .rounded))
                    .foregroundStyle(Color.iosInkPrimary)
                    .padding(.vertical, 2)

                if let banner = palette.bannerTitle {
                    Text(banner)
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundStyle(palette.accentDark)
                        .padding(.horizontal, 10)
                        .padding(.vertical, 4)
                        .background(Capsule().fill(palette.accentSoft))
                }

                HStack(spacing: 6) {
                    Circle()
                        .fill(palette.accent)
                        .frame(width: 8, height: 8)
                    Text("\(detail.lunar.formatDayMonth()) • \(detail.canChi.yearCanChi)")
                        .font(.system(size: 15, weight: .medium))
                        .foregroundStyle(Color.iosInkPrimary)
                }
            }
            .padding(20)
        }
        .frame(maxWidth: .infinity)
        .frame(minHeight: 205)
        .clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 24, style: .continuous)
                .stroke(Color.black.opacity(0.05), lineWidth: 0.5)
        )
        .shadow(color: Color.black.opacity(0.05), radius: 10, x: 0, y: 4)
    }

    private func drawFestiveBackdrop(
        context: inout GraphicsContext,
        size: CGSize,
        time: TimeInterval,
        palette: FestivePalette
    ) {
        let waveOffset = sin(time * 0.9) * 6

        // Rolling layered hills at bottom right
        var hill1 = Path()
        hill1.move(to: CGPoint(x: 0, y: size.height * 0.85 + waveOffset))
        hill1.addQuadCurve(
            to: CGPoint(x: size.width * 0.55, y: size.height * 0.72),
            control: CGPoint(x: size.width * 0.25, y: size.height * 0.68)
        )
        hill1.addQuadCurve(
            to: CGPoint(x: size.width, y: size.height * 0.62 - waveOffset),
            control: CGPoint(x: size.width * 0.82, y: size.height * 0.80)
        )
        hill1.addLine(to: CGPoint(x: size.width, y: size.height))
        hill1.addLine(to: CGPoint(x: 0, y: size.height))
        hill1.closeSubpath()
        context.fill(hill1, with: .color(palette.accent.opacity(0.08)))

        switch palette.kind {
        case .normal:
            let sunCenter = CGPoint(x: size.width * 0.80, y: size.height * 0.28)
            let sunRect = CGRect(x: sunCenter.x - 24, y: sunCenter.y - 24, width: 48, height: 48)
            context.fill(Path(ellipseIn: sunRect), with: .color(palette.accent.opacity(0.85)))

        case .tet:
            // Hanging lanterns + drifting apricot blossoms
            let swing = sin(time * 1.4) * 5
            for i in 0..<2 {
                let lx = size.width * (i == 0 ? 0.72 : 0.86) + swing
                let ly = size.height * (i == 0 ? 0.24 : 0.30)
                var stringPath = Path()
                stringPath.move(to: CGPoint(x: lx, y: 0))
                stringPath.addLine(to: CGPoint(x: lx, y: ly - 14))
                context.stroke(stringPath, with: .color(palette.accentDark.opacity(0.55)), lineWidth: 1.5)
                let lanternRect = CGRect(x: lx - 12, y: ly - 14, width: 24, height: 28)
                context.fill(Path(roundedRect: lanternRect, cornerRadius: 10), with: .color(palette.accent.opacity(0.85)))
            }
            for idx in 0..<5 {
                let phase = (time * 0.35 + Double(idx) * 0.21).truncatingRemainder(dividingBy: 1.0)
                let px = size.width * (0.58 + CGFloat((idx * 17) % 36) / 100.0) + sin(time + Double(idx)) * 8
                let py = size.height * CGFloat(phase)
                let petal = CGRect(x: px - 4, y: py - 4, width: 8, height: 8)
                context.fill(Path(ellipseIn: petal), with: .color(Color.iosWarmGold.opacity(0.65)))
            }

        case .liberation304, .nationalDay29:
            // Soft red flag + golden star glow + subtle fireworks
            let flagRect = CGRect(x: size.width * 0.65, y: size.height * 0.14, width: size.width * 0.30, height: size.height * 0.36)
            context.fill(Path(roundedRect: flagRect, cornerRadius: 8), with: .color(palette.accent.opacity(0.22)))
            let starCenter = CGPoint(x: flagRect.midX, y: flagRect.midY)
            context.fill(
                Path(ellipseIn: CGRect(x: starCenter.x - 12, y: starCenter.y - 12, width: 24, height: 24)),
                with: .color(Color(hex: 0xFBBF24).opacity(0.85))
            )
            let burst = CGFloat(0.6 + 0.4 * sin(time * 2.2))
            for k in 0..<6 {
                let angle = Double(k) * (.pi / 3.0)
                let bx = size.width * 0.64 + cos(angle) * Double(14 * burst)
                let by = size.height * 0.20 + sin(angle) * Double(14 * burst)
                context.fill(
                    Path(ellipseIn: CGRect(x: bx - 2, y: by - 2, width: 4, height: 4)),
                    with: .color(Color.iosWarmGold.opacity(0.55))
                )
            }

        case .midAutumn:
            // Full moon + twinkling stars
            let moonCenter = CGPoint(x: size.width * 0.80, y: size.height * 0.27)
            let glow = CGRect(x: moonCenter.x - 32, y: moonCenter.y - 32, width: 64, height: 64)
            context.fill(Path(ellipseIn: glow), with: .color(Color.iosWarmGold.opacity(0.18)))
            let moon = CGRect(x: moonCenter.x - 21, y: moonCenter.y - 21, width: 42, height: 42)
            context.fill(Path(ellipseIn: moon), with: .color(Color(hex: 0xFBBF24).opacity(0.90)))

        case .gioTo:
            // Warm bronze-gold sun halo
            let halo = CGRect(x: size.width * 0.72, y: size.height * 0.14, width: 56, height: 56)
            context.fill(Path(ellipseIn: halo), with: .color(Color.iosWarmGold.opacity(0.24)))
            let core = CGRect(x: size.width * 0.72 + 12, y: size.height * 0.14 + 12, width: 32, height: 32)
            context.fill(Path(ellipseIn: core), with: .color(Color.iosWarmGold.opacity(0.75)))
        }
    }
}
