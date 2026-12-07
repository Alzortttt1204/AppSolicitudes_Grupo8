package com.example.solicitudes.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.solicitudes.data.local.BaseDatosLocal
import com.example.solicitudes.repository.SolicitudRepository
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.solicitudes.ui.screens.LoginScreen
import com.example.solicitudes.viewmodel.LoginViewModel
import com.example.solicitudes.ui.screens.MenuScreen
import com.example.solicitudes.ui.screens.ListaSolicitudesScreen
import com.example.solicitudes.ui.screens.SolicitudFormScreen
import com.example.solicitudes.viewmodel.SolicitudViewModel
import com.example.solicitudes.viewmodel.TipoCambioViewModel
import com.example.solicitudes.ui.screens.PerfilScreen
import com.example.solicitudes.ui.screens.RecuperarClaveScreen
import com.example.solicitudes.ui.screens.RegistroScreen
import com.example.solicitudes.ui.screens.UsuariosScreen
import com.example.solicitudes.viewmodel.PerfilViewModel
import com.example.solicitudes.viewmodel.RecuperarViewModel
import com.example.solicitudes.viewmodel.RegistroViewModel
import com.example.solicitudes.viewmodel.SesionViewModel
import com.example.solicitudes.viewmodel.UsuariosViewModel

// Secuencia: Login (o Registro / Recuperar clave) -> Menú -> Lista -> Formulario
// Desde el menú también: Mi perfil y, solo administrador, Usuarios y roles
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // Base de datos local (Room) para guardar una copia de las solicitudes en el teléfono
    val dao = BaseDatosLocal.obtener(LocalContext.current).solicitudDao()

    // Un único SolicitudViewModel que comparten el menú, la lista y el formulario.
    // La fábrica le entrega un repositorio que usa Retrofit (servidor) y Room (copia local)
    val solicitudViewModel: SolicitudViewModel = viewModel(
        factory = viewModelFactory {
            initializer { SolicitudViewModel(SolicitudRepository(dao = dao)) }
        }
    )

    // Sesión compartida: guarda el usuario que inició sesión y su rol
    val sesionViewModel: SesionViewModel = viewModel()

    // Cada vez que alguien inicia o cierra sesión, las solicitudes se ajustan a ese usuario
    val usuario by sesionViewModel.usuario.collectAsState()
    LaunchedEffect(usuario) {
        solicitudViewModel.configurarSesion(usuario)
    }

    NavHost(
        navController = navController,
        startDestination = "login",
        // Animación al cambiar de pantalla: la nueva entra deslizándose desde la derecha
        enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -it / 3 }) + fadeOut() },
        // Al volver atrás, el movimiento es al revés
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -it / 3 }) + fadeIn() },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) + fadeOut() }
    ) {
        composable("login") {
            // El LoginViewModel vive solo mientras el login está en la pila:
            // al cerrar sesión se crea uno nuevo y los campos aparecen vacíos
            val loginViewModel: LoginViewModel = viewModel()
            LoginScreen(navController, loginViewModel, sesionViewModel)
        }
        composable("registro") {
            val registroViewModel: RegistroViewModel = viewModel()
            RegistroScreen(navController, registroViewModel, sesionViewModel)
        }
        composable("recuperar") {
            val recuperarViewModel: RecuperarViewModel = viewModel()
            RecuperarClaveScreen(navController, recuperarViewModel)
        }
        composable("menu") {
            // ViewModel de la API externa (tipo de cambio), solo lo usa el menú
            val tipoCambioViewModel: TipoCambioViewModel = viewModel()
            MenuScreen(navController, solicitudViewModel, tipoCambioViewModel, sesionViewModel)
        }
        composable("perfil") {
            val perfilViewModel: PerfilViewModel = viewModel()
            PerfilScreen(navController, perfilViewModel, sesionViewModel)
        }
        composable("usuarios") {
            val usuariosViewModel: UsuariosViewModel = viewModel()
            UsuariosScreen(navController, usuariosViewModel, sesionViewModel)
        }
        composable("lista") {
            ListaSolicitudesScreen(navController, solicitudViewModel)
        }
        composable("formulario") {
            SolicitudFormScreen(navController, solicitudViewModel)
        }
    }
}
