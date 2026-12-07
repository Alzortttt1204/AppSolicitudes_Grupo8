package com.example.solicitudes.data.model

// Usuario tal como lo devuelve el microservicio ms-usuarios (JSON). Nunca trae la clave.
data class Usuario(
    val id: Long,
    val nombre: String,
    val correo: String,
    val telefono: String? = null,
    val rol: String                  // "CLIENTE", "TECNICO", "SUPERVISOR" o "ADMINISTRADOR"
) {
    // Convierte el texto del rol en el objeto Rol, que sabe qué permisos tiene
    val tipoRol: Rol
        get() = Rol.desde(rol)
}
