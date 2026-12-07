package com.example.solicitudes.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Base de datos local de la app (archivo SQLite "solicitudes_local.db" dentro del teléfono)
@Database(entities = [SolicitudEntity::class], version = 1, exportSchema = false)
abstract class BaseDatosLocal : RoomDatabase() {

    abstract fun solicitudDao(): SolicitudDao

    companion object {
        @Volatile
        private var instancia: BaseDatosLocal? = null

        // Singleton: toda la app usa la misma conexión a la base de datos
        fun obtener(context: Context): BaseDatosLocal =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    BaseDatosLocal::class.java,
                    "solicitudes_local.db"
                ).build().also { instancia = it }
            }
    }
}
