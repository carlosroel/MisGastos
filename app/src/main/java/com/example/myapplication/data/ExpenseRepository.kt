package com.example.myapplication.data

import android.content.Context
import com.example.myapplication.model.ExpenseItem
import kotlinx.coroutines.flow.StateFlow

class ExpenseRepository(context: Context) {

    private val dbHelper = LocalDatabaseHelper.getInstance(context)

    val allExpenses: StateFlow<List<ExpenseItem>> = dbHelper.expensesFlow

    suspend fun getExpenseById(id: Long): ExpenseItem? {
        return dbHelper.getExpenseById(id)
    }

    suspend fun insertExpense(expense: ExpenseItem): Long {
        return dbHelper.insertExpense(expense)
    }

    suspend fun updateExpense(expense: ExpenseItem) {
        dbHelper.updateExpense(expense)
    }

    suspend fun deleteExpense(expense: ExpenseItem) {
        dbHelper.deleteExpense(expense)
    }

    suspend fun deleteAllExpenses() {
        dbHelper.deleteAllExpenses()
    }

    suspend fun sendEmailReport(
        recipientEmail: String,
        monthName: String,
        expenses: List<ExpenseItem>,
        totalExpenses: Double,
        totalIncome: Double,
        netBalance: Double,
        pdfFile: java.io.File? = null,
        excelFile: java.io.File? = null
    ): Result<Boolean> {
        return BrevoApiService.sendMonthlySummaryEmail(
            recipientEmail = recipientEmail,
            monthName = monthName,
            expenses = expenses,
            totalExpenses = totalExpenses,
            totalIncome = totalIncome,
            netBalance = netBalance,
            pdfFile = pdfFile,
            excelFile = excelFile
        )
    }
}
