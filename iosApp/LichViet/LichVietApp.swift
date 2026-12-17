import SwiftUI

@main
struct LichVietApp: App {
    @StateObject private var store = PersonalEventStore()

    var body: some Scene {
        WindowGroup {
            MainTabView()
                .environmentObject(store)
        }
    }
}

private struct EditorSession: Identifiable {
    let id = UUID()
    let date: SwiftSolarDate
    let existing: PersonalEventModel?
}

struct MainTabView: View {
    @EnvironmentObject private var store: PersonalEventStore

    @State private var currentTab: AppTab = .today
    @State private var today: SwiftSolarDate = .today()
    @State private var viewingTodayDate: SwiftSolarDate = .today()
    @State private var selectedDate: SwiftSolarDate = .today()
    @State private var displayMonth: Int = SwiftSolarDate.today().month
    @State private var displayYear: Int = SwiftSolarDate.today().year
    @State private var editorSession: EditorSession? = nil

    private var activeDetail: SwiftDayDetail {
        let targetDate = currentTab == .month ? selectedDate : viewingTodayDate
        return LunarEngine.dayDetail(for: targetDate)
    }

    private var activePalette: FestivePalette {
        FestiveThemeResolver.resolve(
            solar: activeDetail.solar,
            lunar: activeDetail.lunar,
            yearCanChi: activeDetail.canChi.yearCanChi
        )
    }

    var body: some View {
        let todayDetail = LunarEngine.dayDetail(for: viewingTodayDate)
        let selectedDetail = LunarEngine.dayDetail(for: selectedDate)
        let palette = activePalette

        ZStack(alignment: .bottom) {
            palette.background.ignoresSafeArea()

            Group {
                switch currentTab {
                case .today:
                    TodayView(
                        viewingDate: $viewingTodayDate,
                        today: today,
                        detail: todayDetail,
                        palette: palette,
                        onAddEvent: { date in
                            editorSession = EditorSession(date: date, existing: nil)
                        },
                        onEditEvent: { ev in
                            editorSession = EditorSession(date: ev.solarDate, existing: ev)
                        }
                    )
                case .month:
                    MonthCalendarView(
                        displayMonth: $displayMonth,
                        displayYear: $displayYear,
                        selectedDate: $selectedDate,
                        today: today,
                        selectedDetail: selectedDetail,
                        palette: palette,
                        onAddEvent: { date in
                            editorSession = EditorSession(date: date, existing: nil)
                        },
                        onEditEvent: { ev in
                            editorSession = EditorSession(date: ev.solarDate, existing: ev)
                        }
                    )
                case .tools:
                    ToolsView(
                        today: today,
                        palette: palette,
                        onJumpToDate: { target in
                            selectedDate = target
                            displayMonth = target.month
                            displayYear = target.year
                            withAnimation(.easeInOut(duration: 0.16)) {
                                currentTab = .month
                            }
                        }
                    )
                case .settings:
                    SettingsView(palette: palette)
                }
            }
            .animation(.easeInOut(duration: 0.15), value: currentTab)

            LiquidGlassTabBar(selectedTab: $currentTab, palette: palette)
        }
        .sheet(item: $editorSession) { session in
            EventEditorSheet(
                initialDate: session.date,
                existingEvent: session.existing,
                palette: palette,
                onSave: { saved in
                    store.upsert(saved)
                },
                onDelete: { id in
                    store.delete(id: id)
                }
            )
            .environmentObject(store)
        }
    }
}
