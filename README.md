# LichViet

Lịch Việt – Lịch của người Việt

Ứng dụng Lịch Âm Dương Việt Nam (UTC+7) với giao diện sáng sạch bằng Jetpack Compose và lõi tính lịch âm Kotlin Multiplatform (`shared`) dùng lại được cho iOS.

## Kiến trúc dự án

- **`shared/` (Kotlin Multiplatform)**:
  - `VietnameseLunarCalendar.kt`: Thuật toán thiên văn chuyển đổi Dương ↔ Âm lịch chuẩn múi giờ Việt Nam (UTC+7), hỗ trợ tháng nhuận, Can Chi (ngày/tháng/năm), Tiết Khí và Giờ Hoàng Đạo.
  - `VietnameseHolidays.kt`: Danh sách ngày lễ Dương lịch & Âm lịch Việt Nam mặc định (offline).
  - `VietnameseLunarCalendarTest.kt`: Unit test kiểm chứng mốc Tết Nguyên Đán 2020–2030, hai mốc đặc trưng lịch Việt (UTC+7) là Tết 2007 (`17/02/2007`) và Tết 1985 (`21/01/1985`) hai chiều, các năm tháng nhuận (2020, 2023, 2025, 2028) và Can Chi.
- **`androidApp/` (Android Kotlin Native + Jetpack Compose)**:
  - UI sáng sạch Material 3 gồm 3 tab: **Hôm nay**, **Lịch tháng**, **Cài đặt**.
  - **SQLite offline** (`HolidayDatabaseHelper.kt`): Lưu sẵn ngày lễ Việt Nam và cache sự kiện đồng bộ từ nguồn công khai.
  - **Đồng bộ lịch công khai online** (`PublicCalendarSyncService.kt`): Chỉ tải nguồn thật công khai không cần đăng nhập từ Google Calendar Public ICS (`vi.vietnamese#holiday@group.v.calendar.google.com`).
  - **Widget ngày** (`TodayLunarWidgetProvider.kt`): Hiển thị ngày dương, ngày âm, Can Chi/ngày lễ trên màn hình chính.
  - **Thông báo tùy bật** (`DailyNotificationScheduler.kt`, `DailyNotificationReceiver.kt`): Mặc định tắt; khi bật sẽ xin quyền `POST_NOTIFICATIONS` (Android 13+) và nhắc lịch lúc 07:00 hàng ngày.
  - **Icon số ngày** (`DynamicIconManager.kt` + 31 `activity-alias` trong `AndroidManifest.xml` + task Gradle `generateDayIconDrawables` trong `androidApp/build.gradle.kts`): Tự sinh 31 vector drawable `ic_day_1`..`ic_day_31` có số ngày và gắn vào từng alias `DayAlias1`..`DayAlias31`.

## Chạy kiểm thử & Build

```bash
# Chạy unit test cho lõi lịch âm KMP
gradle :shared:testDebugUnitTest

# Build APK debug cho Android
gradle :androidApp:assembleDebug
```

## Giới hạn hiện tại

1. **Biểu tượng số ngày (`activity-alias`)**: Hành vi làm mới icon trên màn hình chính phụ thuộc launcher của từng hãng Android.
2. **Gradle Wrapper**: Dự án chưa kèm `gradlew` / `gradle-wrapper.jar`; cần chạy bằng `gradle` cài sẵn hoặc mở bằng Android Studio để tự sinh wrapper.
3. **iOS App**: Module `shared` đã cấu hình sẵn target `iosX64`, `iosArm64`, `iosSimulatorArm64` xuất framework `LichVietShared`, nhưng chưa tạo Xcode project (`iosApp`).
