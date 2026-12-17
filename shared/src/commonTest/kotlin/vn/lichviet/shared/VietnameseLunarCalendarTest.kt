package vn.lichviet.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class VietnameseLunarCalendarTest {

    @Test
    fun testTetNguyenDanDatesVietnamUtcPlus7() {
        // Verified official Vietnamese Tet Nguyen Dan dates (UTC+7)
        val expectedTetDates = mapOf(
            2020 to SolarDate(25, 1, 2020), // Canh Ty
            2021 to SolarDate(12, 2, 2021), // Tan Suu
            2022 to SolarDate(1, 2, 2022),  // Nham Dan
            2023 to SolarDate(22, 1, 2023), // Quy Mao
            2024 to SolarDate(10, 2, 2024), // Giap Thin
            2025 to SolarDate(29, 1, 2025), // At Ty
            2026 to SolarDate(17, 2, 2026), // Binh Ngo
            2027 to SolarDate(6, 2, 2027),  // Dinh Mui
            2028 to SolarDate(26, 1, 2028), // Mau Than
            2029 to SolarDate(13, 2, 2029), // Ky Dau
            2030 to SolarDate(2, 2, 2030)   // Canh Tuat (New Moon 2030-02-02 16:07 UTC = 23:07 UTC+7; China UTC+8 is 03/02)
        )

        for ((lunarYear, expectedSolar) in expectedTetDates) {
            val actualSolar = VietnameseLunarCalendar.lunarToSolar(1, 1, lunarYear, false)
            assertEquals(
                expectedSolar,
                actualSolar,
                "Tet Nguyen Dan $lunarYear solar date mismatch"
            )

            val roundTripLunar = VietnameseLunarCalendar.solarToLunar(expectedSolar)
            assertEquals(
                LunarDate(1, 1, lunarYear, false),
                roundTripLunar,
                "Round-trip solarToLunar failed for Tet $lunarYear"
            )
        }
    }

    @Test
    fun testLeapMonthsVietnamUtcPlus7() {
        // 2020: Leap month 4 (starts 2020-05-23)
        val leap2020 = VietnameseLunarCalendar.solarToLunar(23, 5, 2020)
        assertEquals(LunarDate(1, 4, 2020, true), leap2020)

        // 2023: Leap month 2 (starts 2023-03-22)
        val leap2023 = VietnameseLunarCalendar.solarToLunar(22, 3, 2023)
        assertEquals(LunarDate(1, 2, 2023, true), leap2023)

        // 2025: Leap month 6 (starts 2025-07-25)
        val leap2025 = VietnameseLunarCalendar.solarToLunar(25, 7, 2025)
        assertEquals(LunarDate(1, 6, 2025, true), leap2025)

        // 2028: Leap month 5 (starts 2028-06-23)
        val leap2028 = VietnameseLunarCalendar.solarToLunar(23, 6, 2028)
        assertEquals(LunarDate(1, 5, 2028, true), leap2028)

        // Non-leap month check before leap month 6 in 2025 (2025-06-25 is 1/6 normal)
        val normal2025 = VietnameseLunarCalendar.solarToLunar(25, 6, 2025)
        assertEquals(LunarDate(1, 6, 2025, false), normal2025)
        assertFalse(normal2025.isLeapMonth)

        // Round-trip lunarToSolar for leap month 6/2025
        val solarFromLeap = VietnameseLunarCalendar.lunarToSolar(1, 6, 2025, true)
        assertEquals(SolarDate(25, 7, 2025), solarFromLeap)
    }

    @Test
    fun testVietnameseSpecificTetDates1985And2007() {
        // Mandatory Vietnamese Lunar Calendar (UTC+7) regression cases
        // where Vietnam (UTC+7) differs from China (UTC+8):
        // - Tet 2007 (Dinh Hoi): 17/02/2007 in Vietnam
        // - Tet 1985 (At Suu): 21/01/1985 in Vietnam
        val mandatoryVietnamTet = mapOf(
            2007 to SolarDate(17, 2, 2007),
            1985 to SolarDate(21, 1, 1985)
        )

        for ((lunarYear, expectedSolar) in mandatoryVietnamTet) {
            val actualSolar = VietnameseLunarCalendar.lunarToSolar(1, 1, lunarYear, false)
            assertEquals(
                expectedSolar,
                actualSolar,
                "Vietnamese Tet $lunarYear (UTC+7) lunarToSolar mismatch"
            )

            val roundTripLunar = VietnameseLunarCalendar.solarToLunar(expectedSolar)
            assertEquals(
                LunarDate(1, 1, lunarYear, false),
                roundTripLunar,
                "Vietnamese Tet $lunarYear (UTC+7) solarToLunar mismatch"
            )
        }
    }

    @Test
    fun testCanChiForTet2026() {
        // Tet 2026 is 17/02/2026 -> Year Binh Ngo
        val detail = VietnameseLunarCalendar.getDayDetail(SolarDate(17, 2, 2026))
        assertEquals("Bính Ngọ", detail.canChi.yearCanChi)
        assertTrue(detail.holidays.any { it.name.contains("Tết Nguyên Đán") })
    }

    @Test
    fun testFolkCalendarRulesAndTaboos() {
        // 1. Test Nguyet Ky (lunar day 5) - e.g. 5/1/2026 lunar
        val solarDay5 = VietnameseLunarCalendar.lunarToSolar(5, 1, 2026, false)
        val detailDay5 = VietnameseLunarCalendar.getDayDetail(solarDay5)
        assertTrue(
            detailDay5.folkInfo.tabooDayNames.any { it.contains("Nguyệt Kỵ") },
            "Lunar day 5 should be flagged as Nguyet Ky"
        )
        assertTrue(detailDay5.folkInfo.recommendedActivities.isNotEmpty())
        assertTrue(detailDay5.folkInfo.avoidActivities.isNotEmpty())
        assertTrue(detailDay5.folkInfo.referenceNote.contains("tham khảo"))

        // 2. Test Tam Nuong (lunar day 3) - e.g. 3/1/2026 lunar
        val solarDay3 = VietnameseLunarCalendar.lunarToSolar(3, 1, 2026, false)
        val detailDay3 = VietnameseLunarCalendar.getDayDetail(solarDay3)
        assertTrue(
            detailDay3.folkInfo.tabooDayNames.any { it.contains("Tam Nương") },
            "Lunar day 3 should be flagged as Tam Nuong"
        )

        // 3. Test 12-star Hoang Dao / Hac Dao cycle across 12 consecutive days in lunar month 1
        val tet2026 = VietnameseLunarCalendar.lunarToSolar(1, 1, 2026, false)
        val tetJd = VietnameseLunarCalendar.jdFromDate(tet2026.day, tet2026.month, tet2026.year)
        var hoangDaoCount = 0
        var hacDaoCount = 0
        val seenTrucs = mutableSetOf<String>()
        for (offset in 0 until 12) {
            val s = VietnameseLunarCalendar.jdToDate(tetJd + offset)
            val d = VietnameseLunarCalendar.getDayDetail(s)
            if (d.folkInfo.quality == FolkDayQuality.HOANG_DAO) hoangDaoCount++ else hacDaoCount++
            seenTrucs.add(d.folkInfo.trucName)
            assertTrue(d.folkInfo.dayStarName.isNotBlank())
        }
        assertEquals(6, hoangDaoCount, "Every 12-day cycle in a lunar month must have 6 Hoang Dao days")
        assertEquals(6, hacDaoCount, "Every 12-day cycle in a lunar month must have 6 Hac Dao days")
        assertEquals(12, seenTrucs.size, "Every 12 consecutive days must cover all 12 Truc")
    }
}
