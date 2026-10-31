package com.example.finincecontrol.util

import java.util.Locale

object NumberFormatter {

    private val devanagariDigits = charArrayOf('०', '१', '२', '३', '४', '५', '६', '७', '८', '९')

    /**
     * Formats an amount using Indian Numbering System (e.g. 1,25,000).
     * Replaces digits with Devanagari numerals if locale is Nepali ('ne') or Hindi ('hi').
     */
    fun formatAmount(
        amount: Double,
        locale: Locale,
        currencySymbol: String = if (locale.language == "ne") "रू" else "Rs"
    ): String {
        val formattedNumber = formatIndianSystem(amount)
        val localizedDigits = if (locale.language == "ne" || locale.language == "hi") {
            toDevanagariDigits(formattedNumber)
        } else {
            formattedNumber
        }
        return "$currencySymbol $localizedDigits"
    }

    /**
     * Formats double into Indian numbering system layout (thousands, then pairs: 1,25,000).
     */
    fun formatIndianSystem(amount: Double): String {
        val longVal = amount.toLong()
        val isNegative = longVal < 0
        val absStr = Math.abs(longVal).toString()

        if (absStr.length <= 3) {
            return if (isNegative) "-$absStr" else absStr
        }

        val lastThree = absStr.substring(absStr.length - 3)
        val remaining = absStr.substring(0, absStr.length - 3)

        val result = StringBuilder()
        var count = 0
        for (i in remaining.length - 1 downTo 0) {
            if (count == 2) {
                result.append(',')
                count = 0
            }
            result.append(remaining[i])
            count++
        }

        val formattedRemaining = result.reverse().toString()
        val formatted = "$formattedRemaining,$lastThree"
        return if (isNegative) "-$formatted" else formatted
    }

    private fun toDevanagariDigits(input: String): String {
        val sb = StringBuilder()
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(devanagariDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }
}
