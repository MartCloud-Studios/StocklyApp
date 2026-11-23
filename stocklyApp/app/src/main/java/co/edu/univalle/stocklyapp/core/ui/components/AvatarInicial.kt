package co.edu.univalle.stocklyapp.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import co.edu.univalle.stocklyapp.core.ui.theme.ColoresApp

@Composable
fun AvatarInicial(nombre: String, tamano: Int = 40) {
    val inicial = nombre.trim().firstOrNull()?.uppercase() ?: "?"
    Box(
        modifier = Modifier
            .size(tamano.dp)
            .clip(CircleShape)
            .background(ColoresApp.AzulClaro)
            .border(1.dp, ColoresApp.AzulEnlace, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = inicial,
            color = ColoresApp.AzulEnlace,
            fontWeight = FontWeight.Bold
        )
    }
}
