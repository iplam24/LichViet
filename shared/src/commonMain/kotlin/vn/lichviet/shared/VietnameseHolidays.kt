package vn.lichviet.shared

/**
 * Built-in offline Vietnamese solar and lunar holidays.
 */
object VietnameseHolidays {
    val defaultHolidays: List<VietnameseHoliday> = listOf(
        // Solar holidays
        VietnameseHoliday("Tết Dương lịch", "Nghỉ lễ Tết Dương lịch", false, 1, 1, HolidayType.SOLAR_PUBLIC, true),
        VietnameseHoliday("Ngày Valentine", "Lễ Tình nhân", false, 14, 2, HolidayType.SOLAR_PUBLIC, false),
        VietnameseHoliday("Ngày Thầy thuốc Việt Nam", "Kỷ niệm Ngày Thầy thuốc Việt Nam", false, 27, 2, HolidayType.SOLAR_PUBLIC, false),
        VietnameseHoliday("Ngày Quốc tế Phụ nữ", "Quốc tế Phụ nữ 8/3", false, 8, 3, HolidayType.SOLAR_PUBLIC, false),
        VietnameseHoliday("Ngày Giải phóng miền Nam", "Thống nhất đất nước 30/4", false, 30, 4, HolidayType.SOLAR_PUBLIC, true),
        VietnameseHoliday("Ngày Quốc tế Lao động", "Quốc tế Lao động 1/5", false, 1, 5, HolidayType.SOLAR_PUBLIC, true),
        VietnameseHoliday("Ngày Quốc tế Thiếu nhi", "Tết Thiếu nhi 1/6", false, 1, 6, HolidayType.SOLAR_PUBLIC, false),
        VietnameseHoliday("Ngày Gia đình Việt Nam", "Ngày Gia đình Việt Nam 28/6", false, 28, 6, HolidayType.SOLAR_PUBLIC, false),
        VietnameseHoliday("Ngày Thương binh - Liệt sĩ", "Tưởng niệm 27/7", false, 27, 7, HolidayType.SOLAR_PUBLIC, false),
        VietnameseHoliday("Ngày Quốc khánh", "Quốc khánh nước CHXHCN Việt Nam", false, 2, 9, HolidayType.SOLAR_PUBLIC, true),
        VietnameseHoliday("Ngày Phụ nữ Việt Nam", "Phụ nữ Việt Nam 20/10", false, 20, 10, HolidayType.SOLAR_PUBLIC, false),
        VietnameseHoliday("Ngày Nhà giáo Việt Nam", "Tôn sư trọng đạo 20/11", false, 20, 11, HolidayType.SOLAR_PUBLIC, false),
        VietnameseHoliday("Lễ Giáng sinh", "Giáng sinh (Noel)", false, 25, 12, HolidayType.SOLAR_PUBLIC, false),

        // Lunar holidays
        VietnameseHoliday("Mùng 1 Tết Nguyên Đán", "Tết cổ truyền Việt Nam", true, 1, 1, HolidayType.LUNAR_PUBLIC, true),
        VietnameseHoliday("Mùng 2 Tết Nguyên Đán", "Nghỉ Tết cổ truyền", true, 2, 1, HolidayType.LUNAR_PUBLIC, true),
        VietnameseHoliday("Mùng 3 Tết Nguyên Đán", "Nghỉ Tết cổ truyền", true, 3, 1, HolidayType.LUNAR_PUBLIC, true),
        VietnameseHoliday("Rằm tháng Giêng", "Tết Nguyên Tiêu", true, 15, 1, HolidayType.LUNAR_TRADITIONAL, false),
        VietnameseHoliday("Tết Hàn Thực", "Tết bánh trôi bánh chay", true, 3, 3, HolidayType.LUNAR_TRADITIONAL, false),
        VietnameseHoliday("Giỗ Tổ Hùng Vương", "Quốc giỗ mùng 10 tháng 3 âm lịch", true, 10, 3, HolidayType.LUNAR_PUBLIC, true),
        VietnameseHoliday("Lễ Phật Đản", "Đại lễ Phật Đản", true, 15, 4, HolidayType.LUNAR_TRADITIONAL, false),
        VietnameseHoliday("Tết Đoan Ngọ", "Tết diệt sâu bọ 5/5 âm lịch", true, 5, 5, HolidayType.LUNAR_TRADITIONAL, false),
        VietnameseHoliday("Lễ Vu Lan", "Rằm tháng Bảy - Báo hiếu", true, 15, 7, HolidayType.LUNAR_TRADITIONAL, false),
        VietnameseHoliday("Tết Trung Thu", "Rằm tháng Tám - Tết trông trăng", true, 15, 8, HolidayType.LUNAR_TRADITIONAL, false),
        VietnameseHoliday("Ông Công Ông Táo", "Tiễn Táo Quân về trời", true, 23, 12, HolidayType.LUNAR_TRADITIONAL, false)
    )

    fun getHolidaysForDate(solar: SolarDate, lunar: LunarDate): List<VietnameseHoliday> {
        return defaultHolidays.filter { holiday ->
            if (holiday.isLunar) {
                !lunar.isLeapMonth && holiday.day == lunar.day && holiday.month == lunar.month
            } else {
                holiday.day == solar.day && holiday.month == solar.month
            }
        }
    }
}
