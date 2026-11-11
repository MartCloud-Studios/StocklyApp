package co.edu.univalle.stocklyapp.domain.model

/** Categoría o etiqueta de producto con soporte jerárquico (Padre / Hija). */
data class Etiqueta(
    val id: Long,
    val nombre: String,
    val descripcion: String? = null,
    val idPadre: Long? = null,
    val nombrePadre: String? = null
)

/** Unidad de medida (Unidades, Cajas, Kg, Litros, etc.) */
data class UnidadMedida(
    val id: Long,
    val nombre: String,
    val abreviatura: String,
    val esPersonalizada: Boolean = false
)

/** Producto en el catálogo del negocio. */
data class Producto(
    val id: Long,
    val negocioId: Long,
    val nombre: String,
    val codigoBarras: String? = null,
    val imagenUrl: String? = null,
    val etiqueta: Etiqueta? = null,
    val unidadMedida: UnidadMedida,
    val cantidadDisponible: Float,
    val cantidadMinima: Float,
    val costoActual: Double,
    val precioVenta: Double,
    val fechaIngreso: String = ""
) {
    val bajoStock: Boolean
        get() = cantidadDisponible <= cantidadMinima
}

/** Proveedor de insumos o mercancía. */
data class Proveedor(
    val id: Long,
    val negocioId: Long,
    val nombre: String,
    val telefono: String? = null,
    val email: String? = null,
    val nitCedula: String? = null
)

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

/** Estado de una compra/reabastecimiento. */
enum class EstadoCompra(val clave: String, val etiqueta: String) {
    PENDIENTE("PENDIENTE", "Pendiente"),
    COMPLETA("COMPLETA", "Completa");

    companion object {
        fun desdeClave(clave: String): EstadoCompra =
            entries.firstOrNull { it.clave.equals(clave, ignoreCase = true) } ?: COMPLETA
    }
}

/** Detalle de un ítem en la compra. */
data class ItemCompra(
    val producto: Producto,
    val cantidad: Float,
    val costoUnitario: Double
) {
    val subtotal: Double
        get() = cantidad * costoUnitario
}

/** Registro de compra / reabastecimiento realizada por Almacenista o Propietario. */
data class Compra(
    val id: Long,
    val negocioId: Long,
    val numeroFacturaProveedor: String,
    val proveedor: Proveedor?,
    val usuarioNombre: String,
    val items: List<ItemCompra>,
    val totalCosto: Double,
    val estado: EstadoCompra,
    val fecha: String
)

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

/** Datos mock/estadísticas para dashboard de Inicio (Almacenista/Vendedor). */
data class AlertaStockBajo(
    val productoNombre: String,
    val cantidadActual: Float,
    val cantidadMinima: Float,
    val unidad: String
)

data class ProductoTop(
    val productoNombre: String,
    val cantidadVendida: Float,
    val totalGenerado: Double,
    val unidad: String
)

data class EvolucionStockPunto(
    val dia: String,
    val stockTotal: Float
)

data class EstadisticasInicio(
    val alertasBajoStock: List<AlertaStockBajo>,
    val topMasVendidos: List<ProductoTop>,
    val topMenosVendidos: List<ProductoTop>,
    val evolucionStock: List<EvolucionStockPunto>
)
