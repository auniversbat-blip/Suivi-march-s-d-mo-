package com.example.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object FormatUtils {
    private val frenchSymbols = DecimalFormatSymbols(Locale.FRANCE).apply {
        groupingSeparator = '\u00A0'
        decimalSeparator = ','
    }

    private val integerFormatter = DecimalFormat("#,##0", frenchSymbols)

    fun formatMontantDh(montant: Long): String {
        return "${integerFormatter.format(montant)}\u00A0DH"
    }

    fun formatPercent(pct: Int): String = "$pct\u00A0%"

    fun formatPercentDecimal(pct: Double): String {
        val rounded = Math.round(pct)
        return "${rounded}\u00A0%"
    }

    fun formatNumber(value: Long): String = integerFormatter.format(value)
}
