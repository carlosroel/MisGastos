package com.example.myapplication.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.model.Category
import com.example.myapplication.model.ExpenseItem
import com.example.myapplication.model.TransactionType
import com.example.myapplication.ui.components.CampoTextoBlanco
import com.example.myapplication.viewmodel.ExpenseViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PantallaAgregarGasto(
    viewModel: ExpenseViewModel,
    gastoId: Long? = null,
    alVolver: () -> Unit
) {
    val context = LocalContext.current
    val esModoOscuro by viewModel.isDarkMode.collectAsState()
    val categoriasPersonalizadas by viewModel.categoriesList.collectAsState()

    var textoMonto by remember { mutableStateOf("") }
    var categoriaSeleccionada by remember { mutableStateOf<Category?>(categoriasPersonalizadas.firstOrNull()) }
    var nota by remember { mutableStateOf("") }
    var tipoTransaccion by remember { mutableStateOf(TransactionType.EXPENSE) }
    var formaPago by remember { mutableStateOf("Efectivo") }
    var fechaMs by remember { mutableStateOf(System.currentTimeMillis()) }

    var esEdicion by remember { mutableStateOf(false) }
    var mostrarDialogoEliminar by remember { mutableStateOf(false) }

    LaunchedEffect(gastoId) {
        if (gastoId != null && gastoId > 0) {
            val item = viewModel.getExpenseById(gastoId)
            if (item != null) {
                esEdicion = true
                textoMonto = item.amount.toString()
                categoriaSeleccionada = Category.fromName(item.category, categoriasPersonalizadas)
                nota = item.note
                tipoTransaccion = item.type
                formaPago = item.paymentMethod
                fechaMs = item.date
            }
        }
    }

    if (mostrarDialogoEliminar) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoEliminar = false },
            title = { Text("Eliminar Registro") },
            text = { Text("¿Deseas eliminar permanentemente este registro?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (gastoId != null && gastoId > 0) {
                            val item = ExpenseItem(
                                id = gastoId,
                                amount = textoMonto.toDoubleOrNull() ?: 0.0,
                                category = categoriaSeleccionada?.name ?: "Otros",
                                date = fechaMs,
                                note = nota
                            )
                            viewModel.deleteExpense(item)
                            mostrarDialogoEliminar = false
                            alVolver()
                        }
                    }
                ) {
                    Text("Eliminar", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoEliminar = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (esEdicion) "Editar Registro" else "Nuevo Registro",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = alVolver) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (esEdicion) {
                        IconButton(onClick = { mostrarDialogoEliminar = true }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Red)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = tipoTransaccion == TransactionType.EXPENSE,
                    onClick = { tipoTransaccion = TransactionType.EXPENSE },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) {
                    Text("Gasto", fontWeight = FontWeight.Bold)
                }
                SegmentedButton(
                    selected = tipoTransaccion == TransactionType.INCOME,
                    onClick = { tipoTransaccion = TransactionType.INCOME },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) {
                    Text("Ingreso", fontWeight = FontWeight.Bold)
                }
            }

            Column {
                Text(
                    text = "Monto *",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(6.dp))
                CampoTextoBlanco(
                    value = textoMonto,
                    onValueChange = { textoMonto = it },
                    placeholder = "0.00",
                    icon = Icons.Default.Edit,
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column {
                Text(
                    text = "Categoría *",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    categoriasPersonalizadas.forEach { cat ->
                        val esSeleccionada = categoriaSeleccionada?.name == cat.name
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (esSeleccionada) cat.color else if (esModoOscuro) Color(0xFF262626) else Color(0xFFF0F4F8))
                                .border(
                                    width = if (esSeleccionada) 2.dp else 0.dp,
                                    color = if (esSeleccionada) Color.White else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable { categoriaSeleccionada = cat }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = null,
                                    tint = if (esSeleccionada) Color.White else if (esModoOscuro) Color.LightGray else Color.DarkGray,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = cat.name,
                                    fontSize = 13.sp,
                                    fontWeight = if (esSeleccionada) FontWeight.Bold else FontWeight.Medium,
                                    color = if (esSeleccionada) Color.White else if (esModoOscuro) Color.White else Color.Black
                                )
                            }
                        }
                    }
                }
            }

            Column {
                Text(
                    text = "Fecha",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(6.dp))
                val fechaStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(fechaMs))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (esModoOscuro) Color(0xFF1E1E1E) else Color(0xFFF8F9FA))
                        .border(1.dp, if (esModoOscuro) Color(0xFFFFD500) else Color(0xFFCFD8DC), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null, tint = if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF0D3B85))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = fechaStr, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
                    }
                }
            }

            Column {
                Text(
                    text = "Forma de Pago",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(6.dp))
                val metodos = listOf("Efectivo", "Tarjeta", "Transferencia")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    metodos.forEach { metodo ->
                        val seleccionado = formaPago == metodo
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (seleccionado) (if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF0D3B85)) else if (esModoOscuro) Color(0xFF262626) else Color(0xFFE0E0E0))
                                .clickable { formaPago = metodo },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = metodo,
                                color = if (seleccionado) (if (esModoOscuro) Color.Black else Color.White) else MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            Column {
                Text(
                    text = "Nota u Observación (Opcional)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(6.dp))
                CampoTextoBlanco(
                    value = nota,
                    onValueChange = { nota = it },
                    placeholder = "Ej. Almuerzo, Gasolina...",
                    icon = Icons.Default.Payment,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    val montoVal = textoMonto.toDoubleOrNull()
                    if (montoVal == null || montoVal <= 0) {
                        Toast.makeText(context, "El monto debe ser mayor a 0", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    if (categoriaSeleccionada == null) {
                        Toast.makeText(context, "Selecciona una categoría", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    val item = ExpenseItem(
                        id = if (esEdicion && gastoId != null) gastoId else 0,
                        amount = montoVal,
                        category = categoriaSeleccionada!!.name,
                        date = fechaMs,
                        note = nota,
                        type = tipoTransaccion,
                        paymentMethod = formaPago
                    )

                    if (esEdicion) {
                        viewModel.updateExpense(item)
                        Toast.makeText(context, "Registro actualizado", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.addExpense(item)
                        Toast.makeText(context, "Registro guardado exitosamente", Toast.LENGTH_SHORT).show()
                    }

                    alVolver()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF009639)
                )
            ) {
                Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (esEdicion) "Guardar Cambios" else "Registrar Movimiento",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
        }
    }
}
