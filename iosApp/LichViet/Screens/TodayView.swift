import SwiftUI

struct TodayView: View {
    @Binding var viewingDate: SwiftSolarDate
    let today: SwiftSolarDate
    let detail: SwiftDayDetail
    let palette: FestivePalette
    let onAddEvent: (SwiftSolarDate) -> Void
    let onEditEvent: (PersonalEventModel) -> Void

    @EnvironmentObject private var store: PersonalEventStore
    @State private var showDetailSheet = false

    private var isToday: Bool { viewingDate == today }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                // Header
                HStack(alignment: .center, spacing: 10) {
                    Text(isToday ? "Hôm nay" : viewingDate.formatVn())
                        .font(.system(size: 30, weight: .bold, design: .rounded))
                        .foregroundStyle(Color.iosInkPrimary)

                    Spacer()

                    if !isToday {
                        Button {
                            viewingDate = today
                        } label: {
                            Text("Hôm nay")
                                .font(.system(size: 13, weight: .semibold))
                                .foregroundStyle(palette.accentDark)
                                .padding(.horizontal, 12)
                                .padding(.vertical, 6)
                                .background(Capsule().fill(palette.accentSoft))
                        }
                    }

                    Button {
                        onAddEvent(viewingDate)
                    } label: {
                        Image(systemName: "plus")
                            .font(.system(size: 16, weight: .semibold))
                            .foregroundStyle(palette.accent)
                            .frame(width: 36, height: 36)
                            .background(Circle().fill(palette.accentSoft))
                    }
                }

                // < Trước | Date | Sau > bar above Hero Card
                HStack {
                    Button {
                        viewingDate = viewingDate.addingDays(-1)
                    } label: {
                        Label("Trước", systemImage: "chevron.left")
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundStyle(palette.accentDark)
                    }

                    Spacer()

                    Text(viewingDate.formatVn())
                        .font(.system(size: 15, weight: .semibold))
                        .foregroundStyle(Color.iosInkPrimary)

                    Spacer()

                    Button {
                        viewingDate = viewingDate.addingDays(1)
                    } label: {
                        HStack(spacing: 4) {
                            Text("Sau")
                            Image(systemName: "chevron.right")
                        }
                        .font(.system(size: 13, weight: .semibold))
                        .foregroundStyle(palette.accentDark)
                    }
                }
                .padding(.horizontal, 16)
                .padding(.vertical, 10)
                .background(
                    Capsule()
                        .fill(Color.iosCard)
                        .shadow(color: Color.black.opacity(0.03), radius: 6, x: 0, y: 2)
                )

                // Hero Card
                FestiveHeroCard(detail: detail, palette: palette)

                // Holidays & Personal Events
                let dayEvents = store.events(on: viewingDate)
                VStack(alignment: .leading, spacing: 10) {
                    HStack {
                        Text(isToday ? "Sự kiện hôm nay" : "Sự kiện \(viewingDate.day)/\(viewingDate.month)")
                            .font(.system(size: 17, weight: .semibold))
                            .foregroundStyle(Color.iosInkPrimary)
                        Spacer()
                        Button {
                            onAddEvent(viewingDate)
                        } label: {
                            Text("+ Nhắc nhở")
                                .font(.system(size: 13, weight: .semibold))
                                .foregroundStyle(palette.accentDark)
                        }
                    }

                    if detail.holidays.isEmpty && dayEvents.isEmpty {
                        HStack(spacing: 8) {
                            Image(systemName: "bell.fill")
                                .foregroundStyle(palette.accent)
                            Text("Chưa có lịch hẹn")
                                .font(.system(size: 14))
                                .foregroundStyle(Color.iosInkSecondary)
                            Spacer()
                        }
                        .padding(14)
                        .background(RoundedRectangle(cornerRadius: 16, style: .continuous).fill(Color.iosCard))
                    } else {
                        VStack(spacing: 0) {
                            ForEach(detail.holidays) { holiday in
                                HStack {
                                    Circle()
                                        .fill(holiday.isDayOff ? palette.accent : Color.iosWarmGold)
                                        .frame(width: 8, height: 8)
                                    Text(holiday.name)
                                        .font(.system(size: 15, weight: .medium))
                                        .foregroundStyle(Color.iosInkPrimary)
                                    Spacer()
                                    if holiday.isDayOff {
                                        Text("Nghỉ lễ")
                                            .font(.system(size: 11, weight: .semibold))
                                            .foregroundStyle(palette.accentDark)
                                            .padding(.horizontal, 8)
                                            .padding(.vertical, 3)
                                            .background(Capsule().fill(palette.accentSoft))
                                    }
                                }
                                .padding(14)
                                Divider().padding(.leading, 14)
                            }

                            ForEach(Array(dayEvents.enumerated()), id: \.element.id) { idx, ev in
                                Button {
                                    onEditEvent(ev)
                                } label: {
                                    HStack {
                                        Circle()
                                            .fill(Color.iosBlue)
                                            .frame(width: 8, height: 8)
                                        VStack(alignment: .leading, spacing: 2) {
                                            Text(ev.title)
                                                .font(.system(size: 15, weight: .medium))
                                                .foregroundStyle(Color.iosInkPrimary)
                                            if !ev.timeText.isEmpty || !ev.note.isEmpty {
                                                Text([ev.timeText, ev.note].filter { !$0.isEmpty }.joined(separator: " • "))
                                                    .font(.system(size: 12))
                                                    .foregroundStyle(Color.iosInkSecondary)
                                                    .lineLimit(1)
                                            }
                                        }
                                        Spacer()
                                        if ev.reminderEnabled {
                                            Label(ev.formattedReminderTime, systemImage: "bell.fill")
                                                .font(.system(size: 11, weight: .semibold))
                                                .foregroundStyle(Color.iosBlue)
                                                .padding(.horizontal, 8)
                                                .padding(.vertical, 4)
                                                .background(Capsule().fill(Color.iosBlue.opacity(0.12)))
                                        }
                                    }
                                    .padding(14)
                                }
                                if idx < dayEvents.count - 1 {
                                    Divider().padding(.leading, 14)
                                }
                            }
                        }
                        .background(RoundedRectangle(cornerRadius: 16, style: .continuous).fill(Color.iosCard))
                    }
                }

