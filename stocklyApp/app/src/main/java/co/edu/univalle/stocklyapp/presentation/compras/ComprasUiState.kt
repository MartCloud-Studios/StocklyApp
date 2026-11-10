package co.edu.univalle.stocklyapp.presentation.compras

import co.edu.univalle.stocklyapp.domain.model.Compra
import co.edu.univalle.stocklyapp.domain.model.EstadoCompra
import co.edu.univalle.stocklyapp.domain.model.ItemCompra
import co.edu.univalle.stocklyapp.domain.model.Producto
import co.edu.univalle.stocklyapp.domain.model.Proveedor

data class ComprasUiState(
    val nombreNegocio: String = "",
    val proveedores: List<Proveedor> = emptyList(),
    val productosDisponibles: List<Producto> = emptyList(),
    val comprasHistorial: List<Compra> = emptyList(),

    // Formulario de compra en proceso
    val proveedorSeleccionado: Proveedor? = null,
    val numeroFactura: String = "",
    val estadoCompra: EstadoCompra = EstadoCompra.COMPLETA,
    val itemsCompra: List<ItemCompra> = emptyList(),

    val proveedorNuevoNombre: String = "",
    val proveedorNuevoNit: String = "",

    val cargando: Boolean = true,
    val mostrandoCrearProveedor: Boolean = false,
    val mensaje: String? = null,
    val sinSesion: Boolean = false
) {
    val totalCostoCompra: Double
        get() = itemsCompra.sumOf { it.subtotal }
}
