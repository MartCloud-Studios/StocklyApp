package co.edu.univalle.stocklyapp.features.ventas.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import co.edu.univalle.stocklyapp.app.navigation.BarraNavegacionInferior
import co.edu.univalle.stocklyapp.features.inventario.domain.model.Etiqueta
import co.edu.univalle.stocklyapp.features.inventario.domain.model.Producto
import co.edu.univalle.stocklyapp.features.inventario.domain.model.UnidadMedida
import co.edu.univalle.stocklyapp.features.ventas.domain.model.ItemVenta
import co.edu.univalle.stocklyapp.features.ventas.domain.model.MetodoPago
import co.edu.univalle.stocklyapp.features.ventas.domain.model.Venta
import co.edu.univalle.stocklyapp.core.ui.components.EncabezadoModulo
import co.edu.univalle.stocklyapp.core.ui.components.BotonMenuLateral
import co.edu.univalle.stocklyapp.core.ui.components.MenuLateralDrawer
import co.edu.univalle.stocklyapp.core.ui.utils.formatearPesos
import co.edu.univalle.stocklyapp.app.navigation.Routes
import co.edu.univalle.stocklyapp.core.ui.theme.ColoresApp
import co.edu.univalle.stocklyapp.core.ui.theme.material.StocklyAppTheme

