package vn.lichviet.shared

enum class FolkDayQuality(val label: String) {
    HOANG_DAO("Ngày Hoàng Đạo"),
    HAC_DAO("Ngày Hắc Đạo")
}

data class FolkDayInfo(
    val quality: FolkDayQuality,
    val dayStarName: String,
    val trucName: String,
    val tabooDayNames: List<String>,
    val recommendedActivities: List<String>,
    val avoidActivities: List<String>,
    val referenceNote: String = REFERENCE_NOTE
) {
    companion object {
        const val REFERENCE_NOTE = "Thông tin lịch dân gian chỉ mang tính chất tham khảo."
    }
}

/**
 * Traditional Vietnamese folk calendar rules (Lịch vạn niên dân gian):
 * - 12-star Hoàng Đạo / Hắc Đạo cycle by lunar month and day Địa Chi
 * - 12 Trực (Kiến, Trừ, Mãn, Bình, Định, Chấp, Phá, Nguy, Thành, Thu, Khai, Bế)
 * - Nguyệt Kỵ (mùng 5, 14, 23 âm lịch) and Tam Nương (3, 7, 13, 18, 22, 27 âm lịch)
 */
object VietnameseFolkCalendar {

    private val TWELVE_STARS = arrayOf(
        "Thanh Long",  // 0 - Hoàng Đạo
        "Minh Đường",  // 1 - Hoàng Đạo
        "Thiên Hình",  // 2 - Hắc Đạo
        "Chu Tước",    // 3 - Hắc Đạo
        "Kim Quỹ",     // 4 - Hoàng Đạo
        "Thiên Đức",   // 5 - Hoàng Đạo
        "Bạch Hổ",     // 6 - Hắc Đạo
        "Ngọc Đường",  // 7 - Hoàng Đạo
        "Thiên Lao",   // 8 - Hắc Đạo
        "Nguyên Vũ",   // 9 - Hắc Đạo
        "Tư Mệnh",     // 10 - Hoàng Đạo
        "Câu Trận"     // 11 - Hắc Đạo
    )

    private val HOANG_DAO_STAR_INDICES = setOf(0, 1, 4, 5, 7, 10)

    // Starting day Địa Chi index (0=Tý..11=Hợi) of "Thanh Long" for lunar months 1..12
    // Month 1,7 -> Tý (0); Month 2,8 -> Dần (2); Month 3,9 -> Thìn (4);
    // Month 4,10 -> Ngọ (6); Month 5,11 -> Thân (8); Month 6,12 -> Tuất (10)
    private val THANH_LONG_START_CHI = intArrayOf(0, 2, 4, 6, 8, 10, 0, 2, 4, 6, 8, 10)

    private val TWELVE_TRUC = arrayOf(
        "Kiến", "Trừ", "Mãn", "Bình", "Định", "Chấp",
        "Phá", "Nguy", "Thành", "Thu", "Khai", "Bế"
    )

    private val NGUYET_KY_DAYS = setOf(5, 14, 23)
    private val TAM_NUONG_DAYS = setOf(3, 7, 13, 18, 22, 27)

