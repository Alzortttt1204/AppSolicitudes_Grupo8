package com.example.solicitudes.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

// DAO (Data Access Object): las consultas SQL de la tabla local. Room genera el código al compilar.
@Dao
abstract class SolicitudDao {

    @Query("SELECT * FROM solicitudes_guardadas ORDER BY id DESC")
    abstract suspend fun todas(): List<SolicitudEntity>

    @Query("SELECT * FROM solicitudes_guardadas WHERE usuarioId = :usuarioId ORDER BY id DESC")
    abstract suspend fun deUsuario(usuarioId: Long): List<SolicitudEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertar(solicitudes: List<SolicitudEntity>)

    @Query("DELETE FROM solicitudes_guardadas")
    abstract suspend fun borrarTodas()

    @Query("DELETE FROM solicitudes_guardadas WHERE usuarioId = :usuarioId")
    abstract suspend fun borrarDeUsuario(usuarioId: Long)

    // @Transaction: borrar e insertar ocurren juntos (si algo falla, no queda a medias)
    @Transaction
    open suspend fun reemplazarTodas(solicitudes: List<SolicitudEntity>) {
        borrarTodas()
        insertar(solicitudes)
    }

    @Transaction
    open suspend fun reemplazarDeUsuario(usuarioId: Long, solicitudes: List<SolicitudEntity>) {
        borrarDeUsuario(usuarioId)
        insertar(solicitudes)
    }
}
