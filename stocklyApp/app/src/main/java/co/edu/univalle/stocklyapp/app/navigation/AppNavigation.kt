package co.edu.univalle.stocklyapp.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import co.edu.univalle.stocklyapp.core.ui.theme.material.StocklyAppTheme
import co.edu.univalle.stocklyapp.features.ajustes.presentation.AjustesScreen
import co.edu.univalle.stocklyapp.features.compras.presentation.ComprasScreen
import co.edu.univalle.stocklyapp.features.auth.presentation.contrasena.ContrasenaScreen
import co.edu.univalle.stocklyapp.features.inicio.presentation.GestionUsuariosScreen
import co.edu.univalle.stocklyapp.features.inicio.presentation.InicioScreen
import co.edu.univalle.stocklyapp.features.inventario.presentation.InventarioScreen
import co.edu.univalle.stocklyapp.features.auth.presentation.login.LoginScreen
import co.edu.univalle.stocklyapp.app.presentation.main.MainScreen
import co.edu.univalle.stocklyapp.features.movimientos.presentation.MovimientosScreen
import co.edu.univalle.stocklyapp.features.auth.presentation.registro.RegistroScreen
import co.edu.univalle.stocklyapp.features.ventas.presentation.VentasScreen
import co.edu.univalle.stocklyapp.core.session.PermisosNegocio
import co.edu.univalle.stocklyapp.core.session.SesionManager
import co.edu.univalle.stocklyapp.app.presentation.PantallaPendiente

@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    val usuario by SesionManager.usuario.collectAsState()
    val entradaActual by navController.currentBackStackEntryAsState()
    val inicioActivo = entradaActual?.destination?.route == Routes.INICIO
    val rolActual = usuario?.negocioActual?.rol

    val navegarInferior: (String) -> Unit = { ruta ->
        val rol = rolActual?.trim()?.uppercase()
        val rutaPermitida = when (ruta) {
            Routes.INICIO, Routes.AJUSTES -> true
            Routes.INVENTARIO, Routes.MOVIMIENTOS -> PermisosNegocio.puedeConsultar(rol)
            Routes.COMPRAS -> PermisosNegocio.puedeConsultarCompras(rol)
            Routes.VENTAS -> rol == "VENDEDOR" || rol == "PROPIETARIO"
            Routes.GESTION_USUARIOS -> rol == "PROPIETARIO"
            else -> true
        }
        if (rutaPermitida) {
            navController.navigate(ruta) {
                popUpTo(Routes.INICIO) { saveState = false }
                launchSingleTop = true
                restoreState = false
            }
        }
    }

    val cerrarSesion: () -> Unit = {
        navController.navigate(Routes.MAIN) {
            popUpTo(0) { inclusive = true }
        }
    }

    NavHost(navController = navController, startDestination = Routes.MAIN) {

        composable(Routes.MAIN) {
            MainScreen(
                onCrearCuenta = { navController.navigate(Routes.REGISTRO) },
                onIniciarSesion = { navController.navigate(Routes.LOGIN) }
            )
        }

        composable(Routes.REGISTRO) {
            RegistroScreen(
                onRegistroExitoso = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.REGISTRO) { inclusive = true }
                    }
                },
                onIrALogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.REGISTRO) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginExitoso = {
                    navController.navigate(Routes.INICIO) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                        restoreState = false
                    }
                },
                onIrARegistro = {
                    navController.navigate(Routes.REGISTRO) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onOlvideContrasena = { navController.navigate(Routes.CONTRASENA) }
            )
        }

        composable(Routes.CONTRASENA) {
            ContrasenaScreen(onVolver = { navController.popBackStack() })
        }

        composable(Routes.INICIO) {
            InicioScreen(
                onNavegar = navegarInferior,
                onCerrarSesion = cerrarSesion,
                estaActiva = inicioActivo
            )
        }

        composable(Routes.GESTION_USUARIOS) {
            GestionUsuariosScreen(
                onVolver = { navController.popBackStack() },
                onNavegar = navegarInferior
            )
        }

        composable(Routes.INVENTARIO) {
            val rol = SesionManager.usuario.value?.negocioActual?.rol
            if (PermisosNegocio.puedeConsultar(rol)) InventarioScreen(
                onNavegar = navegarInferior,
                onIrACompras = { navegarInferior(Routes.COMPRAS) },
                onIrAVentas = { navegarInferior(Routes.VENTAS) }
            ) else PantallaPendiente("Inventario", Routes.INVENTARIO, navegarInferior)
        }

        composable(Routes.COMPRAS) {
            val rol = SesionManager.usuario.value?.negocioActual?.rol
            if (PermisosNegocio.puedeConsultarCompras(rol)) ComprasScreen(onNavegar = navegarInferior)
            else PantallaPendiente("Compras", Routes.COMPRAS, navegarInferior)
        }

        composable(Routes.VENTAS) {
            val rol = SesionManager.usuario.value?.negocioActual?.rol
            if (rol?.uppercase() == "VENDEDOR" || rol?.uppercase() == "PROPIETARIO") {
                VentasScreen(onNavegar = navegarInferior)
            } else PantallaPendiente("Ventas", Routes.VENTAS, navegarInferior)
        }

        composable(Routes.MOVIMIENTOS) {
            val rol = SesionManager.usuario.value?.negocioActual?.rol
            if (PermisosNegocio.puedeConsultar(rol)) MovimientosScreen(onNavegar = navegarInferior)
            else PantallaPendiente("Movimientos", Routes.MOVIMIENTOS, navegarInferior)
        }

        composable(Routes.AJUSTES) {
            AjustesScreen(
                onNavegar = navegarInferior,
                onCerrarSesion = cerrarSesion
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppNavigationPreview() {
    StocklyAppTheme {
        AppNavigation()
    }
}
