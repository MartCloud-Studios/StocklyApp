package co.edu.univalle.stocklyapp.core.session

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import co.edu.univalle.stocklyapp.core.session.model.Usuario
import kotlinx.coroutines.flow.first
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private val Context.sessionDataStore by preferencesDataStore(name = "user_session")

data class StoredSession(
    val refreshToken: String,
    val correo: String,
    val negocioSeleccionadoId: Long?
)

class SessionStore(context: Context) {
    private val dataStore = context.applicationContext.sessionDataStore

    suspend fun guardar(usuario: Usuario) {
        val refreshToken = usuario.refreshToken
            ?.takeIf(String::isNotBlank)
            ?: throw IllegalArgumentException("La sesión no incluye un refresh token")
        val encryptedToken = encrypt(refreshToken)
        dataStore.edit { preferences ->
            preferences[REFRESH_TOKEN] = encryptedToken
            preferences[EMAIL] = usuario.correo
            preferences[BUSINESS_ID] = usuario.negocioActualId
        }
    }

    suspend fun leer(): StoredSession? {
        val preferences = dataStore.data.first()
        val encryptedToken = preferences[REFRESH_TOKEN] ?: return null
        val correo = preferences[EMAIL]
        if (correo.isNullOrBlank()) {
            limpiar()
            return null
        }

        val refreshToken = try {
            decrypt(encryptedToken)
        } catch (exception: GeneralSecurityException) {
            Log.w(TAG, "No se pudo descifrar la sesión guardada; se eliminará", exception)
            limpiar()
            return null
        } catch (exception: IllegalArgumentException) {
            Log.w(TAG, "La sesión guardada no tiene un formato válido; se eliminará", exception)
            limpiar()
            return null
        }

        return StoredSession(
            refreshToken = refreshToken,
            correo = correo,
            negocioSeleccionadoId = preferences[BUSINESS_ID]
        )
    }

    suspend fun guardarNegocioSeleccionado(negocioId: Long) {
        dataStore.edit { preferences ->
            if (preferences[REFRESH_TOKEN] != null) {
                preferences[BUSINESS_ID] = negocioId
            }
        }
    }

    suspend fun limpiar() {
        eliminarClave()
        dataStore.edit { it.clear() }
    }

    private fun encrypt(value: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val encrypted = cipher.iv + cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(encrypted, Base64.NO_WRAP)
    }

    private fun decrypt(value: String): String {
        val encrypted = Base64.decode(value, Base64.NO_WRAP)
        if (encrypted.size <= GCM_IV_LENGTH_BYTES) {
            throw IllegalArgumentException("Datos de sesión cifrados incompletos")
        }
        val iv = encrypted.copyOfRange(0, GCM_IV_LENGTH_BYTES)
        val ciphertext = encrypted.copyOfRange(GCM_IV_LENGTH_BYTES, encrypted.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
        return String(cipher.doFinal(ciphertext), Charsets.UTF_8)
    }

    private fun secretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        val existingKey = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existingKey != null) return existingKey

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    private fun eliminarClave() {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        if (keyStore.containsAlias(KEY_ALIAS)) keyStore.deleteEntry(KEY_ALIAS)
    }

    private companion object {
        const val TAG = "SessionStore"
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val KEY_ALIAS = "stockly_session_refresh_key"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_IV_LENGTH_BYTES = 12
        const val GCM_TAG_LENGTH_BITS = 128

        val REFRESH_TOKEN = stringPreferencesKey("encrypted_refresh_token")
        val EMAIL = stringPreferencesKey("user_email")
        val BUSINESS_ID = longPreferencesKey("selected_business_id")
    }
}
