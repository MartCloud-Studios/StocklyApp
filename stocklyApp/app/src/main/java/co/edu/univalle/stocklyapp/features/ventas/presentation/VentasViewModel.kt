package co.edu.univalle.stocklyapp.features.ventas.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import co.edu.univalle.stocklyapp.core.session.SesionManager
import co.edu.univalle.stocklyapp.features.ventas.domain.model.Cliente
import co.edu.univalle.stocklyapp.features.ventas.domain.model.ItemVenta
import co.edu.univalle.stocklyapp.features.ventas.domain.model.MetodoPago
import co.edu.univalle.stocklyapp.features.inventario.domain.model.Producto
import co.edu.univalle.stocklyapp.features.inventario.domain.model.UnidadMedida
import co.edu.univalle.stocklyapp.features.ventas.domain.model.Venta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class VentasViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(VentasUiState())
    val uiState: StateFlow<VentasUiState> = _uiState.asStateFlow()

    init {
        cargarDatos()
    }

    fun cargarDatos() {
        val usuario = SesionManager.usuario.value
        val negocio = usuario?.negocioActual
        if (usuario == null || negocio == null) {
            _uiState.update { it.copy(sinSesion = true, cargando = false) }
            return
        }

        viewModelScope.launch {
            val clis = listOf(
                Cliente(1, negocio.negocioId, "Juan Pérez", "3001234567", "juan@gmail.com", "1012345678"),
                Cliente(2, negocio.negocioId, "María Gómez", "3119876543", "maria@gmail.com", "1029876543"),
                Cliente(3, negocio.negocioId, "Consumidor Final", null, null, "222222222")
            )

            val unidad = UnidadMedida(1, "Unidades", "und")
            val prods = listOf(
                Producto(1, negocio.negocioId, "Coca Cola 1.5L", "770123456789", null, null, unidad, 24f, 10f, 3500.0, 5000.0),
                Producto(2, negocio.negocioId, "Agua Mineral 500ml", "770123456790", null, null, unidad, 5f, 15f, 1200.0, 2000.0),
                Producto(3, negocio.negocioId, "Papas Margaritas Limón 45g", "770123456791", null, null, unidad, 8f, 12f, 1800.0, 2500.0)
            )

            val ventasHist = listOf(
                Venta(
                    id = 501,
                    negocioId = negocio.negocioId,
                    numeroVenta = "VEN-0001",
                    cliente = clis[0],
                    usuarioNombre = usuario.nombreUsuario,
                    items = listOf(ItemVenta(prods[0], 2f, 5000.0), ItemVenta(prods[2], 1f, 2500.0)),
                    subtotal = 12500.0,
                    descuento = 500.0,
                    totalVenta = 12000.0,
                    metodoPago = MetodoPago.EFECTIVO,
                    fecha = "2025-01-20 04:15 PM"
                )
            )

            _uiState.update {
                it.copy(
                    nombreNegocio = negocio.nombre,
                    clientes = clis,
                    productosDisponibles = prods,
                    ventasHistorial = ventasHist,
                    cargando = false
                )
            }
        }
    }

    fun seleccionarCliente(c: Cliente?) {
        _uiState.update { it.copy(clienteSeleccionado = c) }
    }

    fun seleccionarMetodoPago(mp: MetodoPago) {
        _uiState.update { it.copy(metodoPago = mp) }
    }

    fun onDescuentoChange(valStr: String) {
        val d = valStr.toDoubleOrNull() ?: 0.0
        _uiState.update { it.copy(descuento = d) }
    }

    fun agregarProductoACarrito(prod: Producto, cantidad: Float) {
        if (cantidad <= 0) return
        val itemActual = _uiState.value.itemsCarrito.firstOrNull { it.producto.id == prod.id }
        val cantDeseada = (itemActual?.cantidad ?: 0f) + cantidad

        if (cantDeseada > prod.cantidadDisponible) {
            _uiState.update {
                it.copy(mensaje = "Stock insuficiente de '${prod.nombre}'. Disponible: ${prod.cantidadDisponible}")
            }
            return
        }

        val lista = _uiState.value.itemsCarrito.toMutableList()
        val idx = lista.indexOfFirst { it.producto.id == prod.id }
        if (idx != -1) {
            lista[idx] = ItemVenta(prod, cantDeseada, prod.precioVenta)
        } else {
            lista.add(ItemVenta(prod, cantidad, prod.precioVenta))
        }
        _uiState.update { it.copy(itemsCarrito = lista, mensaje = "Agregado '${prod.nombre}' al carrito") }
    }

    fun cambiarCantidadCarrito(idx: Int, nuevaCantidad: Float) {
        val lista = _uiState.value.itemsCarrito.toMutableList()
        if (idx !in lista.indices) return
        val item = lista[idx]

        if (nuevaCantidad <= 0) {
            lista.removeAt(idx)
        } else {
            if (nuevaCantidad > item.producto.cantidadDisponible) {
                _uiState.update {
                    it.copy(mensaje = "Supera stock disponible (${item.producto.cantidadDisponible})")
                }
                return
            }
            lista[idx] = item.copy(cantidad = nuevaCantidad)
        }
        _uiState.update { it.copy(itemsCarrito = lista) }
    }

    fun eliminarItemCarrito(idx: Int) {
        val lista = _uiState.value.itemsCarrito.toMutableList()
        if (idx in lista.indices) {
            lista.removeAt(idx)
            _uiState.update { it.copy(itemsCarrito = lista) }
        }
    }

    fun abrirCrearCliente() {
        _uiState.update { it.copy(mostrandoCrearCliente = true) }
    }

    fun cerrarCrearCliente() {
        _uiState.update { it.copy(mostrandoCrearCliente = false) }
    }

    fun guardarCliente(nombre: String, cedula: String, telefono: String) {
        if (nombre.isBlank()) return
        val lista = _uiState.value.clientes.toMutableList()
        val nuevo = Cliente(
            id = (lista.maxOfOrNull { it.id } ?: 0) + 1,
            negocioId = 1,
            nombre = nombre.trim(),
            identificacion = cedula.ifBlank { null },
            telefono = telefono.ifBlank { null }
        )
        lista.add(nuevo)
        _uiState.update {
            it.copy(
                clientes = lista,
                clienteSeleccionado = nuevo,
                mostrandoCrearCliente = false,
                mensaje = "Cliente '${nombre}' registrado"
            )
        }
    }

    fun procesarVenta() {
        val state = _uiState.value
        if (state.itemsCarrito.isEmpty()) {
            _uiState.update { it.copy(mensaje = "El carrito de venta está vacío") }
            return
        }

        // Validar stock de todos los items
        for (item in state.itemsCarrito) {
            if (item.cantidad > item.producto.cantidadDisponible) {
                _uiState.update {
                    it.copy(mensaje = "Stock insuficiente para '${item.producto.nombre}'")
                }
                return
            }
        }

        val usuario = SesionManager.usuario.value
        val numVenta = "VEN-${String.format("%04d", (state.ventasHistorial.size + 1))}"
        val nuevaVenta = Venta(
            id = (state.ventasHistorial.maxOfOrNull { it.id } ?: 500) + 1,
            negocioId = 1,
            numeroVenta = numVenta,
            cliente = state.clienteSeleccionado,
            usuarioNombre = usuario?.nombreUsuario ?: "Vendedor",
            items = state.itemsCarrito,
            subtotal = state.subtotalCarrito,
            descuento = state.descuento,
            totalVenta = state.totalVenta,
            metodoPago = state.metodoPago,
            fecha = "2025-02-01 05:00 PM"
        )

        // Restar stock en la lista local de productos disponibles
        val prodsActualizados = state.productosDisponibles.map { p ->
            val itemVendido = state.itemsCarrito.firstOrNull { it.producto.id == p.id }
            if (itemVendido != null) {
                p.copy(cantidadDisponible = (p.cantidadDisponible - itemVendido.cantidad).coerceAtLeast(0f))
            } else p
        }

        val hist = state.ventasHistorial.toMutableList()
        hist.add(0, nuevaVenta)

        _uiState.update {
            it.copy(
                ventasHistorial = hist,
                productosDisponibles = prodsActualizados,
                itemsCarrito = emptyList(),
                clienteSeleccionado = null,
                descuento = 0.0,
                comprobanteGenerado = nuevaVenta,
                mensaje = "¡Venta $numVenta registrada con éxito! Stock descontado (-)"
            )
        }
    }

    fun cerrarComprobante() {
        _uiState.update { it.copy(comprobanteGenerado = null) }
    }

    fun mensajeMostrado() {
        _uiState.update { it.copy(mensaje = null) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { VentasViewModel() }
        }
    }
}
