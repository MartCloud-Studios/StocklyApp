package co.edu.univalle.stocklyapp.core.di

import co.edu.univalle.stocklyapp.core.network.NetworkModule
import co.edu.univalle.stocklyapp.data.repository.AuthRepositoryImpl
import co.edu.univalle.stocklyapp.data.repository.NegocioRepositoryImpl
import co.edu.univalle.stocklyapp.domain.repository.AuthRepository
import co.edu.univalle.stocklyapp.domain.repository.NegocioRepository

/** Inyección de dependencias manual (sin Hilt) para mantenerlo simple. */
object AppContainer {
    val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(NetworkModule.authApi)
    }

    val negocioRepository: NegocioRepository by lazy {
        NegocioRepositoryImpl(NetworkModule.negocioApi)
    }
}
