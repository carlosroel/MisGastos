package com.example.myapplication.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.vfx.TeamNames
import com.example.myapplication.vfx.VfxOverlayComposable
import com.example.myapplication.ui.screens.PantallaAgregarGasto
import com.example.myapplication.ui.screens.PantallaAjustes
import com.example.myapplication.ui.screens.PantallaCalendario
import com.example.myapplication.ui.screens.PantallaInformes
import com.example.myapplication.ui.screens.PantallaListaGastos
import com.example.myapplication.ui.screens.PantallaLogin
import com.example.myapplication.viewmodel.ExpenseViewModel

sealed class PantallaRuta(val ruta: String, val titulo: String = "", val icono: ImageVector? = null) {
    object Login : PantallaRuta("login")
    object Inicio : PantallaRuta("inicio", "Inicio", Icons.Default.Home)
    object Calendario : PantallaRuta("calendario", "Calendario", Icons.Default.CalendarMonth)
    object Informes : PantallaRuta("informes", "Informes", Icons.Default.Assessment)
    object Ajustes : PantallaRuta("ajustes", "Ajustes", Icons.Default.Settings)
    object AgregarGasto : PantallaRuta("agregar_gasto?gastoId={gastoId}") {
        fun crearRuta(gastoId: Long? = null) = if (gastoId != null && gastoId > 0) "agregar_gasto?gastoId=$gastoId" else "agregar_gasto"
    }
}

@Composable
fun NavegacionApp(viewModel: ExpenseViewModel) {
    val navController = rememberNavController()
    val esModoOscuro by viewModel.isDarkMode.collectAsState()

    var mostrarVfxOverlay by remember { mutableStateOf(false) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = navBackStackEntry?.destination?.route

    val pantallasBarraInferior = listOf(
        PantallaRuta.Inicio,
        PantallaRuta.Calendario,
        PantallaRuta.Informes,
        PantallaRuta.Ajustes
    )

    val mostrarBarraInferior = rutaActual in pantallasBarraInferior.map { it.ruta } && !mostrarVfxOverlay

    Scaffold(
        bottomBar = {
            if (mostrarBarraInferior) {
                NavigationBar(
                    containerColor = if (esModoOscuro) Color(0xFF1E1E1E) else Color.White,
                    contentColor = if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF0D3B85)
                ) {
                    pantallasBarraInferior.forEach { pantalla ->
                        NavigationBarItem(
                            icon = { Icon(imageVector = pantalla.icono!!, contentDescription = pantalla.titulo) },
                            label = { Text(pantalla.titulo) },
                            selected = rutaActual == pantalla.ruta,
                            onClick = {
                                navController.navigate(pantalla.ruta) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = if (esModoOscuro) Color.Black else Color.White,
                                selectedTextColor = if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF0D3B85),
                                indicatorColor = if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF0D3B85),
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            NavHost(
                navController = navController,
                startDestination = PantallaRuta.Login.ruta
            ) {
                composable(PantallaRuta.Login.ruta) {
                    PantallaLogin(
                        viewModel = viewModel,
                        alIngresarModoPrueba = { navController.navigate(PantallaRuta.Inicio.ruta) { popUpTo(PantallaRuta.Login.ruta) { inclusive = true } } }
                    )
                }

                composable(PantallaRuta.Inicio.ruta) {
                    PantallaListaGastos(
                        viewModel = viewModel,
                        alAgregarGasto = { navController.navigate(PantallaRuta.AgregarGasto.crearRuta()) },
                        alClicGasto = { gastoId -> navController.navigate(PantallaRuta.AgregarGasto.crearRuta(gastoId)) }
                    )
                }

                composable(PantallaRuta.Calendario.ruta) {
                    PantallaCalendario(
                        viewModel = viewModel,
                        alClicGasto = { gastoId -> navController.navigate(PantallaRuta.AgregarGasto.crearRuta(gastoId)) }
                    )
                }

                composable(PantallaRuta.Informes.ruta) {
                    PantallaInformes(viewModel = viewModel)
                }

                composable(PantallaRuta.Ajustes.ruta) {
                    PantallaAjustes(
                        viewModel = viewModel,
                        alCerrarSesion = { navController.navigate(PantallaRuta.Login.ruta) { popUpTo(0) { inclusive = true } } },
                        alEjecutarVfx = { mostrarVfxOverlay = true }
                    )
                }

                composable(
                    route = PantallaRuta.AgregarGasto.ruta,
                    arguments = listOf(
                        navArgument("gastoId") {
                            type = NavType.LongType
                            defaultValue = -1L
                        }
                    )
                ) { backStackEntry ->
                    val idArg = backStackEntry.arguments?.getLong("gastoId")
                    val idValido = if (idArg != null && idArg > 0) idArg else null
                    PantallaAgregarGasto(
                        viewModel = viewModel,
                        gastoId = idValido,
                        alVolver = { navController.popBackStack() }
                    )
                }
            }


            if (mostrarVfxOverlay) {
                VfxOverlayComposable(
                    teamNames = TeamNames.names,
                    onExit = { mostrarVfxOverlay = false }
                )
            }
        }
    }
}
