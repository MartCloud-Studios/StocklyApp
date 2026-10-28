package co.edu.univalle.stocklyapp.data.remote

import co.edu.univalle.stocklyapp.data.remote.dto.LoginRequestDto
import co.edu.univalle.stocklyapp.data.remote.dto.LoginResponseDto
import co.edu.univalle.stocklyapp.data.remote.dto.RegistroRequestDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("api/auth/registro")
    suspend fun registrar(@Body body: RegistroRequestDto): LoginResponseDto

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequestDto): LoginResponseDto
}
