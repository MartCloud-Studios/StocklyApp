package co.edu.univalle.stocklyapp.app.navigation

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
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
    val context = LocalContext.current
    val usuario by SesionManager.usuario.collectAsState()
    val entradaActual by navController.currentBackStackEntryAsState()
    val inicioActivo = entradaActual?.destination?.route == Routes.INICIO
    val rolActual = usuario?.negocioActual?.rol

    BackHandler(enabled = inicioActivo) {
        (context as? Activity)?.moveTaskToBack(true)
    }

    val volverSeguro: () -> Unit = {
        val destinoActual = navController.currentDestination?.route
        if (destinoActual != null && destinoActual != Routes.INICIO && navController.previousBackStackEntry != null) {
            navController.popBackStack()
        }
    }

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
        SesionManager.cerrar()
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
            ContrasenaScreen(onVolver = volverSeguro)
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
                onVolver = volverSeguro,
                onNavegar = navegarInferior
            )
        }

        composable(Routes.INVENTARIO) {
            if (PermisosNegocio.puedeConsultar(rolActual)) InventarioScreen(
                onNavegar = navegarInferior,
                onIrAVentas = { navegarInferior(Routes.VENTAS) },
                onCerrarSesion = cerrarSesion
            ) else PantallaPendiente("Inventario", Routes.INVENTARIO, navegarInferior)
        }

        composable(Routes.COMPRAS) {
            if (PermisosNegocio.puedeConsultarCompras(rolActual)) ComprasScreen(
                onNavegar = navegarInferior,
                onCerrarSesion = cerrarSesion
            )
            else PantallaPendiente("Compras", Routes.COMPRAS, navegarInferior)
        }

        composable(Routes.VENTAS) {
            val rolNormalizado = rolActual?.trim()?.uppercase()
            if (rolNormalizado == "VENDEDOR" || rolNormalizado == "PROPIETARIO") {
                VentasScreen(
                    onNavegar = navegarInferior,
                    onCerrarSesion = cerrarSesion
                )
            } else PantallaPendiente("Ventas", Routes.VENTAS, navegarInferior)
        }

        composable(Routes.MOVIMIENTOS) {
            if (PermisosNegocio.puedeConsultar(rolActual)) MovimientosScreen(
                onNavegar = navegarInferior,
                onCerrarSesion = cerrarSesion
            )
            else PantallaPendiente("Movimientos", Routes.MOVIMIENTOS, navegarInferior)
        }

        composable(Routes.AJUSTES) {
            AjustesScreen(
                onVolver = volverSeguro,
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
