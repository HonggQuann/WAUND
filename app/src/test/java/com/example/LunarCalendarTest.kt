package com.example

import com.example.calendar.VietnameseLunarCalendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LunarCalendarTest {

    @Test
    fun `test Vietnamese Tet Nguyen Dan dates 2020 to 2030`() {
        val knownTetDates = listOf(
            Triple(25, 1, 2020) to Pair(2020, "Canh Tý"),
            Triple(12, 2, 2021) to Pair(2021, "Tân Sửu"),
            Triple(1, 2, 2022) to Pair(2022, "Nhâm Dần"),
            Triple(22, 1, 2023) to Pair(2023, "Quý Mão"),
            Triple(10, 2, 2024) to Pair(2024, "Giáp Thìn"),
            Triple(29, 1, 2025) to Pair(2025, "Ất Tỵ"),
            Triple(17, 2, 2026) to Pair(2026, "Bính Ngọ"),
            Triple(6, 2, 2027) to Pair(2027, "Đinh Mùi"),
            Triple(26, 1, 2028) to Pair(2028, "Mậu Thân"),
            Triple(13, 2, 2029) to Pair(2029, "Kỷ Dậu"),
            Triple(2, 2, 2030) to Pair(2030, "Canh Tuất"),
        )

        for ((gregorian, expectedYear) in knownTetDates) {
            val (dd, mm, yy) = gregorian
            val lunar = VietnameseLunarCalendar.convertSolarToLunar(dd, mm, yy)
            assertEquals("Lunar day for $dd/$mm/$yy", 1, lunar.day)
            assertEquals("Lunar month for $dd/$mm/$yy", 1, lunar.month)
            assertEquals("Lunar year for $dd/$mm/$yy", expectedYear.first, lunar.year)
            assertFalse("Tet is not a leap month for $dd/$mm/$yy", lunar.isLeapMonth)
            assertEquals("Year Can Chi for $dd/$mm/$yy", expectedYear.second, lunar.yearCanChi)
        }
    }

    @Test
    fun `test December 9 2026 matches 1st day of 11th lunar month Binh Ngo`() {
        val lunar = VietnameseLunarCalendar.convertSolarToLunar(9, 12, 2026)
        assertEquals(1, lunar.day)
        assertEquals(11, lunar.month)
        assertEquals(2026, lunar.year)
        assertFalse(lunar.isLeapMonth)
        assertEquals("Bính Ngọ", lunar.yearCanChi)
        assertEquals("Canh Tý", lunar.monthCanChi)
    }

    @Test
    fun `test Vietnamese leap months 2020 2023 2025`() {
        // 2020: Leap Month 4 (Tháng 4 Nhuận) starts 23/05/2020
        val leap2020 = VietnameseLunarCalendar.convertSolarToLunar(23, 5, 2020)
        assertEquals(1, leap2020.day)
        assertEquals(4, leap2020.month)
        assertEquals(2020, leap2020.year)
        assertTrue(leap2020.isLeapMonth)

        // 2023: Regular Month 2 starts 20/02/2023; Leap Month 2 starts 22/03/2023
        val regMonth2_2023 = VietnameseLunarCalendar.convertSolarToLunar(20, 2, 2023)
        assertEquals(1, regMonth2_2023.day)
        assertEquals(2, regMonth2_2023.month)
        assertFalse(regMonth2_2023.isLeapMonth)

        val leap2023 = VietnameseLunarCalendar.convertSolarToLunar(22, 3, 2023)
        assertEquals(1, leap2023.day)
        assertEquals(2, leap2023.month)
        assertEquals(2023, leap2023.year)
        assertTrue(leap2023.isLeapMonth)

        // 2025: Leap Month 6 (Tháng 6 Nhuận) starts 25/07/2025
        val leap2025 = VietnameseLunarCalendar.convertSolarToLunar(25, 7, 2025)
        assertEquals(1, leap2025.day)
        assertEquals(6, leap2025.month)
        assertEquals(2025, leap2025.year)
        assertTrue(leap2025.isLeapMonth)
    }

    @Test
    fun `test Vietnam UTC+7 differs from China UTC+8 on historical boundaries 1985 and 2030`() {
        // In 1985, Vietnamese Tet (At Suu) fell on 21/01/1985 (UTC+7),
        // whereas Chinese New Year fell on 20/02/1985 (UTC+8).
        val vnTet1985 = VietnameseLunarCalendar.convertSolarToLunar(21, 1, 1985, timeZone = 7.0)
        assertEquals(1, vnTet1985.day)
        assertEquals(1, vnTet1985.month)
        assertEquals(1985, vnTet1985.year)
        assertEquals("Ất Sửu", vnTet1985.yearCanChi)

        val cnSameDay1985 = VietnameseLunarCalendar.convertSolarToLunar(21, 1, 1985, timeZone = 8.0)
        assertEquals(1, cnSameDay1985.day)
        assertEquals(12, cnSameDay1985.month)
        assertEquals(1984, cnSameDay1985.year)

        // In 2030, New Moon occurs at ~16:08 UTC on Feb 2 (23:08 UTC+7 vs 00:08 Feb 3 UTC+8).
        // Therefore Vietnam Tet is Feb 2, 2030 while China New Year is Feb 3, 2030.
        val vnFeb2_2030 = VietnameseLunarCalendar.convertSolarToLunar(2, 2, 2030, timeZone = 7.0)
        assertEquals(1, vnFeb2_2030.day)
        assertEquals(1, vnFeb2_2030.month)
        assertEquals(2030, vnFeb2_2030.year)

        val cnFeb2_2030 = VietnameseLunarCalendar.convertSolarToLunar(2, 2, 2030, timeZone = 8.0)
        assertEquals(30, cnFeb2_2030.day)
        assertEquals(12, cnFeb2_2030.month)
        assertEquals(2029, cnFeb2_2030.year)
    }

    @Test
    fun `test Gregorian year boundary preserves lunar year before Tet`() {
        val dec31 = VietnameseLunarCalendar.convertSolarToLunar(31, 12, 2026)
        val jan1 = VietnameseLunarCalendar.convertSolarToLunar(1, 1, 2027)
        assertEquals(dec31.year, jan1.year)
        assertEquals(2026, jan1.year)
        assertEquals("Bính Ngọ", jan1.yearCanChi)
        assertEquals(dec31.day + 1, jan1.day)
        assertEquals(dec31.month, jan1.month)
    }

    @Test
    fun `test Can Chi for Jan 1 2000 and month length continuity`() {
        val jan1_2000 = VietnameseLunarCalendar.convertSolarToLunar(1, 1, 2000)
        assertEquals("Mậu Ngọ", jan1_2000.dayCanChi)

        // Verify consecutive days and exact solar<->lunar round-trip across 16 years (2020..2035)
        val startJd = VietnameseLunarCalendar.jdFromDate(1, 1, 2020)
        val endJd = VietnameseLunarCalendar.jdFromDate(31, 12, 2035)
        var prevDay = -1
        for (jd in startJd..endJd) {
            val (dd, mm, yy) = VietnameseLunarCalendar.jdToDate(jd)
            val lunar = VietnameseLunarCalendar.convertSolarToLunar(dd, mm, yy)
            assertTrue("Lunar day must be 1..30, was ${lunar.day}", lunar.day in 1..30)
            assertTrue("Lunar month must be 1..12, was ${lunar.month}", lunar.month in 1..12)

            if (prevDay != -1) {
                val isConsecutive = lunar.day == prevDay + 1 || (lunar.day == 1 && prevDay in 29..30)
                assertTrue("Discontinuity at $dd/$mm/$yy: prev=$prevDay curr=${lunar.day}", isConsecutive)
            }
            prevDay = lunar.day

            val roundTrip = VietnameseLunarCalendar.convertLunarToSolar(
                lunarDay = lunar.day,
                lunarMonth = lunar.month,
                lunarYear = lunar.year,
                lunarLeap = lunar.isLeapMonth,
            )
            assertEquals("Round-trip failed for $dd/$mm/$yy", Triple(dd, mm, yy), roundTrip)
        }
    }
}
