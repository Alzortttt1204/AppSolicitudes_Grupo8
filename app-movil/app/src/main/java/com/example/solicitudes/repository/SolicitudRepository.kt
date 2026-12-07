package com.example.solicitudes.repository

import com.example.solicitudes.data.local.SolicitudDao
import com.example.solicitudes.data.local.SolicitudEntity
import com.example.solicitudes.data.model.Solicitud
import com.example.solicitudes.remote.ApiService
import com.example.solicitudes.remote.RetrofitInstance

// Este repositorio accede a los datos del microservicio usando Retrofit
// y guarda una copia en Room (dao) para poder mostrarla sin conexión
class SolicitudRepository(
    private val api: ApiService = RetrofitInstance.api,
    private val dao: SolicitudDao? = null
) {

    // usuarioId = null: todas (técnico, supervisor, administrador). Con id: solo las de ese cliente.
    // Si el servidor responde, la lista se guarda en el teléfono reemplazando la copia anterior
    suspend fun getSolicitudes(usuarioId: Long? = null): List<Solicitud> {
        val lista = api.getSolicitudes(usuarioId)
        val filas = lista.map { SolicitudEntity.desde(it) }
        if (usuarioId == null) dao?.reemplazarTodas(filas) else dao?.reemplazarDeUsuario(usuarioId, filas)
        return lista
    }

    // Lo último que se guardó en el teléfono (se usa cuando no hay conexión)
    suspend fun getSolicitudesGuardadas(usuarioId: Long? = null): List<Solicitud> {
        val filas = if (usuarioId == null) dao?.todas() else dao?.deUsuario(usuarioId)
        return filas.orEmpty().map { it.aSolicitud() }
    }

    suspend fun crearSolicitud(solicitud: Solicitud): Solicitud {
        return api.crearSolicitud(solicitud)
    }

    suspend fun actualizarSolicitud(id: Long, solicitud: Solicitud): Solicitud {
        return api.actualizarSolicitud(id, solicitud)
    }

    suspend fun cambiarEstado(id: Long, estado: String): Solicitud {
        return api.cambiarEstado(id, estado)
    }

    // Devuelve true si el microservicio respondió OK (204)
    suspend fun eliminarSolicitud(id: Long): Boolean {
        return api.eliminarSolicitud(id).isSuccessful
    }
}
