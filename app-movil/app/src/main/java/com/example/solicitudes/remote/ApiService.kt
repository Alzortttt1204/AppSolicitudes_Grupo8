package com.example.solicitudes.remote

import com.example.solicitudes.data.model.Solicitud
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Esta interfaz define los endpoints HTTP del microservicio ms-solicitudes
interface ApiService {

    // GET: lista todas las solicitudes, o solo las de un usuario (?usuarioId=4).
    // Si usuarioId es null, Retrofit no agrega el parámetro
    @GET("api/solicitudes")
    suspend fun getSolicitudes(@Query("usuarioId") usuarioId: Long? = null): List<Solicitud>

    // POST: crea una solicitud nueva
    @POST("api/solicitudes")
    suspend fun crearSolicitud(@Body solicitud: Solicitud): Solicitud

    // PUT: actualiza la solicitud con ese id
    @PUT("api/solicitudes/{id}")
    suspend fun actualizarSolicitud(@Path("id") id: Long, @Body solicitud: Solicitud): Solicitud

    // PUT: cambia solo el estado (técnico y administrador)
    @PUT("api/solicitudes/{id}/estado")
    suspend fun cambiarEstado(@Path("id") id: Long, @Query("estado") estado: String): Solicitud

    // DELETE: elimina la solicitud con ese id (el microservicio responde 204 sin contenido)
    @DELETE("api/solicitudes/{id}")
    suspend fun eliminarSolicitud(@Path("id") id: Long): Response<Unit>
}
