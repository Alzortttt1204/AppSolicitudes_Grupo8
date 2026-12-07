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
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.solicitudes.viewmodel.PerfilViewModel
import com.example.solicitudes.viewmodel.SesionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    navController: NavController,
    viewModel: PerfilViewModel,
    sesionViewModel: SesionViewModel
) {
    val usuario by sesionViewModel.usuario.collectAsState()
    val estado by viewModel.estado.collectAsState()

    // Al abrir la pantalla se llenan los campos con los datos de la sesión
    LaunchedEffect(Unit) {
        usuario?.let { viewModel.cargar(it) }
    }

    // Guardado con éxito: la sesión se actualiza para que el menú muestre el nombre nuevo
    LaunchedEffect(estado.usuarioActualizado) {
        estado.usuarioActualizado?.let { sesionViewModel.actualizarUsuario(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi perfil") },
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
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Filled.AccountCircle, contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(72.dp)
            )
            // El correo y el rol no se editan aquí (el rol solo lo cambia un administrador)
            Text(usuario?.correo ?: "", style = MaterialTheme.typography.titleMedium)
            Text("Rol: ${usuario?.tipoRol?.nombreVisible ?: "-"}", style = MaterialTheme.typography.bodyMedium)

            CampoTexto(estado.nombre, viewModel::onNombreChange, "Nombre",
                Icons.Filled.Person, estado.nombreError)
            CampoTexto(estado.telefono, viewModel::onTelefonoChange, "Teléfono (opcional)",
                Icons.Filled.Phone, estado.telefonoError, tipoTeclado = KeyboardType.Phone)

            estado.errorServidor?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
            if (estado.usuarioActualizado != null) {
                Text("Perfil actualizado", color = MaterialTheme.colorScheme.primary)
            }

            Button(
                onClick = { usuario?.let { viewModel.guardar(it.id) } },
                enabled = !estado.cargando && usuario != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (estado.cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Guardar cambios")
                }
            }
        }
    }
}
