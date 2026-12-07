package com.example.solicitudes

import com.example.solicitudes.data.model.RecuperarPeticion
import com.example.solicitudes.data.model.RegistroPeticion
import com.example.solicitudes.remote.ErroresApi
import com.example.solicitudes.repository.UsuarioRepository
import com.example.solicitudes.viewmodel.RecuperarViewModel
import com.example.solicitudes.viewmodel.RegistroViewModel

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
class RegistroRecuperarViewModelTest : StringSpec({

    val dispatcher = StandardTestDispatcher()

    beforeSpec { Dispatchers.setMain(dispatcher) }
    afterSpec { Dispatchers.resetMain() }

    // Llena el registro con datos válidos
    fun RegistroViewModel.llenar(confirmar: String = "clave123") {
        onNombreChange(" Carla Cliente ")
        onCorreoChange("carla@demo.cl")
        onTelefonoChange("912345678")
        onClaveChange("clave123")
        onConfirmarClaveChange(confirmar)
        onRespuestaChange(" Firulais ")
    }

    fun RecuperarViewModel.llenar() {
        onCorreoChange("cliente@demo.cl")
        onRespuestaChange("firulais")
        onNuevaClaveChange("nueva123")
        onConfirmarClaveChange("nueva123")
    }

    // ---------- Registro ----------

    "registro vacío marca todos los obligatorios y no llama al servidor" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            val vm = RegistroViewModel(fakeRepository)

            vm.registrar()
            advanceUntilIdle()

            val e = vm.estado.value
            e.nombreError shouldBe "Campo obligatorio"
            e.correoError shouldBe "Campo obligatorio"
            e.telefonoError.shouldBeNull() // opcional
            e.claveError shouldBe "Campo obligatorio"
            e.confirmarClaveError shouldBe "Campo obligatorio"
            e.respuestaError shouldBe "Campo obligatorio"
            coVerify(exactly = 0) { fakeRepository.registrar(any()) }
        }
    }

    "si las claves no coinciden no se registra" {
        val vm = RegistroViewModel(mockk())
        vm.llenar(confirmar = "otra123")

        vm.validarFormulario() shouldBe false
        vm.estado.value.confirmarClaveError shouldBe "Las claves no coinciden"
    }

    "registro correcto envía los datos recortados y deja el usuario creado" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            val esperado = RegistroPeticion("Carla Cliente", "carla@demo.cl", "912345678", "clave123", "Firulais")
            coEvery { fakeRepository.registrar(esperado) } returns clienteDemo

            val vm = RegistroViewModel(fakeRepository)
            vm.llenar()
            vm.registrar()
            advanceUntilIdle()

            vm.estado.value.usuarioRegistrado shouldBe clienteDemo
            vm.estado.value.cargando shouldBe false
        }
    }

    "correo repetido (409) muestra que ya está registrado" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            coEvery { fakeRepository.registrar(any()) } throws errorHttp(409)

            val vm = RegistroViewModel(fakeRepository)
            vm.llenar()
            vm.registrar()
            advanceUntilIdle()

            vm.estado.value.errorServidor shouldBe "Ese correo ya está registrado"
            vm.estado.value.usuarioRegistrado.shouldBeNull()
        }
    }

    "registro con datos rechazados (400) usa el mensaje general" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            coEvery { fakeRepository.registrar(any()) } throws errorHttp(400)

            val vm = RegistroViewModel(fakeRepository)
            vm.llenar()
            vm.registrar()
            advanceUntilIdle()

            vm.estado.value.errorServidor shouldBe "Revisa los datos ingresados"
        }
    }

    "registro sin conexión muestra el error de red" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            coEvery { fakeRepository.registrar(any()) } throws IOException()

            val vm = RegistroViewModel(fakeRepository)
            vm.llenar()
            vm.registrar()
            advanceUntilIdle()

            vm.estado.value.errorServidor shouldBe ErroresApi.SIN_CONEXION
        }
    }

    "escribir en el registro borra el error de ese campo" {
        val vm = RegistroViewModel(mockk())
        vm.validarFormulario()
        vm.llenar()

        val e = vm.estado.value
        listOf(e.nombreError, e.correoError, e.claveError, e.confirmarClaveError, e.respuestaError)
            .all { it == null } shouldBe true
    }

    // ---------- Recuperar contraseña ----------

    "recuperar vacío marca los errores y no llama al servidor" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            val vm = RecuperarViewModel(fakeRepository)

            vm.recuperar()
            advanceUntilIdle()

            vm.estado.value.correoError shouldBe "Campo obligatorio"
            vm.estado.value.respuestaError shouldBe "Campo obligatorio"
            vm.estado.value.nuevaClaveError shouldBe "Campo obligatorio"
            coVerify(exactly = 0) { fakeRepository.recuperarClave(any()) }
        }
    }

    "recuperar con respuesta correcta cambia la clave" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            coEvery {
                fakeRepository.recuperarClave(RecuperarPeticion("cliente@demo.cl", "firulais", "nueva123"))
            } just runs

            val vm = RecuperarViewModel(fakeRepository)
            vm.llenar()
            vm.recuperar()
            advanceUntilIdle()

            vm.estado.value.claveCambiada shouldBe true
            vm.estado.value.errorServidor.shouldBeNull()
        }
    }

    "recuperar con respuesta incorrecta (401) muestra el error" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            coEvery { fakeRepository.recuperarClave(any()) } throws errorHttp(401)

            val vm = RecuperarViewModel(fakeRepository)
            vm.llenar()
            vm.recuperar()
            advanceUntilIdle()

            vm.estado.value.errorServidor shouldBe "Correo o respuesta incorrectos"
            vm.estado.value.claveCambiada shouldBe false
        }
    }

    "recuperar con otro error HTTP o sin red muestra el mensaje que corresponde" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            coEvery { fakeRepository.recuperarClave(any()) } throws errorHttp(400)

            val vm = RecuperarViewModel(fakeRepository)
            vm.llenar()
            vm.recuperar()
            advanceUntilIdle()
            vm.estado.value.errorServidor shouldBe "Revisa los datos ingresados"

            coEvery { fakeRepository.recuperarClave(any()) } throws IOException()
            vm.recuperar()
            advanceUntilIdle()
            vm.estado.value.errorServidor shouldBe ErroresApi.SIN_CONEXION
        }
    }

    "en recuperar, si la nueva clave no coincide se marca el error" {
        val vm = RecuperarViewModel(mockk())
        vm.llenar()
        vm.onConfirmarClaveChange("distinta")

        vm.validarFormulario() shouldBe false
        vm.estado.value.confirmarClaveError shouldBe "Las claves no coinciden"
    }
})
