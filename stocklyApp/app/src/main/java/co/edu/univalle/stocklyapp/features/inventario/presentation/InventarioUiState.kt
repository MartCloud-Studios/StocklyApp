package co.edu.univalle.stocklyapp.features.inventario.presentation

import co.edu.univalle.stocklyapp.features.inventario.domain.model.Etiqueta
import co.edu.univalle.stocklyapp.features.inventario.domain.model.Producto
import co.edu.univalle.stocklyapp.features.inventario.domain.model.UnidadMedida

sealed interface DialogoInventario {
    data object CrearProducto : DialogoInventario
    data class EditarProducto(val producto: Producto) : DialogoInventario
    data object GestionarEtiquetas : DialogoInventario
    data class ReabastecerRapido(val producto: Producto) : DialogoInventario
    data class VentaRapida(val producto: Producto) : DialogoInventario
}

data class InventarioUiState(
    val nombreNegocio: String = "",
    val rolActual: String = "propietario",
    val productos: List<Producto> = emptyList(),
    val etiquetas: List<Etiqueta> = emptyList(),
    val unidadesMedida: List<UnidadMedida> = emptyList(),

    val etiquetaSeleccionadaId: Long? = null,
    val busquedaTexto: String = "",
    val soloBajoStock: Boolean = false,

    val cargando: Boolean = true,
    val error: String? = null,
    val dialogo: DialogoInventario? = null,
    val mensaje: String? = null,
    val sinSesion: Boolean = false
) {
    val productosFiltrados: List<Producto>
        get() = productos.filter { prod ->
            val coincideEtiqueta = etiquetaSeleccionadaId == null || prod.etiqueta?.id == etiquetaSeleccionadaId
            val coincideTexto = busquedaTexto.isBlank() || prod.nombre.contains(busquedaTexto, ignoreCase = true) ||
                    (prod.codigoBarras?.contains(busquedaTexto, ignoreCase = true) == true)
            val coincideBajoStock = !soloBajoStock || prod.bajoStock
            coincideEtiqueta && coincideTexto && coincideBajoStock
        }

    val esPropietario: Boolean
        get() = rolActual.equals("propietario", ignoreCase = true)

    val esAlmacenista: Boolean
        get() = rolActual.equals("almacenista", ignoreCase = true) || esPropietario

    val esVendedor: Boolean
        get() = rolActual.equals("vendedor", ignoreCase = true) || esPropietario
}
