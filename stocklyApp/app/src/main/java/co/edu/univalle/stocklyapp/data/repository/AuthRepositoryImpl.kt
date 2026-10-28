package co.edu.univalle.stocklyapp.data.repository

import co.edu.univalle.stocklyapp.core.network.safeApiCall
import co.edu.univalle.stocklyapp.core.util.Resource
import co.edu.univalle.stocklyapp.data.remote.AuthApi
import co.edu.univalle.stocklyapp.data.remote.dto.LoginRequestDto
import co.edu.univalle.stocklyapp.data.remote.dto.RegistroRequestDto
import co.edu.univalle.stocklyapp.domain.model.NegocioAcceso
import co.edu.univalle.stocklyapp.domain.model.Usuario
import co.edu.univalle.stocklyapp.domain.repository.AuthRepository

class AuthRepositoryImpl(private val api: AuthApi) : AuthRepository {

    override suspend fun registrar(
        nombreUsuario: String,
        correo: String,
        contrasena: String,
        nombreNegocio: String
    ): Resource<Unit> = safeApiCall(
        mensajePorCodigo = { codigo ->
            if (codigo == 409) "Ese correo ya está registrado" else null
        }
    ) {
        api.registrar(
            RegistroRequestDto(
                nombre = nombreUsuario,
                email = correo,
                password = contrasena,
                nombreNegocio = nombreNegocio,
            )
        )
        Unit
    }

    override suspend fun login(correo: String, contrasena: String): Resource<Usuario> {
        val response = safeApiCall(
            mensajePorCodigo = { codigo ->
                if (codigo == 401) {
                    "Correo o contraseña incorrectos"
                } else null
            }
        ) {
            api.login(LoginRequestDto(email = correo, password = contrasena))
        }

        return when (response) {
            is Resource.Error -> response
            is Resource.Success -> {
                val r = response.data
                val negocios = r.negocios.map { negocio ->
                    NegocioAcceso(negocio.negocioId, negocio.nombre, negocio.rol)
                }
                val negocioInicial = negocios.firstOrNull()
                    ?: return Resource.Error("Tu cuenta no tiene negocios activos")
                Resource.Success(
                    Usuario(
                        id = r.usuarioId,
                        nombreUsuario = r.nombre,
                        correo = correo.trim().lowercase(),
                        negocios = negocios,
                        negocioActualId = negocioInicial.negocioId,
                        accessToken = r.accessToken,
                        tokenType = r.tokenType
                    )
                )
            }
        }
    }

    override suspend fun recuperarContrasena(correo: String): Resource<Unit> =
        Resource.Error("El servidor todavía no ofrece recuperación de contraseña")
}
