package com.example.myapplication.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.BrevoApiService
import com.example.myapplication.model.Category
import com.example.myapplication.ui.components.CampoTextoBlanco
import com.example.myapplication.viewmodel.ExpenseViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PantallaAjustes(
    viewModel: ExpenseViewModel,
    alCerrarSesion: () -> Unit,
    alEjecutarVfx: () -> Unit = {}
) {
    val context = LocalContext.current
    val esModoOscuro by viewModel.isDarkMode.collectAsState()
    val monedaSeleccionada by viewModel.selectedCurrency.collectAsState()
    val categorias by viewModel.categoriesList.collectAsState()

    var mostrarDialogoAgregarCat by remember { mutableStateOf(false) }
    var nombreNuevaCat by remember { mutableStateOf("") }
    var iconoNuevoCat by remember { mutableStateOf<ImageVector>(Icons.Default.Category) }

    var categoriaAEditar by remember { mutableStateOf<Category?>(null) }
    var nombreCategoriaEditada by remember { mutableStateOf("") }
    var iconoCategoriaEditada by remember { mutableStateOf<ImageVector?>(null) }

    var mostrarDialogoRestaurarTodo by remember { mutableStateOf(false) }

    var menuMonedaExpandido by remember { mutableStateOf(false) }
    val opcionesMoneda = listOf(
        "Lps. (Lempira)",
        "USD ($)",
        "EUR (€)",
        "MXN ($)",
        "GTQ (Q)"
    )

    val listaIconosDisponibles = listOf(
        Icons.Default.Fastfood,
        Icons.Default.DirectionsBus,
        Icons.Default.Movie,
        Icons.Default.Favorite,
        Icons.Default.HomeWork,
        Icons.Default.ShoppingCart,
        Icons.Default.Payments,
        Icons.Default.MoreHoriz,
        Icons.Default.School,
        Icons.Default.DirectionsCar,
        Icons.Default.Pets,
        Icons.Default.Flight,
        Icons.Default.FitnessCenter,
        Icons.Default.LocalHospital
    )


    if (mostrarDialogoRestaurarTodo) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoRestaurarTodo = false },
            title = { Text("¿Estas seguro de eliminar Todo?", fontWeight = FontWeight.Bold, color = Color.Red) },
            text = {
                Text(
                    text = "Se eliminarán permanentemente todos los movimientos, gastos e ingresos de tu usuario. Esta acción no se puede deshacer.",
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarDialogoRestaurarTodo = false
                        viewModel.clearAllUserData()
                        Toast.makeText(context, "Eliminando Datos...", Toast.LENGTH_SHORT).show()
                        alEjecutarVfx()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) {
                    Text("Sí, borrar todo", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoRestaurarTodo = false }) {
                    Text("Cancelar")
                }
            }
        )
    }


    if (categoriaAEditar != null) {
        AlertDialog(
            onDismissRequest = { categoriaAEditar = null },
            title = { Text("Editar Categoría e Icono", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Ingresa el nuevo nombre para '${categoriaAEditar?.name}':")
                    CampoTextoBlanco(
                        value = nombreCategoriaEditada,
                        onValueChange = { nombreCategoriaEditada = it },
                        placeholder = "Nombre categoría",
                        icon = Icons.Default.Edit,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Selecciona un nuevo icono:", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listaIconosDisponibles.forEach { iconVec ->
                            val esSeleccionado = (iconoCategoriaEditada ?: categoriaAEditar?.icon) == iconVec
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (esSeleccionado) (categoriaAEditar?.color ?: Color(0xFF0D3B85)) else Color(0xFFE0E0E0))
                                    .border(
                                        width = if (esSeleccionado) 2.dp else 0.dp,
                                        color = if (esSeleccionado) Color.Black else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { iconoCategoriaEditada = iconVec },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = iconVec,
                                    contentDescription = null,
                                    tint = if (esSeleccionado) Color.White else Color.DarkGray,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nombreCategoriaEditada.isNotEmpty() && categoriaAEditar != null) {
                            val catModificada = categoriaAEditar!!.copy(
                                name = nombreCategoriaEditada,
                                icon = iconoCategoriaEditada ?: categoriaAEditar!!.icon
                            )
                            viewModel.updateCategory(categoriaAEditar!!.name, catModificada)
                            categoriaAEditar = null
                            nombreCategoriaEditada = ""
                            iconoCategoriaEditada = null
                            Toast.makeText(context, "Categoría e icono actualizados con éxito", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Guardar Cambios")
                }
            },
            dismissButton = {
                TextButton(onClick = { categoriaAEditar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }


    if (mostrarDialogoAgregarCat) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoAgregarCat = false },
            title = { Text("Nueva Categoría e Icono", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Escribe el nombre de la nueva categoría:")
                    CampoTextoBlanco(
                        value = nombreNuevaCat,
                        onValueChange = { nombreNuevaCat = it },
                        placeholder = "Ej. Educación, Mascotas...",
                        icon = Icons.Default.Category,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Selecciona un icono:", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listaIconosDisponibles.forEach { iconVec ->
                            val esSeleccionado = iconoNuevoCat == iconVec
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (esSeleccionado) Color(0xFF673AB7) else Color(0xFFE0E0E0))
                                    .border(
                                        width = if (esSeleccionado) 2.dp else 0.dp,
                                        color = if (esSeleccionado) Color.Black else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { iconoNuevoCat = iconVec },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = iconVec,
                                    contentDescription = null,
                                    tint = if (esSeleccionado) Color.White else Color.DarkGray,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nombreNuevaCat.isNotEmpty()) {
                            val nuevaCat = Category(
                                name = nombreNuevaCat,
                                icon = iconoNuevoCat,
                                color = Color(0xFF673AB7)
                            )
                            viewModel.addCategory(nuevaCat)
                            nombreNuevaCat = ""
                            mostrarDialogoAgregarCat = false
                            Toast.makeText(context, "Categoría creada con éxito", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoAgregarCat = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Ajustes",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        // 1. Apariencia
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Tune, contentDescription = null, tint = if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF0D3B85))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(text = "Apariencia", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Tema oscuro", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text(text = "El tema claro permanece activo si lo desactivas.", fontSize = 12.sp, color = Color.Gray)
                    }
                    Switch(
                        checked = esModoOscuro,
                        onCheckedChange = { viewModel.toggleDarkMode(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = Color(0xFFFFD500)
                        )
                    )
                }
            }
        }

        // 2. Moneda
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.AttachMoney, contentDescription = null, tint = if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF009639))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(text = "Moneda del sistema", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text(text = monedaSeleccionada, fontSize = 12.sp, color = if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF009639), fontWeight = FontWeight.Bold)
                    }
                }

                Box {
                    Button(
                        onClick = { menuMonedaExpandido = true },
                        colors = ButtonDefaults.buttonColors(containerColor = if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF0D3B85))
                    ) {
                        Text("Cambiar", color = if (esModoOscuro) Color.Black else Color.White, fontSize = 12.sp)
                    }

                    DropdownMenu(
                        expanded = menuMonedaExpandido,
                        onDismissRequest = { menuMonedaExpandido = false }
                    ) {
                        opcionesMoneda.forEach { opcion ->
                            DropdownMenuItem(
                                text = { Text(opcion) },
                                onClick = {
                                    viewModel.setCurrency(opcion)
                                    menuMonedaExpandido = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // 3. Categorías e Iconos Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Tune, contentDescription = null, tint = if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF0D3B85))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text = "Categorías e iconos", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(text = "Personaliza el icono de cada categoría o crea una propia.", fontSize = 12.sp, color = Color.Gray)

                Spacer(modifier = Modifier.height(14.dp))


                categorias.forEach { cat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(cat.color),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = cat.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = cat.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                        }

                        Row {
                            TextButton(onClick = {
                                categoriaAEditar = cat
                                nombreCategoriaEditada = cat.name
                                iconoCategoriaEditada = cat.icon
                            }) {
                                Text("Cambiar", fontSize = 13.sp, color = Color(0xFF0D3B85), fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { viewModel.removeCategory(cat.name) }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Gray, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = { mostrarDialogoAgregarCat = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(23.dp),
                    border = BorderStroke(1.dp, Color(0xFF0D3B85))
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = Color(0xFF0D3B85), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Agregar categoría", color = Color(0xFF0D3B85), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        // 4. Copia Local  & Restaurar
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Backup, contentDescription = null, tint = if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF0D3B85))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text = "Copia local", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(text = "Crea una copia JSON para guardar tus movimientos fuera de la app o restaurarla después.", fontSize = 12.sp, color = Color.Gray)

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            viewModel.exportJsonBackup(context) { exito, ruta ->
                                if (exito) {
                                    Toast.makeText(context, "Copia JSON creada exitosamente en Descargas: CopiaLocal_MisGastos.json", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "Error al crear copia JSON: $ruta", Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Text("Crear copia", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            viewModel.importJsonBackup(context) { exito, mensaje ->
                                Toast.makeText(context, mensaje, Toast.LENGTH_LONG).show()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Text("Restaurar", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))


                Button(
                    onClick = { mostrarDialogoRestaurarTodo = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) {
                    Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Borrar datos", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        // 6. Brevo API Status
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Code, contentDescription = null, tint = Color(0xFF2196F3))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text = "Servidor de Correo", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Estado: ${if (BrevoApiService.BREVO_API_KEY.contains("TU_")) "Esperando API Key" else "Activo"}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (BrevoApiService.BREVO_API_KEY.contains("TU_")) Color(0xFFFF9800) else Color(0xFF2196F3)
                )
            }
        }

        // Logout
        Button(
            onClick = alCerrarSesion,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
        ) {
            Text("Cerrar Sesión", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}
