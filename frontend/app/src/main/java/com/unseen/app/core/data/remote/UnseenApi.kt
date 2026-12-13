package com.unseen.app.core.data.remote

import com.unseen.app.core.data.remote.dto.LoginRequestDto
import com.unseen.app.core.data.remote.dto.RefreshRequestDto
import com.unseen.app.core.data.remote.dto.RegisterRequestDto
import com.unseen.app.core.data.remote.dto.TokenResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

// Every call the app makes to the FastAPI backend. Places, engagement and admin calls are added
// in the steps that build those screens.
interface UnseenApi {

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequestDto): TokenResponseDto

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequestDto): TokenResponseDto

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequestDto): TokenResponseDto
}