@Composable
fun VentasScreen(
    onNavegar: (String) -> Unit,
    previewState: VentasUiState? = null,
    viewModel: VentasViewModel? = if (previewState == null) viewModel(factory = VentasViewModel.Factory) else null,
    onCerrarSesion: () -> Unit = {}
) {
    val stateReal = viewModel?.uiState?.collectAsStateWithLifecycle()?.value ?: VentasUiState()
    val state = previewState ?: stateReal
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)

    LaunchedEffect(state.mensaje) {
        state.mensaje?.let {
            snackbarHostState.showSnackbar(it)
            viewModel?.mensajeMostrado()
        }
    }

    MenuLateralDrawer(
        drawerState = drawerState,
        rutaActual = Routes.VENTAS,
        onNavegar = onNavegar,
        onCerrarSesion = onCerrarSesion
    ) {
        Scaffold(
            bottomBar = { BarraNavegacionInferior(Routes.VENTAS, onNavegar) },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { padding ->
            Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F9FA))
        ) {
            EncabezadoModulo(
                titulo = "Ventas",
                subtitulo = state.nombreNegocio,
                icono = Icons.Default.PointOfSale,
                contenidoInicio = { BotonMenuLateral(drawerState) }
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (state.puedeRegistrarVentas) {
                    item {
                        FormularioNuevaVenta(
                            state = state,
                            onAgregarProducto = { p, c -> viewModel?.agregarProductoACarrito(p, c) },
                            onCambiarCantidad = { idx, cant -> viewModel?.cambiarCantidadCarrito(idx, cant) },
                            onEliminarItem = { viewModel?.eliminarItemCarrito(it) },
                            onProcesarVenta = { viewModel?.procesarVenta(it) }
                        )
                    }
                } else {
                    item { Text("No tienes permiso para registrar ventas.") }
                }

                // Historial de Ventas
                item {
                    Text(
                        text = "Historial de Ventas Realizadas",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                items(state.ventasHistorial, key = { it.id }) { venta ->
                    TarjetaHistorialVenta(venta = venta)
                    }
                }
            }
        }
    }

    // Diálogo Modal de Factura / Comprobante de Venta
    state.comprobanteGenerado?.let { venta ->
        DialogoComprobanteFactura(
            venta = venta,
            nombreNegocio = state.nombreNegocio,
            onCerrar = { viewModel?.cerrarComprobante() }
        )
    }
    if (viewModel != null && state.mensajeStockDialogo != null) {
        AlertDialog(
            onDismissRequest = viewModel::cerrarMensajeStock,
            title = { Text("Stock insuficiente", color = ColoresApp.Error) },
            text = { Text(state.mensajeStockDialogo) },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = viewModel::cerrarMensajeStock
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun FormularioNuevaVenta(
    state: VentasUiState,
    onAgregarProducto: (Producto, Float) -> Unit,
    onCambiarCantidad: (Int, Float) -> Unit,
    onEliminarItem: (Int) -> Unit,
    onProcesarVenta: (MetodoPago) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Registrar Nueva Venta",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ColoresApp.VerdeFondoOscuro
            )

            HorizontalDivider()

            // Agregar Productos al Carrito
            Text("Añadir Productos al Carrito:", fontWeight = FontWeight.Bold)
            SeccionAgregarProductoVenta(
                productos = state.productosDisponibles,
                onAgregar = onAgregarProducto
            )

            // Carrito de Compras
            if (state.itemsCarrito.isNotEmpty()) {
                HorizontalDivider()
                Text("Carrito de Venta:", fontWeight = FontWeight.Bold)

                state.itemsCarrito.forEachIndexed { idx, item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.producto.nombre, fontWeight = FontWeight.SemiBold)
                            Text(
                                "Precio Unit: $${formatearPesos(item.precioUnitario)} • Stock: ${item.producto.cantidadDisponible}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ColoresApp.TextoSecundario
                            )
                        }

                        // Controles - / +
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onCambiarCantidad(idx, item.cantidad - 1) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = null)
                            }

                            Text(
                                "${item.cantidad.toInt()}",
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )

                            IconButton(
                                onClick = { onCambiarCantidad(idx, item.cantidad + 1) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                            }
                        }

                        Spacer(Modifier.width(8.dp))

                        Text(
                            "$${formatearPesos(item.subtotal)}",
                            fontWeight = FontWeight.Bold
                        )

                        IconButton(onClick = { onEliminarItem(idx) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = ColoresApp.Error)
                        }
                    }
                }

                HorizontalDivider()

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { onProcesarVenta(MetodoPago.EFECTIVO) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = ColoresApp.VerdeBoton)
                    ) {
                        Text("Efectivo")
                    }
                    Button(
                        onClick = { onProcesarVenta(MetodoPago.TARJETA) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = ColoresApp.AzulEnlace)
                    ) {
                        Text("Tarjeta")
                    }
                }

                // Totales
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Subtotal:", color = ColoresApp.TextoSecundario)
                        Text("$${formatearPesos(state.subtotalCarrito)}")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("TOTAL A COBRAR:", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(
                            "$${formatearPesos(state.totalVenta)}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = ColoresApp.VerdeFondoOscuro
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeccionAgregarProductoVenta(
    productos: List<Producto>,
    onAgregar: (Producto, Float) -> Unit
) {
    var prodSel by remember { mutableStateOf<Producto?>(null) }
    var cantidadText by remember { mutableStateOf("1") }
    var expProd by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ExposedDropdownMenuBox(
            expanded = expProd,
            onExpandedChange = { expProd = it }
        ) {
            OutlinedTextField(
                value = prodSel?.nombre ?: "Seleccionar Producto",
                onValueChange = {},
                readOnly = true,
                label = { Text("Producto a Vender") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expProd) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
            )
            ExposedDropdownMenu(
                expanded = expProd,
                onDismissRequest = { expProd = false }
            ) {
                productos.forEach { p ->
                    DropdownMenuItem(
                        text = {
                            Text("${p.nombre} (Disponible: ${p.cantidadDisponible} ${p.unidadMedida.abreviatura}) - $${formatearPesos(p.precioVenta)}")
                        },
                        onClick = {
                            prodSel = p
                            expProd = false
                        }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = cantidadText,
                onValueChange = { cantidadText = it },
                label = { Text("Cantidad") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )

            Button(
                onClick = {
                    prodSel?.let { p ->
                        val cant = cantidadText.toFloatOrNull() ?: 1f
                        onAgregar(p, cant)
                    }
                },
                enabled = prodSel != null && (cantidadText.toFloatOrNull() ?: 0f) > 0,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Al Carrito")
            }
        }
    }
}

@Composable
private fun TarjetaHistorialVenta(venta: Venta) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = ColoresApp.VerdeBoton)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Venta #${venta.numeroVenta}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                Surface(
                    color = ColoresApp.AzulClaro,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = venta.metodoPago.etiqueta,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColoresApp.AzulEnlace,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            Text(
                text = "Vendido por: ${venta.usuarioNombre} • ${venta.fecha}",
                style = MaterialTheme.typography.bodySmall,
                color = ColoresApp.TextoSecundario
            )

            Spacer(Modifier.height(8.dp))

            venta.items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("• ${item.producto.nombre} (${item.cantidad.toInt()} ${item.producto.unidadMedida.abreviatura})")
                    Text("$${formatearPesos(item.subtotal)}")
                }
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("TOTAL VENTA:", fontWeight = FontWeight.Bold)
                Text(
                    "$${formatearPesos(venta.totalVenta)}",
                    fontWeight = FontWeight.Bold,
                    color = ColoresApp.VerdeFondoOscuro
                )
            }
        }
    }
}

