import SwiftUI

enum ToolsSegment: String, CaseIterable, Identifiable {
    case converter = "Đổi ngày"
    case countdown = "Đếm ngày"
    case goodDays = "Tra cứu"

    var id: String { rawValue }
}

struct ToolsView: View {
    let today: SwiftSolarDate
    let palette: FestivePalette
    let onJumpToDate: (SwiftSolarDate) -> Void

    @State private var segment: ToolsSegment = .converter
    @State private var solarToLunarMode = true
    @State private var inputDay: Int
    @State private var inputMonth: Int
    @State private var inputYear: Int
    @State private var inputLeapMonth = false
    @State private var goodDayCategory: GoodDayCategory = .opening

    init(
        today: SwiftSolarDate,
        palette: FestivePalette,
        onJumpToDate: @escaping (SwiftSolarDate) -> Void
    ) {
        self.today = today
        self.palette = palette
        self.onJumpToDate = onJumpToDate
        _inputDay = State(initialValue: today.day)
        _inputMonth = State(initialValue: today.month)
        _inputYear = State(initialValue: today.year)
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                Text("Tiện ích")
                    .font(.system(size: 30, weight: .bold, design: .rounded))
                    .foregroundStyle(Color.iosInkPrimary)

                Picker("Chế độ", selection: $segment) {
                    ForEach(ToolsSegment.allCases) { seg in
                        Text(seg.rawValue).tag(seg)
                    }
                }
                .pickerStyle(.segmented)

                switch segment {
                case .converter:
                    converterSection
                case .countdown:
                    countdownSection
                case .goodDays:
                    goodDaysSection
                }

                Spacer(minLength: 92)
            }
            .padding(.horizontal, 16)
            .padding(.top, 8)
        }
    }

    @ViewBuilder
    private var converterSection: some View {
        let maxDay = solarToLunarMode ? LunarEngine.daysInSolarMonth(month: inputMonth, year: inputYear) : 30
        let safeDay = min(max(inputDay, 1), maxDay)
        let resolvedSolar: SwiftSolarDate? = solarToLunarMode
            ? SwiftSolarDate(day: safeDay, month: inputMonth, year: inputYear)
            : LunarEngine.lunarToSolar(day: safeDay, month: inputMonth, year: inputYear, isLeapMonth: inputLeapMonth)

        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Button {
                    solarToLunarMode.toggle()
                    inputLeapMonth = false
                } label: {
                    Label(
                        solarToLunarMode ? "Dương → Âm" : "Âm → Dương",
                        systemImage: "arrow.left.arrow.right"
                    )
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundStyle(palette.accentDark)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 6)
                    .background(Capsule().fill(palette.accentSoft))
                }
                Spacer()
                Button("Hôm nay") {
                    if solarToLunarMode {
                        inputDay = today.day
                        inputMonth = today.month
                        inputYear = today.year
                    } else {
                        let lunar = LunarEngine.solarToLunar(today)
                        inputDay = lunar.day
                        inputMonth = lunar.month
                        inputYear = lunar.year
                        inputLeapMonth = lunar.isLeapMonth
                    }
                }
                .font(.system(size: 14, weight: .semibold))
                .foregroundStyle(palette.accent)
            }

            HStack(spacing: 8) {
                stepperCard(title: "Ngày", value: safeDay) {
                    inputDay = safeDay <= 1 ? maxDay : safeDay - 1
                } onPlus: {
                    inputDay = safeDay >= maxDay ? 1 : safeDay + 1
                }

                stepperCard(title: "Tháng", value: inputMonth) {
                    inputMonth = inputMonth <= 1 ? 12 : inputMonth - 1
                } onPlus: {
                    inputMonth = inputMonth >= 12 ? 1 : inputMonth + 1
                }

                stepperCard(title: "Năm", value: inputYear) {
                    inputYear = max(1900, inputYear - 1)
                } onPlus: {
                    inputYear = min(2100, inputYear + 1)
                }
            }

            if !solarToLunarMode {
                Toggle("Tháng nhuận Âm lịch", isOn: $inputLeapMonth)
                    .tint(palette.accent)
            }
        }
        .padding(14)
        .background(RoundedRectangle(cornerRadius: 18, style: .continuous).fill(Color.iosCard))

        if let resolvedSolar {
            let detail = LunarEngine.dayDetail(for: resolvedSolar)
            VStack(alignment: .leading, spacing: 10) {
                HStack {
                    VStack(alignment: .leading, spacing: 2) {
                        Text("Dương lịch")
                            .font(.system(size: 12))
                            .foregroundStyle(Color.iosInkSecondary)
                        Text("\(detail.dayOfWeekName), \(detail.solar.formatVn())")
                            .font(.system(size: 18, weight: .bold))
                            .foregroundStyle(Color.iosInkPrimary)
                    }
                    Spacer()
                    Text(detail.folkInfo.isHoangDao ? "Hoàng Đạo" : "Hắc Đạo")
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundStyle(detail.folkInfo.isHoangDao ? Color.iosGreen : palette.accentDark)
                        .padding(.horizontal, 10)
                        .padding(.vertical, 5)
                        .background(Capsule().fill(detail.folkInfo.isHoangDao ? Color.iosGreenSoft : palette.accentSoft))
                }

                VStack(alignment: .leading, spacing: 2) {
                    Text("Âm lịch")
                        .font(.system(size: 12))
                        .foregroundStyle(Color.iosInkSecondary)
                    Text("\(detail.lunar.day)/\(detail.lunar.month)/\(detail.lunar.year)\(detail.lunar.isLeapMonth ? " (nhuận)" : "") • \(detail.canChi.yearCanChi)")
                        .font(.system(size: 17, weight: .bold))
                        .foregroundStyle(palette.accentDark)
                    Text("\(detail.canChi.dayCanChi) • \(detail.canChi.monthCanChi) • \(detail.solarTerm)")
                        .font(.system(size: 13))
                        .foregroundStyle(Color.iosInkSecondary)
                }

                Button {
                    onJumpToDate(resolvedSolar)
                } label: {
                    Label("Xem trên Lịch tháng", systemImage: "calendar")
                        .font(.system(size: 14, weight: .semibold))
                        .foregroundStyle(palette.accentDark)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 10)
                        .background(RoundedRectangle(cornerRadius: 12).fill(palette.accentSoft))
                }
            }
            .padding(16)
            .background(RoundedRectangle(cornerRadius: 18, style: .continuous).fill(Color.iosCard))
        } else {
            Text("Ngày Âm lịch không hợp lệ (tháng này không phải tháng nhuận).")
                .font(.system(size: 14))
                .foregroundStyle(palette.accentDark)
                .padding(14)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(RoundedRectangle(cornerRadius: 16).fill(Color.iosCard))
        }
    }

    @ViewBuilder
    private var countdownSection: some View {
        let items = LunarEngine.upcomingHolidays(from: today, limit: 10)
        VStack(spacing: 10) {
            ForEach(items) { item in
                Button {
                    onJumpToDate(item.solarDate)
                } label: {
                    HStack {
                        VStack(alignment: .leading, spacing: 3) {
                            Text(item.holiday.name)
                                .font(.system(size: 15, weight: .semibold))
                                .foregroundStyle(Color.iosInkPrimary)
                            Text("\(item.solarDate.formatVn())" + (item.holiday.isLunar ? " • \(item.holiday.day)/\(item.holiday.month) Âm" : ""))
                                .font(.system(size: 12))
                                .foregroundStyle(Color.iosInkSecondary)
                        }
                        Spacer()
                        Text(item.daysRemaining == 0 ? "Hôm nay" : "Còn \(item.daysRemaining) ngày")
                            .font(.system(size: 12, weight: .bold))
                            .foregroundStyle(palette.accentDark)
                            .padding(.horizontal, 10)
                            .padding(.vertical, 6)
                            .background(Capsule().fill(palette.accentSoft))
                    }
                    .padding(14)
                    .background(RoundedRectangle(cornerRadius: 16, style: .continuous).fill(Color.iosCard))
                }
            }
        }
    }

    @ViewBuilder
    private var goodDaysSection: some View {
        let matches = LunarEngine.findGoodDays(from: today, category: goodDayCategory)
        VStack(alignment: .leading, spacing: 12) {
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 8) {
                    ForEach(GoodDayCategory.allCases) { category in
                        let selected = category == goodDayCategory
                        Button {
                            goodDayCategory = category
                        } label: {
                            Text(category.rawValue)
                                .font(.system(size: 13, weight: .semibold))
                                .foregroundStyle(selected ? .white : Color.iosInkPrimary)
                                .padding(.horizontal, 14)
                                .padding(.vertical, 8)
                                .background(Capsule().fill(selected ? palette.accent : Color.iosCard))
                        }
                    }
                }
            }

            ForEach(matches, id: \.solar.id) { detail in
                Button {
                    onJumpToDate(detail.solar)
                } label: {
                    HStack {
                        VStack(alignment: .leading, spacing: 3) {
                            Text("\(detail.dayOfWeekName), \(detail.solar.formatVn())")
                                .font(.system(size: 15, weight: .semibold))
                                .foregroundStyle(Color.iosInkPrimary)
                            Text("\(detail.lunar.day)/\(detail.lunar.month) Âm • Sao \(detail.folkInfo.dayStarName) • Trực \(detail.folkInfo.trucName)")
                                .font(.system(size: 12))
                                .foregroundStyle(Color.iosInkSecondary)
                        }
                        Spacer()
                        Image(systemName: "chevron.right")
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundStyle(Color.iosInkTertiary)
                    }
                    .padding(14)
                    .background(RoundedRectangle(cornerRadius: 16, style: .continuous).fill(Color.iosCard))
                }
            }
        }
    }

    private func stepperCard(
        title: String,
        value: Int,
        onMinus: @escaping () -> Void,
        onPlus: @escaping () -> Void
    ) -> some View {
        VStack(spacing: 4) {
            Text(title)
                .font(.system(size: 11))
                .foregroundStyle(Color.iosInkSecondary)
            HStack(spacing: 4) {
                Button(action: onMinus) {
                    Image(systemName: "chevron.left")
                        .font(.system(size: 12, weight: .bold))
                        .foregroundStyle(palette.accentDark)
                }
                Text("\(value)")
                    .font(.system(size: 16, weight: .bold))
                    .foregroundStyle(Color.iosInkPrimary)
                    .frame(minWidth: 28)
                Button(action: onPlus) {
                    Image(systemName: "chevron.right")
                        .font(.system(size: 12, weight: .bold))
                        .foregroundStyle(palette.accentDark)
                }
            }
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 10)
        .background(RoundedRectangle(cornerRadius: 12).fill(Color.iosBackground))
    }
}
