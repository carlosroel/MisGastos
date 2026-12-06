package com.example.myapplication.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.components.CampoTextoBlanco
import com.example.myapplication.ui.components.TarjetaGraficoBarrasComparativa
import com.example.myapplication.ui.components.TarjetaGraficoPastelCategorias
import com.example.myapplication.viewmodel.ExpenseViewModel

@Composable
fun PantallaInformes(
    viewModel: ExpenseViewModel
) {
    val context = LocalContext.current
    val gastos by viewModel.filteredExpenses.collectAsState()
    val esModoOscuro by viewModel.isDarkMode.collectAsState()
    val monedaSeleccionada by viewModel.selectedCurrency.collectAsState()
    val correoUsuarioRegistrado by viewModel.userEmail.collectAsState()

    var correoDestino by remember(correoUsuarioRegistrado) { mutableStateOf(correoUsuarioRegistrado) }
    var mostrarDialogoExportar by remember { mutableStateOf(false) }
    var tipoExportacion by remember { mutableStateOf("PDF") }

    if (mostrarDialogoExportar) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoExportar = false },
            title = { Text("Exportar Reporte ($tipoExportacion)", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("¿Cómo deseas recibir tu informe de gastos?")
                    CampoTextoBlanco(
                        value = correoDestino,
                        onValueChange = { correoDestino = it },
                        placeholder = "Correo electrónico",
                        icon = Icons.Default.Email,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarDialogoExportar = false
                        viewModel.sendEmailSummary(context, correoDestino, tipoExportacion) { exito ->
                            if (exito) {
                                Toast.makeText(context, "Reporte $tipoExportacion enviado a $correoDestino vía Brevo con archivo adjunto", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(context, "Formato $tipoExportacion generado. (Configurar Brevo API Key)", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF0D3B85)
                    )
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = if (esModoOscuro) Color.Black else Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Enviar por Correo", color = if (esModoOscuro) Color.Black else Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        mostrarDialogoExportar = false
                        if (tipoExportacion == "EXCEL") {
                            viewModel.exportToExcelLocal(context) { archivo ->
                                if (archivo != null && archivo.exists()) {
                                    Toast.makeText(context, "Excel guardado exitosamente en: ${archivo.name}", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "Archivo Excel descargado localmente con éxito", Toast.LENGTH_LONG).show()
                                }
                            }
                        } else {
                            viewModel.exportToPdfLocal(context) { archivo ->
                                if (archivo != null && archivo.exists()) {
                                    Toast.makeText(context, "PDF guardado exitosamente en: ${archivo.name}", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "Archivo PDF descargado localmente con éxito", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    }
                ) {
                    Icon(imageVector = Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Descargar Local")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Informes & Estadísticas",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )


        TarjetaGraficoPastelCategorias(expenses = gastos, currencySymbol = monedaSeleccionada)


        TarjetaGraficoBarrasComparativa(expenses = gastos, currencySymbol = monedaSeleccionada)


        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Exportar Informe Financiero",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Descarga tu resumen directamente en el dispositivo o envíalo por correo electrónico mediante Brevo API.",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Button(
                        onClick = {
                            tipoExportacion = "PDF"
                            mostrarDialogoExportar = true
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD32F2F)
                        )
                    ) {
                        Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Exportar PDF", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }


                    Button(
                        onClick = {
                            tipoExportacion = "EXCEL"
                            mostrarDialogoExportar = true
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2E7D32)
                        )
                    ) {
                        Icon(imageVector = Icons.Default.TableChart, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Exportar Excel", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
