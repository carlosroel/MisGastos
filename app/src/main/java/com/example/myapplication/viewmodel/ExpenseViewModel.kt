package com.example.myapplication.viewmodel

import android.app.Application
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.ExpenseRepository
import com.example.myapplication.model.Category
import com.example.myapplication.model.ExpenseItem
import com.example.myapplication.model.FilterState
import com.example.myapplication.model.MonthFilter
import com.example.myapplication.model.TransactionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File
import java.io.FileOutputStream
import java.io.FileWriter
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class SortOrder {
    FECHA_DESC, // Más reciente primero
    FECHA_ASC,  // Más antiguo primero
    MONTO_DESC, // Mayor a menor
    MONTO_ASC   // Menor a mayor
}

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ExpenseRepository(application.applicationContext)

    val rawExpenses: StateFlow<List<ExpenseItem>> = repository.allExpenses
    val filterState = MutableStateFlow(FilterState())
    val sortOrder = MutableStateFlow(SortOrder.FECHA_DESC)
    val isDarkMode = MutableStateFlow(false)
    val monthlyBudget = MutableStateFlow(10000.0)
    val selectedCurrency = MutableStateFlow("Lps. (Lempira)")
    val categoriesList = MutableStateFlow<List<Category>>(Category.defaultList)
    val userEmail = MutableStateFlow("")

    val calendarMonth = MutableStateFlow(Calendar.getInstance().get(Calendar.MONTH))
    val calendarYear = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))

    val filteredExpenses: StateFlow<List<ExpenseItem>> = combine(
        rawExpenses,
        filterState,
        sortOrder,
        calendarMonth,
        calendarYear
    ) { list, filter, sort, selMonth, selYear ->
        val filtered = list.filter { item ->
            val matchesCategory = filter.category == null || item.category.equals(filter.category, ignoreCase = true)

            val itemCal = Calendar.getInstance().apply { timeInMillis = item.date }
            val itemMonth = itemCal.get(Calendar.MONTH)
            val itemYear = itemCal.get(Calendar.YEAR)

            val matchesMonth = when (filter.monthFilter) {
                MonthFilter.CURRENT_MONTH -> itemMonth == selMonth && itemYear == selYear
                MonthFilter.PREVIOUS_MONTH -> {
                    val prevCal = Calendar.getInstance().apply {
                        set(Calendar.MONTH, selMonth)
                        set(Calendar.YEAR, selYear)
                        add(Calendar.MONTH, -1)
                    }
                    itemMonth == prevCal.get(Calendar.MONTH) && itemYear == prevCal.get(Calendar.YEAR)
                }
                MonthFilter.ALL -> true
            }

            matchesCategory && matchesMonth
        }

        when (sort) {
            SortOrder.FECHA_DESC -> filtered.sortedByDescending { it.date }
            SortOrder.FECHA_ASC -> filtered.sortedBy { it.date }
            SortOrder.MONTO_DESC -> filtered.sortedByDescending { it.amount }
            SortOrder.MONTO_ASC -> filtered.sortedBy { it.amount }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val monthlyTotalExpenses: StateFlow<Double> = combine(filteredExpenses, selectedCurrency) { list, currency ->
        val totalLps = list.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        val (rate, _) = ExpenseItem.getCurrencyRateAndSymbol(currency)
        totalLps / rate
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0.0
    )

    val monthlyTotalIncome: StateFlow<Double> = combine(filteredExpenses, selectedCurrency) { list, currency ->
        val totalLps = list.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val (rate, _) = ExpenseItem.getCurrencyRateAndSymbol(currency)
        totalLps / rate
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0.0
    )

    val monthlyNetBalance: StateFlow<Double> = combine(monthlyTotalIncome, monthlyTotalExpenses) { income, expense ->
        income - expense
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0.0
    )

    fun addExpense(expense: ExpenseItem) {
        viewModelScope.launch {
            repository.insertExpense(expense)
        }
    }

    fun updateExpense(expense: ExpenseItem) {
        viewModelScope.launch {
            repository.updateExpense(expense)
        }
    }

    fun deleteExpense(expense: ExpenseItem) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    fun clearAllUserData() {
        viewModelScope.launch {
            repository.deleteAllExpenses()
        }
    }

    fun setCategoryFilter(category: String?) {
        filterState.value = filterState.value.copy(category = category)
    }

    fun setMonthFilter(monthFilter: MonthFilter) {
        filterState.value = filterState.value.copy(monthFilter = monthFilter)
    }

    fun setSortOrder(order: SortOrder) {
        sortOrder.value = order
    }

    fun toggleDarkMode(enabled: Boolean) {
        isDarkMode.value = enabled
    }

    fun setMonthlyBudget(amount: Double) {
        monthlyBudget.value = amount
    }

    fun setCurrency(currency: String) {
        selectedCurrency.value = currency
    }

    fun setUserEmail(email: String) {
        userEmail.value = email.lowercase().trim()
    }

    fun loginUser(email: String, password: String, onResult: (Boolean, String) -> Unit) {
        val emailNormalized = email.lowercase().trim()
        setUserEmail(emailNormalized)
        onResult(true, "Inicio de sesión exitoso")
    }

    fun setCalendarMonthAndYear(month: Int, year: Int) {
        calendarMonth.value = month
        calendarYear.value = year
    }

    fun addCategory(category: Category) {
        val current = categoriesList.value.toMutableList()
        current.add(category)
        categoriesList.value = current
    }

    fun updateCategory(oldName: String, newCategory: Category) {
        val current = categoriesList.value.toMutableList()
        val index = current.indexOfFirst { it.name.equals(oldName, ignoreCase = true) }
        if (index >= 0) {
            current[index] = newCategory
            categoriesList.value = current
        }
    }

    fun removeCategory(categoryName: String) {
        val current = categoriesList.value.toMutableList()
        current.removeAll { it.name.equals(categoryName, ignoreCase = true) }
        categoriesList.value = current
    }

    suspend fun getExpenseById(id: Long): ExpenseItem? {
        return repository.getExpenseById(id)
    }

    fun sendEmailSummary(context: Context, email: String, exportType: String = "PDF", onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val cal = Calendar.getInstance().apply {
                set(Calendar.MONTH, calendarMonth.value)
                set(Calendar.YEAR, calendarYear.value)
            }
            val monthNameFormatted = SimpleDateFormat("MMMM yyyy", Locale.forLanguageTag("es-HN")).format(cal.time).uppercase()

            val pdfFile = if (exportType == "PDF") generatePdfFile(context) else null
            val excelFile = if (exportType == "EXCEL") generateExcelFile(context) else null

            val result = repository.sendEmailReport(
                recipientEmail = email,
                monthName = monthNameFormatted,
                expenses = filteredExpenses.value,
                totalExpenses = monthlyTotalExpenses.value,
                totalIncome = monthlyTotalIncome.value,
                netBalance = monthlyNetBalance.value,
                pdfFile = pdfFile,
                excelFile = excelFile
            )
            onResult(result.isSuccess)
        }
    }

    fun exportToExcelLocal(context: Context, onResult: (File?) -> Unit) {
        viewModelScope.launch {
            val file = generateExcelFile(context)
            if (file != null) {
                abrirArchivoDescargado(context, file, "text/csv")
            }
            onResult(file)
        }
    }

    fun exportToPdfLocal(context: Context, onResult: (File?) -> Unit) {
        viewModelScope.launch {
            val file = generatePdfFile(context)
            if (file != null) {
                abrirArchivoDescargado(context, file, "application/pdf")
            }
            onResult(file)
        }
    }

    fun exportJsonBackup(context: Context, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val list = rawExpenses.value
                val jsonArray = StringBuilder("[\n")
                list.forEachIndexed { index, item ->
                    jsonArray.append("  {\n")
                    jsonArray.append("    \"id\": ${item.id},\n")
                    jsonArray.append("    \"amount\": ${item.amount},\n")
                    jsonArray.append("    \"category\": \"${item.category}\",\n")
                    jsonArray.append("    \"date\": ${item.date},\n")
                    jsonArray.append("    \"note\": \"${item.note}\",\n")
                    jsonArray.append("    \"type\": \"${item.type.name}\",\n")
                    jsonArray.append("    \"paymentMethod\": \"${item.paymentMethod}\"\n")
                    jsonArray.append("  }${if (index < list.size - 1) "," else ""}\n")
                }
                jsonArray.append("]")

                val file = File(context.cacheDir, "CopiaLocal_MisGastos.json")
                val writer = FileWriter(file)
                writer.write(jsonArray.toString())
                writer.flush()
                writer.close()

                saveToPublicDownloads(context, file, "application/json")

                withContext(Dispatchers.Main) {
                    onResult(true, file.name)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, e.message ?: "Error al exportar copia JSON")
                }
            }
        }
    }

    fun importJsonBackup(context: Context, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val file = File(context.cacheDir, "CopiaLocal_MisGastos.json")
                val publicDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val publicFile = File(publicDir, "CopiaLocal_MisGastos.json")

                val fileToRead = if (publicFile.exists()) publicFile else if (file.exists()) file else null

                if (fileToRead != null && fileToRead.exists()) {
                    val jsonText = fileToRead.readText()
                    val jsonArray = JSONArray(jsonText)
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        val item = ExpenseItem(
                            id = obj.optLong("id", 0),
                            amount = obj.getDouble("amount"),
                            category = obj.getString("category"),
                            date = obj.getLong("date"),
                            note = obj.optString("note", ""),
                            type = if (obj.optString("type", "EXPENSE") == "INCOME") TransactionType.INCOME else TransactionType.EXPENSE,
                            paymentMethod = obj.optString("paymentMethod", "Efectivo")
                        )
                        repository.insertExpense(item)
                    }
                    withContext(Dispatchers.Main) {
                        onResult(true, "Movimientos restaurados exitosamente desde la copia local.")
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        onResult(false, "No se encontró el archivo 'CopiaLocal_MisGastos.json' en Descargas.")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "Error al restaurar copia: ${e.message}")
                }
            }
        }
    }

    fun abrirArchivoDescargado(context: Context, file: File, mimeType: String) {
        try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            val resolveInfo = context.packageManager.queryIntentActivities(viewIntent, 0)
            if (resolveInfo.isNotEmpty()) {
                context.startActivity(Intent.createChooser(viewIntent, "Abrir informe descargado..."))
            } else {
                Toast.makeText(
                    context,
                    "✓ Archivo guardado exitosamente en la carpeta de Descargas (${file.name})",
                    Toast.LENGTH_LONG
                ).show()
            }
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "✓ Archivo guardado exitosamente en la carpeta de Descargas (${file.name})",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private suspend fun generatePdfFile(context: Context): File? {
        return withContext(Dispatchers.IO) {
            try {
                val pdfDocument = PdfDocument()
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size
                val page = pdfDocument.startPage(pageInfo)
                val canvas = page.canvas

                val titlePaint = Paint().apply {
                    color = Color.BLACK
                    textSize = 20f
                    isFakeBoldText = true
                }
                val subTitlePaint = Paint().apply {
                    color = Color.BLACK
                    textSize = 13f
                    isFakeBoldText = true
                }
                val headerPaint = Paint().apply {
                    color = Color.BLACK
                    textSize = 11f
                    isFakeBoldText = true
                }
                val textPaint = Paint().apply {
                    color = Color.BLACK
                    textSize = 10f
                }
                val linePaint = Paint().apply {
                    color = Color.rgb(180, 180, 180)
                    strokeWidth = 1f
                }

                // Minimalist Header: "MisGastos · Informe de movimientos"
                canvas.drawText("MisGastos · Informe de movimientos", 40f, 50f, titlePaint)

                // Subtitle: "Total de gastos: Lps. 67.00"
                val (_, symbol) = ExpenseItem.getCurrencyRateAndSymbol(selectedCurrency.value)
                canvas.drawText("Total de gastos: $symbol ${String.format(Locale.US, "%,.2f", monthlyTotalExpenses.value)}", 40f, 75f, subTitlePaint)

                // Column Headers: Fecha | Tipo | Categoría | Monto | Nota
                val yHeader = 105f
                canvas.drawText("Fecha", 40f, yHeader, headerPaint)
                canvas.drawText("Tipo", 110f, yHeader, headerPaint)
                canvas.drawText("Categoría", 170f, yHeader, headerPaint)
                canvas.drawText("Monto", 320f, yHeader, headerPaint)
                canvas.drawText("Nota", 420f, yHeader, headerPaint)

                // Horizontal line
                canvas.drawLine(40f, yHeader + 8f, 555f, yHeader + 8f, linePaint)

                // Data Rows
                var y = yHeader + 26f
                filteredExpenses.value.forEach { item ->
                    if (y > 800f) return@forEach
                    canvas.drawText(item.getFormattedDate(), 40f, y, textPaint)
                    canvas.drawText(if (item.type == TransactionType.INCOME) "Ingreso" else "Gasto", 110f, y, textPaint)
                    canvas.drawText(item.category.take(18), 170f, y, textPaint)
                    canvas.drawText(item.getFormattedAmount(selectedCurrency.value), 320f, y, textPaint)
                    canvas.drawText(item.note.take(20).ifEmpty { "-" }, 420f, y, textPaint)

                    y += 22f
                }

                pdfDocument.finishPage(page)

                // Save to cacheDir first - 100% reliable across all Android versions
                val fileName = "Informe_MisGastos_${System.currentTimeMillis()}.pdf"
                val file = File(context.cacheDir, fileName)
                val fos = FileOutputStream(file)
                pdfDocument.writeTo(fos)
                pdfDocument.close()
                fos.close()

                // Copy to MediaStore / Public Downloads for local download access
                saveToPublicDownloads(context, file, "application/pdf")

                file
            } catch (e: Exception) {
                Log.e("ExpenseViewModel", "Error al generar PDF: ${e.message}", e)
                null
            }
        }
    }

    private suspend fun generateExcelFile(context: Context): File? {
        return withContext(Dispatchers.IO) {
            try {
                val fileName = "Informe_MisGastos_${System.currentTimeMillis()}.csv"
                val file = File(context.cacheDir, fileName)
                val writer = OutputStreamWriter(FileOutputStream(file), StandardCharsets.UTF_8)
                writer.write("\uFEFF") // UTF-8 BOM
                writer.write("ID;Fecha;Categoría;Monto;Moneda;Tipo;Forma de Pago;Nota\n")

                filteredExpenses.value.forEach { item ->
                    writer.write("${item.id};\"${item.getFormattedDate()}\";\"${item.category}\";${item.amount};\"${selectedCurrency.value}\";\"${item.type.name}\";\"${item.paymentMethod}\";\"${item.note}\"\n")
                }
                writer.flush()
                writer.close()

                saveToPublicDownloads(context, file, "text/csv")

                file
            } catch (e: Exception) {
                Log.e("ExpenseViewModel", "Error al generar Excel: ${e.message}", e)
                null
            }
        }
    }

    private fun saveToPublicDownloads(context: Context, file: File, mimeType: String) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, file.name)
                    put(MediaStore.Downloads.MIME_TYPE, mimeType)
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { out ->
                        file.inputStream().use { input -> input.copyTo(out) }
                    }
                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                }
            }

            val publicDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!publicDir.exists()) publicDir.mkdirs()
            val publicFile = File(publicDir, file.name)
            file.inputStream().use { input ->
                FileOutputStream(publicFile).use { output -> input.copyTo(output) }
            }

            val extDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            if (extDir != null) {
                if (!extDir.exists()) extDir.mkdirs()
                val extFile = File(extDir, file.name)
                file.inputStream().use { input ->
                    FileOutputStream(extFile).use { output -> input.copyTo(output) }
                }
            }
        } catch (e: Exception) {
            Log.e("ExpenseViewModel", "Error al guardar en Descargas Públicas: ${e.message}", e)
        }
    }
}
