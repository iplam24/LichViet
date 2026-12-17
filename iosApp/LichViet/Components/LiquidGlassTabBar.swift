import SwiftUI
import UIKit

enum AppTab: Int, CaseIterable, Identifiable {
    case today = 0
    case month = 1
    case tools = 2
    case settings = 3

    var id: Int { rawValue }

    var title: String {
        switch self {
        case .today: return "Hôm nay"
        case .month: return "Lịch tháng"
        case .tools: return "Tiện ích"
        case .settings: return "Cài đặt"
        }
    }

    var systemImage: String {
        switch self {
        case .today: return "calendar.badge.clock"
        case .month: return "calendar"
        case .tools: return "safari.fill"
        case .settings: return "gearshape.fill"
        }
    }
}

struct LiquidGlassTabBar: View {
    @Binding var selectedTab: AppTab
    let palette: FestivePalette

    @State private var isScrubbing = false
    @State private var dragFraction: CGFloat? = nil
    @State private var hoveredIndex: Int = 0

    var body: some View {
        let count = AppTab.allCases.count
        let activeFloat = dragFraction ?? CGFloat(selectedTab.rawValue)
        let highlightedIndex = isScrubbing ? hoveredIndex : selectedTab.rawValue

        GeometryReader { geo in
            let innerWidth = max(geo.size.width - 8, 1)
            let slotWidth = innerWidth / CGFloat(count)

            ZStack(alignment: .leading) {
                RoundedRectangle(cornerRadius: 28, style: .continuous)
                    .fill(
                        LinearGradient(
                            colors: [
                                Color.white.opacity(isScrubbing ? 0.96 : 0.92),
                                palette.accentSoft.opacity(isScrubbing ? 0.72 : 0.56)
                            ],
                            startPoint: .top,
                            endPoint: .bottom
                        )
                    )
                    .overlay(
                        RoundedRectangle(cornerRadius: 28, style: .continuous)
                            .stroke(
                                LinearGradient(
                                    colors: [
                                        Color.white,
                                        palette.accent.opacity(isScrubbing ? 0.36 : 0.22)
                                    ],
                                    startPoint: .top,
                                    endPoint: .bottom
                                ),
                                lineWidth: isScrubbing ? 1.25 : 1.0
                            )
                    )
                    .frame(width: slotWidth, height: 54)
                    .scaleEffect(x: isScrubbing ? 1.07 : 1.0, y: isScrubbing ? 1.10 : 1.0)
                    .offset(x: activeFloat * slotWidth)

                HStack(spacing: 0) {
                    ForEach(AppTab.allCases) { tab in
                        let highlighted = tab.rawValue == highlightedIndex
                        VStack(spacing: 3) {
                            Image(systemName: tab.systemImage)
                                .font(.system(size: 18, weight: highlighted ? .semibold : .medium))
                                .scaleEffect(highlighted ? 1.08 : 1.0)
                            Text(tab.title)
                                .font(.system(size: 11, weight: highlighted ? .bold : .medium))
                                .lineLimit(1)
                        }
                        .foregroundStyle(highlighted ? palette.accentDark : Color.iosInkSecondary)
                        .frame(maxWidth: .infinity, maxHeight: .infinity)
                    }
                }
            }
            .padding(4)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .contentShape(Rectangle())
            .gesture(
                DragGesture(minimumDistance: 0)
                    .onChanged { value in
                        let rawSlot = (value.location.x - 4) / slotWidth
                        if abs(value.translation.width) > 6 || isScrubbing {
                            let clampedFraction = min(max(rawSlot - 0.5, 0), CGFloat(count - 1))
                            let candidate = min(max(Int(round(clampedFraction)), 0), count - 1)
                            if !isScrubbing {
                                isScrubbing = true
                                hoveredIndex = selectedTab.rawValue
                            }
                            dragFraction = clampedFraction
                            if candidate != hoveredIndex {
                                hoveredIndex = candidate
                                UIImpactFeedbackGenerator(style: .light).impactOccurred()
                            }
                        }
                    }
                    .onEnded { value in
                        if isScrubbing {
                            let chosen = AppTab(rawValue: hoveredIndex) ?? selectedTab
                            withAnimation(.spring(response: 0.28, dampingFraction: 0.8)) {
                                selectedTab = chosen
                                dragFraction = nil
                                isScrubbing = false
                            }
                        } else {
                            let idx = min(max(Int((value.location.x - 4) / slotWidth), 0), count - 1)
                            if let chosen = AppTab(rawValue: idx) {
                                withAnimation(.spring(response: 0.28, dampingFraction: 0.82)) {
                                    selectedTab = chosen
                                }
                            }
                            dragFraction = nil
                            isScrubbing = false
                        }
                    }
            )
        }
        .frame(height: 62)
        .background(
            RoundedRectangle(cornerRadius: 32, style: .continuous)
                .fill(.ultraThinMaterial)
                .overlay(
                    RoundedRectangle(cornerRadius: 32, style: .continuous)
                        .fill(
                            LinearGradient(
                                colors: [
                                    Color.white.opacity(0.65),
                                    Color(hex: 0xF5F5FA).opacity(0.45)
                                ],
                                startPoint: .top,
                                endPoint: .bottom
                            )
                        )
                )
        )
        .overlay(
            RoundedRectangle(cornerRadius: 32, style: .continuous)
                .stroke(
                    LinearGradient(
                        colors: [
                            Color.white.opacity(0.95),
                            Color.white.opacity(0.45),
                            Color(hex: 0xD2D6E2).opacity(0.45)
                        ],
                        startPoint: .top,
                        endPoint: .bottom
                    ),
                    lineWidth: 1
                )
        )
        .shadow(color: Color.black.opacity(0.12), radius: 14, x: 0, y: 6)
        .padding(.horizontal, 16)
        .padding(.bottom, 8)
    }
}
