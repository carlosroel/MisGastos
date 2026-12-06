package com.example.myapplication.model

enum class MonthFilter {
    CURRENT_MONTH,
    PREVIOUS_MONTH,
    ALL
}

data class FilterState(
    val category: String? = null,
    val monthFilter: MonthFilter = MonthFilter.CURRENT_MONTH
)
