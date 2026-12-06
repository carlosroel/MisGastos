package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.model.TransactionType
import com.example.myapplication.viewmodel.ExpenseViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun PantallaCalendario(
    viewModel: ExpenseViewModel,
    alClicGasto: (Long) -> Unit
) {
    val gastos by viewModel.rawExpenses.collectAsState()
    val esModoOscuro by viewModel.isDarkMode.collectAsState()
    val monedaSeleccionada by viewModel.selectedCurrency.collectAsState()
    val simboloMoneda = monedaSeleccionada.split(" ").firstOrNull() ?: "Lps."

    val mesActualIndex by viewModel.calendarMonth.collectAsState()
    val anioActual by viewModel.calendarYear.collectAsState()

    var diaSeleccionado by remember { mutableIntStateOf(1) }
    var menuMesesExpandido by remember { mutableStateOf(false) }

    val nombresMeses = listOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    )

    val aniosDisponibles = (2023..2030).toList()

    val calConsulta = Calendar.getInstance().apply {
        set(Calendar.MONTH, mesActualIndex)
        set(Calendar.YEAR, anioActual)
    }

    val diasEnMes = calConsulta.getActualMaximum(Calendar.DAY_OF_MONTH)

    val gastosDia = gastos.filter { item ->
        val cal = Calendar.getInstance().apply { timeInMillis = item.date }
        cal.get(Calendar.DAY_OF_MONTH) == diaSeleccionado &&
                cal.get(Calendar.MONTH) == mesActualIndex &&
                cal.get(Calendar.YEAR) == anioActual
    }

    val totalDia = gastosDia.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Calendario de Gastos",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )


            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (esModoOscuro) Color(0xFF262626) else Color(0xFFF0F4F8))
                        .clickable { menuMesesExpandido = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = null, tint = if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF0D3B85), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${nombresMeses[mesActualIndex]} $anioActual",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF0D3B85)
                    )
                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF0D3B85))
                }

                DropdownMenu(
                    expanded = menuMesesExpandido,
                    onDismissRequest = { menuMesesExpandido = false }
                ) {
                    nombresMeses.forEachIndexed { idx, mesNombre ->
                        DropdownMenuItem(
                            text = { Text("$mesNombre $anioActual") },
                            onClick = {
                                viewModel.setCalendarMonthAndYear(idx, anioActual)
                                menuMesesExpandido = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))


        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            listOf("Dom", "Lun", "Mar", "Mié", "Jue", "Vie", "Sáb").forEach { dia ->
                Text(
                    text = dia,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))


        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier.height(260.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items((1..diasEnMes).toList()) { diaNum ->
                val esSeleccionado = diaNum == diaSeleccionado
                val tieneGastos = gastos.any { item ->
                    val cal = Calendar.getInstance().apply { timeInMillis = item.date }
                    cal.get(Calendar.DAY_OF_MONTH) == diaNum && cal.get(Calendar.MONTH) == mesActualIndex && cal.get(Calendar.YEAR) == anioActual
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (esSeleccionado) (if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF0D3B85))
                            else if (tieneGastos) (if (esModoOscuro) Color(0xFF262626) else Color(0xFFFFF8E1))
                            else Color.Transparent
                        )
                        .clickable { diaSeleccionado = diaNum },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = diaNum.toString(),
                            fontSize = 13.sp,
                            fontWeight = if (esSeleccionado) FontWeight.Bold else FontWeight.Normal,
                            color = if (esSeleccionado) (if (esModoOscuro) Color.Black else Color.White) else MaterialTheme.colorScheme.onBackground
                        )
                        if (tieneGastos && !esSeleccionado) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFD32F2F))
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))


        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Día $diaSeleccionado - Movimientos",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Total: $simboloMoneda ${String.format(Locale.US, "%.2f", totalDia)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = if (esModoOscuro) Color(0xFFFFD500) else Color(0xFFD32F2F)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))


        if (gastosDia.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay transacciones registradas para el día $diaSeleccionado.",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(gastosDia) { item ->
                    ElementoListaGastoTarjeta(
                        item = item,
                        monedaSeleccionada = monedaSeleccionada,
                        alClic = { alClicGasto(item.id) },
                        alEliminar = { viewModel.deleteExpense(item) }
                    )
                }
            }
        }
    }
}
