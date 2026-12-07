package com.example.solicitudes.remote

// Mensajes para el usuario según el error de red. Los ViewModels capturan excepciones específicas:
// - retrofit2.HttpException: el servidor respondió con un código de error (400, 401, 409...)
// - java.io.IOException: no hubo respuesta (servidor apagado, sin internet)
object ErroresApi {

    const val SIN_CONEXION = "No se pudo conectar con el servidor"

    fun mensajePorCodigo(codigo: Int): String = when (codigo) {
        400 -> "Revisa los datos ingresados"
        401 -> "Datos de acceso incorrectos"
        403 -> "No tienes permisos para esta acción"
        404 -> "El registro ya no existe"
        409 -> "El dato ya está registrado"
        else -> "Error del servidor ($codigo)"
    }
}