    fun evaluateDay(jd: Int, lunar: LunarDate): FolkDayInfo {
        val dayChiIndex = ((jd + 1) % 12 + 12) % 12
        val monthIdx = (lunar.month - 1).coerceIn(0, 11)

        // 1. Hoàng Đạo / Hắc Đạo star
        val startChi = THANH_LONG_START_CHI[monthIdx]
        val starIndex = (dayChiIndex - startChi + 12) % 12
        val starName = TWELVE_STARS[starIndex]
        val quality = if (starIndex in HOANG_DAO_STAR_INDICES) {
            FolkDayQuality.HOANG_DAO
        } else {
            FolkDayQuality.HAC_DAO
        }

        // 2. 12 Trực: Month 1 starts at Dần (chi=2), Month m starts at (m + 1) % 12
        val monthChiIndex = (lunar.month + 1) % 12
        val trucIndex = (dayChiIndex - monthChiIndex + 12) % 12
        val trucName = TWELVE_TRUC[trucIndex]

        // 3. Traditional taboo days
        val taboos = mutableListOf<String>()
        if (lunar.day in NGUYET_KY_DAYS) {
            taboos.add("Ngày Nguyệt Kỵ (mùng 5, 14, 23 âm lịch)")
        }
        if (lunar.day in TAM_NUONG_DAYS) {
            taboos.add("Ngày Tam Nương (mùng 3, 7, 13, 18, 22, 27 âm lịch)")
        }

        // 4. Recommended & avoid activities by Trực + quality + taboos
        val recommended = mutableListOf<String>()
        val avoid = mutableListOf<String>()

        when (trucName) {
            "Kiến" -> {
                recommended.addAll(listOf("Xuất hành", "Khởi sự việc nhỏ", "Gặp gỡ đối tác"))
                avoid.addAll(listOf("Động thổ", "Đào ao giếng"))
            }
            "Trừ" -> {
                recommended.addAll(listOf("Dọn dẹp nhà cửa", "Chữa bệnh", "Giải trừ việc cũ"))
                avoid.addAll(listOf("Ký kết lớn", "Cưới hỏi"))
            }
            "Mãn" -> {
                recommended.addAll(listOf("Cúng tế", "Cầu phúc", "Khai trương nhỏ"))
                avoid.addAll(listOf("Kiện tụng", "An táng"))
            }
            "Bình" -> {
                recommended.addAll(listOf("Sửa chữa nhỏ", "Giao dịch thường nhật", "Bình ổn công việc"))
                avoid.addAll(listOf("Khởi công lớn", "Tranh chấp"))
            }
            "Định" -> {
                recommended.addAll(listOf("Cưới hỏi", "Ký kết hợp đồng", "Giao dịch"))
                avoid.addAll(listOf("Kiện tụng", "Xuất hành xa gấp"))
            }
            "Chấp" -> {
                recommended.addAll(listOf("Xây dựng", "Lập kế hoạch", "Thu nạp nhân sự"))
                avoid.addAll(listOf("Xuất tiền lớn", "Di chuyển nhà"))
            }
            "Phá" -> {
                recommended.addAll(listOf("Phá dỡ cũ", "Chữa bệnh", "Thanh lý đồ cũ"))
                avoid.addAll(listOf("Cưới hỏi", "Khai trương", "Ký kết quan trọng"))
            }
            "Nguy" -> {
                recommended.addAll(listOf("Cầu an", "Tĩnh tâm", "Rà soát công việc"))
                avoid.addAll(listOf("Leo cao, đi xa", "Khởi công lớn"))
            }
            "Thành" -> {
                recommended.addAll(listOf("Khai trương", "Cưới hỏi", "Nhập trạch", "Ký kết"))
                avoid.addAll(listOf("Kiện tụng", "Tranh cãi"))
            }
            "Thu" -> {
                recommended.addAll(listOf("Thu hoạch", "Thu hồi công nợ", "Lưu trữ tài sản"))
                avoid.addAll(listOf("Xuất hành xa", "An táng"))
            }
            "Khai" -> {
                recommended.addAll(listOf("Khai trương", "Động thổ", "Xuất hành", "Cưới hỏi"))
                avoid.addAll(listOf("An táng", "Phá dỡ"))
            }
            "Bế" -> {
                recommended.addAll(listOf("Tu sửa nhỏ", "Đắp đê, gia cố", "Nghỉ ngơi"))
                avoid.addAll(listOf("Khai trương", "Cưới hỏi", "Xuất hành xa"))
            }
        }

        if (quality == FolkDayQuality.HAC_DAO) {
            avoid.add("Việc trọng đại nếu không cấp thiết")
        }
        if (taboos.isNotEmpty()) {
            avoid.add("Khởi sự lớn, xuất hành xa theo quan niệm dân gian")
        }

        return FolkDayInfo(
            quality = quality,
            dayStarName = starName,
            trucName = trucName,
            tabooDayNames = taboos,
            recommendedActivities = recommended.distinct(),
            avoidActivities = avoid.distinct(),
            referenceNote = FolkDayInfo.REFERENCE_NOTE
        )
    }
}
