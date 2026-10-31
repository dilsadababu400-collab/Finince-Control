package com.example.finincecontrol.util

import java.util.Calendar
import java.util.Locale

object BikramSambatConverter {

    private val devanagariDigits = charArrayOf('०', '१', '२', '३', '४', '५', '६', '७', '८', '९')

    private val bsMonthsNepali = listOf(
        "वैशाख", "जेठ", "असार", "साउन", "भदौ", "असोज",
        "कात्तिक", "मंसिर", "पुस", "माघ", "फागुन", "चैत"
    )

    private val bsMonthsEnglish = listOf(
        "Baisakh", "Jeth", "Asar", "Shrawan", "Bhadau", "Ashoj",
        "Kattik", "Mangsir", "Poush", "Magh", "Falgun", "Chaitra"
    )

    fun getBsDateString(timestamp: Long = System.currentTimeMillis(), locale: Locale = Locale.getDefault()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
        val adYear = cal.get(Calendar.YEAR)
        val adMonth = cal.get(Calendar.MONTH)
        val adDay = cal.get(Calendar.DAY_OF_MONTH)

        val bsYear = if (adMonth > 3 || (adMonth == 3 && adDay >= 14)) {
            adYear + 57
        } else {
            adYear + 56
        }

        val (bsMonthIdx, bsDay) = getBsMonthAndDay(adMonth, adDay)

        val monthName = if (locale.language == "ne" || locale.language == "hi") {
            bsMonthsNepali[bsMonthIdx]
        } else {
            bsMonthsEnglish[bsMonthIdx]
        }

        val dayStr = if (locale.language == "ne" || locale.language == "hi") {
            toDevanagari(bsDay)
        } else {
            bsDay.toString()
        }

        val yearStr = if (locale.language == "ne" || locale.language == "hi") {
            toDevanagari(bsYear)
        } else {
            bsYear.toString()
        }

        return "$dayStr $monthName $yearStr"
    }

    fun getBsYear(timestamp: Long = System.currentTimeMillis()): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
        val adYear = cal.get(Calendar.YEAR)
        val adMonth = cal.get(Calendar.MONTH)
        val adDay = cal.get(Calendar.DAY_OF_MONTH)
        return if (adMonth > 3 || (adMonth == 3 && adDay >= 14)) adYear + 57 else adYear + 56
    }

    private fun getBsMonthAndDay(adMonth: Int, adDay: Int): Pair<Int, Int> {
        return when (adMonth) {
            0 -> if (adDay < 15) Pair(8, adDay + 16) else Pair(9, adDay - 14)
            1 -> if (adDay < 13) Pair(9, adDay + 17) else Pair(10, adDay - 12)
            2 -> if (adDay < 15) Pair(10, adDay + 16) else Pair(11, adDay - 14)
            3 -> if (adDay < 14) Pair(11, adDay + 17) else Pair(0, adDay - 13)
            4 -> if (adDay < 15) Pair(0, adDay + 17) else Pair(1, adDay - 14)
            5 -> if (adDay < 15) Pair(1, adDay + 17) else Pair(2, adDay - 14)
            6 -> if (adDay < 17) Pair(2, adDay + 15) else Pair(3, adDay - 16)
            7 -> if (adDay < 17) Pair(3, adDay + 15) else Pair(4, adDay - 16)
            8 -> if (adDay < 17) Pair(4, adDay + 15) else Pair(5, adDay - 16)
            9 -> if (adDay < 18) Pair(5, adDay + 14) else Pair(6, adDay - 17)
            10 -> if (adDay < 17) Pair(6, adDay + 14) else Pair(7, adDay - 16)
            else -> if (adDay < 16) Pair(7, adDay + 15) else Pair(8, adDay - 15)
        }
    }

    private fun toDevanagari(num: Int): String {
        val sb = StringBuilder()
        val str = num.toString()
        for (ch in str) {
            if (ch in '0'..'9') {
                sb.append(devanagariDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }
}
