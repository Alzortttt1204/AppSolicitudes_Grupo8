package com.example.solicitudes.data.model

// Estados de las pantallas de usuarios (cada pantalla observa el suyo)

data class RegistroUiState(
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val clave: String = "",
    val confirmarClave: String = "",
    val respuesta: String = "",

    val nombreError: String? = null,
    val correoError: String? = null,
    val telefonoError: String? = null,
    val claveError: String? = null,
    val confirmarClaveError: String? = null,
    val respuestaError: String? = null,

    val cargando: Boolean = false,
    val errorServidor: String? = null,
    val usuarioRegistrado: Usuario? = null
)

data class RecuperarUiState(
    val correo: String = "",
    val respuesta: String = "",
    val nuevaClave: String = "",
    val confirmarClave: String = "",

    val correoError: String? = null,
    val respuestaError: String? = null,
    val nuevaClaveError: String? = null,
    val confirmarClaveError: String? = null,

    val cargando: Boolean = false,
    val errorServidor: String? = null,
    val claveCambiada: Boolean = false
)

data class PerfilUiState(
    val nombre: String = "",
    val telefono: String = "",

    val nombreError: String? = null,
    val telefonoError: String? = null,

    val cargando: Boolean = false,
    val errorServidor: String? = null,
    val usuarioActualizado: Usuario? = null
)

data class UsuariosUiState(
    val usuarios: List<Usuario> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
    val mensaje: String? = null
)
