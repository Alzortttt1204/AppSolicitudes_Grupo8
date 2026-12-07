package com.example.solicitudes

import com.example.solicitudes.data.model.Solicitud
import com.example.solicitudes.data.model.Usuario
import com.example.solicitudes.remote.ErroresApi
import com.example.solicitudes.repository.SolicitudRepository
import com.example.solicitudes.viewmodel.SolicitudViewModel

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import java.io.IOException

// Solicitudes según el rol de quien inició sesión, cambio de estado y copia sin conexión (Room)
@OptIn(ExperimentalCoroutinesApi::class)
class SolicitudRolesTest : StringSpec({

    val dispatcher = StandardTestDispatcher()

    beforeSpec { Dispatchers.setMain(dispatcher) }
    afterSpec { Dispatchers.resetMain() }

    val tecnico = Usuario(3, "Tomás Técnico", "tecnico@demo.cl", null, "TECNICO")
    val supervisor = Usuario(2, "Sergio Supervisor", "supervisor@demo.cl", null, "SUPERVISOR")

    // Solicitud creada por el cliente de prueba (id 4)
    val delCliente = Solicitud(
        id = 10, codigo = "SOL-CCCC0001", titulo = "Correo caído", descripcion = "No llegan los correos",
        categoria = "Soporte de correo", servicio = "Correo", estado = "Recibida",
        usuarioId = 4, usuarioNombre = "Carla Cliente"
    )
    // Solicitud de otro cliente (id 7)
    val deOtro = delCliente.copy(id = 11, codigo = "SOL-OOOO0002", usuarioId = 7, usuarioNombre = "Otro", estado = "Resuelta")

    fun repositorio(): SolicitudRepository {
        val repo = mockk<SolicitudRepository>()
        coEvery { repo.getSolicitudes(any()) } returns listOf(delCliente, deOtro)
        coEvery { repo.getSolicitudes(4) } returns listOf(delCliente)
        return repo
    }

    // ---------- Qué lista ve cada rol ----------

    "el cliente solo pide sus propias solicitudes" {
        runTest(dispatcher) {
            val repo = repositorio()
            val vm = SolicitudViewModel(repo)

            vm.configurarSesion(clienteDemo)
            advanceUntilIdle()

            coVerify { repo.getSolicitudes(4) }
            vm.solicitudes.value shouldBe listOf(delCliente)
        }
    }

    "técnico y supervisor ven todas las solicitudes" {
        runTest(dispatcher) {
            val repo = repositorio()
            val vm = SolicitudViewModel(repo)

            vm.configurarSesion(tecnico)
            advanceUntilIdle()
            vm.solicitudes.value shouldBe listOf(delCliente, deOtro)

            vm.configurarSesion(supervisor)
            advanceUntilIdle()
            coVerify(exactly = 2) { repo.getSolicitudes(null) }
        }
    }

    "al cerrar sesión se borra la lista y no se pide nada al servidor" {
        runTest(dispatcher) {
            val repo = repositorio()
            val vm = SolicitudViewModel(repo)
            vm.configurarSesion(clienteDemo)
            advanceUntilIdle()

            vm.configurarSesion(null)
            advanceUntilIdle()

            vm.solicitudes.value shouldBe emptyList()
            coVerify(exactly = 1) { repo.getSolicitudes(any()) }
        }
    }

    // ---------- Permisos ----------

    "el cliente crea, edita y elimina lo suyo, pero no lo de otros ni cambia estados" {
        val vm = SolicitudViewModel(repositorio())
        vm.configurarSesion(clienteDemo)

        vm.puedeCrear() shouldBe true
        vm.puedeVerResumen() shouldBe false

        vm.editarSolicitud(delCliente)
        vm.puedeEditar() shouldBe true
        vm.puedeEliminar() shouldBe true
        vm.puedeCambiarEstado() shouldBe false

        vm.editarSolicitud(deOtro)
        vm.puedeEditar() shouldBe false
        vm.puedeEliminar() shouldBe false
    }

    "el técnico cambia el estado pero no edita ni crea" {
        val vm = SolicitudViewModel(repositorio())
        vm.configurarSesion(tecnico)

        vm.puedeCrear() shouldBe false
        vm.editarSolicitud(delCliente)
        vm.puedeCambiarEstado() shouldBe true
        vm.puedeEditar() shouldBe false
        vm.puedeEliminar() shouldBe false
    }

    "el supervisor solo mira y ve el resumen" {
        val vm = SolicitudViewModel(repositorio())
        vm.configurarSesion(supervisor)

        vm.puedeVerResumen() shouldBe true
        vm.editarSolicitud(delCliente)
        vm.puedeEditar() shouldBe false
        vm.puedeCambiarEstado() shouldBe false
    }

    "el administrador puede todo, incluso con solicitudes de otros" {
        val vm = SolicitudViewModel(repositorio())
        vm.configurarSesion(adminDemo)

        vm.editarSolicitud(deOtro)
        vm.puedeEditar() shouldBe true
        vm.puedeEliminar() shouldBe true
        vm.puedeCambiarEstado() shouldBe true
        vm.puedeVerResumen() shouldBe true
    }

    "sin sesión no se permite nada" {
        val vm = SolicitudViewModel(repositorio())
        vm.puedeCrear() shouldBe false
        vm.editarSolicitud(delCliente)
        vm.puedeEditar() shouldBe false
    }

    "el resumen cuenta cuántas hay en cada estado" {
        val vm = SolicitudViewModel(repositorio())
        vm.resumen(listOf(delCliente, deOtro, delCliente.copy(id = 12))) shouldBe
            mapOf("Recibida" to 2, "En proceso" to 0, "Resuelta" to 1, "Cerrada" to 0)
    }

    // ---------- Dueño de la solicitud ----------

    "una solicitud nueva queda a nombre de quien inició sesión" {
        runTest(dispatcher) {
            val repo = repositorio()
            coEvery { repo.crearSolicitud(any()) } returns delCliente
            val vm = SolicitudViewModel(repo)
            vm.configurarSesion(clienteDemo)
            vm.onTituloChange("Correo caído")
            vm.onDescripcionChange("No llegan los correos")
            vm.onCategoriaChange("Soporte de correo")
            vm.onServicioChange("Correo")

            vm.guardar()
            advanceUntilIdle()

            coVerify { repo.crearSolicitud(match { it.usuarioId == 4L && it.usuarioNombre == "Carla Cliente" }) }
        }
    }

    "si el administrador edita la solicitud de otro, el dueño no cambia" {
        runTest(dispatcher) {
            val repo = repositorio()
            coEvery { repo.actualizarSolicitud(any(), any()) } returns deOtro
            val vm = SolicitudViewModel(repo)
            vm.configurarSesion(adminDemo)
            vm.editarSolicitud(deOtro)

            vm.guardar()
            advanceUntilIdle()

            coVerify { repo.actualizarSolicitud(11, match { it.usuarioId == 7L && it.usuarioNombre == "Otro" }) }
        }
    }

    "guardar con datos rechazados (HttpException 400) muestra el mensaje del código" {
        runTest(dispatcher) {
            val repo = repositorio()
            coEvery { repo.crearSolicitud(any()) } throws errorHttp(400)
            val vm = SolicitudViewModel(repo)

            vm.guardar()
            advanceUntilIdle()

            vm.estado.value.errorServidor shouldBe "Revisa los datos ingresados"
            vm.estado.value.guardando shouldBe false
        }
    }

    // ---------- Cambiar estado ----------

    "cambiar estado actualiza la solicitud y avisa" {
        runTest(dispatcher) {
            val repo = repositorio()
            val enProceso = delCliente.copy(estado = "En proceso")
            coEvery { repo.cambiarEstado(10, "En proceso") } returns enProceso
            val vm = SolicitudViewModel(repo)
            vm.configurarSesion(tecnico)
            vm.editarSolicitud(delCliente)

            vm.cambiarEstado("En proceso")
            advanceUntilIdle()

            vm.estado.value.solicitudEditando shouldBe enProceso
            vm.estado.value.mensajeExito shouldBe "Estado: En proceso"
            vm.estado.value.guardando shouldBe false
        }
    }

    "cambiar estado con error HTTP o sin conexión muestra el mensaje" {
        runTest(dispatcher) {
            val repo = repositorio()
            coEvery { repo.cambiarEstado(any(), any()) } throws errorHttp(404)
            val vm = SolicitudViewModel(repo)
            vm.editarSolicitud(delCliente)

            vm.cambiarEstado("Resuelta")
            advanceUntilIdle()
            vm.estado.value.errorServidor shouldBe "El registro ya no existe"

            coEvery { repo.cambiarEstado(any(), any()) } throws IOException()
            vm.cambiarEstado("Resuelta")
            advanceUntilIdle()
            vm.estado.value.errorServidor shouldBe ErroresApi.SIN_CONEXION
        }
    }

    "cambiar estado sin una solicitud abierta no llama al servidor" {
        runTest(dispatcher) {
            val repo = repositorio()
            val vm = SolicitudViewModel(repo)

            vm.cambiarEstado("Resuelta")
            advanceUntilIdle()

            coVerify(exactly = 0) { repo.cambiarEstado(any(), any()) }
        }
    }

    "eliminar con error HTTP muestra el mensaje del código" {
        runTest(dispatcher) {
            val repo = repositorio()
            coEvery { repo.eliminarSolicitud(any()) } throws errorHttp(500)
            val vm = SolicitudViewModel(repo)
            vm.editarSolicitud(delCliente)

            vm.eliminar()
            advanceUntilIdle()

            vm.estado.value.errorServidor shouldBe "Error del servidor (500)"
        }
    }

    // ---------- Sin conexión: copia guardada en Room ----------

    "sin conexión se muestran las solicitudes guardadas en el teléfono" {
        runTest(dispatcher) {
            val repo = repositorio()
            coEvery { repo.getSolicitudes(4) } throws IOException()
            coEvery { repo.getSolicitudesGuardadas(4) } returns listOf(delCliente)
            val vm = SolicitudViewModel(repo)

            vm.configurarSesion(clienteDemo)
            advanceUntilIdle()

            vm.solicitudes.value shouldBe listOf(delCliente)
            vm.sinConexion.value shouldBe true
            vm.errorLista.value.shouldBeNull()
        }
    }

    "cuando vuelve la conexión se quita el aviso" {
        runTest(dispatcher) {
            val repo = repositorio()
            coEvery { repo.getSolicitudes(4) } throws IOException()
            coEvery { repo.getSolicitudesGuardadas(4) } returns listOf(delCliente)
            val vm = SolicitudViewModel(repo)
            vm.configurarSesion(clienteDemo)
            advanceUntilIdle()

            coEvery { repo.getSolicitudes(4) } returns listOf(delCliente)
            vm.cargarSolicitudes()
            advanceUntilIdle()

            vm.sinConexion.value shouldBe false
        }
    }

    "si el servidor responde con error la lista muestra el mensaje del código" {
        runTest(dispatcher) {
            val repo = repositorio()
            coEvery { repo.getSolicitudes(null) } throws errorHttp(500)
            val vm = SolicitudViewModel(repo)

            vm.configurarSesion(tecnico)
            advanceUntilIdle()

            vm.errorLista.value shouldBe "Error del servidor (500)"
        }
    }
})
