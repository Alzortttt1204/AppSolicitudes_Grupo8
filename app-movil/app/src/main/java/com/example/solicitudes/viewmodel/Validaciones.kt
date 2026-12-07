package com.example.solicitudes.viewmodel

// Reglas de validación compartidas por login, registro, recuperar clave y perfil.
// Son las mismas reglas que valida el microservicio (doble validación).
object Validaciones {

    private val formatoCorreo = Regex("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")
    private val formatoTelefono = Regex("^\\+?\\d{8,12}$")

    const val CLAVE_MINIMA = 6

    fun errorCorreo(correo: String): String? = when {
        correo.isBlank() -> "Campo obligatorio"
        !formatoCorreo.matches(correo.trim()) -> "Correo no válido"
        else -> null
    }

    fun errorObligatorio(valor: String): String? =
        if (valor.isBlank()) "Campo obligatorio" else null

    // El teléfono es opcional: vacío está bien, pero si se escribe debe tener 8 a 12 dígitos
    fun errorTelefono(telefono: String): String? =
        if (telefono.isBlank() || formatoTelefono.matches(telefono.trim())) null
        else "Debe tener entre 8 y 12 dígitos"

    fun errorClave(clave: String): String? = when {
        clave.isBlank() -> "Campo obligatorio"
        clave.length < CLAVE_MINIMA -> "Mínimo $CLAVE_MINIMA caracteres"
        else -> null
    }

    fun errorConfirmacion(clave: String, confirmar: String): String? = when {
        confirmar.isBlank() -> "Campo obligatorio"
        clave != confirmar -> "Las claves no coinciden"
        else -> null
    }
}
