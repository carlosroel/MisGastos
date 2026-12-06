package com.example.myapplication.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.myapplication.model.ExpenseItem
import com.example.myapplication.model.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LocalDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    private val _expensesFlow = MutableStateFlow<List<ExpenseItem>>(emptyList())
    val expensesFlow: StateFlow<List<ExpenseItem>> = _expensesFlow.asStateFlow()

    init {
        refreshExpenses()
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = """
            CREATE TABLE $TABLE_EXPENSES (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_AMOUNT REAL NOT NULL,
                $COLUMN_CATEGORY TEXT NOT NULL,
                $COLUMN_DATE INTEGER NOT NULL,
                $COLUMN_NOTE TEXT,
                $COLUMN_TYPE TEXT NOT NULL,
                $COLUMN_PAYMENT_METHOD TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_EXPENSES")
        onCreate(db)
    }

    fun refreshExpenses() {
        val list = mutableListOf<ExpenseItem>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_EXPENSES ORDER BY $COLUMN_DATE DESC", null)

        cursor.use { c ->
            if (c.moveToFirst()) {
                val idIdx = c.getColumnIndexOrThrow(COLUMN_ID)
                val amountIdx = c.getColumnIndexOrThrow(COLUMN_AMOUNT)
                val categoryIdx = c.getColumnIndexOrThrow(COLUMN_CATEGORY)
                val dateIdx = c.getColumnIndexOrThrow(COLUMN_DATE)
                val noteIdx = c.getColumnIndexOrThrow(COLUMN_NOTE)
                val typeIdx = c.getColumnIndexOrThrow(COLUMN_TYPE)
                val methodIdx = c.getColumnIndexOrThrow(COLUMN_PAYMENT_METHOD)

                do {
                    val id = c.getLong(idIdx)
                    val amount = c.getDouble(amountIdx)
                    val category = c.getString(categoryIdx)
                    val date = c.getLong(dateIdx)
                    val note = c.getString(noteIdx) ?: ""
                    val typeStr = c.getString(typeIdx)
                    val method = c.getString(methodIdx) ?: "Efectivo"

                    val type = if (typeStr == "INCOME") TransactionType.INCOME else TransactionType.EXPENSE

                    list.add(
                        ExpenseItem(
                            id = id,
                            amount = amount,
                            category = category,
                            date = date,
                            note = note,
                            type = type,
                            paymentMethod = method
                        )
                    )
                } while (c.moveToNext())
            }
        }
        _expensesFlow.value = list
    }

    fun insertExpense(item: ExpenseItem): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_AMOUNT, item.amount)
            put(COLUMN_CATEGORY, item.category)
            put(COLUMN_DATE, item.date)
            put(COLUMN_NOTE, item.note)
            put(COLUMN_TYPE, item.type.name)
            put(COLUMN_PAYMENT_METHOD, item.paymentMethod)
        }
        val id = db.insert(TABLE_EXPENSES, null, values)
        refreshExpenses()
        return id
    }

    fun updateExpense(item: ExpenseItem) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_AMOUNT, item.amount)
            put(COLUMN_CATEGORY, item.category)
            put(COLUMN_DATE, item.date)
            put(COLUMN_NOTE, item.note)
            put(COLUMN_TYPE, item.type.name)
            put(COLUMN_PAYMENT_METHOD, item.paymentMethod)
        }
        db.update(TABLE_EXPENSES, values, "$COLUMN_ID = ?", arrayOf(item.id.toString()))
        refreshExpenses()
    }

    fun deleteExpense(item: ExpenseItem) {
        val db = writableDatabase
        db.delete(TABLE_EXPENSES, "$COLUMN_ID = ?", arrayOf(item.id.toString()))
        refreshExpenses()
    }

    fun deleteAllExpenses() {
        val db = writableDatabase
        db.delete(TABLE_EXPENSES, null, null)
        refreshExpenses()
    }

    fun getExpenseById(id: Long): ExpenseItem? {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_EXPENSES WHERE $COLUMN_ID = ? LIMIT 1", arrayOf(id.toString()))
        cursor.use { c ->
            if (c.moveToFirst()) {
                val amount = c.getDouble(c.getColumnIndexOrThrow(COLUMN_AMOUNT))
                val category = c.getString(c.getColumnIndexOrThrow(COLUMN_CATEGORY))
                val date = c.getLong(c.getColumnIndexOrThrow(COLUMN_DATE))
                val note = c.getString(c.getColumnIndexOrThrow(COLUMN_NOTE)) ?: ""
                val typeStr = c.getString(c.getColumnIndexOrThrow(COLUMN_TYPE))
                val method = c.getString(c.getColumnIndexOrThrow(COLUMN_PAYMENT_METHOD)) ?: "Efectivo"
                val type = if (typeStr == "INCOME") TransactionType.INCOME else TransactionType.EXPENSE

                return ExpenseItem(
                    id = id,
                    amount = amount,
                    category = category,
                    date = date,
                    note = note,
                    type = type,
                    paymentMethod = method
                )
            }
        }
        return null
    }

    companion object {
        private const val DATABASE_NAME = "mis_gastos.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_EXPENSES = "expenses"
        private const val COLUMN_ID = "id"
        private const val COLUMN_AMOUNT = "amount"
        private const val COLUMN_CATEGORY = "category"
        private const val COLUMN_DATE = "date"
        private const val COLUMN_NOTE = "note"
        private const val COLUMN_TYPE = "type"
        private const val COLUMN_PAYMENT_METHOD = "payment_method"

        @Volatile
        private var instance: LocalDatabaseHelper? = null

        fun getInstance(context: Context): LocalDatabaseHelper {
            return instance ?: synchronized(this) {
                instance ?: LocalDatabaseHelper(context.applicationContext).also { instance = it }
            }
        }
    }
}
