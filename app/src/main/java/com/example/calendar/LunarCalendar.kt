package com.example.calendar

import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

/**
 * Represents a resolved Vietnamese Lunar Calendar date along with its
 * Sexagenary cycle (Can Chi / Heavenly Stem & Earthly Branch) for day, month, and year.
 */
data class VietnameseLunarDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val isLeapMonth: Boolean,
    val julianDay: Int,
    val dayCanChi: String,
    val monthCanChi: String,
    val yearCanChi: String,
) {
    fun formatVietnamesePrimary(): String {
        val dayLabel = if (day <= 10) "MÙNG $day" else "$day"
        val monthLabel = when (month) {
            1 -> "THÁNG GIÊNG"
            12 -> "THÁNG CHẠP"
            else -> "THÁNG $month"
        }
        val leapSuffix = if (isLeapMonth) " (NHUẬN)" else ""
        return "$dayLabel $monthLabel$leapSuffix · NĂM ${yearCanChi.uppercase(Locale("vi", "VN"))}"
    }

    fun formatVietnameseCanChiLine(): String {
        return "Ngày $dayCanChi · Tháng $monthCanChi" +
            if (isLeapMonth) " (Nhuận)" else ""
    }

    fun formatEnglishPrimary(): String {
        val ordinalDay = ordinal(day)
        val ordinalMonth = ordinal(month)
        val leapSuffix = if (isLeapMonth) " (LEAP)" else ""
        return "$ordinalDay DAY – $ordinalMonth LUNAR MONTH$leapSuffix · ${yearCanChi.uppercase(Locale.US)} YEAR"
    }

    fun formatEnglishCanChiLine(): String {
        return "Day $dayCanChi · Month $monthCanChi · Year $yearCanChi" +
            if (isLeapMonth) " (Leap Month)" else ""
    }

    private fun ordinal(number: Int): String {
        val mod100 = number % 100
        val suffix = if (mod100 in 11..13) {
            "TH"
        } else {
            when (number % 10) {
                1 -> "ST"
                2 -> "ND"
                3 -> "RD"
                else -> "TH"
            }
        }
        return "$number$suffix"
    }
}

/**
 * Represents the Gregorian date ready for display in Vietnamese or English.
 */
data class GregorianDateInfo(
    val dayOfWeekIndex: Int,
    val day: Int,
    val month: Int,
    val year: Int,
) {
    fun dayOfWeekVietnamese(): String = when (dayOfWeekIndex) {
        Calendar.SUNDAY -> "CHỦ NHẬT"
        Calendar.MONDAY -> "THỨ HAI"
        Calendar.TUESDAY -> "THỨ BA"
        Calendar.WEDNESDAY -> "THỨ TƯ"
        Calendar.THURSDAY -> "THỨ NĂM"
        Calendar.FRIDAY -> "THỨ SÁU"
        Calendar.SATURDAY -> "THỨ BẢY"
        else -> ""
    }

    fun dayOfWeekEnglish(): String = when (dayOfWeekIndex) {
        Calendar.SUNDAY -> "SUNDAY"
        Calendar.MONDAY -> "MONDAY"
        Calendar.TUESDAY -> "TUESDAY"
        Calendar.WEDNESDAY -> "WEDNESDAY"
        Calendar.THURSDAY -> "THURSDAY"
        Calendar.FRIDAY -> "FRIDAY"
        Calendar.SATURDAY -> "SATURDAY"
        else -> ""
    }

    fun formatDateVietnamese(): String {
        val dd = day.toString().padStart(2, '0')
        val mm = month.toString().padStart(2, '0')
        return "$dd THÁNG $mm, $year"
    }

    fun formatDateEnglish(): String {
        val dd = day.toString().padStart(2, '0')
        val monthName = when (month) {
            1 -> "JANUARY"
            2 -> "FEBRUARY"
            3 -> "MARCH"
            4 -> "APRIL"
            5 -> "MAY"
            6 -> "JUNE"
            7 -> "JULY"
            8 -> "AUGUST"
            9 -> "SEPTEMBER"
            10 -> "OCTOBER"
            11 -> "NOVEMBER"
            12 -> "DECEMBER"
            else -> ""
        }
        return "$dd $monthName $year"
    }
}

