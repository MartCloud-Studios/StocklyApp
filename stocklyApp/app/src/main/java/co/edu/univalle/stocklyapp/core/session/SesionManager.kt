package co.edu.univalle.stocklyapp.core.session

import co.edu.univalle.stocklyapp.core.session.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object SesionManager {
    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario.asStateFlow()

    private val _restaurando = MutableStateFlow(true)
    val restaurando: StateFlow<Boolean> = _restaurando.asStateFlow()

    private val _errorRestauracion = MutableStateFlow<String?>(null)
    val errorRestauracion: StateFlow<String?> = _errorRestauracion.asStateFlow()

    fun iniciar(usuario: Usuario) {
        _usuario.value = usuario
        _errorRestauracion.value = null
        _restaurando.value = false
    }

    fun sesionNoEncontrada() {
        _usuario.value = null
        _errorRestauracion.value = null
        _restaurando.value = false
    }

    fun errorAlRestaurar(mensaje: String) {
        _usuario.value = null
        _errorRestauracion.value = mensaje
        _restaurando.value = false
    }

    fun iniciarRestauracion() {
        _usuario.value = null
        _restaurando.value = true
        _errorRestauracion.value = null
    }

    fun seleccionarNegocio(negocioId: Long) {
        val usuario = _usuario.value ?: return
        if (usuario.negocios.none { it.negocioId == negocioId }) return
        _usuario.value = usuario.copy(negocioActualId = negocioId)
    }

    fun cerrar() {
        _usuario.value = null
        _errorRestauracion.value = null
        _restaurando.value = false
    }
}
