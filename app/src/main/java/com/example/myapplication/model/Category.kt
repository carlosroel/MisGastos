package com.example.myapplication.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class Category(
    val name: String,
    val icon: ImageVector,
    val color: Color
) {
    companion object {
        val Alimentacion = Category("Alimentación", Icons.Default.Fastfood, Color(0xFFFF9800))
        val Transporte = Category("Transporte", Icons.Default.DirectionsBus, Color(0xFF2196F3))
        val Ocio = Category("Ocio", Icons.Default.Movie, Color(0xFF9C27B0))
        val Salud = Category("Salud", Icons.Default.Favorite, Color(0xFFE91E63))
        val Servicios = Category("Servicios", Icons.Default.HomeWork, Color(0xFF009688))
        val Compras = Category("Compras", Icons.Default.ShoppingCart, Color(0xFF3F51B5))
        val Ingresos = Category("Ingresos / Sueldo", Icons.Default.Payments, Color(0xFF4CAF50))
        val Otros = Category("Otros", Icons.Default.MoreHoriz, Color(0xFF607D8B))

        val defaultList = listOf(
            Alimentacion,
            Transporte,
            Ocio,
            Salud,
            Servicios,
            Compras,
            Ingresos,
            Otros
        )

        fun fromName(name: String, customList: List<Category> = defaultList): Category {
            return customList.find { it.name.equals(name, ignoreCase = true) }
                ?: defaultList.find { it.name.equals(name, ignoreCase = true) }
                ?: Otros
        }
    }
}
