package com.example.solicitudes

import com.example.solicitudes.data.model.PerfilPeticion
import com.example.solicitudes.data.model.Permiso
import com.example.solicitudes.data.model.Rol
import com.example.solicitudes.remote.ErroresApi
import com.example.solicitudes.repository.UsuarioRepository
import com.example.solicitudes.viewmodel.PerfilViewModel
import com.example.solicitudes.viewmodel.SesionViewModel
import com.example.solicitudes.viewmodel.UsuariosViewModel

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class PerfilUsuariosViewModelTest : StringSpec({

    val dispatcher = StandardTestDispatcher()

    beforeSpec { Dispatchers.setMain(dispatcher) }
    afterSpec { Dispatchers.resetMain() }

    // ---------- Sesión ----------

    "la sesión guarda el usuario, responde permisos según su rol y se cierra" {
        val sesion = SesionViewModel()
        sesion.puede(Permiso.CREAR_SOLICITUD) shouldBe false // sin sesión no se permite nada

        sesion.iniciarSesion(clienteDemo)
        sesion.usuario.value shouldBe clienteDemo
        sesion.puede(Permiso.CREAR_SOLICITUD) shouldBe true
        sesion.puede(Permiso.GESTIONAR_USUARIOS) shouldBe false

        sesion.actualizarUsuario(clienteDemo.copy(nombre = "Carla C."))
        sesion.usuario.value?.nombre shouldBe "Carla C."

        sesion.cerrarSesion()
        sesion.usuario.value.shouldBeNull()
    }

    // ---------- Perfil ----------

    "cargar llena el formulario con los datos del usuario" {
        val vm = PerfilViewModel(mockk())
        vm.cargar(adminDemo) // teléfono null

        vm.estado.value.nombre shouldBe "Ana Administradora"
        vm.estado.value.telefono shouldBe ""
    }

    "perfil con nombre vacío o teléfono inválido no se guarda" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            val vm = PerfilViewModel(fakeRepository)
            vm.onNombreChange(" ")
            vm.onTelefonoChange("12")

            vm.guardar(4)
            advanceUntilIdle()

            vm.estado.value.nombreError shouldBe "Campo obligatorio"
            vm.estado.value.telefonoError shouldBe "Debe tener entre 8 y 12 dígitos"
            coVerify(exactly = 0) { fakeRepository.actualizarPerfil(any(), any(), any()) }
        }
    }

    "guardar perfil envía el propio id como solicitante y devuelve el usuario actualizado" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            val actualizado = clienteDemo.copy(nombre = "Carla C.")
            coEvery {
                fakeRepository.actualizarPerfil(4, PerfilPeticion("Carla C.", "912345678"), 4)
            } returns actualizado

            val vm = PerfilViewModel(fakeRepository)
            vm.cargar(clienteDemo)
            vm.onNombreChange("Carla C. ")
            vm.guardar(4)
            advanceUntilIdle()

            vm.estado.value.usuarioActualizado shouldBe actualizado
            vm.estado.value.cargando shouldBe false
        }
    }

    "perfil: error HTTP y sin conexión muestran su mensaje" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            coEvery { fakeRepository.actualizarPerfil(any(), any(), any()) } throws errorHttp(403)

            val vm = PerfilViewModel(fakeRepository)
            vm.cargar(clienteDemo)
            vm.guardar(4)
            advanceUntilIdle()
            vm.estado.value.errorServidor shouldBe "No tienes permisos para esta acción"

            coEvery { fakeRepository.actualizarPerfil(any(), any(), any()) } throws IOException()
            vm.onTelefonoChange("987654321") // escribir limpia el error anterior
            vm.estado.value.errorServidor.shouldBeNull()
            vm.guardar(4)
            advanceUntilIdle()
            vm.estado.value.errorServidor shouldBe ErroresApi.SIN_CONEXION
        }
    }

    // ---------- Administración de usuarios ----------

    "el administrador carga la lista de usuarios" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            coEvery { fakeRepository.listar(1) } returns listOf(adminDemo, clienteDemo)

            val vm = UsuariosViewModel(fakeRepository)
            vm.cargar(1)
            advanceUntilIdle()

            vm.estado.value.usuarios shouldBe listOf(adminDemo, clienteDemo)
            vm.estado.value.cargando shouldBe false
            vm.estado.value.error.shouldBeNull()
        }
    }

    "si quien pide la lista no es administrador (403) se muestra el error" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            coEvery { fakeRepository.listar(4) } throws errorHttp(403)

            val vm = UsuariosViewModel(fakeRepository)
            vm.cargar(4)
            advanceUntilIdle()

            vm.estado.value.error shouldBe "No tienes permisos para esta acción"
            vm.estado.value.usuarios shouldBe emptyList()
        }
    }

    "lista sin conexión muestra el error de red" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            coEvery { fakeRepository.listar(any()) } throws IOException()

            val vm = UsuariosViewModel(fakeRepository)
            vm.cargar(1)
            advanceUntilIdle()

            vm.estado.value.error shouldBe ErroresApi.SIN_CONEXION
        }
    }

    "cambiar rol reemplaza solo a ese usuario en la lista" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            val ahoraTecnico = clienteDemo.copy(rol = "TECNICO")
            coEvery { fakeRepository.listar(1) } returns listOf(adminDemo, clienteDemo)
            coEvery { fakeRepository.cambiarRol(4, "TECNICO", 1) } returns ahoraTecnico

            val vm = UsuariosViewModel(fakeRepository)
            vm.cargar(1)
            advanceUntilIdle()
            vm.cambiarRol(4, Rol.Tecnico, 1)
            advanceUntilIdle()

            vm.estado.value.usuarios shouldBe listOf(adminDemo, ahoraTecnico)
            vm.estado.value.mensaje shouldBe "Rol de Carla Cliente: Técnico"

            vm.limpiarMensaje()
            vm.estado.value.mensaje.shouldBeNull()
        }
    }

    "cambiar rol con error HTTP o sin red no modifica la lista" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            coEvery { fakeRepository.listar(1) } returns listOf(adminDemo, clienteDemo)
            coEvery { fakeRepository.cambiarRol(any(), any(), any()) } throws errorHttp(404)

            val vm = UsuariosViewModel(fakeRepository)
            vm.cargar(1)
            advanceUntilIdle()
            vm.cambiarRol(4, Rol.Supervisor, 1)
            advanceUntilIdle()
            vm.estado.value.error shouldBe "El registro ya no existe"

            coEvery { fakeRepository.cambiarRol(any(), any(), any()) } throws IOException()
            vm.cambiarRol(4, Rol.Supervisor, 1)
            advanceUntilIdle()
            vm.estado.value.error shouldBe ErroresApi.SIN_CONEXION
            vm.estado.value.usuarios shouldBe listOf(adminDemo, clienteDemo)
        }
    }

    "eliminar quita al usuario de la lista" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            coEvery { fakeRepository.listar(1) } returns listOf(adminDemo, clienteDemo)
            coEvery { fakeRepository.eliminar(4, 1) } just runs

            val vm = UsuariosViewModel(fakeRepository)
            vm.cargar(1)
            advanceUntilIdle()
            vm.eliminar(4, 1)
            advanceUntilIdle()

            vm.estado.value.usuarios shouldBe listOf(adminDemo)
            vm.estado.value.mensaje shouldBe "Usuario eliminado"
        }
    }

    "eliminar con error HTTP o sin red mantiene la lista y muestra el error" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            coEvery { fakeRepository.listar(1) } returns listOf(adminDemo, clienteDemo)
            coEvery { fakeRepository.eliminar(any(), any()) } throws errorHttp(403)

            val vm = UsuariosViewModel(fakeRepository)
            vm.cargar(1)
            advanceUntilIdle()
            vm.eliminar(1, 1)
            advanceUntilIdle()
            vm.estado.value.error shouldBe "No tienes permisos para esta acción"

            coEvery { fakeRepository.eliminar(any(), any()) } throws IOException()
            vm.eliminar(4, 1)
            advanceUntilIdle()
            vm.estado.value.error shouldBe ErroresApi.SIN_CONEXION
            vm.estado.value.usuarios shouldBe listOf(adminDemo, clienteDemo)
        }
    }
})
