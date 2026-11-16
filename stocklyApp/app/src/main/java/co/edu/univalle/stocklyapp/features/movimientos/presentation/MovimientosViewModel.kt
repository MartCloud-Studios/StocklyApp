package co.edu.univalle.stocklyapp.features.movimientos.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import co.edu.univalle.stocklyapp.core.session.SesionManager
import co.edu.univalle.stocklyapp.features.movimientos.domain.model.MovimientoInventario
import co.edu.univalle.stocklyapp.features.movimientos.domain.model.TipoMovimiento
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MovimientosViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MovimientosUiState())
    val uiState: StateFlow<MovimientosUiState> = _uiState.asStateFlow()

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
            val ventasMock = listOf(
                MovimientoInventario(
                    id = 1,
                    negocioId = negocio.negocioId,
                    productoNombre = "Coca Cola 1.5L",
                    usuarioNombre = "Carlos (Vendedor)",
                    tipo = TipoMovimiento.VENTA,
                    cantidad = 2f,
                    valorUnitario = 5000.0,
                    total = 10000.0,
                    fecha = "2025-01-20 04:15 PM",
                    referenciaOrigen = "VEN-0001"
                ),
                MovimientoInventario(
                    id = 2,
                    negocioId = negocio.negocioId,
                    productoNombre = "Papas Margaritas Limón 45g",
                    usuarioNombre = "Carlos (Vendedor)",
                    tipo = TipoMovimiento.VENTA,
                    cantidad = 1f,
                    valorUnitario = 2500.0,
                    total = 2500.0,
                    fecha = "2025-01-20 04:15 PM",
                    referenciaOrigen = "VEN-0001"
                )
            )

            val comprasMock = listOf(
                MovimientoInventario(
                    id = 101,
                    negocioId = negocio.negocioId,
                    productoNombre = "Coca Cola 1.5L",
                    usuarioNombre = "Ana (Almacenista)",
                    tipo = TipoMovimiento.COMPRA,
                    cantidad = 50f,
                    valorUnitario = 3500.0,
                    total = 175000.0,
                    fecha = "2025-01-20 10:30 AM",
                    referenciaOrigen = "FAC-2025-089"
                ),
                MovimientoInventario(
                    id = 102,
                    negocioId = negocio.negocioId,
                    productoNombre = "Agua Mineral 500ml",
                    usuarioNombre = "Ana (Almacenista)",
                    tipo = TipoMovimiento.COMPRA,
                    cantidad = 30f,
                    valorUnitario = 1200.0,
                    total = 36000.0,
                    fecha = "2025-01-18 09:00 AM",
                    referenciaOrigen = "FAC-2025-042"
                )
            )

            _uiState.update {
                it.copy(
                    nombreNegocio = negocio.nombre,
                    rolActual = negocio.rol.lowercase(),
                    movimientosVentas = ventasMock,
                    movimientosCompras = comprasMock,
                    cargando = false
                )
            }
        }
    }

    fun cambiarPestana(index: Int) {
        _uiState.update { it.copy(pestanaSeleccionada = index) }
    }

    fun onBusquedaChange(texto: String) {
        _uiState.update { it.copy(busquedaTexto = texto) }
    }

    fun mensajeMostrado() {
        _uiState.update { it.copy(mensaje = null) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { MovimientosViewModel() }
        }
    }
}
