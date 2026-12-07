package com.example.solicitudes.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.solicitudes.data.model.RegistroPeticion
import com.example.solicitudes.data.model.RegistroUiState
import com.example.solicitudes.remote.ErroresApi
import com.example.solicitudes.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Crear cuenta nueva. El servidor siempre la crea con rol CLIENTE
class RegistroViewModel(
    private val repository: UsuarioRepository = UsuarioRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(RegistroUiState())
    val estado: StateFlow<RegistroUiState> = _estado

    fun onNombreChange(valor: String) =
        _estado.update { it.copy(nombre = valor, nombreError = null, errorServidor = null) }

    fun onCorreoChange(valor: String) =
        _estado.update { it.copy(correo = valor, correoError = null, errorServidor = null) }

    fun onTelefonoChange(valor: String) =
        _estado.update { it.copy(telefono = valor, telefonoError = null, errorServidor = null) }

    fun onClaveChange(valor: String) =
        _estado.update { it.copy(clave = valor, claveError = null, errorServidor = null) }

    fun onConfirmarClaveChange(valor: String) =
        _estado.update { it.copy(confirmarClave = valor, confirmarClaveError = null, errorServidor = null) }

    fun onRespuestaChange(valor: String) =
        _estado.update { it.copy(respuesta = valor, respuestaError = null, errorServidor = null) }

    fun validarFormulario(): Boolean {
        val a = _estado.value
        val nuevo = a.copy(
            nombreError = Validaciones.errorObligatorio(a.nombre),
            correoError = Validaciones.errorCorreo(a.correo),
            telefonoError = Validaciones.errorTelefono(a.telefono),
            claveError = Validaciones.errorClave(a.clave),
            confirmarClaveError = Validaciones.errorConfirmacion(a.clave, a.confirmarClave),
            respuestaError = Validaciones.errorObligatorio(a.respuesta)
        )
        _estado.value = nuevo
        return listOf(
            nuevo.nombreError, nuevo.correoError, nuevo.telefonoError,
            nuevo.claveError, nuevo.confirmarClaveError, nuevo.respuestaError
        ).all { it == null }
    }

    // POST /api/usuarios/registro
    fun registrar() {
        if (!validarFormulario()) return
        val a = _estado.value
        _estado.update { it.copy(cargando = true, errorServidor = null) }

        viewModelScope.launch {
            try {
                val usuario = repository.registrar(
                    RegistroPeticion(
                        nombre = a.nombre.trim(),
                        correo = a.correo.trim(),
                        telefono = a.telefono.trim(),
                        clave = a.clave,
                        respuestaSeguridad = a.respuesta.trim()
                    )
                )
                _estado.update { it.copy(cargando = false, usuarioRegistrado = usuario) }
            } catch (e: HttpException) {
                // 409 = el correo ya existe
                val mensaje = if (e.code() == 409) "Ese correo ya está registrado"
                              else ErroresApi.mensajePorCodigo(e.code())
                _estado.update { it.copy(cargando = false, errorServidor = mensaje) }
            } catch (e: IOException) {
                _estado.update { it.copy(cargando = false, errorServidor = ErroresApi.SIN_CONEXION) }
            }
        }
    }
}
