package com.example.solicitudes.data.model

data class LoginUiState(
    val correo: String = "",
    val clave: String = "",

    val correoError: String? = null,
    val claveError: String? = null,

    val cargando: Boolean = false,          // true mientras se espera al servidor
    val errorServidor: String? = null,      // error que devolvió ms-usuarios o la red
    val usuarioIngresado: Usuario? = null   // distinto de null cuando el login fue correcto
)
