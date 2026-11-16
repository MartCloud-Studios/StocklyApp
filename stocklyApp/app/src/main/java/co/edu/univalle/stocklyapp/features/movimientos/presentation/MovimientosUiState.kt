package co.edu.univalle.stocklyapp.features.movimientos.presentation

import co.edu.univalle.stocklyapp.features.movimientos.domain.model.MovimientoInventario

data class MovimientosUiState(
    val nombreNegocio: String = "",
    val rolActual: String = "propietario",
    val pestanaSeleccionada: Int = 0, // 0 = Ventas, 1 = Compras

    val movimientosVentas: List<MovimientoInventario> = emptyList(),
    val movimientosCompras: List<MovimientoInventario> = emptyList(),

    val busquedaTexto: String = "",
    val cargando: Boolean = true,
    val mensaje: String? = null,
    val sinSesion: Boolean = false
) {
    val movimientosFiltrados: List<MovimientoInventario>
        get() {
            val lista = if (pestanaSeleccionada == 0) movimientosVentas else movimientosCompras
            return if (busquedaTexto.isBlank()) lista
            else lista.filter {
                it.productoNombre.contains(busquedaTexto, ignoreCase = true) ||
                        it.usuarioNombre.contains(busquedaTexto, ignoreCase = true) ||
                        (it.referenciaOrigen?.contains(busquedaTexto, ignoreCase = true) == true)
            }
        }
}
