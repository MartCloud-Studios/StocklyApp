package co.edu.univalle.stocklyapp.features.ajustes.presentation

import co.edu.univalle.stocklyapp.core.session.model.NegocioAcceso

data class AjustesUiState(
    val nombreUsuario: String = "",
    val correoUsuario: String = "",
    val nombreNegocio: String = "",
    val rolActual: String = "",
    val negociosAcceso: List<NegocioAcceso> = emptyList(),

    val mostrandoCambiarNegocio: Boolean = false,
    val mostrandoConfirmarCerrarSesion: Boolean = false,
    val mensaje: String? = null,
    val sinSesion: Boolean = false
)
