package com.example.solicitudes.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.solicitudes.data.model.Permiso
import com.example.solicitudes.data.model.Solicitud
import com.example.solicitudes.data.model.SolicitudUiState
import com.example.solicitudes.data.model.Usuario
import com.example.solicitudes.remote.ErroresApi
import com.example.solicitudes.repository.SolicitudRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// ViewModel que mantiene la lista de solicitudes y el estado del formulario
class SolicitudViewModel(
    private val repository: SolicitudRepository = SolicitudRepository()
) : ViewModel() {

    // Categorías del caso
    val categorias = listOf(
        "Desarrollo web",
        "Mantenimiento web",
        "Incidente técnico",
        "Hosting",
        "Soporte de correo",
        "Marketing digital",
        "Solicitud de cambio",
        "Consulta",
        "Acceso o configuración",
        "Otro requerimiento"
    )

    // Estados por los que pasa una solicitud (los mismos que acepta el microservicio)
    val estados = listOf("Recibida", "En proceso", "Resuelta", "Cerrada")

    // Usuario que inició sesión: decide qué solicitudes se ven y qué se puede hacer
    private var usuario: Usuario? = null

    // Lista de solicitudes que viene del microservicio
    private val _solicitudes = MutableStateFlow<List<Solicitud>>(emptyList())
    val solicitudes: StateFlow<List<Solicitud>> = _solicitudes

    // Mensaje de error de la lista (null = sin error)
    private val _errorLista = MutableStateFlow<String?>(null)
    val errorLista: StateFlow<String?> = _errorLista

    // true cuando no hay conexión y se muestra la copia guardada en el teléfono (Room)
    private val _sinConexion = MutableStateFlow(false)
    val sinConexion: StateFlow<Boolean> = _sinConexion

    // Estado interno mutable del formulario
    private val _estado = MutableStateFlow(SolicitudUiState())

    // Estado expuesto para la UI
    val estado: StateFlow<SolicitudUiState> = _estado

    // Se llama al iniciar y al cerrar sesión. Limpia la lista del usuario anterior y carga la del nuevo
    fun configurarSesion(nuevo: Usuario?) {
        usuario = nuevo
        _solicitudes.value = emptyList()
        _errorLista.value = null
        _sinConexion.value = false
        if (nuevo != null) cargarSolicitudes()
    }

    // ---------- Permisos según el rol (cada Rol responde con sus propios permisos) ----------

    private fun puede(permiso: Permiso): Boolean = usuario?.tipoRol?.puede(permiso) ?: false

    fun puedeCrear(): Boolean = puede(Permiso.CREAR_SOLICITUD)

    fun puedeVerResumen(): Boolean = puede(Permiso.VER_RESUMEN)

    // Editar o eliminar: quien la creó, o un rol que puede eliminar cualquiera (administrador)
    fun puedeEditar(): Boolean {
        val solicitud = _estado.value.solicitudEditando ?: return puedeCrear()
        val actual = usuario ?: return false
        return puede(Permiso.ELIMINAR_SOLICITUD) || solicitud.usuarioId == actual.id
    }

    fun puedeEliminar(): Boolean = _estado.value.solicitudEditando != null && puedeEditar()

    fun puedeCambiarEstado(): Boolean = _estado.value.solicitudEditando != null && puede(Permiso.CAMBIAR_ESTADO)

    // Cuántas solicitudes hay en cada estado (resumen del supervisor)
    fun resumen(lista: List<Solicitud>): Map<String, Int> =
        estados.associateWith { estado -> lista.count { it.estado == estado } }

    // GET: pide la lista al microservicio en segundo plano.
    // Un cliente solo pide las suyas; los demás roles ven todas
    fun cargarSolicitudes() {
        val actual = usuario
        val filtro = if (actual == null || puede(Permiso.VER_TODAS_LAS_SOLICITUDES)) null else actual.id
        viewModelScope.launch {
            try {
                _solicitudes.value = repository.getSolicitudes(filtro)
                _errorLista.value = null
                _sinConexion.value = false
            } catch (e: HttpException) {
                _errorLista.value = ErroresApi.mensajePorCodigo(e.code())
            } catch (e: IOException) {
                // Sin conexión: se muestra lo último que se guardó en el teléfono
                val guardadas = repository.getSolicitudesGuardadas(filtro)
                _solicitudes.value = guardadas
                _sinConexion.value = guardadas.isNotEmpty()
                _errorLista.value = if (guardadas.isEmpty()) ErroresApi.SIN_CONEXION else null
            }
        }
    }

    // Actualiza el campo título y limpia su error
    fun onTituloChange(valor: String) {
        _estado.update { it.copy(titulo = valor, tituloError = null) }
    }

    // Actualiza el campo descripción y limpia su error
    fun onDescripcionChange(valor: String) {
        _estado.update { it.copy(descripcion = valor, descripcionError = null) }
    }

    // Actualiza la categoría y limpia su error
    fun onCategoriaChange(valor: String) {
        _estado.update { it.copy(categoria = valor, categoriaError = null) }
    }

    // Actualiza el servicio relacionado y limpia su error
    fun onServicioChange(valor: String) {
        _estado.update { it.copy(servicio = valor, servicioError = null) }
    }

    // Guarda la Uri de la foto (cámara o galería)
    fun onEvidenciaChange(uri: String) {
        _estado.update { it.copy(evidenciaUri = uri) }
    }

    // Deja el formulario vacío para registrar una solicitud nueva
    fun nuevaSolicitud() {
        _estado.value = SolicitudUiState()
    }

    // Carga en el formulario los datos de una solicitud para consultarla o editarla
    fun editarSolicitud(solicitud: Solicitud) {
        _estado.value = SolicitudUiState(
            titulo = solicitud.titulo,
            descripcion = solicitud.descripcion,
            categoria = solicitud.categoria,
            servicio = solicitud.servicio,
            evidenciaUri = solicitud.evidenciaUri,
            solicitudEditando = solicitud
        )
    }

    // REGLAS DEL NEGOCIO
    fun validarFormulario(): Boolean {
        val estadoActual = _estado.value

        val tituloError = if (estadoActual.titulo.isBlank()) "El título es obligatorio" else null

        val descripcionError = when {
            estadoActual.descripcion.isBlank() -> "La descripción es obligatoria"
            estadoActual.descripcion.trim().length < MIN_DESCRIPCION ->
                "Debe tener al menos $MIN_DESCRIPCION caracteres"
            else -> null
        }

        val categoriaError = if (estadoActual.categoria.isBlank()) "Selecciona una categoría" else null

        val servicioError = if (estadoActual.servicio.isBlank()) "El servicio relacionado es obligatorio" else null

        _estado.update {
            it.copy(
                tituloError = tituloError,
                descripcionError = descripcionError,
                categoriaError = categoriaError,
                servicioError = servicioError
            )
        }

        return listOfNotNull(tituloError, descripcionError, categoriaError, servicioError).isEmpty()
    }

    // POST si es nueva o PUT si se está editando
    fun guardar() {
        val a = _estado.value
        // Al crear, la solicitud queda a nombre de quien inició sesión; al editar se mantiene el dueño
        val duenoId = a.solicitudEditando?.usuarioId ?: if (a.solicitudEditando == null) usuario?.id else null
        val duenoNombre = a.solicitudEditando?.usuarioNombre ?: if (a.solicitudEditando == null) usuario?.nombre else null
        val datos = Solicitud(
            titulo = a.titulo.trim(),
            descripcion = a.descripcion.trim(),
            categoria = a.categoria,
            servicio = a.servicio.trim(),
            evidenciaUri = a.evidenciaUri,
            usuarioId = duenoId,
            usuarioNombre = duenoNombre
        )
        _estado.update { it.copy(guardando = true, errorServidor = null) }
        viewModelScope.launch {
            try {
                val id = a.solicitudEditando?.id
                if (id == null) {
                    repository.crearSolicitud(datos)
                } else {
                    repository.actualizarSolicitud(id, datos)
                }
                cargarSolicitudes()
                _estado.update { it.copy(guardando = false, mensajeExito = "Solicitud guardada") }
            } catch (e: HttpException) {
                // El microservicio respondió con error (400 datos inválidos, 404 ya no existe...)
                _estado.update { it.copy(guardando = false, errorServidor = ErroresApi.mensajePorCodigo(e.code())) }
            } catch (e: IOException) {
                _estado.update { it.copy(guardando = false, errorServidor = ErroresApi.SIN_CONEXION) }
            }
        }
    }

    // PUT /api/solicitudes/{id}/estado: técnico y administrador
    fun cambiarEstado(nuevoEstado: String) {
        val id = _estado.value.solicitudEditando?.id ?: return
        _estado.update { it.copy(guardando = true, errorServidor = null, mensajeExito = null) }
        viewModelScope.launch {
            try {
                val actualizada = repository.cambiarEstado(id, nuevoEstado)
                cargarSolicitudes()
                _estado.update {
                    it.copy(guardando = false, solicitudEditando = actualizada, mensajeExito = "Estado: $nuevoEstado")
                }
            } catch (e: HttpException) {
                _estado.update { it.copy(guardando = false, errorServidor = ErroresApi.mensajePorCodigo(e.code())) }
            } catch (e: IOException) {
                _estado.update { it.copy(guardando = false, errorServidor = ErroresApi.SIN_CONEXION) }
            }
        }
    }

    // DELETE: elimina la solicitud que se está editando
    fun eliminar() {
        val id = _estado.value.solicitudEditando?.id ?: return
        _estado.update { it.copy(guardando = true, errorServidor = null) }
        viewModelScope.launch {
            try {
                if (repository.eliminarSolicitud(id)) {
                    cargarSolicitudes()
                    _estado.update { it.copy(guardando = false, mensajeExito = "Solicitud eliminada") }
                } else {
                    _estado.update { it.copy(guardando = false, errorServidor = "La solicitud ya no existe") }
                }
            } catch (e: HttpException) {
                _estado.update { it.copy(guardando = false, errorServidor = ErroresApi.mensajePorCodigo(e.code())) }
            } catch (e: IOException) {
                _estado.update { it.copy(guardando = false, errorServidor = ErroresApi.SIN_CONEXION) }
            }
        }
    }

    companion object {
        const val MIN_DESCRIPCION = 10
    }
}
