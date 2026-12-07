package com.example.solicitudes

import com.example.solicitudes.data.model.LoginPeticion
import com.example.solicitudes.data.model.PerfilPeticion
import com.example.solicitudes.data.model.RecuperarPeticion
import com.example.solicitudes.data.model.RegistroPeticion
import com.example.solicitudes.remote.UsuarioApiService
import com.example.solicitudes.repository.UsuarioRepository

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import retrofit2.HttpException
import retrofit2.Response

// El repositorio solo traspasa las llamadas a la API (simulada con MockK)
class UsuarioRepositoryTest : StringSpec({

    "login, registro, perfil, lista y rol devuelven lo que responde la API" {
        val api = mockk<UsuarioApiService>()
        val registro = RegistroPeticion("Carla", "c@demo.cl", "", "clave123", "firulais")
        val perfil = PerfilPeticion("Carla", "")
        coEvery { api.login(LoginPeticion("c@demo.cl", "clave123")) } returns clienteDemo
        coEvery { api.registrar(registro) } returns clienteDemo
        coEvery { api.actualizarPerfil(4, perfil, 4) } returns clienteDemo
        coEvery { api.listar(1) } returns listOf(adminDemo)
        coEvery { api.cambiarRol(4, "TECNICO", 1) } returns clienteDemo.copy(rol = "TECNICO")

        val repository = UsuarioRepository(api)

        repository.login("c@demo.cl", "clave123") shouldBe clienteDemo
        repository.registrar(registro) shouldBe clienteDemo
        repository.actualizarPerfil(4, perfil, 4) shouldBe clienteDemo
        repository.listar(1) shouldBe listOf(adminDemo)
        repository.cambiarRol(4, "TECNICO", 1).rol shouldBe "TECNICO"
    }

    "recuperar y eliminar responden 204: si salió bien no lanza nada" {
        val api = mockk<UsuarioApiService>()
        val datos = RecuperarPeticion("c@demo.cl", "firulais", "nueva123")
        coEvery { api.recuperarClave(datos) } returns Response.success(204, Unit)
        coEvery { api.eliminar(4, 1) } returns Response.success(204, Unit)

        val repository = UsuarioRepository(api)
        repository.recuperarClave(datos)
        repository.eliminar(4, 1)

        coVerify { api.recuperarClave(datos) }
        coVerify { api.eliminar(4, 1) }
    }

    "si recuperar o eliminar fallan, se lanza HttpException con el código" {
        val api = mockk<UsuarioApiService>()
        coEvery { api.recuperarClave(any()) } returns respuestaFallida(401)
        coEvery { api.eliminar(any(), any()) } returns respuestaFallida(403)

        val repository = UsuarioRepository(api)

        shouldThrow<HttpException> {
            repository.recuperarClave(RecuperarPeticion("c@demo.cl", "otra", "nueva123"))
        }.code() shouldBe 401
        shouldThrow<HttpException> { repository.eliminar(1, 1) }.code() shouldBe 403
    }
})
