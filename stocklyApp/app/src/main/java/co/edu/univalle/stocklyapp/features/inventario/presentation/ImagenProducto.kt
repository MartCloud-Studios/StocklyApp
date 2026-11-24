package co.edu.univalle.stocklyapp.features.inventario.presentation

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.univalle.stocklyapp.core.network.NetworkModule
import co.edu.univalle.stocklyapp.core.session.SesionManager
import coil3.compose.AsyncImage
import coil3.network.httpHeaders
import coil3.request.ImageRequest
import coil3.network.NetworkHeaders

@Composable
fun ImagenProducto(
    imagenUrl: String?,
    modifier: Modifier = Modifier,
    imagenLocal: Uri? = null
) {
    val context = LocalContext.current
    val usuario by SesionManager.usuario.collectAsStateWithLifecycle()
    val token = usuario?.accessToken
    val modelo = remember(imagenUrl, imagenLocal, token) {
        when {
            imagenLocal != null -> ImageRequest.Builder(context).data(imagenLocal).build()
            imagenUrl != null -> ImageRequest.Builder(context)
                .data(NetworkModule.absoluteUrl(imagenUrl))
                .httpHeaders(
                    NetworkHeaders.Builder().apply {
                        if (!token.isNullOrBlank()) {
                            this["Authorization"] = "${usuario?.tokenType ?: "Bearer"} $token"
                        }
                    }.build()
                )
                .build()
            else -> null
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Image,
            contentDescription = null,
            tint = Color.Gray
        )
        if (modelo != null) {
            AsyncImage(
                model = modelo,
                contentDescription = "Imagen del producto",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}
