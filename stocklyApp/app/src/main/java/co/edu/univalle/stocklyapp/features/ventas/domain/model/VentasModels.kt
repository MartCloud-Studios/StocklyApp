package co.edu.univalle.stocklyapp.features.ventas.domain.model

import co.edu.univalle.stocklyapp.features.inventario.domain.model.Producto

/** Cliente que compra en el negocio. */
data class Cliente(
    val id: Long,
    val negocioId: Long,
    val nombre: String,
    val telefono: String? = null,
    val email: String? = null,
    val identificacion: String? = null
)

/** Método de pago aceptado. */
enum class MetodoPago(val id: Long, val etiqueta: String) {
    EFECTIVO(1, "Efectivo"),
    TRANSFERENCIA(2, "Transferencia Bancaria"),
    TARJETA(3, "Tarjeta Débito/Crédito");

    companion object {
        fun desdeId(id: Long): MetodoPago = entries.firstOrNull { it.id == id } ?: EFECTIVO
    }
}

/** Detalle de un ítem en la venta. */
data class ItemVenta(
    val producto: Producto,
    val cantidad: Float,
    val precioUnitario: Double
) {
    val subtotal: Double
        get() = cantidad * precioUnitario
}

/** Registro de venta realizada por Vendedor o Propietario. */
data class Venta(
    val id: Long,
    val negocioId: Long,
    val numeroVenta: String,
    val cliente: Cliente?,
    val usuarioNombre: String,
    val items: List<ItemVenta>,
    val subtotal: Double,
    val descuento: Double,
    val totalVenta: Double,
    val metodoPago: MetodoPago,
    val fecha: String
)
