# Lịch Việt — Lịch của người Việt

Ứng dụng Lịch Âm Dương Việt Nam chuẩn múi giờ **UTC+7**, giao diện sáng sạch theo phong cách iOS kết hợp thanh điều hướng **Liquid Glass**, cùng lõi tính toán Âm Dương lịch dùng chung bằng **Kotlin Multiplatform (`shared`)**.

- **Tác giả:** Vũ Xuân Lâm
- **Liên hệ:** [vxlcontact143@gmail.com](mailto:vxlcontact143@gmail.com)

---

## Giao diện ứng dụng

<table>
  <tr>
    <td align="center">
      <img src="docs/screenshots/today.png" alt="Màn hình Hôm nay" width="220" /><br />
      <sub><b>Hôm nay</b> — Lịch ngày, lịch dân gian &amp; giờ Hoàng Đạo</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/month.png" alt="Màn hình Lịch tháng" width="220" /><br />
      <sub><b>Lịch tháng</b> — Lưới Âm Dương &amp; nhắc hẹn cá nhân</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/tools.png" alt="Màn hình Tiện ích" width="220" /><br />
      <sub><b>Tiện ích</b> — Đổi ngày, đếm ngày &amp; tra cứu</sub>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="docs/screenshots/settings.png" alt="Màn hình Cài đặt" width="220" /><br />
      <sub><b>Cài đặt</b> — Thông báo, hiển thị &amp; kiểm tra cập nhật</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/festive_tet.png" alt="Giao diện Tết Nguyên Đán" width="220" /><br />
      <sub><b>Chủ đề Tết Nguyên Đán</b> — Tự đổi theo mùng 1–3 Tết</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/festive_304.png" alt="Giao diện lễ 30/4" width="220" /><br />
      <sub><b>Chủ đề 30/4</b> — Hiệu ứng cờ &amp; pháo hoa ngày lễ</sub>
    </td>
  </tr>
</table>

---

## Tính năng nổi bật

- **Âm Dương lịch Việt Nam chuẩn UTC+7:** Chuyển đổi hai chiều Dương ↔ Âm lịch, tính Can Chi (giờ, ngày, tháng, năm), 24 Tiết Khí và Giờ Hoàng Đạo hoàn toàn ngoại tuyến.
- **Lịch dân gian & Chi tiết ngày:** Hiển thị Sao chiếu, Trực, việc Nên làm / Kiêng kỵ, ngày Hắc Đạo / Nguyệt Kỵ / Tam Nương và bảng chi tiết mở rộng.
- **Chủ đề lễ hội động:** Giao diện và hoạ tiết Canvas tự biến đổi theo các dịp lễ lớn (Tết Nguyên Đán mùng 1–3 Âm lịch, Giỗ Tổ Hùng Vương, 30/4, Quốc khánh 2/9, Trung Thu).
- **Thanh điều hướng iOS Liquid Glass:** Viên kính mờ nổi bo tròn hỗ trợ chạm hoặc giữ kéo trực tiếp sang tab khác kèm phản hồi haptic.
- **Nhắc hẹn & Thông báo chuẩn giờ:** Tạo lịch hẹn cá nhân, chọn giờ bằng **Đồng hồ quay** hoặc **Nhập tay**, dùng `USE_EXACT_ALARM` + `AlarmManager.setAlarmClock` để phát thông báo đúng giờ.
- **Tiện ích mở rộng:** Đổi ngày Dương ↔ Âm, đếm ngược tới dịp lễ / ngày bất kỳ, tra cứu ngày tốt (Khai trương, Cưới hỏi, Xuất hành, Nhập trạch).
- **4 kích cỡ Widget màn hình chính:** `1x1` (Ngày nhỏ), `2x2` (Hôm nay), `4x1` (Thanh ngang) và `4x4` (Lịch tháng).
- **Biểu tượng ứng dụng động:** Tuỳ chọn đổi icon theo số ngày trong tháng (`1..31`) hoặc theo dịp lễ lớn qua các `activity-alias`.
- **Tự động cập nhật trong ứng dụng:** Kiểm tra bản phát hành mới từ GitHub Releases (`AppUpdateManager` + `AppUpdateDialog`), tải APK có thanh tiến trình và cài đặt trực tiếp qua `FileProvider`.

