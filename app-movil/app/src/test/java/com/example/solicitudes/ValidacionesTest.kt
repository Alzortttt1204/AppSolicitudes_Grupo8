package com.example.solicitudes

import com.example.solicitudes.remote.ErroresApi
import com.example.solicitudes.viewmodel.Validaciones
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

class ValidacionesTest : StringSpec({

    "correo vacío o sin formato da error; correo válido no" {
        Validaciones.errorCorreo("") shouldBe "Campo obligatorio"
        Validaciones.errorCorreo("ana@") shouldBe "Correo no válido"
        Validaciones.errorCorreo("ana.perez") shouldBe "Correo no válido"
        Validaciones.errorCorreo(" ana@demo.cl ").shouldBeNull()
    }

    "teléfono es opcional, pero si se escribe debe tener 8 a 12 dígitos" {
        Validaciones.errorTelefono("").shouldBeNull()
        Validaciones.errorTelefono("+56912345678").shouldBeNull()
        Validaciones.errorTelefono("1234") shouldBe "Debe tener entre 8 y 12 dígitos"
        Validaciones.errorTelefono("abcdefghi") shouldBe "Debe tener entre 8 y 12 dígitos"
    }

    "la clave debe tener al menos 6 caracteres" {
        Validaciones.errorClave("") shouldBe "Campo obligatorio"
        Validaciones.errorClave("12345") shouldBe "Mínimo 6 caracteres"
        Validaciones.errorClave("123456").shouldBeNull()
    }

    "la confirmación debe ser igual a la clave" {
        Validaciones.errorConfirmacion("123456", "") shouldBe "Campo obligatorio"
        Validaciones.errorConfirmacion("123456", "654321") shouldBe "Las claves no coinciden"
        Validaciones.errorConfirmacion("123456", "123456").shouldBeNull()
    }

    "campo obligatorio no acepta solo espacios" {
        Validaciones.errorObligatorio("   ") shouldBe "Campo obligatorio"
        Validaciones.errorObligatorio("Ana").shouldBeNull()
    }

    "cada código HTTP tiene un mensaje para el usuario" {
        ErroresApi.mensajePorCodigo(400) shouldBe "Revisa los datos ingresados"
        ErroresApi.mensajePorCodigo(401) shouldBe "Datos de acceso incorrectos"
        ErroresApi.mensajePorCodigo(403) shouldBe "No tienes permisos para esta acción"
        ErroresApi.mensajePorCodigo(404) shouldBe "El registro ya no existe"
        ErroresApi.mensajePorCodigo(409) shouldBe "El dato ya está registrado"
        ErroresApi.mensajePorCodigo(500) shouldBe "Error del servidor (500)"
    }
})