/**
 * Astronomical Vietnamese Lunar Calendar engine based on Hồ Ngọc Đức's canonical algorithm
 * (derived from Jean Meeus' Astronomical Algorithms) anchored strictly to Vietnam Time Zone (UTC+7).
 *
 * Because Vietnam uses UTC+7 rather than UTC+8, New Moon (Sóc) and Major Solar Terms (Trung Khí)
 * falling between 16:00 UTC and 16:59:59 UTC shift by one calendar day compared to the Chinese
 * lunar calendar, preserving authentic Vietnamese lunar month starts and leap months.
 */
object VietnameseLunarCalendar {

    const val VIETNAM_TIMEZONE_HOURS = 7.0

    private val HEAVENLY_STEMS = arrayOf(
        "Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý"
    )

    private val EARTHLY_BRANCHES = arrayOf(
        "Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi"
    )

    /**
     * Converts a Gregorian date (dd/mm/yy) to its integer Julian Day Number (at noon UT).
     */
    fun jdFromDate(dd: Int, mm: Int, yy: Int): Int {
        val a = (14 - mm) / 12
        val y = yy + 4800 - a
        val m = mm + 12 * a - 3
        var jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
        if (jd < 2299161) {
            jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - 32083
        }
        return jd
    }

    /**
     * Converts a Julian Day Number back to a Gregorian date Triple(day, month, year).
     */
    fun jdToDate(jd: Int): Triple<Int, Int, Int> {
        val a: Int
        val b: Int
        val c: Int
        if (jd > 2299160) {
            a = jd + 32044
            b = (4 * a + 3) / 146097
            c = a - (b * 146097) / 4
        } else {
            b = 0
            c = jd + 32082
        }
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month = m + 3 - 12 * (m / 10)
        val year = b * 100 + d - 4800 + m / 10
        return Triple(day, month, year)
    }

    /**
     * Computes the Julian Day Number of the k-th New Moon since 1900-01-01 in the given time zone.
     * Uses Meeus' Astronomical Algorithms Ch. 49 with Delta-T correction.
     */
    fun getNewMoonDay(k: Int, timeZone: Double = VIETNAM_TIMEZONE_HOURS): Int {
        val kDouble = k.toDouble()
        val t = kDouble / 1236.85 // Time in Julian centuries from 1900 January 0.5
        val t2 = t * t
        val t3 = t2 * t
        val dr = PI / 180.0

        var jd1 = 2415020.75933 + 29.53058868 * kDouble + 0.0001178 * t2 - 0.000000155 * t3
        jd1 += 0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * dr)

        val m = 359.2242 + 29.10535608 * kDouble - 0.0000333 * t2 - 0.00000347 * t3
        val mpr = 306.0253 + 385.81691806 * kDouble + 0.0107306 * t2 + 0.00001236 * t3
        val f = 21.2964 + 390.67050646 * kDouble - 0.0016528 * t2 - 0.00000239 * t3

        var c1 = (0.1734 - 0.000393 * t) * sin(m * dr) + 0.0021 * sin(2.0 * dr * m)
        c1 = c1 - 0.4068 * sin(mpr * dr) + 0.0161 * sin(dr * 2.0 * mpr)
        c1 -= 0.0004 * sin(dr * 3.0 * mpr)
        c1 = c1 + 0.0104 * sin(dr * 2.0 * f) - 0.0051 * sin(dr * (m + mpr))
        c1 = c1 - 0.0074 * sin(dr * (m - mpr)) + 0.0004 * sin(dr * (2.0 * f + m))
        c1 = c1 - 0.0004 * sin(dr * (2.0 * f - m)) - 0.0006 * sin(dr * (2.0 * f + mpr))
        c1 = c1 + 0.0010 * sin(dr * (2.0 * f - mpr)) + 0.0005 * sin(dr * (2.0 * mpr + m))

