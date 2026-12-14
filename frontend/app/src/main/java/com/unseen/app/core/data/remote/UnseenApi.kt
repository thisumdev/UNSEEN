package com.unseen.app.core.data.remote

import com.unseen.app.core.data.remote.dto.LoginRequestDto
import com.unseen.app.core.data.remote.dto.PlaceRequestDto
import com.unseen.app.core.data.remote.dto.PlaceResponseDto
import com.unseen.app.core.data.remote.dto.RefreshRequestDto
import com.unseen.app.core.data.remote.dto.RegisterRequestDto
import com.unseen.app.core.data.remote.dto.TokenResponseDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

// Every call the app makes to the FastAPI backend. Engagement and admin calls are added
// in the steps that build those screens.
interface UnseenApi {

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequestDto): TokenResponseDto

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequestDto): TokenResponseDto

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequestDto): TokenResponseDto

    // A null filter is left out of the request, which is how the backend asks for "everything".
    @GET("places")
    suspend fun getPlaces(
        @Query("province") province: String? = null,
        @Query("category") category: String? = null
    ): List<PlaceResponseDto>

    @GET("places/{placeId}")
    suspend fun getPlace(@Path("placeId") placeId: String): PlaceResponseDto

    @POST("places")
    suspend fun createPlace(@Body body: PlaceRequestDto): PlaceResponseDto

    @PUT("places/{placeId}")
    suspend fun updatePlace(
        @Path("placeId") placeId: String,
        @Body body: PlaceRequestDto
    ): PlaceResponseDto

    @Multipart
    @POST("places/{placeId}/photos")
    suspend fun addPhotos(
        @Path("placeId") placeId: String,
        @Part files: List<MultipartBody.Part>
    ): PlaceResponseDto

    // The backend deletes by stored path, for example "<place id>/<file>.jpg", not by URL.
    @DELETE("places/{placeId}/photos")
    suspend fun deletePhoto(
        @Path("placeId") placeId: String,
        @Query("path") path: String
    ): PlaceResponseDto
}
