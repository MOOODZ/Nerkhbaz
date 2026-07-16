package ir.moodz.sarafkoochooloo.domain.mapper

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

typealias Day = Int
typealias Month = Int
typealias Year = Int
object DateMapper {
    fun mapInstantToJalaliDate(instantString: String): String {
        val localDate = Instant.parse(instantString)
            .atZone(ZoneId.of("Asia/Tehran"))
            .toLocalDate()

        val jalali = gregorianToJalali(
            localDate.year,
            localDate.monthValue,
            localDate.dayOfMonth
        )

        return "${jalali.first}/${jalali.second}/${jalali.third}"
    }

    fun mapJalaliDateToInstantString(date: String): String {
        val parts = date.split("/")
        require(parts.size == 3)

        val jy = parts[0].toInt()
        val jm = parts[1].toInt()
        val jd = parts[2].toInt()

        val (gy, gm, gd) = jalaliToGregorian(jy, jm, jd)

        return LocalDate
            .of(gy, gm, gd)
            .atStartOfDay(ZoneId.of("Asia/Tehran"))
            .toInstant()
            .toString()
    }

    fun removeYear(date: String,separatorChar: String = "/") : String {
        val dateParts = date.split(separatorChar)
        if (dateParts.size != 3) return date
        return "${dateParts[1]}/${dateParts[2]}"
    }

    private fun gregorianToJalali(
        gy: Int,
        gm: Int,
        gd: Int
    ): Triple<Year, Month, Day> {

        val gDays = intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        val jDays = intArrayOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 29)

        var gy2 = gy - 1600
        val gm2 = gm - 1
        val gd2 = gd - 1

        var gDayNo =
            365 * gy2 +
                    (gy2 + 3) / 4 -
                    (gy2 + 99) / 100 +
                    (gy2 + 399) / 400

        for (i in 0 until gm2)
            gDayNo += gDays[i]

        if (gm > 2 &&
            ((gy % 4 == 0 && gy % 100 != 0) || gy % 400 == 0)
        ) {
            gDayNo++
        }

        gDayNo += gd2

        var jDayNo = gDayNo - 79

        val jNp = jDayNo / 12053
        jDayNo %= 12053

        var jy = 979 + 33 * jNp

        jy += 4 * (jDayNo / 1461)
        jDayNo %= 1461

        if (jDayNo >= 366) {
            jy += (jDayNo - 1) / 365
            jDayNo = (jDayNo - 1) % 365
        }

        var jm = 0
        while (jm < 11 && jDayNo >= jDays[jm]) {
            jDayNo -= jDays[jm]
            jm++
        }

        val jd = jDayNo + 1

        return Triple(jy, jm + 1, jd)
    }

    private fun jalaliToGregorian(
        jy: Int,
        jm: Int,
        jd: Int
    ): Triple<Year, Month, Day> {

        val gDays = intArrayOf(31,28,31,30,31,30,31,31,30,31,30,31)
        val jDays = intArrayOf(31,31,31,31,31,31,30,30,30,30,30,29)

        var jy2 = jy - 979
        val jm2 = jm - 1
        val jd2 = jd - 1

        var jDayNo = 365 * jy2
        jDayNo += jy2 / 33 * 8
        jDayNo += ((jy2 % 33) + 3) / 4

        for (i in 0 until jm2)
            jDayNo += jDays[i]

        jDayNo += jd2

        var gDayNo = jDayNo + 79

        var gy = 1600 + 400 * (gDayNo / 146097)
        gDayNo %= 146097

        var leap = true

        if (gDayNo >= 36525) {
            gDayNo--
            gy += 100 * (gDayNo / 36524)
            gDayNo %= 36524

            if (gDayNo >= 365)
                gDayNo++
            else
                leap = false
        }

        gy += 4 * (gDayNo / 1461)
        gDayNo %= 1461

        if (gDayNo >= 366) {
            leap = false
            gDayNo--
            gy += gDayNo / 365
            gDayNo %= 365
        }

        var gm = 0
        while (gDayNo >= gDays[gm] + if (gm == 1 && leap) 1 else 0) {
            gDayNo -= gDays[gm] + if (gm == 1 && leap) 1 else 0
            gm++
        }

        val gd = gDayNo + 1

        return Triple(gy, gm + 1, gd)
    }
}