package com.example.solicitudes

import com.example.solicitudes.data.model.Permiso
import com.example.solicitudes.data.model.Rol
import com.example.solicitudes.data.model.Usuario
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

// Herencia y polimorfismo: cada subclase de Rol responde distinto a la misma pregunta
class RolTest : StringSpec({

    "el cliente solo puede crear solicitudes" {
        Rol.Cliente.puede(Permiso.CREAR_SOLICITUD) shouldBe true
        Rol.Cliente.puede(Permiso.CAMBIAR_ESTADO) shouldBe false
        Rol.Cliente.puede(Permiso.GESTIONAR_USUARIOS) shouldBe false
    }

    "el técnico ve todas las solicitudes y cambia su estado, pero no crea" {
        Rol.Tecnico.puede(Permiso.VER_TODAS_LAS_SOLICITUDES) shouldBe true
        Rol.Tecnico.puede(Permiso.CAMBIAR_ESTADO) shouldBe true
        Rol.Tecnico.puede(Permiso.CREAR_SOLICITUD) shouldBe false
    }

    "el supervisor ve todas las solicitudes y el resumen, pero no gestiona usuarios" {
        Rol.Supervisor.puede(Permiso.VER_TODAS_LAS_SOLICITUDES) shouldBe true
        Rol.Supervisor.puede(Permiso.VER_RESUMEN) shouldBe true
        Rol.Supervisor.puede(Permiso.GESTIONAR_USUARIOS) shouldBe false
    }

    "el administrador tiene todos los permisos" {
        Permiso.entries.all { Rol.Administrador.puede(it) } shouldBe true
    }

    "la misma llamada da resultados distintos según el objeto (polimorfismo)" {
        val quienesGestionan = Rol.todos.filter { it.puede(Permiso.GESTIONAR_USUARIOS) }
        quienesGestionan shouldBe listOf(Rol.Administrador)
    }

    "desde convierte el texto del servidor en el rol correcto" {
        Rol.desde("TECNICO") shouldBe Rol.Tecnico
        Rol.desde("SUPERVISOR") shouldBe Rol.Supervisor
        Rol.desde("ADMINISTRADOR") shouldBe Rol.Administrador
    }

    "un texto desconocido se trata como cliente (el rol con menos permisos)" {
        Rol.desde("JEFE") shouldBe Rol.Cliente
    }

    "el usuario expone su rol como objeto" {
        Usuario(1, "Ana", "a@b.cl", null, "ADMINISTRADOR").tipoRol shouldBe Rol.Administrador
        Rol.Tecnico.nombreVisible shouldBe "Técnico"
    }
})
