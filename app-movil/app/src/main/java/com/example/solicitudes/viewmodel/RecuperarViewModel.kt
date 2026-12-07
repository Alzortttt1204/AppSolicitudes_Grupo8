package com.example.solicitudes.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.solicitudes.data.model.RecuperarPeticion
import com.example.solicitudes.data.model.RecuperarUiState
import com.example.solicitudes.remote.ErroresApi
import com.example.solicitudes.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Recuperar contraseña con la pregunta de seguridad elegida al registrarse
class RecuperarViewModel(
    private val repository: UsuarioRepository = UsuarioRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(RecuperarUiState())
    val estado: StateFlow<RecuperarUiState> = _estado

    fun onCorreoChange(valor: String) =
        _estado.update { it.copy(correo = valor, correoError = null, errorServidor = null) }

    fun onRespuestaChange(valor: String) =
        _estado.update { it.copy(respuesta = valor, respuestaError = null, errorServidor = null) }

    fun onNuevaClaveChange(valor: String) =
        _estado.update { it.copy(nuevaClave = valor, nuevaClaveError = null, errorServidor = null) }

    fun onConfirmarClaveChange(valor: String) =
        _estado.update { it.copy(confirmarClave = valor, confirmarClaveError = null, errorServidor = null) }

    fun validarFormulario(): Boolean {
        val a = _estado.value
        val nuevo = a.copy(
            correoError = Validaciones.errorCorreo(a.correo),
            respuestaError = Validaciones.errorObligatorio(a.respuesta),
            nuevaClaveError = Validaciones.errorClave(a.nuevaClave),
            confirmarClaveError = Validaciones.errorConfirmacion(a.nuevaClave, a.confirmarClave)
        )
        _estado.value = nuevo
        return listOf(
            nuevo.correoError, nuevo.respuestaError, nuevo.nuevaClaveError, nuevo.confirmarClaveError
        ).all { it == null }
    }

    // POST /api/usuarios/recuperar
    fun recuperar() {
        if (!validarFormulario()) return
        val a = _estado.value
        _estado.update { it.copy(cargando = true, errorServidor = null) }

        viewModelScope.launch {
            try {
                repository.recuperarClave(
                    RecuperarPeticion(a.correo.trim(), a.respuesta.trim(), a.nuevaClave)
                )
                _estado.update { it.copy(cargando = false, claveCambiada = true) }
            } catch (e: HttpException) {
                // 401 = el correo no existe o la respuesta no coincide (no se dice cuál, por seguridad)
                val mensaje = if (e.code() == 401) "Correo o respuesta incorrectos"
                              else ErroresApi.mensajePorCodigo(e.code())
                _estado.update { it.copy(cargando = false, errorServidor = mensaje) }
            } catch (e: IOException) {
                _estado.update { it.copy(cargando = false, errorServidor = ErroresApi.SIN_CONEXION) }
            }
        }
    }
}
