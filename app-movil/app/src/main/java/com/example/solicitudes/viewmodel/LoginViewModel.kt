package com.example.solicitudes.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.solicitudes.data.model.LoginUiState
import com.example.solicitudes.remote.ErroresApi
import com.example.solicitudes.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class LoginViewModel(
    private val repository: UsuarioRepository = UsuarioRepository()
) : ViewModel() {

    // Estado interno mutable
    private val _estado = MutableStateFlow(LoginUiState())

    // Estado expuesto para la UI
    val estado: StateFlow<LoginUiState> = _estado

    // Actualiza el campo correo y limpia su error
    fun onCorreoChange(valor: String) {
        _estado.update { it.copy(correo = valor, correoError = null, errorServidor = null) }
    }

    // Actualiza el campo clave y limpia su error
    fun onClaveChange(valor: String) {
        _estado.update { it.copy(clave = valor, claveError = null, errorServidor = null) }
    }

    // REGLAS DEL NEGOCIO (antes de llamar al servidor)
    fun validarFormulario(): Boolean {
        val actual = _estado.value
        val correoError = Validaciones.errorCorreo(actual.correo)
        val claveError = Validaciones.errorObligatorio(actual.clave)
        _estado.update { it.copy(correoError = correoError, claveError = claveError) }
        return correoError == null && claveError == null
    }

    // POST /api/usuarios/login. Si es correcto, usuarioIngresado deja de ser null
    fun ingresar() {
        if (!validarFormulario()) return
        val actual = _estado.value
        _estado.update { it.copy(cargando = true, errorServidor = null) }

        viewModelScope.launch {
            try {
                val usuario = repository.login(actual.correo.trim(), actual.clave)
                _estado.update { it.copy(cargando = false, usuarioIngresado = usuario) }
            } catch (e: HttpException) {
                // El servidor respondió con error: 401 = correo o clave incorrectos
                val mensaje = if (e.code() == 401) "Correo o clave incorrectos"
                              else ErroresApi.mensajePorCodigo(e.code())
                _estado.update { it.copy(cargando = false, errorServidor = mensaje) }
            } catch (e: IOException) {
                // No hubo respuesta (servidor apagado o sin internet)
                _estado.update { it.copy(cargando = false, errorServidor = ErroresApi.SIN_CONEXION) }
            }
        }
    }
}