@Composable
private fun DialogoComprobanteFactura(
    venta: Venta,
    nombreNegocio: String,
    onCerrar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCerrar,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("COMPROBANTE DE PAGO", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(nombreNegocio, style = MaterialTheme.typography.titleMedium, color = ColoresApp.AzulEnlace)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Venta #${venta.numeroVenta} • ${venta.fecha}", style = MaterialTheme.typography.bodySmall)
                Text("Atendido por: ${venta.usuarioNombre}", style = MaterialTheme.typography.bodySmall)
                Text("Método de pago: ${venta.metodoPago.etiqueta}", style = MaterialTheme.typography.bodySmall)

                HorizontalDivider(Modifier.padding(vertical = 4.dp))

                venta.items.forEach {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${it.producto.nombre} x${it.cantidad.toInt()}", modifier = Modifier.weight(1f))
                        Text("$${formatearPesos(it.subtotal)}", fontWeight = FontWeight.SemiBold)
                    }
                }

                HorizontalDivider(Modifier.padding(vertical = 4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("TOTAL PAGADO:", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        "$${formatearPesos(venta.totalVenta)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = ColoresApp.VerdeFondoOscuro
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onCerrar) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Cerrar")
            }
        }
    )
}

@Preview(
    name = "Vista previa - Ventas",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun VentasScreenPreview() {
    val unidadKg = UnidadMedida(1L, "Kilogramo", "kg")
    val catGranos = Etiqueta(1L, "Granos y Abarrotes", activo = true)
    val productoMock = Producto(
        id = 1L,
        negocioId = 1L,
        nombre = "Arroz Diana 1kg",
        etiqueta = catGranos,
        unidadMedida = unidadKg,
        cantidadDisponible = 20f,
        cantidadMinima = 5f,
        costoActual = 3200.0,
        precioVenta = 4000.0
    )

    StocklyAppTheme {
        VentasScreen(
            onNavegar = {},
            previewState = VentasUiState(
                nombreNegocio = "Abarrotes La Esquina",
                rolActual = "vendedor",
                cargando = false,
                productosDisponibles = listOf(productoMock),
                itemsCarrito = listOf(
                    ItemVenta(
                        producto = productoMock,
                        cantidad = 2f,
                        precioUnitario = 4000.0
                    )
                ),
                ventasHistorial = listOf(
                    Venta(
                        id = 1L,
                        negocioId = 1L,
                        numeroVenta = "VEN-001",
                        usuarioNombre = "María Fernanda",
                        items = listOf(
                            ItemVenta(
                                producto = productoMock,
                                cantidad = 1f,
                                precioUnitario = 4000.0
                            )
                        ),
                        totalVenta = 4000.0,
                        metodoPago = MetodoPago.EFECTIVO,
                        fecha = "21 Nov 2026, 11:00 AM"
                    )
                )
            )
        )
    }
}