                // Folk calendar inline card
                if store.showFolkCalendar {
                    VStack(alignment: .leading, spacing: 10) {
                        HStack {
                            Text("Lịch dân gian")
                                .font(.system(size: 17, weight: .semibold))
                                .foregroundStyle(Color.iosInkPrimary)
                            Spacer()
                            Button {
                                showDetailSheet = true
                            } label: {
                                Text("Chi tiết ›")
                                    .font(.system(size: 14, weight: .semibold))
                                    .foregroundStyle(palette.accentDark)
                            }
                        }

                        VStack(alignment: .leading, spacing: 10) {
                            HStack {
                                Text(detail.folkInfo.qualityLabel)
                                    .font(.system(size: 12, weight: .semibold))
                                    .foregroundStyle(detail.folkInfo.isHoangDao ? Color.iosGreen : palette.accentDark)
                                    .padding(.horizontal, 10)
                                    .padding(.vertical, 5)
                                    .background(
                                        Capsule().fill(detail.folkInfo.isHoangDao ? Color.iosGreenSoft : palette.accentSoft)
                                    )
                                Spacer()
                                Text("Sao \(detail.folkInfo.dayStarName) • Trực \(detail.folkInfo.trucName)")
                                    .font(.system(size: 12, weight: .medium))
                                    .foregroundStyle(Color.iosInkSecondary)
                            }

                            HStack(alignment: .top, spacing: 14) {
                                VStack(alignment: .leading, spacing: 4) {
                                    Label("Nên làm", systemImage: "checkmark.circle")
                                        .font(.system(size: 12, weight: .semibold))
                                        .foregroundStyle(Color.iosGreen)
                                    ForEach(detail.folkInfo.recommendedActivities.prefix(3), id: \.self) { item in
                                        Text("• \(item)")
                                            .font(.system(size: 12))
                                            .foregroundStyle(Color.iosInkPrimary)
                                    }
                                }
                                .frame(maxWidth: .infinity, alignment: .leading)

                                VStack(alignment: .leading, spacing: 4) {
                                    Label("Kiêng kỵ", systemImage: "minus.circle")
                                        .font(.system(size: 12, weight: .semibold))
                                        .foregroundStyle(palette.accent)
                                    ForEach(detail.folkInfo.avoidActivities.prefix(2), id: \.self) { item in
                                        Text("• \(item)")
                                            .font(.system(size: 12))
                                            .foregroundStyle(Color.iosInkSecondary)
                                    }
                                }
                                .frame(maxWidth: .infinity, alignment: .leading)
                            }
                        }
                        .padding(14)
                        .background(RoundedRectangle(cornerRadius: 16, style: .continuous).fill(Color.iosCard))
                    }
                }

                // Auspicious Hours 2x3 grid
                if store.showAuspiciousHours {
                    VStack(alignment: .leading, spacing: 10) {
                        Text("Giờ Hoàng Đạo")
                            .font(.system(size: 17, weight: .semibold))
                            .foregroundStyle(Color.iosInkPrimary)

                        LazyVGrid(
                            columns: [GridItem(.flexible()), GridItem(.flexible()), GridItem(.flexible())],
                            spacing: 8
                        ) {
                            ForEach(detail.auspiciousHours, id: \.self) { slot in
                                let parts = slot.split(separator: " ")
                                VStack(spacing: 2) {
                                    Text(parts.first.map(String.init) ?? slot)
                                        .font(.system(size: 14, weight: .semibold))
                                        .foregroundStyle(Color.iosInkPrimary)
                                    if parts.count > 1 {
                                        Text(parts[1].replacingOccurrences(of: "(", with: "").replacingOccurrences(of: ")", with: ""))
                                            .font(.system(size: 11))
                                            .foregroundStyle(Color.iosInkSecondary)
                                    }
                                }
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 10)
                                .background(RoundedRectangle(cornerRadius: 12).fill(Color.iosBackground))
                            }
                        }
                        .padding(12)
                        .background(RoundedRectangle(cornerRadius: 16, style: .continuous).fill(Color.iosCard))
                    }
                }

                Spacer(minLength: 92)
            }
            .padding(.horizontal, 16)
            .padding(.top, 8)
        }
        .sheet(isPresented: $showDetailSheet) {
            DayDetailSheet(detail: detail, palette: palette)
        }
    }
}
