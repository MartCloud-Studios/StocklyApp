package co.edu.univalle.stocklyapp.features.ajustes.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import co.edu.univalle.stocklyapp.core.session.SesionManager
import co.edu.univalle.stocklyapp.features.inicio.domain.model.AlertaStockBajo
import co.edu.univalle.stocklyapp.features.inicio.domain.model.EstadisticasInicio
import co.edu.univalle.stocklyapp.features.inicio.domain.model.EvolucionStockPunto
import co.edu.univalle.stocklyapp.core.session.model.NegocioAcceso
import co.edu.univalle.stocklyapp.features.inicio.domain.model.ProductoTop
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class AjustesViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AjustesUiState())
    val uiState: StateFlow<AjustesUiState> = _uiState.asStateFlow()

    init {
        cargarDatos()
    }

    fun cargarDatos() {
        val usuario = SesionManager.usuario.value
        val negocio = usuario?.negocioActual
        if (usuario == null || negocio == null) {
            _uiState.update { it.copy(sinSesion = true) }
            return
        }

        val statsMock = EstadisticasInicio(
            alertasBajoStock = listOf(
                AlertaStockBajo("Agua Mineral 500ml", 5f, 15f, "und"),
                AlertaStockBajo("Papas Margaritas Limón 45g", 8f, 12f, "und"),
                AlertaStockBajo("Detergente Multiusos 1Kg", 2f, 5f, "kg")
            ),
            topMasVendidos = listOf(
                ProductoTop("Coca Cola 1.5L", 120f, 600000.0, "und"),
                ProductoTop("Leche Entera 1L", 85f, 357000.0, "lt"),
                ProductoTop("Papas Margaritas Limón 45g", 64f, 160000.0, "und")
            ),
            topMenosVendidos = listOf(
                ProductoTop("Detergente Multiusos 1Kg", 3f, 25500.0, "kg"),
                ProductoTop("Agua Mineral 500ml", 12f, 24000.0, "und")
            ),
            evolucionStock = listOf(
                EvolucionStockPunto("Lun", 150f),
                EvolucionStockPunto("Mar", 142f),
                EvolucionStockPunto("Mié", 128f),
                EvolucionStockPunto("Jue", 185f),
                EvolucionStockPunto("Vie", 170f)
            )
        )

        _uiState.update {
            it.copy(
                nombreUsuario = usuario.nombreUsuario,
                correoUsuario = usuario.correo,
                nombreNegocio = negocio.nombre,
                rolActual = negocio.rol.lowercase(),
                negociosAcceso = usuario.negocios,
                estadisticasDashboard = statsMock
            )
        }
    }

    fun abrirCambiarNegocio() {
        _uiState.update { it.copy(mostrandoCambiarNegocio = true) }
    }

    fun cerrarCambiarNegocio() {
        _uiState.update { it.copy(mostrandoCambiarNegocio = false) }
    }

    fun seleccionarNegocio(negocio: NegocioAcceso) {
        SesionManager.seleccionarNegocio(negocio.negocioId)
        _uiState.update {
            it.copy(
                nombreNegocio = negocio.nombre,
                rolActual = negocio.rol.lowercase(),
                mostrandoCambiarNegocio = false,
                mensaje = "Cambiado al negocio: ${negocio.nombre}"
            )
        }
    }

    fun abrirConfirmarCerrarSesion() {
        _uiState.update { it.copy(mostrandoConfirmarCerrarSesion = true) }
    }

    fun cerrarConfirmarCerrarSesion() {
        _uiState.update { it.copy(mostrandoConfirmarCerrarSesion = false) }
    }

    fun cerrarSesion() {
        SesionManager.cerrar()
        _uiState.update { it.copy(sinSesion = true) }
    }

    fun mensajeMostrado() {
        _uiState.update { it.copy(mensaje = null) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { AjustesViewModel() }
        }
    }
}
