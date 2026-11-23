package co.edu.univalle.stocklyapp.features.inicio.presentation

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import co.edu.univalle.stocklyapp.app.navigation.BarraNavegacionInferior
import co.edu.univalle.stocklyapp.app.navigation.Routes
import co.edu.univalle.stocklyapp.core.ui.components.AvatarInicial
import co.edu.univalle.stocklyapp.core.ui.components.EncabezadoModulo
import co.edu.univalle.stocklyapp.core.ui.theme.ColoresApp
import co.edu.univalle.stocklyapp.core.ui.theme.material.StocklyAppTheme
import co.edu.univalle.stocklyapp.features.inicio.domain.model.AlertaStockBajo
import co.edu.univalle.stocklyapp.features.inicio.domain.model.EstadisticasInicio
import co.edu.univalle.stocklyapp.features.inicio.domain.model.EvolucionStockPunto
import co.edu.univalle.stocklyapp.features.inicio.domain.model.ProductoTop
import kotlinx.coroutines.launch

@Composable
fun InicioScreen(
    onNavegar: (String) -> Unit,
    onCerrarSesion: () -> Unit,
    previewState: InicioUiState? = null,
    estaActiva: Boolean = true,
    viewModel: InicioViewModel? = if (previewState == null) viewModel(factory = InicioViewModel.Factory) else null
) {
    val stateReal = viewModel?.uiState?.collectAsStateWithLifecycle()?.value ?: InicioUiState()
    val state = previewState ?: stateReal
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    LaunchedEffect(estaActiva, viewModel) {
        if (estaActiva) viewModel?.alMostrarInicio()
    }

    LaunchedEffect(state.sinSesion) {
        if (state.sinSesion) onCerrarSesion()
    }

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

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            MenuLateral(
                state = state,
                onIrAInicio = { scope.launch { drawerState.close() } },
                onIrAGestionUsuarios = {
                    scope.launch {
                        drawerState.close()
                        onNavegar(Routes.GESTION_USUARIOS)
                    }
                },
                onIrAAjustes = {
                    scope.launch {
                        drawerState.close()
                        onNavegar(Routes.AJUSTES)
                    }
                },
                onCerrarSesion = {
                    scope.launch {
                        drawerState.close()
                        viewModel?.confirmarCerrarSesion()
                    }
                }
            )
        }
    ) {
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
                    titulo = "Inicio",
                    subtitulo = "${state.rolActual} · ${state.nombreNegocio}",
                    contenidoInicio = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Abrir menú",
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
                    // DASHBOARD DE STOCK PARA TODOS LOS ROLES (INCLUYENDO PROPIETARIO)
                    if (state.estadisticasDashboard != null) {
                        item {
                            SeccionDashboardStock(stats = state.estadisticasDashboard)
                        }
                    } else {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = ColoresApp.AzulEnlace)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// DASHBOARD DE STOCK (ALERTAS, EVOLUCIÓN Y TOP PRODUCTOS)
// ---------------------------------------------------------------------------

@Composable
private fun SeccionDashboardStock(stats: EstadisticasInicio) {
    val locale = LocalConfiguration.current.locales[0]
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

        // Card 1: Alertas de Stock Bajo´.
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = ColoresApp.Error)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Alertas de Stock Bajo",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ColoresApp.Error
                    )
                }

                Spacer(Modifier.height(12.dp))

                if (stats.alertasBajoStock.isEmpty()) {
                    Text("No hay productos con stock bajo.", color = ColoresApp.TextoSecundario)
                } else {
                    stats.alertasBajoStock.forEach { alerta ->
                        val proporcion = (alerta.cantidadActual / alerta.cantidadMinima).coerceIn(0f, 1f)
                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(alerta.productoNombre, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(
                                    "${alerta.cantidadActual.toInt()} / Mín: ${alerta.cantidadMinima.toInt()} ${
                                        if (alerta.cantidadActual.toInt() == 1) "Unidad" else "Unidades"
                                    }",
                                    fontWeight = FontWeight.Bold,
                                    color = ColoresApp.Error,
                                    fontSize = 13.sp
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { proporcion },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = ColoresApp.Error,
                                trackColor = ColoresApp.Error.copy(alpha = 0.2f)
                            )
                        }
                    }
                }
            }
        }

        // Card 2: Evolución de Stock
        if (stats.evolucionStock.isNotEmpty()) Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.BarChart, contentDescription = null, tint = ColoresApp.AzulEnlace)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Evolución de Stock (Últimos días)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    stats.evolucionStock.forEach { p ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            val altura = (p.stockTotal / 200f * 80).dp
                            Box(
                                modifier = Modifier
                                    .width(18.dp)
                                    .height(altura)
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(ColoresApp.AzulEnlace)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(p.dia, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // Card 3: Top Productos
        var verMasVendidos by remember { mutableStateOf(true) }

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (verMasVendidos) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                            contentDescription = null,
                            tint = if (verMasVendidos) ColoresApp.VerdeFondoOscuro else Color(0xFFD97706)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (verMasVendidos) "Más vendidos recientemente" else "Menos vendidos recientemente",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    TextButton(onClick = { verMasVendidos = !verMasVendidos }) {
                        Text(if (verMasVendidos) "Ver Menos" else "Ver Más", fontSize = 12.sp)
                    }
                }

                Spacer(Modifier.height(8.dp))

                val listaTop = if (verMasVendidos) stats.topMasVendidos else stats.topMenosVendidos
                if (listaTop.isEmpty()) {
                    Text("No hay ventas registradas recientemente.", color = ColoresApp.TextoSecundario)
                } else listaTop.forEachIndexed { idx, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${idx + 1}.", fontWeight = FontWeight.Bold, color = ColoresApp.TextoSecundario)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(item.productoNombre, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(
                                    "${item.cantidadVendida} ${item.unidad} vendidas",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ColoresApp.TextoSecundario
                                )
                            }
                        }

                        Text(
                            "$${String.format(locale, "%,.0f", item.totalGenerado)}",
                            fontWeight = FontWeight.Bold,
                            color = ColoresApp.VerdeFondoOscuro
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuLateral(
    state: InicioUiState,
    onIrAInicio: () -> Unit,
    onIrAGestionUsuarios: () -> Unit,
    onIrAAjustes: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    ModalDrawerSheet {
        Column(modifier = Modifier.padding(24.dp)) {
            AvatarInicial(nombre = state.nombreUsuario, tamano = 56)
            Spacer(Modifier.height(12.dp))
            Text(
                text = state.nombreUsuario,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = state.correoUsuario,
                style = MaterialTheme.typography.bodyMedium,
                color = ColoresApp.TextoSecundario
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Negocio: ${state.nombreNegocio}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        HorizontalDivider()
        Spacer(Modifier.height(8.dp))

        NavigationDrawerItem(
            label = { Text("Inicio") },
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            selected = true,
            onClick = onIrAInicio,
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )

        if (state.puedeAdministrarUsuarios) {
            NavigationDrawerItem(
                label = { Text("Gestión de usuarios") },
                icon = { Icon(Icons.Default.People, contentDescription = null) },
                selected = false,
                onClick = onIrAGestionUsuarios,
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
        }

        NavigationDrawerItem(
            label = { Text("Ajustes") },
            icon = { Icon(Icons.Default.Settings, contentDescription = null) },
            selected = false,
            onClick = onIrAAjustes,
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
            onClick = onCerrarSesion,
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Vista previa - Inicio usuario"
)
@Composable
private fun InicioScreenPreview() {
    StocklyAppTheme {
        InicioScreen(
            onNavegar = {},
            onCerrarSesion = {},
            previewState = InicioUiState(
                nombreUsuario = "Oscar Martínez",
                correoUsuario = "oscar@univalle.edu.co",
                nombreNegocio = "Stockly Store",
                rolActual = "propietario",
                puedeAdministrarUsuarios = true,
                estadisticasDashboard = EstadisticasInicio(
                    alertasBajoStock = listOf(
                        AlertaStockBajo("Arroz Diana 1kg", 3f, 10f, "kg")
                    ),
                    evolucionStock = listOf(
                        EvolucionStockPunto("Lun", 120f),
                        EvolucionStockPunto("Mar", 110f),
                        EvolucionStockPunto("Mié", 95f)
                    ),
                    topMasVendidos = listOf(
                        ProductoTop("Arroz Diana 1kg", 50f, 200000.0, "kg")
                    ),
                    topMenosVendidos = emptyList()
                )
            )
        )
    }
}
