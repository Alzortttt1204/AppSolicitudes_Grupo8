package com.example.solicitudes.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.solicitudes.data.model.Rol
import com.example.solicitudes.data.model.UsuariosUiState
import com.example.solicitudes.remote.ErroresApi
import com.example.solicitudes.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Pantalla del administrador: ver usuarios, cambiarles el rol y eliminarlos.
// idAdmin viaja en el header X-Usuario-Id para que el servidor confirme que es administrador.
class UsuariosViewModel(
    private val repository: UsuarioRepository = UsuarioRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(UsuariosUiState())
    val estado: StateFlow<UsuariosUiState> = _estado

    // GET /api/usuarios
    fun cargar(idAdmin: Long) {
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            try {
                val lista = repository.listar(idAdmin)
                _estado.update { it.copy(cargando = false, usuarios = lista) }
            } catch (e: HttpException) {
                _estado.update { it.copy(cargando = false, error = ErroresApi.mensajePorCodigo(e.code())) }
            } catch (e: IOException) {
                _estado.update { it.copy(cargando = false, error = ErroresApi.SIN_CONEXION) }
            }
        }
    }

    // PUT /api/usuarios/{id}/rol?rol=X. Reemplaza solo ese usuario en la lista
    fun cambiarRol(id: Long, rol: Rol, idAdmin: Long) {
        viewModelScope.launch {
            try {
                val actualizado = repository.cambiarRol(id, rol.codigo, idAdmin)
                _estado.update { estado ->
                    estado.copy(
                        usuarios = estado.usuarios.map { if (it.id == id) actualizado else it },
                        error = null,
                        mensaje = "Rol de ${actualizado.nombre}: ${rol.nombreVisible}"
                    )
                }
            } catch (e: HttpException) {
                _estado.update { it.copy(error = ErroresApi.mensajePorCodigo(e.code()), mensaje = null) }
            } catch (e: IOException) {
                _estado.update { it.copy(error = ErroresApi.SIN_CONEXION, mensaje = null) }
            }
        }
    }

    // DELETE /api/usuarios/{id}. El servidor no deja que el admin se elimine a sí mismo (403)
    fun eliminar(id: Long, idAdmin: Long) {
        viewModelScope.launch {
            try {
                repository.eliminar(id, idAdmin)
                _estado.update { estado ->
                    estado.copy(
                        usuarios = estado.usuarios.filter { it.id != id },
                        error = null,
                        mensaje = "Usuario eliminado"
                    )
                }
            } catch (e: HttpException) {
                _estado.update { it.copy(error = ErroresApi.mensajePorCodigo(e.code()), mensaje = null) }
            } catch (e: IOException) {
                _estado.update { it.copy(error = ErroresApi.SIN_CONEXION, mensaje = null) }
            }
        }
    }

    fun limpiarMensaje() = _estado.update { it.copy(mensaje = null) }
}
