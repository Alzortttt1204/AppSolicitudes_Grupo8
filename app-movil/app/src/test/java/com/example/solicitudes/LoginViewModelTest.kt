package com.example.solicitudes

import com.example.solicitudes.remote.ErroresApi
import com.example.solicitudes.repository.UsuarioRepository
import com.example.solicitudes.viewmodel.LoginViewModel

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

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest : StringSpec({

    val dispatcher = StandardTestDispatcher()

    beforeSpec { Dispatchers.setMain(dispatcher) }
    afterSpec { Dispatchers.resetMain() }

    "con campos vacíos no llama al servidor y marca ambos errores" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            val testViewModel = LoginViewModel(fakeRepository)

            testViewModel.ingresar()
            advanceUntilIdle()

            testViewModel.estado.value.correoError shouldBe "Campo obligatorio"
            testViewModel.estado.value.claveError shouldBe "Campo obligatorio"
            coVerify(exactly = 0) { fakeRepository.login(any(), any()) }
        }
    }

    "un correo sin formato marca error en el correo" {
        val testViewModel = LoginViewModel(mockk())
        testViewModel.onCorreoChange("cliente.demo.cl")
        testViewModel.onClaveChange("cliente123")

        testViewModel.validarFormulario() shouldBe false
        testViewModel.estado.value.correoError shouldBe "Correo no válido"
    }

    "login correcto deja el usuario listo para la sesión" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            coEvery { fakeRepository.login("cliente@demo.cl", "cliente123") } returns clienteDemo

            val testViewModel = LoginViewModel(fakeRepository)
            testViewModel.onCorreoChange(" cliente@demo.cl ") // con espacios: se envían recortados
            testViewModel.onClaveChange("cliente123")
            testViewModel.ingresar()
            advanceUntilIdle()

            testViewModel.estado.value.usuarioIngresado shouldBe clienteDemo
            testViewModel.estado.value.cargando shouldBe false
            testViewModel.estado.value.errorServidor.shouldBeNull()
        }
    }

    "si el servidor responde 401 muestra correo o clave incorrectos (HttpException)" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            coEvery { fakeRepository.login(any(), any()) } throws errorHttp(401)

            val testViewModel = LoginViewModel(fakeRepository)
            testViewModel.onCorreoChange("cliente@demo.cl")
            testViewModel.onClaveChange("otra")
            testViewModel.ingresar()
            advanceUntilIdle()

            testViewModel.estado.value.errorServidor shouldBe "Correo o clave incorrectos"
            testViewModel.estado.value.usuarioIngresado.shouldBeNull()
        }
    }

    "otro código de error usa el mensaje general" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            coEvery { fakeRepository.login(any(), any()) } throws errorHttp(500)

            val testViewModel = LoginViewModel(fakeRepository)
            testViewModel.onCorreoChange("cliente@demo.cl")
            testViewModel.onClaveChange("cliente123")
            testViewModel.ingresar()
            advanceUntilIdle()

            testViewModel.estado.value.errorServidor shouldBe "Error del servidor (500)"
        }
    }

    "si el servidor está apagado muestra sin conexión (IOException)" {
        runTest(dispatcher) {
            val fakeRepository = mockk<UsuarioRepository>()
            coEvery { fakeRepository.login(any(), any()) } throws IOException("sin red")

            val testViewModel = LoginViewModel(fakeRepository)
            testViewModel.onCorreoChange("cliente@demo.cl")
            testViewModel.onClaveChange("cliente123")
            testViewModel.ingresar()
            advanceUntilIdle()

            testViewModel.estado.value.errorServidor shouldBe ErroresApi.SIN_CONEXION
            testViewModel.estado.value.cargando shouldBe false
        }
    }

    "escribir en un campo borra su error y el error del servidor" {
        val testViewModel = LoginViewModel(mockk())
        testViewModel.validarFormulario()

        testViewModel.onCorreoChange("a")
        testViewModel.onClaveChange("1")

        testViewModel.estado.value.correoError.shouldBeNull()
        testViewModel.estado.value.claveError.shouldBeNull()
        testViewModel.estado.value.errorServidor.shouldBeNull()
    }
})
