package co.edu.univalle.stocklyapp.core.ui.utils

import java.util.Locale

private val LocaleCO: Locale = Locale.forLanguageTag("es-CO")

fun formatearPesos(valor: Number, decimales: Int = 0): String =
    String.format(LocaleCO, "%,.${decimales}f", valor)
