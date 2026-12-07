package com.example.solicitudes.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.solicitudes.R
import com.example.solicitudes.viewmodel.LoginViewModel
import com.example.solicitudes.viewmodel.SesionViewModel

@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: LoginViewModel,
    sesionViewModel: SesionViewModel
) {
    val estado by viewModel.estado.collectAsState()

    // Cuando el servidor confirma el login: se guarda la sesión y se va al menú
    LaunchedEffect(estado.usuarioIngresado) {
        estado.usuarioIngresado?.let { usuario ->
            sesionViewModel.iniciarSesion(usuario)
            // Al entrar al menú, el login sale de la pila (atrás no vuelve al login)
            navController.navigate("menu") {
                popUpTo("login") { inclusive = true }
            }
        }
    }

    Scaffold { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                // Permite desplazar la pantalla en vertical para llegar al botón Ingresar
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo propio de la app (res/drawable/logo_solitrack.xml), nombre y lema (res/values/strings.xml)
            Image(
                painter = painterResource(R.drawable.logo_solitrack),
                contentDescription = "Logo de SoliTrack",
                modifier = Modifier.size(96.dp)
            )
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(stringResource(R.string.app_lema), style = MaterialTheme.typography.titleMedium)

            CampoTexto(
                valor = estado.correo,
                onCambio = viewModel::onCorreoChange,
                etiqueta = "Correo",
                icono = Icons.Filled.Email,
                error = estado.correoError,
                tipoTeclado = KeyboardType.Email
            )

            CampoTexto(
                valor = estado.clave,
                onCambio = viewModel::onClaveChange,
                etiqueta = "Clave",
                icono = Icons.Filled.Lock,
                error = estado.claveError,
                esClave = true
            )

            // Error que devolvió el servidor (credenciales incorrectas o sin conexión)
            estado.errorServidor?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = { viewModel.ingresar() },
                enabled = !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (estado.cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Ingresar")
                }
            }

            TextButton(onClick = { navController.navigate("registro") }) {
                Text("¿No tienes cuenta? Crear cuenta")
            }
            TextButton(onClick = { navController.navigate("recuperar") }) {
                Text("¿Olvidaste tu contraseña?")
            }
        }
    }
}
