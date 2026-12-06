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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.model.Category
import com.example.myapplication.model.ExpenseItem
import com.example.myapplication.model.MonthFilter
import com.example.myapplication.model.TransactionType
import com.example.myapplication.viewmodel.ExpenseViewModel
import com.example.myapplication.viewmodel.SortOrder
import java.util.Locale

@Composable
fun PantallaListaGastos(
    viewModel: ExpenseViewModel,
    alAgregarGasto: () -> Unit,
    alClicGasto: (Long) -> Unit
) {
    val gastos by viewModel.filteredExpenses.collectAsState()
    val totalGastos by viewModel.monthlyTotalExpenses.collectAsState()
    val totalIngresos by viewModel.monthlyTotalIncome.collectAsState()
    val balanceNeto by viewModel.monthlyNetBalance.collectAsState()
    val estadoFiltro by viewModel.filterState.collectAsState()
    val ordenActual by viewModel.sortOrder.collectAsState()
    val esModoOscuro by viewModel.isDarkMode.collectAsState()
    val monedaSeleccionada by viewModel.selectedCurrency.collectAsState()
    val categoriasPersonalizadas by viewModel.categoriesList.collectAsState()

    var gastoAEliminar by remember { mutableStateOf<ExpenseItem?>(null) }
    var menuOrdenExpandido by remember { mutableStateOf(false) }

    val (_, simboloMoneda) = ExpenseItem.getCurrencyRateAndSymbol(monedaSeleccionada)

    if (gastoAEliminar != null) {
        AlertDialog(
            onDismissRequest = { gastoAEliminar = null },
            title = { Text("Eliminar Registro") },
            text = { Text("¿Deseas eliminar este registro de ${gastoAEliminar?.getFormattedAmount(monedaSeleccionada)}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        gastoAEliminar?.let { viewModel.deleteExpense(it) }
                        gastoAEliminar = null
                    }
                ) {
                    Text("Eliminar", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { gastoAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (esModoOscuro) Color(0xFF1E1E1E) else Color(0xFF0D3B85)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "TOTAL DEL MES ($simboloMoneda)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (esModoOscuro) Color(0xFFFFD500) else Color.White.copy(alpha = 0.8f),
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "$simboloMoneda ${String.format(Locale.US, "%,.2f", totalGastos)}",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = if (esModoOscuro) Color(0xFFFFD500) else Color.White
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(text = "Ingresos", fontSize = 11.sp, color = if (esModoOscuro) Color.LightGray else Color.White.copy(0.7f))
                            Text(
                                text = "$simboloMoneda ${String.format(Locale.US, "%,.2f", totalIngresos)}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4CAF50)
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "Balance Neto", fontSize = 11.sp, color = if (esModoOscuro) Color.LightGray else Color.White.copy(0.7f))
                            Text(
                                text = "$simboloMoneda ${String.format(Locale.US, "%,.2f", balanceNeto)}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (balanceNeto >= 0) Color(0xFF81C784) else Color(0xFFE57373)
                            )
                        }
                    }
                }
            }


            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val filtrosMes = listOf(
                    MonthFilter.CURRENT_MONTH to "Mes Actual",
                    MonthFilter.PREVIOUS_MONTH to "Mes Anterior",
                    MonthFilter.ALL to "Todas"
                )

                SecondaryTabRow(
                    selectedTabIndex = filtrosMes.indexOfFirst { it.first == estadoFiltro.monthFilter },
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF0D3B85),
                    modifier = Modifier.weight(1f)
                ) {
                    filtrosMes.forEach { (filtro, label) ->
                        Tab(
                            selected = estadoFiltro.monthFilter == filtro,
                            onClick = { viewModel.setMonthFilter(filtro) },
                            text = { Text(text = label, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                        )
                    }
                }


                Box {
                    IconButton(onClick = { menuOrdenExpandido = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Sort,
                            contentDescription = "Ordenar",
                            tint = if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF0D3B85)
                        )
                    }

                    DropdownMenu(
                        expanded = menuOrdenExpandido,
                        onDismissRequest = { menuOrdenExpandido = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Más reciente primero", fontWeight = if (ordenActual == SortOrder.FECHA_DESC) FontWeight.Bold else FontWeight.Normal) },
                            onClick = {
                                viewModel.setSortOrder(SortOrder.FECHA_DESC)
                                menuOrdenExpandido = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Más antiguo primero", fontWeight = if (ordenActual == SortOrder.FECHA_ASC) FontWeight.Bold else FontWeight.Normal) },
                            onClick = {
                                viewModel.setSortOrder(SortOrder.FECHA_ASC)
                                menuOrdenExpandido = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Monto: Mayor a menor", fontWeight = if (ordenActual == SortOrder.MONTO_DESC) FontWeight.Bold else FontWeight.Normal) },
                            onClick = {
                                viewModel.setSortOrder(SortOrder.MONTO_DESC)
                                menuOrdenExpandido = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Monto: Menor a mayor", fontWeight = if (ordenActual == SortOrder.MONTO_ASC) FontWeight.Bold else FontWeight.Normal) },
                            onClick = {
                                viewModel.setSortOrder(SortOrder.MONTO_ASC)
                                menuOrdenExpandido = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))


            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    FilterChip(
                        selected = estadoFiltro.category == null,
                        onClick = { viewModel.setCategoryFilter(null) },
                        label = { Text("Todas") },
                        leadingIcon = { Icon(imageVector = Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF0D3B85),
                            selectedLabelColor = if (esModoOscuro) Color.Black else Color.White
                        )
                    )
                }

                items(categoriasPersonalizadas) { cat ->
                    val esSeleccionado = estadoFiltro.category.equals(cat.name, ignoreCase = true)
                    FilterChip(
                        selected = esSeleccionado,
                        onClick = { viewModel.setCategoryFilter(if (esSeleccionado) null else cat.name) },
                        label = { Text(cat.name) },
                        leadingIcon = { Icon(imageVector = cat.icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = cat.color,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))


            if (gastos.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay gastos o ingresos registrados.\nToca el botón (+) para agregar uno.",
                        color = Color.Gray,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(gastos, key = { it.id }) { item ->
                        ElementoListaGastoTarjeta(
                            item = item,
                            monedaSeleccionada = monedaSeleccionada,
                            alClic = { alClicGasto(item.id) },
                            alEliminar = { gastoAEliminar = item }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = alAgregarGasto,
            containerColor = if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF009639),
            contentColor = Color.Black,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Agregar Gasto")
        }
    }
}

@Composable
fun ElementoListaGastoTarjeta(
    item: ExpenseItem,
    monedaSeleccionada: String,
    alClic: () -> Unit,
    alEliminar: () -> Unit
) {
    val categoria = Category.fromName(item.category)
    val esIngreso = item.type == TransactionType.INCOME

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { alClic() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(categoria.color),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoria.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.category,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (item.note.isNotEmpty()) {
                    Text(
                        text = item.note,
                        fontSize = 13.sp,
                        color = Color.Gray,
                        maxLines = 1
                    )
                }
                Text(
                    text = "${item.getFormattedDate()} • ${item.paymentMethod}",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (esIngreso) "+" else "-"} ${item.getFormattedAmount(monedaSeleccionada)}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (esIngreso) Color(0xFF2E7D32) else Color(0xFFC62828)
                )
                IconButton(
                    onClick = alEliminar,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar",
                        tint = Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
