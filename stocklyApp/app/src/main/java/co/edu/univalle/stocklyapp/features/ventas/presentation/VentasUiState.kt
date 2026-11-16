package co.edu.univalle.stocklyapp.features.ventas.presentation

import co.edu.univalle.stocklyapp.features.ventas.domain.model.Cliente
import co.edu.univalle.stocklyapp.features.ventas.domain.model.ItemVenta
import co.edu.univalle.stocklyapp.features.ventas.domain.model.MetodoPago
import co.edu.univalle.stocklyapp.features.inventario.domain.model.Producto
import co.edu.univalle.stocklyapp.features.ventas.domain.model.Venta

data class VentasUiState(
    val nombreNegocio: String = "",
    val clientes: List<Cliente> = emptyList(),
    val productosDisponibles: List<Producto> = emptyList(),
    val ventasHistorial: List<Venta> = emptyList(),

    // Formulario de venta en proceso
    val clienteSeleccionado: Cliente? = null,
    val metodoPago: MetodoPago = MetodoPago.EFECTIVO,
    val descuento: Double = 0.0,
    val itemsCarrito: List<ItemVenta> = emptyList(),

    val clienteNuevoNombre: String = "",
    val clienteNuevoCedula: String = "",

    val cargando: Boolean = true,
    val mostrandoCrearCliente: Boolean = false,
    val comprobanteGenerado: Venta? = null,
    val mensaje: String? = null,
    val sinSesion: Boolean = false
) {
    val subtotalCarrito: Double
        get() = itemsCarrito.sumOf { it.subtotal }

    val totalVenta: Double
        get() = (subtotalCarrito - descuento).coerceAtLeast(0.0)
}
