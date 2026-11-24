package co.edu.univalle.stocklyapp.features.catalogo.data

import android.content.ContentResolver
import android.net.Uri
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okio.BufferedSink
import okio.source
import java.io.IOException

class ProductoImagenPartFactory(private val contentResolver: ContentResolver) {
    fun crear(uri: Uri): MultipartBody.Part {
        val tipoContenido = contentResolver.getType(uri)?.toMediaTypeOrNull()
        val body = object : RequestBody() {
            override fun contentType(): MediaType? = tipoContenido

            override fun writeTo(sink: BufferedSink) {
                val stream = contentResolver.openInputStream(uri)
                    ?: throw IOException("No se pudo abrir la imagen seleccionada")
                stream.source().use { source -> sink.writeAll(source) }
            }
        }
        return MultipartBody.Part.createFormData("archivo", "producto", body)
    }
}
