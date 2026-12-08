package com.example.solicitudes

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.solicitudes.data.local.BaseDatosLocal
import com.example.solicitudes.data.local.SolicitudDao
import com.example.solicitudes.data.local.SolicitudEntity
import com.example.solicitudes.data.model.Solicitud
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

// Prueba instrumentada: corre en el emulador o teléfono, con el SQLite real de Android.
// Usa una base de datos en memoria, así no toca la copia local que guarda la app.
@RunWith(AndroidJUnit4::class)
class SolicitudDaoTest {

    private lateinit var db: BaseDatosLocal
    private lateinit var dao: SolicitudDao

    private fun solicitud(id: Long, usuarioId: Long?, titulo: String = "Solicitud $id") = SolicitudEntity(
        id = id,
        codigo = "SOL-$id",
        titulo = titulo,
        descripcion = "Descripción de la solicitud $id",
        categoria = "Consulta",
        servicio = "Sitio web",
        estado = "Recibida",
        fechaHora = "2026-12-01 10:00",
        evidenciaUri = null,
        usuarioId = usuarioId,
        usuarioNombre = "Usuario $usuarioId"
    )

    @Before
    fun crearBaseDeDatos() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            BaseDatosLocal::class.java
        ).build()
        dao = db.solicitudDao()
    }

    @After
    fun cerrarBaseDeDatos() {
        db.close()
    }

    @Test
    fun insertarYLeerTodasOrdenadasPorIdDescendente() = runBlocking {
        dao.insertar(listOf(solicitud(1, 10), solicitud(3, 10), solicitud(2, 20)))

        val todas = dao.todas()

        assertEquals(listOf(3L, 2L, 1L), todas.map { it.id })
    }

    @Test
    fun deUsuarioDevuelveSoloLasDeEseUsuario() = runBlocking {
        dao.insertar(listOf(solicitud(1, 10), solicitud(2, 20), solicitud(3, 10)))

        val delUsuario10 = dao.deUsuario(10)

        assertEquals(listOf(3L, 1L), delUsuario10.map { it.id })
        assertTrue(delUsuario10.all { it.usuarioId == 10L })
    }

    @Test
    fun insertarConElMismoIdReemplazaLaFila() = runBlocking {
        dao.insertar(listOf(solicitud(1, 10, titulo = "Título viejo")))
        dao.insertar(listOf(solicitud(1, 10, titulo = "Título nuevo")))

        val todas = dao.todas()

        assertEquals(1, todas.size)
        assertEquals("Título nuevo", todas.first().titulo)
    }

    @Test
    fun reemplazarTodasBorraLoAnteriorYGuardaLoNuevo() = runBlocking {
        dao.insertar(listOf(solicitud(1, 10), solicitud(2, 20)))

        dao.reemplazarTodas(listOf(solicitud(5, 30)))

        assertEquals(listOf(5L), dao.todas().map { it.id })
    }

    @Test
    fun reemplazarDeUsuarioNoTocaLasDeOtrosUsuarios() = runBlocking {
        dao.insertar(listOf(solicitud(1, 10), solicitud(2, 20)))

        dao.reemplazarDeUsuario(10, listOf(solicitud(3, 10)))

        assertEquals(listOf(3L, 2L), dao.todas().map { it.id })
        assertEquals(listOf(3L), dao.deUsuario(10).map { it.id })
    }

    @Test
    fun laEntidadSeConvierteEnSolicitudSinPerderDatos() = runBlocking {
        val original = Solicitud(
            id = 7, codigo = "SOL-7", titulo = "Arreglar formulario", descripcion = "El botón no responde",
            categoria = "Soporte", servicio = "Sitio web", estado = "En proceso",
            fechaHora = "2026-12-02 09:30", evidenciaUri = null, usuarioId = 4, usuarioNombre = "Ana"
        )

        dao.insertar(listOf(SolicitudEntity.desde(original)))
        val leida = dao.todas().first().aSolicitud()

        assertEquals(original, leida)
    }
}
