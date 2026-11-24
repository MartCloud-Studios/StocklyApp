package co.edu.univalle.stocklyapp.core.session

import android.util.Log
import co.edu.univalle.stocklyapp.app.di.AppContainer
import co.edu.univalle.stocklyapp.core.session.model.Usuario
import co.edu.univalle.stocklyapp.core.util.Resource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException
import java.security.GeneralSecurityException

object SessionRefresher {
    private const val TAG = "SessionRefresher"
    private val mutex = Mutex()

    suspend fun renovarSiNecesario(
        usuarioId: Long,
        accessTokenUsado: String?
    ): Resource<Usuario> = mutex.withLock {
        val usuarioActual = SesionManager.usuario.value
        if (usuarioActual == null || usuarioActual.id != usuarioId) {
            return@withLock Resource.Error("La sesión ya no está disponible", 401)
        }
        if (usuarioActual.accessToken != accessTokenUsado &&
            !usuarioActual.accessToken.isNullOrBlank()
        ) {
            return@withLock Resource.Success(usuarioActual)
        }
        if (!AppContainer.sessionStoreInicializado) {
            return@withLock Resource.Error("No se pudo acceder a la sesión guardada")
        }

        val sesionGuardada = try {
            AppContainer.sessionStore.leer()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: IOException) {
            Log.e(TAG, "No se pudo leer la sesión guardada", exception)
            return@withLock Resource.Error("No se pudo leer la sesión guardada")
        } catch (exception: GeneralSecurityException) {
            Log.e(TAG, "No se pudo descifrar la sesión guardada", exception)
            return@withLock Resource.Error("No se pudo proteger la sesión guardada")
        } catch (exception: IllegalArgumentException) {
            Log.e(TAG, "La sesión guardada no tiene un formato válido", exception)
            return@withLock Resource.Error("La sesión guardada no tiene un formato válido")
        } catch (exception: Exception) {
            Log.e(TAG, "No se pudo leer la sesión guardada", exception)
            return@withLock Resource.Error("No se pudo leer la sesión guardada")
        } ?: return@withLock Resource.Error("La sesión guardada ya no está disponible", 401)

        val renovacion = AppContainer.authRepository.renovarSesion(
            sesionGuardada.refreshToken,
            sesionGuardada.correo
        )
        when (renovacion) {
            is Resource.Error -> {
                if (renovacion.code == 401) {
                    cerrarSesionExpirada()
                }
                renovacion
            }
            is Resource.Success -> {
                val usuarioMasReciente = SesionManager.usuario.value
                if (usuarioMasReciente == null || usuarioMasReciente.id != usuarioId) {
                    return@withLock Resource.Error("La sesión ya no está disponible", 401)
                }
                val negocioActualId = usuarioMasReciente.negocioActualId
                    .takeIf { id -> renovacion.data.negocios.any { it.negocioId == id } }
                    ?: renovacion.data.negocioActualId
                val usuarioRenovado = renovacion.data.copy(negocioActualId = negocioActualId)
                try {
                    AppContainer.sessionStore.guardar(usuarioRenovado)
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: IOException) {
                    Log.e(TAG, "No se pudo guardar la sesión renovada", exception)
                    return@withLock Resource.Error("No se pudo guardar la sesión renovada")
                } catch (exception: GeneralSecurityException) {
                    Log.e(TAG, "No se pudo proteger la sesión renovada", exception)
                    return@withLock Resource.Error("No se pudo proteger la sesión renovada")
                } catch (exception: IllegalArgumentException) {
                    Log.e(TAG, "La sesión renovada no tiene un formato válido", exception)
                    return@withLock Resource.Error("La sesión renovada no tiene un formato válido")
                } catch (exception: Exception) {
                    Log.e(TAG, "No se pudo guardar la sesión renovada", exception)
                    return@withLock Resource.Error("No se pudo guardar la sesión renovada")
                }
                SesionManager.iniciar(usuarioRenovado)
                Resource.Success(usuarioRenovado)
            }
        }
    }

    private suspend fun cerrarSesionExpirada() {
        try {
            AppContainer.sessionStore.limpiar()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.e(TAG, "No se pudo eliminar la sesión expirada del almacenamiento", exception)
        } finally {
            SesionManager.cerrar()
        }
    }
}
