package com.example.solicitudes.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.solicitudes.viewmodel.RegistroViewModel
import com.example.solicitudes.viewmodel.SesionViewModel

// Pregunta de seguridad fija: se usa para recuperar la contraseña
const val PREGUNTA_SEGURIDAD = "¿Nombre de tu primera mascota?"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(
    navController: NavController,
    viewModel: RegistroViewModel,
    sesionViewModel: SesionViewModel
) {
    val estado by viewModel.estado.collectAsState()

    // Cuenta creada: se inicia sesión con ella y se va directo al menú
    LaunchedEffect(estado.usuarioRegistrado) {
        estado.usuarioRegistrado?.let { usuario ->
            sesionViewModel.iniciarSesion(usuario)
            navController.navigate("menu") {
                popUpTo("login") { inclusive = true }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear cuenta") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CampoTexto(estado.nombre, viewModel::onNombreChange, "Nombre completo",
                Icons.Filled.Person, estado.nombreError)
            CampoTexto(estado.correo, viewModel::onCorreoChange, "Correo",
                Icons.Filled.Email, estado.correoError, tipoTeclado = KeyboardType.Email)
            CampoTexto(estado.telefono, viewModel::onTelefonoChange, "Teléfono (opcional)",
                Icons.Filled.Phone, estado.telefonoError, tipoTeclado = KeyboardType.Phone)
            CampoTexto(estado.clave, viewModel::onClaveChange, "Clave (mínimo 6)",
                Icons.Filled.Lock, estado.claveError, esClave = true)
            CampoTexto(estado.confirmarClave, viewModel::onConfirmarClaveChange, "Repetir clave",
                Icons.Filled.Lock, estado.confirmarClaveError, esClave = true)

            Text(PREGUNTA_SEGURIDAD, style = MaterialTheme.typography.titleSmall)
            CampoTexto(estado.respuesta, viewModel::onRespuestaChange, "Respuesta",
                Icons.Filled.Pets, estado.respuestaError)

            estado.errorServidor?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = { viewModel.registrar() },
                enabled = !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (estado.cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Crear cuenta")
                }
            }
        }
    }
}
