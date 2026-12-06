package com.example.myapplication.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.myapplication.model.ExpenseItem
import com.example.myapplication.model.TransactionType

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val category: String,
    val date: Long,
    val note: String,
    val type: String, // "EXPENSE" or "INCOME"
    val paymentMethod: String,
    val photoUri: String? = null
) {
    fun toExpenseItem(): ExpenseItem {
        return ExpenseItem(
            id = id,
            amount = amount,
            category = category,
            date = date,
            note = note,
            type = if (type == "INCOME") TransactionType.INCOME else TransactionType.EXPENSE,
            paymentMethod = paymentMethod,
            photoUri = photoUri
        )
    }

    companion object {
        fun fromExpenseItem(item: ExpenseItem): ExpenseEntity {
            return ExpenseEntity(
                id = item.id,
                amount = item.amount,
                category = item.category,
                date = item.date,
                note = item.note,
                type = item.type.name,
                paymentMethod = item.paymentMethod,
                photoUri = item.photoUri
            )
        }
    }
}
