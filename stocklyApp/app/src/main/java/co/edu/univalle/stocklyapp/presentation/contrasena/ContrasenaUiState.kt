package co.edu.univalle.stocklyapp.presentation.contrasena

data class ContrasenaUiState(
    val correo: String = "",
    val errorCorreo: String? = null,
    val cargando: Boolean = false,
    val errorGeneral: String? = null,
    val mensajeExito: String? = null
)
