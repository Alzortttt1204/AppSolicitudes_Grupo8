package com.example.solicitudes.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.solicitudes.data.model.Rol
import com.example.solicitudes.data.model.Usuario
import com.example.solicitudes.viewmodel.SesionViewModel
import com.example.solicitudes.viewmodel.UsuariosViewModel

// Solo la ve el administrador (el menú muestra el botón solo si tiene el permiso GESTIONAR_USUARIOS)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsuariosScreen(
    navController: NavController,
    viewModel: UsuariosViewModel,
    sesionViewModel: SesionViewModel
) {
    val admin by sesionViewModel.usuario.collectAsState()
    val estado by viewModel.estado.collectAsState()

    // Usuario que se quiere eliminar (null = no hay diálogo abierto)
    var porEliminar by remember { mutableStateOf<Usuario?>(null) }

    LaunchedEffect(Unit) {
        admin?.let { viewModel.cargar(it.id) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Usuarios y roles") },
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
                .padding(horizontal = 16.dp)
        ) {
            estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            estado.mensaje?.let { Text(it, color = MaterialTheme.colorScheme.primary) }

            if (estado.cargando) {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(estado.usuarios, key = { it.id }) { usuario ->
                    TarjetaUsuario(
                        usuario = usuario,
                        esYoMismo = usuario.id == admin?.id,
                        onCambiarRol = { rol -> admin?.let { viewModel.cambiarRol(usuario.id, rol, it.id) } },
                        onEliminar = { porEliminar = usuario }
                    )
                }
            }
        }
    }

    // Confirmación antes de eliminar
    porEliminar?.let { usuario ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar usuario") },
            text = { Text("¿Eliminar a ${usuario.nombre}? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    admin?.let { viewModel.eliminar(usuario.id, it.id) }
                    porEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { porEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun TarjetaUsuario(
    usuario: Usuario,
    esYoMismo: Boolean,
    onCambiarRol: (Rol) -> Unit,
    onEliminar: () -> Unit
) {
    var menuAbierto by remember { mutableStateOf(false) }

    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(usuario.nombre, style = MaterialTheme.typography.titleMedium)
                Text(usuario.correo, style = MaterialTheme.typography.bodySmall)

                // Chip con el rol actual; al tocarlo se elige otro rol
                Box {
                    AssistChip(
                        onClick = { if (!esYoMismo) menuAbierto = true },
                        label = { Text(usuario.tipoRol.nombreVisible) },
                        trailingIcon = {
                            if (!esYoMismo) Icon(Icons.Filled.ArrowDropDown, contentDescription = "Cambiar rol")
                        }
                    )
                    DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                        Rol.todos.forEach { rol ->
                            DropdownMenuItem(
                                text = { Text(rol.nombreVisible) },
                                onClick = {
                                    menuAbierto = false
                                    if (rol != usuario.tipoRol) onCambiarRol(rol)
                                }
                            )
                        }
                    }
                }
            }
            // El administrador no puede eliminarse ni cambiarse el rol a sí mismo
            if (!esYoMismo) {
                IconButton(onClick = onEliminar) {
                    Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                }
            } else {
                Text("(tú)", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
