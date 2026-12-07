package com.example.solicitudes.repository

import com.example.solicitudes.data.model.LoginPeticion
import com.example.solicitudes.data.model.PerfilPeticion
import com.example.solicitudes.data.model.RecuperarPeticion
import com.example.solicitudes.data.model.RegistroPeticion
import com.example.solicitudes.data.model.Usuario
import com.example.solicitudes.remote.RetrofitInstance
import com.example.solicitudes.remote.UsuarioApiService
import retrofit2.HttpException
import retrofit2.Response

// Este repositorio accede al microservicio ms-usuarios usando Retrofit
class UsuarioRepository(
    private val api: UsuarioApiService = RetrofitInstance.apiUsuarios
) {

    suspend fun login(correo: String, clave: String): Usuario =
        api.login(LoginPeticion(correo, clave))

    suspend fun registrar(datos: RegistroPeticion): Usuario =
        api.registrar(datos)

    suspend fun recuperarClave(datos: RecuperarPeticion) =
        exigirExito(api.recuperarClave(datos))

    suspend fun actualizarPerfil(id: Long, datos: PerfilPeticion, idSolicitante: Long): Usuario =
        api.actualizarPerfil(id, datos, idSolicitante)

    suspend fun listar(idSolicitante: Long): List<Usuario> =
        api.listar(idSolicitante)

    suspend fun cambiarRol(id: Long, rol: String, idSolicitante: Long): Usuario =
        api.cambiarRol(id, rol, idSolicitante)

    suspend fun eliminar(id: Long, idSolicitante: Long) =
        exigirExito(api.eliminar(id, idSolicitante))

    // Las respuestas sin cuerpo (204) llegan como Response: si no fue exitosa se lanza
    // la misma HttpException que lanzan los demás endpoints, así el ViewModel trata todo igual
    private fun exigirExito(respuesta: Response<Unit>) {
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }
}
