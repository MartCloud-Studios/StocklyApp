package co.edu.univalle.stocklyapp.features.compras.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import co.edu.univalle.stocklyapp.core.session.SesionManager
import co.edu.univalle.stocklyapp.features.compras.domain.model.Compra
import co.edu.univalle.stocklyapp.features.compras.domain.model.EstadoCompra
import co.edu.univalle.stocklyapp.features.compras.domain.model.ItemCompra
import co.edu.univalle.stocklyapp.features.inventario.domain.model.Producto
import co.edu.univalle.stocklyapp.features.compras.domain.model.Proveedor
import co.edu.univalle.stocklyapp.features.inventario.domain.model.UnidadMedida
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ComprasViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ComprasUiState())
    val uiState: StateFlow<ComprasUiState> = _uiState.asStateFlow()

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
            val provs = listOf(
                Proveedor(1, negocio.negocioId, "Distribuidora Bebidas S.A.S", "3101234567", "ventas@distbebi.com", "900123456-1"),
                Proveedor(2, negocio.negocioId, "Lácteos del Valle", "3159876543", "contacto@lacteosvalle.com", "900987654-2"),
                Proveedor(3, negocio.negocioId, "Aseo y Limpieza Nacional", "3204567890", "info@aseo.com", "800555444-3")
            )

            val unidad = UnidadMedida(1, "Unidades", "und")
            val prods = listOf(
                Producto(1, negocio.negocioId, "Coca Cola 1.5L", "770123456789", null, null, unidad, 24f, 10f, 3500.0, 5000.0),
                Producto(2, negocio.negocioId, "Agua Mineral 500ml", "770123456790", null, null, unidad, 5f, 15f, 1200.0, 2000.0),
                Producto(3, negocio.negocioId, "Papas Margaritas Limón 45g", "770123456791", null, null, unidad, 8f, 12f, 1800.0, 2500.0)
            )

            val comprasHist = listOf(
                Compra(
                    id = 101,
                    negocioId = negocio.negocioId,
                    numeroFacturaProveedor = "FAC-2025-089",
                    proveedor = provs[0],
                    usuarioNombre = usuario.nombreUsuario,
                    items = listOf(ItemCompra(prods[0], 50f, 3500.0)),
                    totalCosto = 175000.0,
                    estado = EstadoCompra.COMPLETA,
                    fecha = "2025-01-20 10:30 AM"
                )
            )

            _uiState.update {
                it.copy(
                    nombreNegocio = negocio.nombre,
                    proveedores = provs,
                    productosDisponibles = prods,
                    comprasHistorial = comprasHist,
                    cargando = false
                )
            }
        }
    }

    fun seleccionarProveedor(p: Proveedor?) {
        _uiState.update { it.copy(proveedorSeleccionado = p) }
    }

    fun onNumeroFacturaChange(valStr: String) {
        _uiState.update { it.copy(numeroFactura = valStr) }
    }

    fun seleccionarEstado(estado: EstadoCompra) {
        _uiState.update { it.copy(estadoCompra = estado) }
    }

    fun agregarProductoACompra(prod: Producto, cantidad: Float, costoUnitario: Double) {
        if (cantidad <= 0) {
            _uiState.update { it.copy(mensaje = "La cantidad debe ser mayor a 0") }
            return
        }
        val lista = _uiState.value.itemsCompra.toMutableList()
        val idx = lista.indexOfFirst { it.producto.id == prod.id }
        if (idx != -1) {
            lista[idx] = ItemCompra(prod, lista[idx].cantidad + cantidad, costoUnitario)
        } else {
            lista.add(ItemCompra(prod, cantidad, costoUnitario))
        }
        _uiState.update { it.copy(itemsCompra = lista, mensaje = "Producto agregado a la orden") }
    }

    fun eliminarItemCompra(idx: Int) {
        val lista = _uiState.value.itemsCompra.toMutableList()
        if (idx in lista.indices) {
            lista.removeAt(idx)
            _uiState.update { it.copy(itemsCompra = lista) }
        }
    }

    fun abrirCrearProveedor() {
        _uiState.update { it.copy(mostrandoCrearProveedor = true) }
    }

    fun cerrarCrearProveedor() {
        _uiState.update { it.copy(mostrandoCrearProveedor = false) }
    }

    fun guardarProveedor(nombre: String, nit: String) {
        if (nombre.isBlank()) return
        val lista = _uiState.value.proveedores.toMutableList()
        val nuevo = Proveedor(
            id = (lista.maxOfOrNull { it.id } ?: 0) + 1,
            negocioId = 1,
            nombre = nombre.trim(),
            nitCedula = nit.ifBlank { null }
        )
        lista.add(nuevo)
        _uiState.update {
            it.copy(
                proveedores = lista,
                proveedorSeleccionado = nuevo,
                mostrandoCrearProveedor = false,
                mensaje = "Proveedor '${nombre}' creado"
            )
        }
    }

    fun registrarCompra() {
        val state = _uiState.value
        if (state.itemsCompra.isEmpty()) {
            _uiState.update { it.copy(mensaje = "Agrega al menos un producto a la compra") }
            return
        }
        if (state.numeroFactura.isBlank()) {
            _uiState.update { it.copy(mensaje = "Ingresa el número de factura o comprobante") }
            return
        }

        val usuario = SesionManager.usuario.value
        val nuevaCompra = Compra(
            id = (state.comprasHistorial.maxOfOrNull { it.id } ?: 100) + 1,
            negocioId = 1,
            numeroFacturaProveedor = state.numeroFactura.trim(),
            proveedor = state.proveedorSeleccionado,
            usuarioNombre = usuario?.nombreUsuario ?: "Almacenista",
            items = state.itemsCompra,
            totalCosto = state.totalCostoCompra,
            estado = state.estadoCompra,
            fecha = "2025-02-01 11:00 AM"
        )

        val hist = state.comprasHistorial.toMutableList()
        hist.add(0, nuevaCompra)

        _uiState.update {
            it.copy(
                comprasHistorial = hist,
                itemsCompra = emptyList(),
                numeroFactura = "",
                proveedorSeleccionado = null,
                mensaje = "¡Compra registrada con éxito! Stock actualizado (+) "
            )
        }
    }

    fun mensajeMostrado() {
        _uiState.update { it.copy(mensaje = null) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { ComprasViewModel() }
        }
    }
}
