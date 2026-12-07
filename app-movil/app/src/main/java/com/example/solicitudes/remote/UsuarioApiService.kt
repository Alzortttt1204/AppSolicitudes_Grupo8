package com.example.solicitudes.remote

import com.example.solicitudes.data.model.LoginPeticion
import com.example.solicitudes.data.model.PerfilPeticion
import com.example.solicitudes.data.model.RecuperarPeticion
import com.example.solicitudes.data.model.RegistroPeticion
import com.example.solicitudes.data.model.Usuario
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Endpoints del microservicio ms-usuarios (puerto 8081).
// X-Usuario-Id dice quién hace la petición, para que el servidor revise su rol.
interface UsuarioApiService {

    @POST("api/usuarios/registro")
    suspend fun registrar(@Body datos: RegistroPeticion): Usuario

    @POST("api/usuarios/login")
    suspend fun login(@Body datos: LoginPeticion): Usuario

    // Responde 204 sin contenido
    @POST("api/usuarios/recuperar")
    suspend fun recuperarClave(@Body datos: RecuperarPeticion): Response<Unit>

    @PUT("api/usuarios/{id}")
    suspend fun actualizarPerfil(
        @Path("id") id: Long,
        @Body datos: PerfilPeticion,
        @Header("X-Usuario-Id") idSolicitante: Long
    ): Usuario

    // Solo administrador
    @GET("api/usuarios")
    suspend fun listar(@Header("X-Usuario-Id") idSolicitante: Long): List<Usuario>

    // Solo administrador
    @PUT("api/usuarios/{id}/rol")
    suspend fun cambiarRol(
        @Path("id") id: Long,
        @Query("rol") rol: String,
        @Header("X-Usuario-Id") idSolicitante: Long
    ): Usuario

    // Solo administrador. Responde 204 sin contenido
    @DELETE("api/usuarios/{id}")
    suspend fun eliminar(
        @Path("id") id: Long,
        @Header("X-Usuario-Id") idSolicitante: Long
    ): Response<Unit>
}
