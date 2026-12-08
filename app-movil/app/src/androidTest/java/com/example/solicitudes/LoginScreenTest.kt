package com.example.solicitudes

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// Prueba de interfaz de la app completa: abre MainActivity, que parte en el login.
// Ninguna prueba llega al servidor: las validaciones fallan antes de llamar a ms-usuarios.
@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun alAbrirLaAppSeVeElLoginConLogoYNombre() {
        composeTestRule.onNodeWithContentDescription("Logo de SoliTrack").assertIsDisplayed()
        composeTestRule.onNodeWithText("SoliTrack").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ingresar").assertIsDisplayed()
    }

    @Test
    fun ingresarConCamposVaciosMuestraCampoObligatorio() {
        composeTestRule.onNodeWithText("Ingresar").performScrollTo().performClick()

        // Un mensaje para el correo y otro para la clave
        composeTestRule.onAllNodesWithText("Campo obligatorio").assertCountEquals(2)
    }

    @Test
    fun correoConFormatoIncorrectoMuestraCorreoNoValido() {
        composeTestRule.onNodeWithText("Correo").performTextInput("correo-sin-arroba")
        composeTestRule.onNodeWithText("Clave").performTextInput("123456")
        composeTestRule.onNodeWithText("Ingresar").performScrollTo().performClick()

        composeTestRule.onNodeWithText("Correo no válido").assertIsDisplayed()
    }

    @Test
    fun crearCuentaAbreLaPantallaDeRegistro() {
        composeTestRule.onNodeWithText("¿No tienes cuenta? Crear cuenta").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // "Crear cuenta" aparece en la barra superior y en el botón del formulario
        composeTestRule.onAllNodesWithText("Crear cuenta").assertCountEquals(2)
    }

    @Test
    fun olvidasteTuContrasenaAbreRecuperarClave() {
        composeTestRule.onNodeWithText("¿Olvidaste tu contraseña?").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Recuperar contraseña").assertIsDisplayed()
    }
}
