package com.example.solicitudes.viewmodel

import androidx.lifecycle.ViewModel
import com.example.solicitudes.data.model.Permiso
import com.example.solicitudes.data.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// Guarda quién inició sesión. Se crea una sola vez en AppNavigation y lo comparten todas las pantallas.
class SesionViewModel : ViewModel() {

    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario

    fun iniciarSesion(usuario: Usuario) {
        _usuario.value = usuario
    }

    // Después de editar el perfil, el menú debe mostrar el nombre nuevo
    fun actualizarUsuario(usuario: Usuario) {
        _usuario.value = usuario
    }

    fun cerrarSesion() {
        _usuario.value = null
    }

    // Sin sesión no se permite nada; con sesión decide el rol (polimorfismo de Rol)
    fun puede(permiso: Permiso): Boolean =
        _usuario.value?.tipoRol?.puede(permiso) ?: false
}
