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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pets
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.solicitudes.viewmodel.RecuperarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecuperarClaveScreen(
    navController: NavController,
    viewModel: RecuperarViewModel
) {
    val estado by viewModel.estado.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recuperar contraseña") },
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
            if (estado.claveCambiada) {
                // Éxito: se muestra el aviso y se vuelve al login
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        Icons.Filled.CheckCircle, contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(64.dp)
                    )
                    Text("Tu clave fue actualizada", style = MaterialTheme.typography.titleMedium)
                    Button(onClick = { navController.popBackStack() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Volver a iniciar sesión")
                    }
                }
            } else {
                CampoTexto(estado.correo, viewModel::onCorreoChange, "Correo",
                    Icons.Filled.Email, estado.correoError, tipoTeclado = KeyboardType.Email)

                Text(PREGUNTA_SEGURIDAD, style = MaterialTheme.typography.titleSmall)
                CampoTexto(estado.respuesta, viewModel::onRespuestaChange, "Respuesta",
                    Icons.Filled.Pets, estado.respuestaError)

                CampoTexto(estado.nuevaClave, viewModel::onNuevaClaveChange, "Nueva clave (mínimo 6)",
                    Icons.Filled.Lock, estado.nuevaClaveError, esClave = true)
                CampoTexto(estado.confirmarClave, viewModel::onConfirmarClaveChange, "Repetir nueva clave",
                    Icons.Filled.Lock, estado.confirmarClaveError, esClave = true)

                estado.errorServidor?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }

                Button(
                    onClick = { viewModel.recuperar() },
                    enabled = !estado.cargando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (estado.cargando) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Cambiar clave")
                    }
                }
            }
        }
    }
}
