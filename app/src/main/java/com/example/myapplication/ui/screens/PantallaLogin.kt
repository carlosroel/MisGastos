package com.example.myapplication.ui.screens

import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.components.CampoTextoBlanco
import com.example.myapplication.ui.components.CarruselBanner
import com.example.myapplication.viewmodel.ExpenseViewModel

@Composable
fun PantallaLogin(
    viewModel: ExpenseViewModel,
    alIngresarModoPrueba: () -> Unit
) {
    val context = LocalContext.current
    var correo by remember { mutableStateOf("") }

    val esModoOscuro = MaterialTheme.colorScheme.background == Color(0xFF000000)

    fun esCorreoValido(emailText: String): Boolean {
        val emailTrim = emailText.trim()
        if (emailTrim.isEmpty()) return false
        if (emailTrim.all { it.isDigit() }) return false
        return Patterns.EMAIL_ADDRESS.matcher(emailTrim).matches()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CarruselBanner()

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Iniciar Sesión",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "MisGastos — Control Financiero Personal",
                fontSize = 13.sp,
                color = if (esModoOscuro) Color(0xFFFFE57F) else Color.Gray
            )

            Spacer(modifier = Modifier.height(24.dp))

            CampoTextoBlanco(
                value = correo,
                onValueChange = { correo = it },
                placeholder = "Correo electrónico",
                icon = Icons.Default.Email,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            //  Requiere y valida correo electrónico obligatorio
            Button(
                onClick = {
                    if (esCorreoValido(correo)) {
                        viewModel.setUserEmail(correo.trim())
                        Toast.makeText(context, "Bienvenido: ${correo.trim()}", Toast.LENGTH_SHORT).show()
                        alIngresarModoPrueba()
                    } else {
                        Toast.makeText(context, "Por favor ingresa un correo electrónico válido (ej. usuario@dominio.com)", Toast.LENGTH_LONG).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF009639)
                )
            ) {
                Text(
                    text = "ingresar",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Botón de Acceso directo en Modo Prueba sin correo
            OutlinedButton(
                onClick = {
                    viewModel.setUserEmail("") // Sin correo en Modo Prueba
                    Toast.makeText(context, "Ingresando en Modo Invitado...", Toast.LENGTH_SHORT).show()
                    alIngresarModoPrueba()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF0D3B85)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.Transparent
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Build,
                    contentDescription = null,
                    tint = if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF0D3B85),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Ingresar sin cuenta",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (esModoOscuro) Color(0xFFFFD500) else Color(0xFF0D3B85)
                )
            }
        }
    }
}