        val deltaT = if (t < -11.0) {
            0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
        } else {
            -0.000278 + 0.000265 * t + 0.000262 * t2
        }

        val jdNew = jd1 + c1 - deltaT
        return floor(jdNew + 0.5 + timeZone / 24.0).toInt()
    }

    /**
     * Computes the ecliptic longitude sector (0..11, each 30°) of the Sun at 00:00 local time
     * on the given Julian Day Number in the specified time zone.
     * Sector 9 corresponds to Winter Solstice (270°..300°).
     */
    fun getSunLongitude(jdn: Int, timeZone: Double = VIETNAM_TIMEZONE_HOURS): Int {
        val time = jdn.toDouble() - 0.5 - timeZone / 24.0
        val t = (time - 2451545.0) / 36525.0 // Julian centuries from J2000.0
        val t2 = t * t
        val dr = PI / 180.0

        val m = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
        val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
        var dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(dr * m)
        dl += (0.019993 - 0.000101 * t) * sin(dr * 2.0 * m) + 0.000290 * sin(dr * 3.0 * m)

        var l = (l0 + dl) * dr
        l -= PI * 2.0 * floor(l / (PI * 2.0)) // Normalize to [0, 2*PI)
        return floor(l / PI * 6.0).toInt()
    }

    /**
     * Finds the Julian Day Number of the 1st day of Lunar Month 11 (Tháng Một / Tháng 11)
     * containing the Winter Solstice for the given Gregorian year.
     */
    fun getLunarMonth11(yy: Int, timeZone: Double = VIETNAM_TIMEZONE_HOURS): Int {
        val off = jdFromDate(31, 12, yy) - 2415021
        val k = floor(off / 29.530588853).toInt()
        var nm = getNewMoonDay(k, timeZone)
        val sunLong = getSunLongitude(nm, timeZone)
        if (sunLong >= 9) {
            nm = getNewMoonDay(k - 1, timeZone)
        }
        return nm
    }

    /**
     * Determines the offset (in lunar months after Lunar Month 11 `a11`) of the leap month,
     * identified as the first month whose Sun longitude sector does not advance across its boundaries.
     */
    fun getLeapMonthOffset(a11: Int, timeZone: Double = VIETNAM_TIMEZONE_HOURS): Int {
        val k = floor((a11 - 2415021.076998695) / 29.530588853 + 0.5).toInt()
        var last: Int
        var i = 1
        var arc = getSunLongitude(getNewMoonDay(k + i, timeZone), timeZone)
        do {
            last = arc
            i++
            arc = getSunLongitude(getNewMoonDay(k + i, timeZone), timeZone)
        } while (arc != last && i < 14)
        return i - 1
    }

    /**
     * Converts a Gregorian date (day, month, year) to an accurate [VietnameseLunarDate]
     * in Vietnam Time Zone (UTC+7).
     */
    fun convertSolarToLunar(
        dd: Int,
        mm: Int,
        yy: Int,
        timeZone: Double = VIETNAM_TIMEZONE_HOURS,
    ): VietnameseLunarDate {
        val dayNumber = jdFromDate(dd, mm, yy)
        val k = floor((dayNumber - 2415021.076998695) / 29.530588853).toInt()
        var monthStart = getNewMoonDay(k + 1, timeZone)
        if (monthStart > dayNumber) {
            monthStart = getNewMoonDay(k, timeZone)
        }

        var a11 = getLunarMonth11(yy, timeZone)
        var b11 = a11
        var lunarYear: Int
        if (a11 >= monthStart) {
            lunarYear = yy
            a11 = getLunarMonth11(yy - 1, timeZone)
        } else {
            lunarYear = yy + 1
            b11 = getLunarMonth11(yy + 1, timeZone)
        }

        val lunarDay = dayNumber - monthStart + 1
        val diff = floor((monthStart - a11) / 29.0).toInt()
        var lunarLeap = false
        var lunarMonth = diff + 11
        if (b11 - a11 > 365) {
            val leapMonthDiff = getLeapMonthOffset(a11, timeZone)
            if (diff >= leapMonthDiff) {
                lunarMonth = diff + 10
                if (diff == leapMonthDiff) {
                    lunarLeap = true
                }
            }
        }
        if (lunarMonth > 12) {
            lunarMonth -= 12
        }
        if (lunarMonth >= 11 && diff < 4) {
            lunarYear -= 1
        }

        return VietnameseLunarDate(
            day = lunarDay,
            month = lunarMonth,
            year = lunarYear,
            isLeapMonth = lunarLeap,
            julianDay = dayNumber,
            dayCanChi = getDayCanChi(dayNumber),
            monthCanChi = getMonthCanChi(lunarMonth, lunarYear),
            yearCanChi = getYearCanChi(lunarYear),
        )
    }

    /**
     * Converts a Vietnamese Lunar date back to a Gregorian date Triple(day, month, year).
     */
    fun convertLunarToSolar(
        lunarDay: Int,
        lunarMonth: Int,
        lunarYear: Int,
        lunarLeap: Boolean = false,
        timeZone: Double = VIETNAM_TIMEZONE_HOURS,
    ): Triple<Int, Int, Int> {
        val a11: Int
        val b11: Int
        if (lunarMonth < 11) {
            a11 = getLunarMonth11(lunarYear - 1, timeZone)
            b11 = getLunarMonth11(lunarYear, timeZone)
        } else {
            a11 = getLunarMonth11(lunarYear, timeZone)
            b11 = getLunarMonth11(lunarYear + 1, timeZone)
        }

        var off = lunarMonth - 11
        if (off < 0) {
            off += 12
        }
        if (b11 - a11 > 365) {
            val leapOff = getLeapMonthOffset(a11, timeZone)
            var leapMonth = leapOff - 2
            if (leapMonth < 0) {
                leapMonth += 12
            }
            if (lunarLeap && lunarMonth != leapMonth) {
                return Triple(0, 0, 0)
            } else if (lunarLeap || off >= leapOff) {
                off += 1
            }
        }
        val k = floor(0.5 + (a11 - 2415021.076998695) / 29.530588853).toInt()
        val monthStart = getNewMoonDay(k + off, timeZone)
        return jdToDate(monthStart + lunarDay - 1)
    }

    /**
     * Returns the Sexagenary (Can Chi) name of the lunar year.
     */
    fun getYearCanChi(lunarYear: Int): String {
        val can = HEAVENLY_STEMS[positiveMod(lunarYear + 6, 10)]
        val chi = EARTHLY_BRANCHES[positiveMod(lunarYear + 8, 12)]
        return "$can $chi"
    }

    /**
     * Returns the Sexagenary (Can Chi) name of the lunar month using the Ngũ Hổ Độn rule.
     */
    fun getMonthCanChi(lunarMonth: Int, lunarYear: Int): String {
        val can = HEAVENLY_STEMS[positiveMod(lunarYear * 12 + lunarMonth + 3, 10)]
        val chi = EARTHLY_BRANCHES[positiveMod(lunarMonth + 1, 12)]
        return "$can $chi"
    }

    /**
     * Returns the Sexagenary (Can Chi) name of the day from its Julian Day Number.
     */
    fun getDayCanChi(julianDay: Int): String {
        val can = HEAVENLY_STEMS[positiveMod(julianDay + 9, 10)]
        val chi = EARTHLY_BRANCHES[positiveMod(julianDay + 1, 12)]
        return "$can $chi"
    }

    private fun positiveMod(value: Int, modulus: Int): Int {
        val rem = value % modulus
        return if (rem < 0) rem + modulus else rem
    }
}
