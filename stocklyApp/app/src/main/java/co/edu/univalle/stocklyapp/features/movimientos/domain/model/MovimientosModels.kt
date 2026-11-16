package co.edu.univalle.stocklyapp.features.movimientos.domain.model

enum class TipoMovimiento(val etiqueta: String, val esEntrada: Boolean) {
    COMPRA("Entrada / Compra", true),
    VENTA("Salida / Venta", false),
    AJUSTE("Ajuste de Inventario", true)
}

/** Registro en el historial unificado de movimientos. */
data class MovimientoInventario(
    val id: Long,
    val negocioId: Long,
    val productoNombre: String,
    val usuarioNombre: String,
    val tipo: TipoMovimiento,
    val cantidad: Float,
    val valorUnitario: Double,
    val total: Double,
    val fecha: String,
    val referenciaOrigen: String? = null
)
