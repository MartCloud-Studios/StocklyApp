package co.edu.univalle.stocklyapp.presentation.ajustes

import co.edu.univalle.stocklyapp.domain.model.EstadisticasInicio
import co.edu.univalle.stocklyapp.domain.model.NegocioAcceso

data class AjustesUiState(
    val nombreUsuario: String = "",
    val correoUsuario: String = "",
    val nombreNegocio: String = "",
    val rolActual: String = "",
    val negociosAcceso: List<NegocioAcceso> = emptyList(),
    val estadisticasDashboard: EstadisticasInicio? = null,

    val mostrandoCambiarNegocio: Boolean = false,
    val mostrandoConfirmarCerrarSesion: Boolean = false,
    val mensaje: String? = null,
    val sinSesion: Boolean = false
)
