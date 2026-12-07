package com.example.solicitudes.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.solicitudes.data.model.Solicitud
import com.example.solicitudes.viewmodel.SolicitudViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaSolicitudesScreen(
    navController: NavController,
    viewModel: SolicitudViewModel
) {
    // La lista viene del microservicio
    val solicitudes by viewModel.solicitudes.collectAsState()
    val errorLista by viewModel.errorLista.collectAsState()
    val sinConexion by viewModel.sinConexion.collectAsState()

    // Cada vez que se abre la pantalla se pide la lista actualizada (GET)
    LaunchedEffect(Unit) {
        viewModel.cargarSolicitudes()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Solicitudes") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        // Botón: agregar una nueva solicitud (solo roles con permiso CREAR_SOLICITUD)
        floatingActionButton = {
            if (viewModel.puedeCrear()) {
                FloatingActionButton(
                    onClick = {
                        viewModel.nuevaSolicitud()
                        navController.navigate("formulario")
                    }
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Nueva solicitud")
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Sin conexión: se muestran las solicitudes guardadas en el teléfono (Room)
            if (sinConexion) {
                item {
                    Text(
                        "Sin conexión: se muestran las solicitudes guardadas en el teléfono",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            // Error con el microservicio; si no hay error y la lista está vacía, un aviso
            if (errorLista != null) {
                item { Text(errorLista ?: "", color = MaterialTheme.colorScheme.error) }
            } else if (solicitudes.isEmpty()) {
                item { Text("No hay solicitudes registradas.") }
            }
            // Resumen por estado (supervisor y administrador)
            if (viewModel.puedeVerResumen() && solicitudes.isNotEmpty()) {
                item { ResumenEstados(viewModel.resumen(solicitudes)) }
            }
            items(solicitudes, key = { it.id ?: 0L }) { solicitud ->
                SolicitudItem(
                    solicitud = solicitud,
                    onClick = {
                        viewModel.editarSolicitud(solicitud)
                        navController.navigate("formulario")
                    },
                    // Animación: la tarjeta aparece y se reacomoda suavemente al agregar una solicitud
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}

// Tarjeta con los datos principales de una solicitud
@Composable
fun SolicitudItem(
    solicitud: Solicitud,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    solicitud.codigo ?: "",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                AssistChip(onClick = onClick, label = { Text(solicitud.estado ?: "") })
            }
            Text(solicitud.titulo, style = MaterialTheme.typography.titleMedium)
            Text("Categoría: ${solicitud.categoria}", style = MaterialTheme.typography.bodyMedium)
            solicitud.usuarioNombre?.let {
                Text("Cliente: $it", style = MaterialTheme.typography.bodySmall)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    solicitud.fechaHora ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                if (solicitud.evidenciaUri != null) {
                    Icon(Icons.Filled.Image, contentDescription = "Tiene foto de evidencia")
                }
            }
        }
    }
}

// Tarjeta con la cantidad de solicitudes en cada estado
@Composable
fun ResumenEstados(resumen: Map<String, Int>) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text("Resumen", style = MaterialTheme.typography.titleMedium)
            resumen.forEach { (estado, cantidad) ->
                Row {
                    Text(estado, modifier = Modifier.weight(1f))
                    Text("$cantidad")
                }
            }
        }
    }
}
