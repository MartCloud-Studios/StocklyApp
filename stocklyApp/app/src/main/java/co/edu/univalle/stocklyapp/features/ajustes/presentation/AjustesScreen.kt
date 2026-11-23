package co.edu.univalle.stocklyapp.features.ajustes.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import co.edu.univalle.stocklyapp.app.navigation.BarraNavegacionInferior
import co.edu.univalle.stocklyapp.app.navigation.Routes
import co.edu.univalle.stocklyapp.core.session.model.NegocioAcceso
import co.edu.univalle.stocklyapp.core.ui.components.BotonCancelar
import co.edu.univalle.stocklyapp.core.ui.components.BotonConfirmar
import co.edu.univalle.stocklyapp.core.ui.components.EncabezadoModulo
import co.edu.univalle.stocklyapp.core.ui.theme.ColoresApp

@Composable
fun AjustesScreen(
    onNavegar: (String) -> Unit,
    onCerrarSesion: () -> Unit,
    previewState: AjustesUiState? = null,
    viewModel: AjustesViewModel? = if (previewState == null) viewModel(factory = AjustesViewModel.Factory) else null
) {
    val stateReal = viewModel?.uiState?.collectAsStateWithLifecycle()?.value ?: AjustesUiState()
    val state = previewState ?: stateReal
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.sinSesion) {
        if (state.sinSesion) onCerrarSesion()
    }

    LaunchedEffect(state.mensaje) {
        state.mensaje?.let {
            snackbarHostState.showSnackbar(it)
            viewModel?.mensajeMostrado()
        }
    }

    Scaffold(
        bottomBar = { BarraNavegacionInferior(Routes.AJUSTES, onNavegar) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F9FA))
        ) {
            EncabezadoModulo(
                titulo = "Ajustes",
                subtitulo = "Cuenta y configuración del negocio",
                icono = Icons.Default.Settings
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Perfil de Usuario
                item {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = ColoresApp.AzulClaro,
                                shape = CircleShape,
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.Person,
                                        contentDescription = null,
                                        tint = ColoresApp.AzulEnlace,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.width(16.dp))

                            Column {
                                Text(
                                    text = state.nombreUsuario.ifBlank { "Usuario" },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = state.correoUsuario,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ColoresApp.TextoSecundario
                                )
                                Spacer(Modifier.height(4.dp))
                                Surface(
                                    color = ColoresApp.VerdeBoton.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = "Negocio: ${state.nombreNegocio} (${state.rolActual.uppercase()})",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ColoresApp.VerdeFondoOscuro,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Botón Cerrar Sesión
                item {
                    OutlinedButton(
                        onClick = { viewModel?.abrirConfirmarCerrarSesion() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, ColoresApp.Error)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            tint = ColoresApp.Error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("CERRAR SESIÓN", color = ColoresApp.Error, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (state.mostrandoCambiarNegocio) {
        DialogoSeleccionNegocio(
            negocios = state.negociosAcceso,
            onCancelar = { viewModel?.cerrarCambiarNegocio() },
            onSeleccionar = { viewModel?.seleccionarNegocio(it) }
        )
    }

    if (state.mostrandoConfirmarCerrarSesion) {
        AlertDialog(
            onDismissRequest = { viewModel?.cerrarConfirmarCerrarSesion() },
            title = { Text("¿Cerrar sesión?") },
            text = { Text("Tendrás que ingresar nuevamente tus credenciales para acceder a tus negocios.") },
            confirmButton = {
                BotonConfirmar("Aceptar", onClick = { viewModel?.cerrarSesion() })
            },
            dismissButton = {
                BotonCancelar("Cancelar", onClick = { viewModel?.cerrarConfirmarCerrarSesion() })
            }
        )
    }
}

@Composable
private fun OpcionMenuAjustes(
    icono: ImageVector,
    titulo: String,
    subtitulo: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icono, contentDescription = null, tint = ColoresApp.AzulEnlace)
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(titulo, fontWeight = FontWeight.Bold)
            Text(subtitulo, style = MaterialTheme.typography.bodySmall, color = ColoresApp.TextoSecundario)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = ColoresApp.TextoSecundario)
    }
}

@Composable
private fun DialogoSeleccionNegocio(
    negocios: List<NegocioAcceso>,
    onCancelar: () -> Unit,
    onSeleccionar: (NegocioAcceso) -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Seleccionar Negocio Activo") },
        text = {
            Column {
                if (negocios.isEmpty()) {
                    Text("No tienes negocios asignados.")
                } else {
                    negocios.forEachIndexed { idx, neg ->
                        if (idx > 0) HorizontalDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSeleccionar(neg) }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(neg.nombre, fontWeight = FontWeight.Bold)
                                Text(
                                    "Rol: ${neg.rol.lowercase().replace('_', ' ')}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ColoresApp.TextoSecundario
                                )
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = ColoresApp.AzulEnlace)
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { BotonCancelar("Cerrar", onClick = onCancelar) }
    )
}

@Preview(
    name = "Ajustes - Pantalla completa",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun AjustesScreenPreview() {
    AjustesScreen(
        onNavegar = {},
        onCerrarSesion = {},
        previewState = AjustesUiState(
            nombreUsuario = "Oscar Martínez",
            correoUsuario = "oscar@univalle.edu.co",
            nombreNegocio = "Stockly Store",
            rolActual = "propietario"
        )
    )
}
