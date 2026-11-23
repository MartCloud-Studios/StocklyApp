package co.edu.univalle.stocklyapp.app.navigation

import android.app.Activity
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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
import co.edu.univalle.stocklyapp.app.di.AppContainer
import co.edu.univalle.stocklyapp.core.util.Resource
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.io.IOException
import java.security.GeneralSecurityException

@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current
    val usuario by SesionManager.usuario.collectAsState()
    val restaurando by SesionManager.restaurando.collectAsState()
    val errorRestauracion by SesionManager.errorRestauracion.collectAsState()
    val entradaActual by navController.currentBackStackEntryAsState()
    val scope = rememberCoroutineScope()
    var intentoRestauracion by remember { mutableIntStateOf(0) }
    val inicioActivo = entradaActual?.destination?.route == Routes.INICIO
    val rolActual = usuario?.negocioActual?.rol

    LaunchedEffect(intentoRestauracion) {
        if (SesionManager.usuario.value != null) return@LaunchedEffect
        SesionManager.iniciarRestauracion()
        if (!AppContainer.sessionStoreInicializado) {
            SesionManager.sesionNoEncontrada()
            return@LaunchedEffect
        }
        try {
            val stored = AppContainer.sessionStore.leer()
            if (stored == null) {
                SesionManager.sesionNoEncontrada()
                return@LaunchedEffect
            }

            when (val result = AppContainer.authRepository.renovarSesion(
                stored.refreshToken,
                stored.correo
            )) {
                is Resource.Success -> {
                    val negocioGuardado = stored.negocioSeleccionadoId
                        ?.takeIf { id -> result.data.negocios.any { it.negocioId == id } }
                    val usuarioRestaurado = result.data.copy(
                        negocioActualId = negocioGuardado ?: result.data.negocioActualId
                    )
                    AppContainer.sessionStore.guardar(usuarioRestaurado)
                    SesionManager.iniciar(usuarioRestaurado)
                }
                is Resource.Error -> {
                    if (result.code == 401) {
                        AppContainer.sessionStore.limpiar()
                        SesionManager.sesionNoEncontrada()
                    } else {
                        SesionManager.errorAlRestaurar(result.message)
                    }
                }
            }
        } catch (exception: IOException) {
            SesionManager.errorAlRestaurar("No se pudo leer o guardar la sesión")
        } catch (exception: GeneralSecurityException) {
            SesionManager.errorAlRestaurar("No se pudo proteger la sesión guardada")
        }
    }

    LaunchedEffect(usuario?.accessToken, restaurando) {
        val usuarioActivo = usuario ?: return@LaunchedEffect
        if (restaurando) return@LaunchedEffect

        var esperaRenovacion =
            (usuarioActivo.accessTokenExpiresInSeconds * 1_000L - 60_000L).coerceAtLeast(30_000L)
        while (
            SesionManager.usuario.value?.id == usuarioActivo.id &&
            SesionManager.usuario.value?.accessToken == usuarioActivo.accessToken
        ) {
            delay(esperaRenovacion)

            try {
                val sesionGuardada = AppContainer.sessionStore.leer()
                if (sesionGuardada == null) {
                    SesionManager.cerrar()
                    break
                }
                when (val result = AppContainer.authRepository.renovarSesion(
                    sesionGuardada.refreshToken,
                    sesionGuardada.correo
                )) {
                    is Resource.Success -> {
                        val usuarioActual = SesionManager.usuario.value
                        if (usuarioActual?.id != usuarioActivo.id ||
                            usuarioActual.accessToken != usuarioActivo.accessToken
                        ) break
                        val negocioActualId = usuarioActual.negocioActualId
                            .takeIf { id -> result.data.negocios.any { it.negocioId == id } }
                        val renovado = result.data.copy(
                            negocioActualId = negocioActualId ?: result.data.negocioActualId
                        )
                        AppContainer.sessionStore.guardar(renovado)
                        SesionManager.iniciar(renovado)
                        break
                    }
                    is Resource.Error -> {
                        if (result.code == 401) {
                            AppContainer.sessionStore.limpiar()
                            SesionManager.cerrar()
                            break
                        }
                        Log.w(TAG, "No se pudo renovar la sesión; se volverá a intentar")
                        esperaRenovacion = 60_000L
                    }
                }
            } catch (exception: IOException) {
                SesionManager.errorAlRestaurar("No se pudo leer o guardar la sesión")
                break
            } catch (exception: GeneralSecurityException) {
                SesionManager.errorAlRestaurar("No se pudo proteger la sesión guardada")
                break
            }
        }
    }

    LaunchedEffect(usuario?.id, restaurando, errorRestauracion) {
        if (usuario != null || restaurando || errorRestauracion != null) return@LaunchedEffect
        val ruta = navController.currentDestination?.route
        if (ruta != null && ruta !in setOf(
                Routes.MAIN,
                Routes.REGISTRO,
                Routes.LOGIN,
                Routes.CONTRASENA
            )
        ) {
            navController.navigate(Routes.MAIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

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
        if (usuario != null && rutaPermitida) {
            navController.navigate(ruta) {
                popUpTo(Routes.INICIO) { saveState = false }
                launchSingleTop = true
                restoreState = false
            }
        }
    }

    val cerrarSesion: () -> Unit = {
        SesionManager.iniciarRestauracion()
        scope.launch {
            try {
                AppContainer.sessionStore.limpiar()
                SesionManager.cerrar()
                navController.navigate(Routes.MAIN) {
                    popUpTo(0) { inclusive = true }
                }
            } catch (exception: IOException) {
                SesionManager.errorAlRestaurar("No se pudieron eliminar los datos de sesión")
            } catch (exception: GeneralSecurityException) {
                SesionManager.errorAlRestaurar("No se pudieron eliminar los datos de sesión")
            }
        }
    }

    if (restaurando) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else if (errorRestauracion != null) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(errorRestauracion.orEmpty())
            Button(onClick = { intentoRestauracion++ }) {
                Text("Reintentar")
            }
            Button(
                onClick = {
                    scope.launch {
                        try {
                            AppContainer.sessionStore.limpiar()
                            SesionManager.cerrar()
                        } catch (exception: IOException) {
                            SesionManager.errorAlRestaurar("No se pudieron eliminar los datos de sesión")
                        } catch (exception: GeneralSecurityException) {
                            SesionManager.errorAlRestaurar("No se pudieron eliminar los datos de sesión")
                        }
                    }
                }
            ) {
                Text("Iniciar sesión con otra cuenta")
            }
        }
    } else {
        NavHost(
            navController = navController,
            startDestination = if (usuario != null) Routes.INICIO else Routes.MAIN
        ) {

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
            if (usuario != null) {
                InicioScreen(
                    onNavegar = navegarInferior,
                    onCerrarSesion = cerrarSesion,
                    estaActiva = inicioActivo
                )
            } else {
                MainScreen(
                    onCrearCuenta = { navController.navigate(Routes.REGISTRO) },
                    onIniciarSesion = { navController.navigate(Routes.LOGIN) }
                )
            }
        }

        composable(Routes.GESTION_USUARIOS) {
            if (usuario != null && rolActual.equals("PROPIETARIO", ignoreCase = true)) {
                GestionUsuariosScreen(
                    onVolver = volverSeguro,
                    onNavegar = navegarInferior
                )
            } else if (usuario != null) {
                PantallaPendiente("Gestión de usuarios", Routes.GESTION_USUARIOS, navegarInferior)
            }
        }

        composable(Routes.INVENTARIO) {
            if (usuario == null) {
                MainScreen(
                    onCrearCuenta = { navController.navigate(Routes.REGISTRO) },
                    onIniciarSesion = { navController.navigate(Routes.LOGIN) }
                )
            } else if (PermisosNegocio.puedeConsultar(rolActual)) InventarioScreen(
                onNavegar = navegarInferior,
                onIrAVentas = { navegarInferior(Routes.VENTAS) },
                onCerrarSesion = cerrarSesion
            ) else PantallaPendiente("Inventario", Routes.INVENTARIO, navegarInferior)
        }

        composable(Routes.COMPRAS) {
            if (usuario == null) {
                MainScreen(
                    onCrearCuenta = { navController.navigate(Routes.REGISTRO) },
                    onIniciarSesion = { navController.navigate(Routes.LOGIN) }
                )
            } else if (PermisosNegocio.puedeConsultarCompras(rolActual)) ComprasScreen(
                onNavegar = navegarInferior,
                onCerrarSesion = cerrarSesion
            )
            else PantallaPendiente("Compras", Routes.COMPRAS, navegarInferior)
        }

        composable(Routes.VENTAS) {
            val rolNormalizado = rolActual?.trim()?.uppercase()
            if (usuario == null) {
                MainScreen(
                    onCrearCuenta = { navController.navigate(Routes.REGISTRO) },
                    onIniciarSesion = { navController.navigate(Routes.LOGIN) }
                )
            } else if (rolNormalizado == "VENDEDOR" || rolNormalizado == "PROPIETARIO") {
                VentasScreen(
                    onNavegar = navegarInferior,
                    onCerrarSesion = cerrarSesion
                )
            } else PantallaPendiente("Ventas", Routes.VENTAS, navegarInferior)
        }

        composable(Routes.MOVIMIENTOS) {
            if (usuario == null) {
                MainScreen(
                    onCrearCuenta = { navController.navigate(Routes.REGISTRO) },
                    onIniciarSesion = { navController.navigate(Routes.LOGIN) }
                )
            } else if (PermisosNegocio.puedeConsultar(rolActual)) MovimientosScreen(
                onNavegar = navegarInferior,
                onCerrarSesion = cerrarSesion
            )
            else PantallaPendiente("Movimientos", Routes.MOVIMIENTOS, navegarInferior)
        }

        composable(Routes.AJUSTES) {
            if (usuario != null) {
                AjustesScreen(
                    onVolver = volverSeguro,
                    onNavegar = navegarInferior,
                    onCerrarSesion = cerrarSesion
                )
            }
        }
        }
    }
}

private const val TAG = "AppNavigation"

@Preview(showBackground = true)
@Composable
private fun AppNavigationPreview() {
    StocklyAppTheme {
        AppNavigation()
    }
}
