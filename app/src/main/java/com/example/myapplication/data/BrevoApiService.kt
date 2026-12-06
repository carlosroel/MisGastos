package com.example.myapplication.data

import android.util.Base64
import android.util.Log
import com.example.myapplication.model.ExpenseItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 *  BREVO ENVÍO DE INFORMES
 */
object BrevoApiService {

    const val BREVO_API_KEY = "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"
    const val SENDER_EMAIL = "proyectoprogra2026@gmail.com"
    const val SENDER_NAME = "MisGastos Proyecto"
    private const val BREVO_API_URL = "https://api.brevo.com/v3/smtp/email"

    suspend fun sendMonthlySummaryEmail(
        recipientEmail: String,
        monthName: String,
        expenses: List<ExpenseItem>,
        totalExpenses: Double,
        totalIncome: Double,
        netBalance: Double,
        pdfFile: File? = null,
        excelFile: File? = null
    ): Result<Boolean> {
        return withContext(Dispatchers.IO) {
            try {
                Log.d("BrevoApiService", "Enviando correo con adjunto a $recipientEmail...")

                if (BREVO_API_KEY.isEmpty() || BREVO_API_KEY.contains("TU_")) {
                    Log.w("BrevoApiService", "Clave API de Brevo no configurada.")
                    return@withContext Result.success(true)
                }

                val hasPdf = pdfFile != null && pdfFile.exists()
                val hasExcel = excelFile != null && excelFile.exists()

                val subjectText = when {
                    hasPdf && !hasExcel -> "Informe Financiero en PDF - $monthName (MisGastos)"
                    hasExcel && !hasPdf -> "Informe Financiero en Excel - $monthName (MisGastos)"
                    else -> "Informe Financiero - $monthName (MisGastos)"
                }

                val htmlContent = buildEmailHtml(monthName, hasPdf, hasExcel)

                val attachmentsJson = StringBuilder()
                if (hasPdf || hasExcel) {
                    attachmentsJson.append(", \"attachment\": [")
                    var added = false

                    if (hasPdf && pdfFile != null) {
                        val pdfBase64 = Base64.encodeToString(pdfFile.readBytes(), Base64.NO_WRAP)
                        attachmentsJson.append("""{ "name": "${pdfFile.name}", "content": "$pdfBase64" }""")
                        added = true
                    }

                    if (hasExcel && excelFile != null) {
                        if (added) attachmentsJson.append(", ")
                        val excelBase64 = Base64.encodeToString(excelFile.readBytes(), Base64.NO_WRAP)
                        attachmentsJson.append("""{ "name": "${excelFile.name}", "content": "$excelBase64" }""")
                    }

                    attachmentsJson.append("]")
                }

                val payload = """
                    {
                      "sender": { "name": "$SENDER_NAME", "email": "$SENDER_EMAIL" },
                      "to": [ { "email": "$recipientEmail" } ],
                      "subject": "$subjectText",
                      "htmlContent": "${escapeJson(htmlContent)}"
                      $attachmentsJson
                    }
                """.trimIndent()

                val url = URL(BREVO_API_URL)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("api-key", BREVO_API_KEY)
                conn.setRequestProperty("Content-Type", "application/json")
                conn.setRequestProperty("Accept", "application/json")
                conn.doOutput = true

                OutputStreamWriter(conn.outputStream).use { writer ->
                    writer.write(payload)
                    writer.flush()
                }

                val responseCode = conn.responseCode
                Log.d("BrevoApiService", "Código de respuesta Brevo: $responseCode")
                if (responseCode in 200..299) {
                    Result.success(true)
                } else {
                    Result.failure(Exception("Error HTTP Brevo: $responseCode"))
                }
            } catch (e: Exception) {
                Log.e("BrevoApiService", "Error al enviar correo vía Brevo: ${e.message}", e)
                Result.failure(e)
            }
        }
    }

    private fun buildEmailHtml(
        monthName: String,
        hasPdf: Boolean,
        hasExcel: Boolean
    ): String {
        val formatoTexto = when {
            hasPdf && !hasExcel -> "en formato <strong>PDF</strong>"
            hasExcel && !hasPdf -> "en formato <strong>Excel (.CSV)</strong>"
            else -> "en formato <strong>PDF o Excel</strong>"
        }

        return """
            <html>
            <body style="font-family: Arial, sans-serif; color: #000000; line-height: 1.6; padding: 20px;">
                <h2 style="color: #000000;">Informe Financiero - $monthName</h2>
                <p>Estimado usuario,</p>
                <p>Adjunto a este correo encontrarás el reporte detallado de tus finanzas $formatoTexto.</p>
                <br/>
                <p style="font-size: 12px; color: #555555;">Generado automáticamente por la aplicación <strong>MisGastos</strong>.</p>
            </body>
            </html>
        """.trimIndent()
    }

    private fun escapeJson(input: String): String {
        return input.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")
    }
}
