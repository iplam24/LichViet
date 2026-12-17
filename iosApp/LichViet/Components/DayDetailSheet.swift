import SwiftUI

struct DayDetailSheet: View {
    let detail: SwiftDayDetail
    let palette: FestivePalette
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 14) {
                    VStack(alignment: .leading, spacing: 6) {
                        Text("\(detail.dayOfWeekName), \(detail.solar.formatVn())")
                            .font(.system(size: 20, weight: .bold))
                            .foregroundStyle(Color.iosInkPrimary)
                        Text("\(detail.lunar.formatFull()) • \(detail.canChi.yearCanChi)")
                            .font(.system(size: 14, weight: .medium))
                            .foregroundStyle(palette.accentDark)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(16)
                    .background(
                        RoundedRectangle(cornerRadius: 18, style: .continuous)
                            .fill(Color.iosCard)
                    )

                    if !detail.holidays.isEmpty {
                        VStack(alignment: .leading, spacing: 8) {
                            Text("Ngày lễ & Sự kiện")
                                .font(.system(size: 14, weight: .semibold))
                                .foregroundStyle(Color.iosInkSecondary)
                            ForEach(detail.holidays) { h in
                                HStack {
                                    Circle()
                                        .fill(h.isDayOff ? palette.accent : Color.iosWarmGold)
                                        .frame(width: 8, height: 8)
                                    VStack(alignment: .leading, spacing: 2) {
                                        Text(h.name)
                                            .font(.system(size: 15, weight: .semibold))
                                        if !h.descriptionText.isEmpty {
                                            Text(h.descriptionText)
                                                .font(.system(size: 12))
                                                .foregroundStyle(Color.iosInkSecondary)
                                        }
                                    }
                                    Spacer()
                                }
                            }
                        }
                        .padding(16)
                        .background(RoundedRectangle(cornerRadius: 18, style: .continuous).fill(Color.iosCard))
                    }

                    VStack(alignment: .leading, spacing: 10) {
                        HStack {
                            Text(detail.folkInfo.qualityLabel)
                                .font(.system(size: 13, weight: .semibold))
                                .foregroundStyle(detail.folkInfo.isHoangDao ? Color.iosGreen : palette.accentDark)
                                .padding(.horizontal, 10)
                                .padding(.vertical, 5)
                                .background(
                                    Capsule().fill(detail.folkInfo.isHoangDao ? Color.iosGreenSoft : palette.accentSoft)
                                )
                            Spacer()
                            Text("Sao \(detail.folkInfo.dayStarName) • Trực \(detail.folkInfo.trucName)")
                                .font(.system(size: 13, weight: .medium))
                                .foregroundStyle(Color.iosInkSecondary)
                        }

                        if !detail.folkInfo.tabooDayNames.isEmpty {
                            ForEach(detail.folkInfo.tabooDayNames, id: \.self) { taboo in
                                Label(taboo, systemImage: "exclamationmark.triangle.fill")
                                    .font(.system(size: 13, weight: .medium))
                                    .foregroundStyle(Color.iosWarmGold)
                                    .padding(10)
                                    .frame(maxWidth: .infinity, alignment: .leading)
                                    .background(RoundedRectangle(cornerRadius: 12).fill(Color.iosWarmGoldSoft))
                            }
                        }

                        HStack(alignment: .top, spacing: 16) {
                            VStack(alignment: .leading, spacing: 4) {
                                Label("Nên làm", systemImage: "checkmark.circle")
                                    .font(.system(size: 13, weight: .semibold))
                                    .foregroundStyle(Color.iosGreen)
                                ForEach(detail.folkInfo.recommendedActivities, id: \.self) { item in
                                    Text("• \(item)")
                                        .font(.system(size: 13))
                                        .foregroundStyle(Color.iosInkPrimary)
                                }
                            }
                            .frame(maxWidth: .infinity, alignment: .leading)

                            VStack(alignment: .leading, spacing: 4) {
                                Label("Kiêng kỵ", systemImage: "minus.circle")
                                    .font(.system(size: 13, weight: .semibold))
                                    .foregroundStyle(palette.accent)
                                ForEach(detail.folkInfo.avoidActivities, id: \.self) { item in
                                    Text("• \(item)")
                                        .font(.system(size: 13))
                                        .foregroundStyle(Color.iosInkSecondary)
                                }
                            }
                            .frame(maxWidth: .infinity, alignment: .leading)
                        }

                        Divider()

                        VStack(alignment: .leading, spacing: 4) {
                            Text("Can Chi & Tiết khí")
                                .font(.system(size: 13, weight: .semibold))
                                .foregroundStyle(Color.iosInkSecondary)
                            Text("Ngày \(detail.canChi.dayCanChi) • Tháng \(detail.canChi.monthCanChi) • Năm \(detail.canChi.yearCanChi)")
                                .font(.system(size: 13))
                            Text("Tiết khí: \(detail.solarTerm)")
                                .font(.system(size: 13))
                        }

                        Text(detail.folkInfo.referenceNote)
                            .font(.system(size: 11))
                            .foregroundStyle(Color.iosInkTertiary)
                    }
                    .padding(16)
                    .background(RoundedRectangle(cornerRadius: 18, style: .continuous).fill(Color.iosCard))

                    VStack(alignment: .leading, spacing: 10) {
                        Text("Giờ Hoàng Đạo")
                            .font(.system(size: 14, weight: .semibold))
                            .foregroundStyle(Color.iosInkSecondary)
                        LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible()), GridItem(.flexible())], spacing: 8) {
                            ForEach(detail.auspiciousHours, id: \.self) { slot in
                                Text(slot)
                                    .font(.system(size: 12, weight: .medium))
                                    .multilineTextAlignment(.center)
                                    .padding(.vertical, 8)
                                    .padding(.horizontal, 6)
                                    .frame(maxWidth: .infinity)
                                    .background(RoundedRectangle(cornerRadius: 12).fill(Color.iosBackground))
                            }
                        }
                    }
                    .padding(16)
                    .background(RoundedRectangle(cornerRadius: 18, style: .continuous).fill(Color.iosCard))
                }
                .padding(16)
            }
            .background(palette.background)
            .navigationTitle("Chi tiết ngày")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Button("Đóng") { dismiss() }
                        .tint(palette.accentDark)
                }
            }
        }
    }
}
