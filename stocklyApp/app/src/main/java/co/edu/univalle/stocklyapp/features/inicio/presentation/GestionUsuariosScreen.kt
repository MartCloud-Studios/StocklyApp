package co.edu.univalle.stocklyapp.features.inicio.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import co.edu.univalle.stocklyapp.app.navigation.BarraNavegacionInferior
import co.edu.univalle.stocklyapp.app.navigation.Routes
import co.edu.univalle.stocklyapp.core.ui.components.AvatarInicial
import co.edu.univalle.stocklyapp.core.ui.components.EncabezadoModulo
import co.edu.univalle.stocklyapp.core.ui.theme.ColoresApp
import co.edu.univalle.stocklyapp.core.ui.theme.material.StocklyAppTheme
import co.edu.univalle.stocklyapp.features.negocio.domain.model.Rol
import co.edu.univalle.stocklyapp.features.negocio.domain.model.UsuarioNegocio

@Composable
fun GestionUsuariosScreen(
    onVolver: () -> Unit,
    onNavegar: (String) -> Unit,
    previewState: InicioUiState? = null,
    viewModel: InicioViewModel? = if (previewState == null) viewModel(factory = InicioViewModel.Factory) else null
) {
    val stateReal = viewModel?.uiState?.collectAsStateWithLifecycle()?.value ?: InicioUiState()
    val state = previewState ?: stateReal
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.mensaje) {
        state.mensaje?.let {
            snackbarHostState.showSnackbar(it)
            viewModel?.mensajeMostrado()
        }
    }

    if (viewModel != null) {
        DialogosInicio(
            state = state,
            viewModel = viewModel,
            onCerrarSesionConfirmado = viewModel::cerrarSesion
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = { BarraNavegacionInferior(Routes.INICIO, onNavegar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F9FA))
        ) {
            EncabezadoModulo(
                titulo = "Gestión de usuarios",
                subtitulo = "Colaboradores · ${state.nombreNegocio}",
                contenidoInicio = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                }
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    OutlinedButton(
                        onClick = { viewModel?.abrirOtrosRoles() },
                        enabled = !state.ocupado,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, ColoresApp.VerdeFondo),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = ColoresApp.VerdeFondo,
                            contentColor = ColoresApp.TextoBlanco
                        )
                    ) {
                        Text(
                            "CAMBIAR DE ROL Y/O NEGOCIO",
                            style = MaterialTheme.typography.labelLarge,
                            color = ColoresApp.TextoBlanco,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                item {
                    if (state.puedeAdministrarUsuarios) {
                        SeccionAnadirUsuario(
                            correo = state.correoBusqueda,
                            error = state.errorBusqueda,
                            onCorreoChange = { viewModel?.onCorreoBusquedaChange(it) },
                            onAnadir = { viewModel?.buscar() }
                        )
                    }
                }

                item {
                    Text(
                        text = "Colaboradores añadidos a tu empresa:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                when {
                    state.cargandoLista -> item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = ColoresApp.AzulEnlace)
                        }
                    }

                    state.errorLista != null -> item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = state.errorLista,
                                color = ColoresApp.Error,
                                textAlign = TextAlign.Center
                            )
                            TextButton(onClick = { viewModel?.cargarUsuarios() }) {
                                Text("Reintentar", color = ColoresApp.AzulEnlace)
                            }
                        }
                    }

                    state.usuariosNegocio.isEmpty() -> item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Aún no has añadido usuarios a tu negocio",
                                color = ColoresApp.TextoSecundario,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    else -> items(state.usuariosNegocio, key = { it.id }) { usuario ->
                        Column {
                            FilaUsuario(
                                usuario = usuario,
                                puedeAdministrar = state.puedeAdministrarUsuarios,
                                enabled = !state.ocupado,
                                onRolClick = { viewModel?.abrirCambiarRol(usuario) },
                                onEliminar = { viewModel?.abrirEliminarUsuario(usuario) }
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SeccionAnadirUsuario(
    correo: String,
    error: String?,
    onCorreoChange: (String) -> Unit,
    onAnadir: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Añade un usuario a tu negocio:",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            OutlinedTextField(
                value = correo,
                onValueChange = onCorreoChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("ej: correo@gmail.com") },
                singleLine = true,
                isError = error != null,
                supportingText = error?.let { { Text(it) } },
                shape = RoundedCornerShape(6.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { onAnadir() })
            )
            Button(
                onClick = onAnadir,
                modifier = Modifier
                    .height(56.dp)
                    .width(88.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ColoresApp.VerdeFondo),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Text("Añadir", fontWeight = FontWeight.Bold)
            }
        }
    }
}


@Composable
fun FilaUsuario(
    usuario: UsuarioNegocio,
    puedeAdministrar: Boolean,
    enabled: Boolean,
    onRolClick: () -> Unit,
    onEliminar: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AvatarInicial(nombre = usuario.nombre)

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = usuario.nombre,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = usuario.correo,
                style = MaterialTheme.typography.bodySmall,
                color = ColoresApp.TextoSecundario,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.width(8.dp))

        if (puedeAdministrar) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onRolClick,
                    enabled = enabled,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, ColoresApp.AzulEnlace),
                    contentPadding = PaddingValues(
                        start = 12.dp,
                        end = 4.dp
                    )
                ) {
                    Text(usuario.rol.etiqueta.lowercase())

                    Icon(
                        Icons.Default.ArrowDropDown,
                        contentDescription = "Cambiar rol"
                    )
                }

                IconButton(
                    onClick = onEliminar,
                    enabled = enabled
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Eliminar colaborador",
                        tint = ColoresApp.Error
                    )
                }
            }
        } else {
            Text(
                text = usuario.rol.etiqueta,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = ColoresApp.AzulEnlace
            )
        }
    }
}


@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Vista previa - Gestión de usuarios"
)
@Composable
private fun GestionUsuariosScreenPreview() {
    StocklyAppTheme {
        GestionUsuariosScreen(
            onVolver = {},
            onNavegar = {},
            previewState = InicioUiState(
                nombreUsuario = "Oscar Martínez",
                correoUsuario = "oscar@univalle.edu.co",
                nombreNegocio = "Stockly Store",
                rolActual = "propietario",
                puedeAdministrarUsuarios = true,
                cargandoLista = false,
                usuariosNegocio = listOf(
                    UsuarioNegocio(
                        id = 1L,
                        nombre = "María Fernanda",
                        correo = "maria@gmail.com",
                        rol = Rol.ALMACENISTA
                    ),
                    UsuarioNegocio(
                        id = 2L,
                        nombre = "Carlos Andrés",
                        correo = "carlos@gmail.com",
                        rol = Rol.VENDEDOR
                    )
                )
            )
        )
    }
}
