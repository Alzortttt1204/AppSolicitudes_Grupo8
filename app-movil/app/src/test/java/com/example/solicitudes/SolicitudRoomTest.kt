package com.example.solicitudes

import com.example.solicitudes.data.local.SolicitudDao
import com.example.solicitudes.data.local.SolicitudEntity
import com.example.solicitudes.data.model.Solicitud
import com.example.solicitudes.remote.ApiService
import com.example.solicitudes.repository.SolicitudRepository

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs

// El repositorio guarda en Room (DAO simulado) lo que responde el microservicio
class SolicitudRoomTest : StringSpec({

    val solicitud = Solicitud(
        id = 10, codigo = "SOL-CCCC0001", titulo = "Correo caído", descripcion = "No llegan los correos",
        categoria = "Soporte de correo", servicio = "Correo", estado = "Recibida",
        fechaHora = "07/12/2026 10:00", evidenciaUri = null, usuarioId = 4, usuarioNombre = "Carla Cliente"
    )
    val fila = SolicitudEntity.desde(solicitud)

    "la entidad de Room conserva todos los datos de la solicitud" {
        fila.id shouldBe 10L
        fila.usuarioId shouldBe 4L
        fila.aSolicitud() shouldBe solicitud
    }

    "al traer todas, la copia local completa se reemplaza" {
        val api = mockk<ApiService>()
        val dao = mockk<SolicitudDao>()
        coEvery { api.getSolicitudes(null) } returns listOf(solicitud)
        coEvery { dao.reemplazarTodas(any()) } just runs

        SolicitudRepository(api, dao).getSolicitudes() shouldBe listOf(solicitud)

        coVerify { dao.reemplazarTodas(listOf(fila)) }
    }

    "al traer las de un cliente, solo se reemplazan las suyas" {
        val api = mockk<ApiService>()
        val dao = mockk<SolicitudDao>()
        coEvery { api.getSolicitudes(4) } returns listOf(solicitud)
        coEvery { dao.reemplazarDeUsuario(any(), any()) } just runs

        SolicitudRepository(api, dao).getSolicitudes(4)

        coVerify { dao.reemplazarDeUsuario(4, listOf(fila)) }
        coVerify(exactly = 0) { dao.reemplazarTodas(any()) }
    }

    "sin conexión se leen las guardadas (todas o solo las de un cliente)" {
        val dao = mockk<SolicitudDao>()
        coEvery { dao.todas() } returns listOf(fila)
        coEvery { dao.deUsuario(4) } returns listOf(fila)
        val repository = SolicitudRepository(mockk(), dao)

        repository.getSolicitudesGuardadas() shouldBe listOf(solicitud)
        repository.getSolicitudesGuardadas(4) shouldBe listOf(solicitud)
    }

    "sin base local (dao null) no hay nada guardado y no falla" {
        val api = mockk<ApiService>()
        coEvery { api.getSolicitudes(null) } returns listOf(solicitud)
        val repository = SolicitudRepository(api)

        repository.getSolicitudes() shouldBe listOf(solicitud)
        repository.getSolicitudesGuardadas() shouldBe emptyList()
    }

    "cambiarEstado llama al endpoint de estado (PUT)" {
        val api = mockk<ApiService>()
        coEvery { api.cambiarEstado(10, "Resuelta") } returns solicitud.copy(estado = "Resuelta")

        SolicitudRepository(api).cambiarEstado(10, "Resuelta").estado shouldBe "Resuelta"
    }

    "reemplazar en el DAO borra primero y después inserta (transacción)" {
        val dao = mockk<SolicitudDao>()
        coEvery { dao.borrarTodas() } just runs
        coEvery { dao.borrarDeUsuario(any()) } just runs
        coEvery { dao.insertar(any()) } just runs
        // Se ejecuta el código real de los métodos @Transaction
        coEvery { dao.reemplazarTodas(any()) } coAnswers { callOriginal() }
        coEvery { dao.reemplazarDeUsuario(any(), any()) } coAnswers { callOriginal() }

        dao.reemplazarTodas(listOf(fila))
        dao.reemplazarDeUsuario(4, listOf(fila))

        coVerifyOrder {
            dao.borrarTodas()
            dao.insertar(listOf(fila))
            dao.borrarDeUsuario(4)
            dao.insertar(listOf(fila))
        }
    }
})
