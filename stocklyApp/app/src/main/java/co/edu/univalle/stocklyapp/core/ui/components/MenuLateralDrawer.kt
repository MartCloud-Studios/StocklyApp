package co.edu.univalle.stocklyapp.core.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import co.edu.univalle.stocklyapp.app.navigation.Routes
import co.edu.univalle.stocklyapp.core.session.SesionManager
import co.edu.univalle.stocklyapp.core.ui.theme.ColoresApp
import kotlinx.coroutines.launch

@Composable
fun BotonMenuLateral(drawerState: DrawerState) {
    val scope = rememberCoroutineScope()
    IconButton(onClick = { scope.launch { drawerState.open() } }) {
        Icon(
            imageVector = Icons.Default.Menu,
            contentDescription = "Abrir menú",
            tint = Color.White
        )
    }
}

@Composable
fun MenuLateralDrawer(
    drawerState: DrawerState,
    rutaActual: String,
    onNavegar: (String) -> Unit,
    onCerrarSesion: () -> Unit = {},
    nombreUsuario: String? = null,
    correoUsuario: String? = null,
    nombreNegocio: String? = null,
    rolActual: String? = null,
    contenido: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val usuarioState by SesionManager.usuario.collectAsState()

    val nombre = nombreUsuario ?: usuarioState?.nombreUsuario ?: "Usuario"
    val correo = correoUsuario ?: usuarioState?.correo.orEmpty()
    val negocio = nombreNegocio ?: usuarioState?.negocioActual?.nombre.orEmpty()
    val rol = (rolActual ?: usuarioState?.negocioActual?.rol).orEmpty()
    val esPropietario = rol.trim().uppercase() == "PROPIETARIO"

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(modifier = Modifier.padding(24.dp)) {
                    AvatarInicial(nombre = nombre, tamano = 56)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = nombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (correo.isNotEmpty()) {
                        Text(
                            text = correo,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ColoresApp.TextoSecundario
                        )
                    }
                    if (negocio.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Negocio: $negocio",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))

                NavigationDrawerItem(
                    label = { Text("Inicio") },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    selected = rutaActual == Routes.INICIO,
                    onClick = {
                        scope.launch {
                            drawerState.close()
                            onNavegar(Routes.INICIO)
                        }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                if (esPropietario) {
                    NavigationDrawerItem(
                        label = { Text("Gestión de usuarios") },
                        icon = { Icon(Icons.Default.People, contentDescription = null) },
                        selected = rutaActual == Routes.GESTION_USUARIOS,
                        onClick = {
                            scope.launch {
                                drawerState.close()
                                onNavegar(Routes.GESTION_USUARIOS)
                            }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }

                NavigationDrawerItem(
                    label = { Text("Ajustes") },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    selected = rutaActual == Routes.AJUSTES,
                    onClick = {
                        scope.launch {
                            drawerState.close()
                            onNavegar(Routes.AJUSTES)
                        }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                Spacer(Modifier.weight(1f))
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))

                NavigationDrawerItem(
                    label = { Text("Cerrar sesión", color = ColoresApp.Error) },
                    icon = {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            tint = ColoresApp.Error
                        )
                    },
                    selected = false,
                    onClick = {
                        scope.launch {
                            drawerState.close()
                            onCerrarSesion()
                        }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                Spacer(Modifier.height(16.dp))
            }
        },
        content = contenido
    )
}
