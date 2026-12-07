package com.example.solicitudes.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.solicitudes.data.model.PerfilPeticion
import com.example.solicitudes.data.model.PerfilUiState
import com.example.solicitudes.data.model.Usuario
import com.example.solicitudes.remote.ErroresApi
import com.example.solicitudes.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Editar el nombre y el teléfono del usuario que inició sesión
class PerfilViewModel(
    private val repository: UsuarioRepository = UsuarioRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(PerfilUiState())
    val estado: StateFlow<PerfilUiState> = _estado

    // Llena el formulario con los datos actuales del usuario
    fun cargar(usuario: Usuario) {
        _estado.value = PerfilUiState(nombre = usuario.nombre, telefono = usuario.telefono ?: "")
    }

    fun onNombreChange(valor: String) =
        _estado.update { it.copy(nombre = valor, nombreError = null, errorServidor = null, usuarioActualizado = null) }

    fun onTelefonoChange(valor: String) =
        _estado.update { it.copy(telefono = valor, telefonoError = null, errorServidor = null, usuarioActualizado = null) }

    fun validarFormulario(): Boolean {
        val a = _estado.value
        val nombreError = Validaciones.errorObligatorio(a.nombre)
        val telefonoError = Validaciones.errorTelefono(a.telefono)
        _estado.update { it.copy(nombreError = nombreError, telefonoError = telefonoError) }
        return nombreError == null && telefonoError == null
    }

    // PUT /api/usuarios/{id}: cada usuario edita su propio perfil
    fun guardar(idUsuario: Long) {
        if (!validarFormulario()) return
        val a = _estado.value
        _estado.update { it.copy(cargando = true, errorServidor = null) }

        viewModelScope.launch {
            try {
                val usuario = repository.actualizarPerfil(
                    idUsuario, PerfilPeticion(a.nombre.trim(), a.telefono.trim()), idUsuario
                )
                _estado.update { it.copy(cargando = false, usuarioActualizado = usuario) }
            } catch (e: HttpException) {
                _estado.update { it.copy(cargando = false, errorServidor = ErroresApi.mensajePorCodigo(e.code())) }
            } catch (e: IOException) {
                _estado.update { it.copy(cargando = false, errorServidor = ErroresApi.SIN_CONEXION) }
            }
        }
    }
}
