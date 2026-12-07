package com.example.solicitudes.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.solicitudes.data.model.Solicitud

// Entidad de Room: cada objeto es una fila de la tabla local "solicitudes_guardadas" (SQLite del teléfono).
// Es una copia de lo último que respondió el microservicio, para mostrarla sin conexión.
@Entity(tableName = "solicitudes_guardadas")
data class SolicitudEntity(
    @PrimaryKey val id: Long,
    val codigo: String?,
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val servicio: String,
    val estado: String?,
    val fechaHora: String?,
    val evidenciaUri: String?,
    val usuarioId: Long?,
    val usuarioNombre: String?
) {
    fun aSolicitud() = Solicitud(
        id = id,
        codigo = codigo,
        titulo = titulo,
        descripcion = descripcion,
        categoria = categoria,
        servicio = servicio,
        estado = estado,
        fechaHora = fechaHora,
        evidenciaUri = evidenciaUri,
        usuarioId = usuarioId,
        usuarioNombre = usuarioNombre
    )

    companion object {
        // Las solicitudes que vienen del servidor siempre traen id
        fun desde(s: Solicitud) = SolicitudEntity(
            id = s.id ?: 0L,
            codigo = s.codigo,
            titulo = s.titulo,
            descripcion = s.descripcion,
            categoria = s.categoria,
            servicio = s.servicio,
            estado = s.estado,
            fechaHora = s.fechaHora,
            evidenciaUri = s.evidenciaUri,
            usuarioId = s.usuarioId,
            usuarioNombre = s.usuarioNombre
        )
    }
}
