package com.example.solicitudes.data.model

// Acciones que la app puede permitir o no según el rol
enum class Permiso {
    CREAR_SOLICITUD,
    VER_TODAS_LAS_SOLICITUDES,
    CAMBIAR_ESTADO,
    ELIMINAR_SOLICITUD,
    VER_RESUMEN,
    GESTIONAR_USUARIOS
}

// Clase base de los 4 roles (herencia): cada subclase define SUS permisos (polimorfismo).
// La pantalla solo pregunta rol.puede(...) sin saber qué rol es: cada objeto responde lo suyo.
sealed class Rol(val codigo: String, val nombreVisible: String) {

    abstract fun permisos(): Set<Permiso>

    fun puede(permiso: Permiso): Boolean = permiso in permisos()

    // Crea y sigue sus propias solicitudes
    object Cliente : Rol("CLIENTE", "Cliente") {
        override fun permisos() = setOf(Permiso.CREAR_SOLICITUD)
    }

    // Atiende las solicitudes de todos y cambia su estado
    object Tecnico : Rol("TECNICO", "Técnico") {
        override fun permisos() = setOf(Permiso.VER_TODAS_LAS_SOLICITUDES, Permiso.CAMBIAR_ESTADO)
    }

    // Revisa todas las solicitudes y el resumen
    object Supervisor : Rol("SUPERVISOR", "Supervisor") {
        override fun permisos() = setOf(Permiso.VER_TODAS_LAS_SOLICITUDES, Permiso.VER_RESUMEN)
    }

    // Puede hacer todo, incluso gestionar usuarios y roles
    object Administrador : Rol("ADMINISTRADOR", "Administrador") {
        override fun permisos() = Permiso.entries.toSet()
    }

    companion object {
        val todos: List<Rol> = listOf(Cliente, Tecnico, Supervisor, Administrador)

        // Si llega un texto desconocido se usa el rol con menos permisos
        fun desde(codigo: String): Rol = todos.firstOrNull { it.codigo == codigo } ?: Cliente
    }
}
