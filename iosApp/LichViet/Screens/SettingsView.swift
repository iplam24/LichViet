import SwiftUI

struct SettingsView: View {
    let palette: FestivePalette

    @EnvironmentObject private var store: PersonalEventStore
    @Environment(\.openURL) private var openURL

    @State private var dailyPickerTime: Date = Date()
    @State private var isCheckingUpdate = false
    @State private var updateStatusText = "Kiểm tra bản mới từ GitHub Releases"
    @State private var availableRelease: IosReleaseInfo? = nil

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 18) {
                Text("Cài đặt")
                    .font(.system(size: 30, weight: .bold, design: .rounded))
                    .foregroundStyle(Color.iosInkPrimary)

                // Reminders Group
                VStack(alignment: .leading, spacing: 8) {
                    Text("NHẮC NHỞ")
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundStyle(Color.iosInkSecondary)
                        .padding(.horizontal, 6)

                    VStack(spacing: 0) {
                        Toggle(isOn: $store.dailyReminderEnabled) {
                            Label("Nhắc lịch hàng ngày", systemImage: "bell.badge.fill")
                                .font(.system(size: 15, weight: .medium))
                        }
                        .tint(Color.iosGreen)
                        .padding(14)
                        .onChange(of: store.dailyReminderEnabled) { _, enabled in
                            if enabled {
                                Task {
                                    let granted = await store.requestNotificationPermission()
                                    if !granted {
                                        store.dailyReminderEnabled = false
                                    }
                                }
                            }
                        }

                        Divider().padding(.leading, 14)

                        DatePicker(
                            "Giờ nhắc",
                            selection: $dailyPickerTime,
                            displayedComponents: .hourAndMinute
                        )
                        .padding(14)
                        .onChange(of: dailyPickerTime) { _, newValue in
                            let comps = Calendar.current.dateComponents([.hour, .minute], from: newValue)
                            store.dailyReminderHour = comps.hour ?? 7
                            store.dailyReminderMinute = comps.minute ?? 0
                        }
                    }
                    .background(RoundedRectangle(cornerRadius: 18, style: .continuous).fill(Color.iosCard))
                }

                // Display Group
                VStack(alignment: .leading, spacing: 8) {
                    Text("HIỂN THỊ")
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundStyle(Color.iosInkSecondary)
                        .padding(.horizontal, 6)

                    VStack(spacing: 0) {
                        Toggle(isOn: $store.showFolkCalendar) {
                            Label("Lịch dân gian", systemImage: "eye.fill")
                                .font(.system(size: 15, weight: .medium))
                        }
                        .tint(Color.iosGreen)
                        .padding(14)

                        Divider().padding(.leading, 14)

                        Toggle(isOn: $store.showAuspiciousHours) {
                            Label("Giờ Hoàng Đạo", systemImage: "clock.fill")
                                .font(.system(size: 15, weight: .medium))
                        }
                        .tint(Color.iosGreen)
                        .padding(14)
                    }
                    .background(RoundedRectangle(cornerRadius: 18, style: .continuous).fill(Color.iosCard))
                }

                // About & Update Group
                VStack(alignment: .leading, spacing: 8) {
                    Text("GIỚI THIỆU")
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundStyle(Color.iosInkSecondary)
                        .padding(.horizontal, 6)

                    VStack(alignment: .leading, spacing: 0) {
                        VStack(alignment: .leading, spacing: 6) {
                            Text("Lịch Việt — Lịch của người Việt")
                                .font(.system(size: 16, weight: .semibold))
                                .foregroundStyle(Color.iosInkPrimary)
                            Text("Phiên bản \(IosUpdateChecker.currentAppVersion())")
                                .font(.system(size: 13, weight: .semibold))
                                .foregroundStyle(palette.accentDark)
                            Text("Ứng dụng tra cứu Âm Dương lịch chuẩn múi giờ Việt Nam (UTC+7), tích hợp lịch dân gian, chuyển đổi ngày, đếm ngược dịp lễ và nhắc nhở lịch hẹn cá nhân.")
                                .font(.system(size: 13))
                                .foregroundStyle(Color.iosInkSecondary)
                        }
                        .padding(14)

                        Divider().padding(.leading, 14)

                        Button {
                            checkUpdates()
                        } label: {
                            HStack {
                                VStack(alignment: .leading, spacing: 2) {
                                    Text("Kiểm tra cập nhật")
                                        .font(.system(size: 15, weight: .medium))
                                        .foregroundStyle(Color.iosInkPrimary)
                                    Text(updateStatusText)
                                        .font(.system(size: 12))
                                        .foregroundStyle(Color.iosInkSecondary)
                                }
                                Spacer()
                                if isCheckingUpdate {
                                    ProgressView()
                                } else {
                                    Image(systemName: "arrow.down.circle.fill")
                                        .foregroundStyle(Color.iosGreen)
                                }
                            }
                            .padding(14)
                        }
                        .disabled(isCheckingUpdate)

                        Divider().padding(.leading, 14)

                        HStack {
                            VStack(alignment: .leading, spacing: 2) {
                                Text("Tác giả")
                                    .font(.system(size: 12))
                                    .foregroundStyle(Color.iosInkSecondary)
                                Text("Vũ Xuân Lâm")
                                    .font(.system(size: 15, weight: .medium))
                                    .foregroundStyle(Color.iosInkPrimary)
                            }
                            Spacer()
                        }
                        .padding(14)

                        Divider().padding(.leading, 14)

                        Button {
                            if let url = URL(string: "mailto:vxlcontact143@gmail.com") {
                                openURL(url)
                            }
                        } label: {
                            HStack {
                                VStack(alignment: .leading, spacing: 2) {
                                    Text("Email liên hệ")
                                        .font(.system(size: 12))
                                        .foregroundStyle(Color.iosInkSecondary)
                                    Text("vxlcontact143@gmail.com")
                                        .font(.system(size: 15, weight: .medium))
                                        .foregroundStyle(Color.iosBlue)
                                }
                                Spacer()
                                Image(systemName: "arrow.up.right.square")
                                    .foregroundStyle(Color.iosInkSecondary)
                            }
                            .padding(14)
                        }

                        Divider().padding(.leading, 14)

                        Button {
                            if let url = URL(string: "https://github.com/iplam24/LichViet") {
                                openURL(url)
                            }
                        } label: {
                            HStack {
                                VStack(alignment: .leading, spacing: 2) {
                                    Text("Mã nguồn GitHub")
                                        .font(.system(size: 15, weight: .medium))
                                        .foregroundStyle(Color.iosInkPrimary)
                                    Text("github.com/iplam24/LichViet")
                                        .font(.system(size: 12))
                                        .foregroundStyle(Color.iosBlue)
                                }
                                Spacer()
                                Image(systemName: "arrow.up.right.square")
                                    .foregroundStyle(Color.iosInkSecondary)
                            }
                            .padding(14)
                        }
                    }
                    .background(RoundedRectangle(cornerRadius: 18, style: .continuous).fill(Color.iosCard))
                }

                Spacer(minLength: 92)
            }
            .padding(.horizontal, 16)
            .padding(.top, 8)
        }
        .onAppear {
            var comps = DateComponents()
            comps.hour = store.dailyReminderHour
            comps.minute = store.dailyReminderMinute
            if let dt = Calendar.current.date(from: comps) {
                dailyPickerTime = dt
            }
        }
        .alert(
            "Có bản cập nhật mới",
            isPresented: Binding(
                get: { availableRelease != nil },
                set: { if !$0 { availableRelease = nil } }
            ),
            presenting: availableRelease
        ) { release in
            Button("Xem trên GitHub") {
                openURL(release.releasePageURL)
            }
            Button("Đóng", role: .cancel) {}
        } message: { release in
            Text("Phiên bản \(release.versionName)\n\n\(release.changelog)")
        }
    }

    private func checkUpdates() {
        isCheckingUpdate = true
        updateStatusText = "Đang kiểm tra..."
        Task {
            let result = await IosUpdateChecker.checkLatestRelease()
            switch result {
            case .updateAvailable(let release):
                updateStatusText = "Có bản mới v\(release.versionName)"
                availableRelease = release
            case .upToDate(let current):
                updateStatusText = "Đang ở bản mới nhất (v\(current))"
            case .noReleasePublished:
                updateStatusText = "Chưa có bản phát hành trên GitHub"
            case .error(let msg):
                updateStatusText = msg
            }
            isCheckingUpdate = false
        }
    }
}