---

## Kiến trúc dự án

- **`shared/` (Kotlin Multiplatform)**:
  - `VietnameseLunarCalendar.kt`: Thuật toán thiên văn Âm Dương lịch Việt Nam (UTC+7), tháng nhuận, Can Chi, Tiết Khí, Giờ Hoàng Đạo.
  - `VietnameseHolidays.kt` & `FolkCalendar.kt`: Hệ thống ngày lễ Việt Nam và dữ liệu lịch dân gian.
  - `AppVersionComparator.kt`: Bộ so sánh phiên bản semantic phục vụ kiểm tra cập nhật.
  - `commonTest/`: Unit test kiểm chứng mốc Tết 2020–2030, Tết 1985 & 2007, năm nhuận, lịch dân gian và so sánh phiên bản.
- **`androidApp/` (Kotlin + Jetpack Compose + Material 3)**:
  - `ui/`: 4 tab giữ trạng thái (`TodayScreen`, `MonthCalendarScreen`, `ToolsScreen`, `SettingsScreen`) cùng thanh `IosLiquidGlassTabBar`, `FestiveHeroCanvas` và `AppUpdateDialog`.
  - `data/`: `HolidayDatabaseHelper` (SQLite lưu ngày lễ + sự kiện cá nhân), `CalendarDataCache`, `PreferencesManager`, `PublicCalendarSyncService` (tự đồng bộ lịch công khai ICS ở nền).
  - `notification/`: `EventReminderScheduler`, `EventReminderReceiver`, `DailyNotificationScheduler`, `DailyNotificationReceiver`, `BootReceiver`.
  - `update/`: `AppUpdateManager` & `ApkInstallResultReceiver` (kiểm tra GitHub Releases API, đối chiếu chữ ký, tải `.apk` về `cacheDir/updates/`, cài qua `PackageInstaller` / `FileProvider`).
  - `widget/` & `icon/`: 4 Widget màn hình chính và `DynamicIconManager`.
- **`iosApp/` (SwiftUI — iOS 17+)**:
  - Dùng chung framework `LichVietShared` biên dịch từ module `shared/`.
  - Giao diện SwiftUI đầy đủ 4 tab (`TodayView`, `MonthCalendarView`, `ToolsView`, `SettingsView`), thanh `LiquidGlassTabBar` hỗ trợ kéo vuốt, `FestiveHeroCard` (Canvas động), nhắc hẹn cục bộ qua `UNUserNotificationCenter`, và `IosUpdateChecker` kiểm tra GitHub Releases.

---

## Chạy kiểm thử & Build

```bash
# Chạy toàn bộ unit test trong module shared
gradle :shared:testDebugUnitTest

# Build APK debug
gradle :androidApp:assembleDebug

# Build APK release (dùng keystore.properties nếu có)
gradle :androidApp:assembleRelease

# Trên macOS: sinh Xcode project cho ứng dụng SwiftUI iOS và build
cd iosApp && xcodegen generate && open LichViet.xcodeproj
```

---

## Phát hành bản cập nhật qua GitHub Releases

Workflow [.github/workflows/release.yml](.github/workflows/release.yml) tự động chạy `:shared:testDebugUnitTest`, build APK và tạo bản Release đính kèm file `.apk` mỗi khi đẩy tag dạng `v*`:

```bash
git tag v1.1.0
git push origin v1.1.0
```

> **Lưu ý chữ ký ứng dụng:** Để người dùng cài đè bản mới trực tiếp trong app không bị lỗi xung đột chữ ký, hãy dùng cùng một release keystore cố định thông qua 4 GitHub Repository Secrets (`SIGNING_KEYSTORE_BASE64`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`) hoặc tệp `keystore.properties` ở máy (đã được `.gitignore` loại trừ khỏi Git).
