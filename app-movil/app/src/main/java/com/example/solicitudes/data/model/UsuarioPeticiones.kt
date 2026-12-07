package com.example.solicitudes.data.model

// Datos que la app envía al microservicio ms-usuarios (cada clase se convierte en JSON)

data class LoginPeticion(
    val correo: String,
    val clave: String
)

data class RegistroPeticion(
    val nombre: String,
    val correo: String,
    val telefono: String,
    val clave: String,
    val respuestaSeguridad: String
)

data class RecuperarPeticion(
    val correo: String,
    val respuestaSeguridad: String,
    val nuevaClave: String
)

data class PerfilPeticion(
    val nombre: String,
    val telefono: String
)
