package com.example.solicitudes

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.solicitudes.ui.screens.CampoTexto
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// Prueba de interfaz del campo de texto reutilizable (ícono, error y escritura)
@RunWith(AndroidJUnit4::class)
class CampoTextoTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun sinErrorNoMuestraMensajeNiIconoDeError() {
        composeTestRule.setContent {
            CampoTexto(valor = "", onCambio = {}, etiqueta = "Correo", icono = Icons.Filled.Email, error = null)
        }

        composeTestRule.onNodeWithText("Correo").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Error").assertDoesNotExist()
    }

    @Test
    fun conErrorMuestraElMensajeYElIconoDeError() {
        composeTestRule.setContent {
            CampoTexto(valor = "", onCambio = {}, etiqueta = "Correo", icono = Icons.Filled.Email, error = "Campo obligatorio")
        }

        composeTestRule.onNodeWithText("Campo obligatorio").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Error").assertIsDisplayed()
    }

    @Test
    fun loQueSeEscribeLlegaAlEstado() {
        composeTestRule.setContent {
            var texto by remember { mutableStateOf("") }
            CampoTexto(valor = texto, onCambio = { texto = it }, etiqueta = "Correo", icono = Icons.Filled.Email, error = null)
        }

        composeTestRule.onNodeWithText("Correo").performTextInput("ana@duoc.cl")

        composeTestRule.onNodeWithText("ana@duoc.cl").assertIsDisplayed()
    }
}
