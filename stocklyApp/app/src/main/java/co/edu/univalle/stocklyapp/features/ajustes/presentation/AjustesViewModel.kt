package co.edu.univalle.stocklyapp.features.ajustes.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import co.edu.univalle.stocklyapp.app.di.AppContainer
import co.edu.univalle.stocklyapp.core.session.SesionManager
import co.edu.univalle.stocklyapp.core.session.model.NegocioAcceso
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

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

        _uiState.update {
            it.copy(
                nombreUsuario = usuario.nombreUsuario,
                correoUsuario = usuario.correo,
                nombreNegocio = negocio.nombre,
                rolActual = negocio.rol.lowercase(),
                negociosAcceso = usuario.negocios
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
        viewModelScope.launch {
            try {
                AppContainer.sessionStore.guardarNegocioSeleccionado(negocio.negocioId)
            } catch (exception: IOException) {
                _uiState.update { it.copy(mensaje = "No se pudo guardar el negocio seleccionado") }
            }
        }
        _uiState.update {
            it.copy(
                nombreNegocio = negocio.nombre,
                rolActual = negocio.rol.lowercase(),
                mostrandoCambiarNegocio = false,
                mensaje = "Cambiado al negocio: ${negocio.nombre}"
            )
        }
        cargarDatos()
    }

    fun abrirConfirmarCerrarSesion() {
        _uiState.update { it.copy(mostrandoConfirmarCerrarSesion = true) }
    }

    fun cerrarConfirmarCerrarSesion() {
        _uiState.update { it.copy(mostrandoConfirmarCerrarSesion = false) }
    }

    fun cerrarSesion() {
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
