package com.example.myapplication.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ExpenseItem(
    val id: Long = 0,
    val amount: Double,
    val category: String,
    val date: Long,
    val note: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val paymentMethod: String = "Efectivo",
    val photoUri: String? = null
) {
    fun getFormattedAmount(selectedCurrency: String = "Lps. (Lempira)"): String {
        val (rate, symbol) = getCurrencyRateAndSymbol(selectedCurrency)
        val convertedAmount = amount / rate
        return "$symbol ${String.format(Locale.US, "%,.2f", convertedAmount)}"
    }

    fun getConvertedAmount(selectedCurrency: String = "Lps. (Lempira)"): Double {
        val (rate, _) = getCurrencyRateAndSymbol(selectedCurrency)
        return amount / rate
    }

    fun getFormattedDate(): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return sdf.format(Date(date))
    }

    companion object {
        fun getCurrencyRateAndSymbol(selectedCurrency: String): Pair<Double, String> {
            return when {
                selectedCurrency.contains("USD") -> Pair(24.8, "$")
                selectedCurrency.contains("EUR") -> Pair(27.0, "€")
                selectedCurrency.contains("MXN") -> Pair(1.25, "MXN$")
                selectedCurrency.contains("GTQ") -> Pair(3.2, "Q")
                else -> Pair(1.0, "Lps.")
            }
        }
    }
}
