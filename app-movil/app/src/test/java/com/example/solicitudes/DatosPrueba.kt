package com.example.solicitudes

import com.example.solicitudes.data.model.Usuario
import io.mockk.every
import io.mockk.mockk
import retrofit2.HttpException
import retrofit2.Response

// Datos y errores simulados que comparten los tests de usuarios

val clienteDemo = Usuario(4, "Carla Cliente", "cliente@demo.cl", "912345678", "CLIENTE")
val adminDemo = Usuario(1, "Ana Administradora", "admin@demo.cl", null, "ADMINISTRADOR")

// Lo mismo que lanza Retrofit cuando el servidor responde con un código de error (401, 409...)
// (la respuesta del servidor se simula con MockK; la excepción es la real de Retrofit)
fun errorHttp(codigo: Int): HttpException = HttpException(respuestaFallida(codigo))

fun respuestaFallida(codigo: Int): Response<Unit> = mockk {
    every { code() } returns codigo
    every { message() } returns "error"
    every { isSuccessful } returns false
}
