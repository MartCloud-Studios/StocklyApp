package co.edu.univalle.stocklyapp.core.network

import co.edu.univalle.stocklyapp.core.session.SesionManager
import co.edu.univalle.stocklyapp.core.session.SessionRefresher
import co.edu.univalle.stocklyapp.core.util.Resource
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

/** Ejecuta una llamada de Retrofit y convierte errores en Resource.Error con mensaje en español. */
suspend fun <T> safeApiCall(
    mensajePorCodigo: (Int) -> String? = { null },
    permitirRenovacion: Boolean = true,
    block: suspend () -> T
): Resource<T> {
    val usuarioAlEnviar = if (permitirRenovacion) SesionManager.usuario.value else null
    return try {
        Resource.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val codigo = e.code()
        if (codigo == 401 && usuarioAlEnviar != null) {
            when (
                val renovacion = SessionRefresher.renovarSiNecesario(
                    usuarioAlEnviar.id,
                    usuarioAlEnviar.accessToken
                )
            ) {
                is Resource.Success -> return reintentarApiCall(mensajePorCodigo, block)
                is Resource.Error -> {
                    return Resource.Error(
                        mensajePorCodigo(renovacion.code ?: codigo) ?: renovacion.message,
                        code = renovacion.code ?: codigo
                    )
                }
            }
        }
        Resource.Error(
            mensajePorCodigo(codigo) ?: when (codigo) {
                401 -> "Tu sesión expiró, inicia sesión de nuevo"
                403 -> "No tienes permisos para realizar esta acción"
                409 -> "Stock insuficiente o conflicto al actualizar el inventario"
                else -> "Error del servidor ($codigo)"
            },
            code = codigo
        )
    } catch (e: IOException) {
        Resource.Error("No se pudo conectar con el servidor")
    } catch (e: Exception) {
        Resource.Error("Ocurrió un error inesperado")
    }
}

private suspend fun <T> reintentarApiCall(
    mensajePorCodigo: (Int) -> String?,
    block: suspend () -> T
): Resource<T> = try {
    Resource.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: HttpException) {
    Resource.Error(
        mensajePorCodigo(e.code()) ?: when (e.code()) {
            401 -> "Tu sesión expiró, inicia sesión de nuevo"
            403 -> "No tienes permisos para realizar esta acción"
            409 -> "Stock insuficiente o conflicto al actualizar el inventario"
            else -> "Error del servidor (${e.code()})"
        },
        code = e.code()
    )
} catch (_: IOException) {
    Resource.Error("No se pudo conectar con el servidor")
} catch (_: Exception) {
    Resource.Error("Ocurrió un error inesperado")
}
