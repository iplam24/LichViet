import SwiftUI

struct MonthCalendarView: View {
    @Binding var displayMonth: Int
    @Binding var displayYear: Int
    @Binding var selectedDate: SwiftSolarDate
    let today: SwiftSolarDate
    let selectedDetail: SwiftDayDetail
    let palette: FestivePalette
    let onAddEvent: (SwiftSolarDate) -> Void
    let onEditEvent: (PersonalEventModel) -> Void

    @EnvironmentObject private var store: PersonalEventStore
    @State private var showDetailSheet = false

    private let weekdayHeaders = ["T2", "T3", "T4", "T5", "T6", "T7", "CN"]

    private var monthCells: [SwiftSolarDate?] {
        let totalDays = LunarEngine.daysInSolarMonth(month: displayMonth, year: displayYear)
        let firstDetail = LunarEngine.dayDetail(for: SwiftSolarDate(day: 1, month: displayMonth, year: displayYear))
        // Kotlin dayOfWeekIndex: 0 = Sunday, 1 = Monday..6 = Saturday -> Monday-first column 0..6
        let startOffset = (firstDetail.dayOfWeekIndex + 6) % 7
        var cells: [SwiftSolarDate?] = Array(repeating: nil, count: startOffset)
        for day in 1...totalDays {
            cells.append(SwiftSolarDate(day: day, month: displayMonth, year: displayYear))
        }
        while cells.count % 7 != 0 {
            cells.append(nil)
        }
        return cells
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                // Header
                HStack(spacing: 10) {
                    Text("Tháng \(displayMonth), \(displayYear)")
                        .font(.system(size: 28, weight: .bold, design: .rounded))
                        .foregroundStyle(Color.iosInkPrimary)

                    Spacer()

                    HStack(spacing: 6) {
                        Button {
                            shiftMonth(-1)
                        } label: {
                            Image(systemName: "chevron.left")
                                .font(.system(size: 14, weight: .semibold))
                                .foregroundStyle(palette.accentDark)
                                .frame(width: 32, height: 32)
                                .background(Circle().fill(palette.accentSoft))
                        }
                        Button {
                            shiftMonth(1)
                        } label: {
                            Image(systemName: "chevron.right")
                                .font(.system(size: 14, weight: .semibold))
                                .foregroundStyle(palette.accentDark)
                                .frame(width: 32, height: 32)
                                .background(Circle().fill(palette.accentSoft))
                        }
                    }

                    Button {
                        onAddEvent(selectedDate)
                    } label: {
                        Image(systemName: "plus")
                            .font(.system(size: 15, weight: .semibold))
                            .foregroundStyle(.white)
                            .frame(width: 34, height: 34)
                            .background(Circle().fill(palette.accent))
                    }
                }

                // Month Grid Card
                VStack(spacing: 10) {
                    HStack(spacing: 0) {
                        ForEach(Array(weekdayHeaders.enumerated()), id: \.offset) { idx, label in
                            Text(label)
                                .font(.system(size: 12, weight: .semibold))
                                .foregroundStyle(idx == 6 ? palette.accent : Color.iosInkSecondary)
                                .frame(maxWidth: .infinity)
                        }
                    }

                    LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 4), count: 7), spacing: 6) {
                        ForEach(Array(monthCells.enumerated()), id: \.offset) { idx, cellDate in
                            if let cellDate {
                                let isSelected = cellDate == selectedDate
                                let isTodayCell = cellDate == today
                                let lunar = LunarEngine.solarToLunar(cellDate)
                                let hasPersonal = store.hasEvents(on: cellDate)
                                let isSunday = idx % 7 == 6

                                Button {
                                    selectedDate = cellDate
                                } label: {
                                    VStack(spacing: 2) {
                                        Text("\(cellDate.day)")
                                            .font(.system(size: 16, weight: (isSelected || isTodayCell) ? .bold : .medium))
                                            .foregroundStyle(
                                                isSelected ? .white : (isTodayCell ? palette.accent : (isSunday ? palette.accentDark : Color.iosInkPrimary))
                                            )
                                        Text(lunar.formatShort())
                                            .font(.system(size: 10, weight: lunar.day == 1 ? .semibold : .regular))
                                            .foregroundStyle(
                                                isSelected ? Color.white.opacity(0.92) : (lunar.day == 1 ? palette.accent : Color.iosInkSecondary)
                                            )
                                        Circle()
                                            .fill(hasPersonal ? (isSelected ? Color.white : Color.iosWarmGold) : Color.clear)
                                            .frame(width: 4, height: 4)
                                    }
                                    .frame(maxWidth: .infinity)
                                    .padding(.vertical, 6)
                                    .background(
                                        RoundedRectangle(cornerRadius: 12, style: .continuous)
                                            .fill(isSelected ? palette.accent : (isTodayCell ? palette.accentSoft.opacity(0.6) : Color.clear))
                                    )
                                }
                            } else {
                                Color.clear.frame(height: 46)
                            }
                        }
                    }
                }
                .padding(14)
                .background(
                    RoundedRectangle(cornerRadius: 20, style: .continuous)
                        .fill(Color.iosCard)
                        .shadow(color: Color.black.opacity(0.04), radius: 8, x: 0, y: 2)
                )

                // Selected Day Summary Card
                let selectedEvents = store.events(on: selectedDate)
                VStack(alignment: .leading, spacing: 10) {
                    HStack {
                        VStack(alignment: .leading, spacing: 3) {
                            Text("\(selectedDetail.dayOfWeekName), \(selectedDate.day)/\(selectedDate.month)")
                                .font(.system(size: 17, weight: .bold))
                                .foregroundStyle(Color.iosInkPrimary)
                            Text("Âm \(selectedDetail.lunar.day)/\(selectedDetail.lunar.month) • \(selectedDetail.folkInfo.qualityLabel) • \(selectedDetail.solarTerm)")
                                .font(.system(size: 13))
                                .foregroundStyle(Color.iosInkSecondary)
                        }
                        Spacer()
                        Button {
                            showDetailSheet = true
                        } label: {
                            Text("Chi tiết ›")
                                .font(.system(size: 13, weight: .semibold))
                                .foregroundStyle(palette.accentDark)
                                .padding(.horizontal, 10)
                                .padding(.vertical, 6)
                                .background(Capsule().fill(palette.accentSoft))
                        }
                    }

                    Divider()

                    HStack {
                        Text(selectedDetail.holidays.isEmpty && selectedEvents.isEmpty ? "Không có sự kiện" : "Sự kiện trong ngày")
                            .font(.system(size: 13))
                            .foregroundStyle(Color.iosInkSecondary)
                        Spacer()
                        Button {
                            onAddEvent(selectedDate)
                        } label: {
                            Text("+ Đặt nhắc nhở")
                                .font(.system(size: 13, weight: .semibold))
                                .foregroundStyle(palette.accentDark)
                        }
                    }

                    ForEach(selectedDetail.holidays) { h in
                        HStack {
                            Circle().fill(palette.accent).frame(width: 7, height: 7)
                            Text(h.name).font(.system(size: 14, weight: .medium))
                            Spacer()
                        }
                    }

                    ForEach(selectedEvents) { ev in
                        Button {
                            onEditEvent(ev)
                        } label: {
                            HStack {
                                Circle().fill(Color.iosBlue).frame(width: 7, height: 7)
                                Text(ev.title)
                                    .font(.system(size: 14, weight: .medium))
                                    .foregroundStyle(Color.iosInkPrimary)
                                Spacer()
                                if ev.reminderEnabled {
                                    Text(ev.formattedReminderTime)
                                        .font(.system(size: 12, weight: .semibold))
                                        .foregroundStyle(Color.iosBlue)
                                }
                            }
                        }
                    }
                }
                .padding(16)
                .background(RoundedRectangle(cornerRadius: 18, style: .continuous).fill(Color.iosCard))

                Spacer(minLength: 92)
            }
            .padding(.horizontal, 16)
            .padding(.top, 8)
        }
        .sheet(isPresented: $showDetailSheet) {
            DayDetailSheet(detail: selectedDetail, palette: palette)
        }
    }

    private func shiftMonth(_ delta: Int) {
        var m = displayMonth + delta
        var y = displayYear
        if m < 1 {
            m = 12
            y -= 1
        } else if m > 12 {
            m = 1
            y += 1
        }
        displayMonth = m
        displayYear = y
    }
}
