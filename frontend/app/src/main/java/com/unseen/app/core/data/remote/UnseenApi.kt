package com.unseen.app.core.data.remote

import com.unseen.app.core.data.remote.dto.AdminReportCardDto
import com.unseen.app.core.data.remote.dto.AdminReportDetailDto
import com.unseen.app.core.data.remote.dto.AdminUserCardDto
import com.unseen.app.core.data.remote.dto.CommentRequestDto
import com.unseen.app.core.data.remote.dto.CommentResponseDto
import com.unseen.app.core.data.remote.dto.LoginRequestDto
import com.unseen.app.core.data.remote.dto.PlaceRequestDto
import com.unseen.app.core.data.remote.dto.PlaceResponseDto
import com.unseen.app.core.data.remote.dto.ProfileResponseDto
import com.unseen.app.core.data.remote.dto.ProfileUpdateDto
import com.unseen.app.core.data.remote.dto.RefreshRequestDto
import com.unseen.app.core.data.remote.dto.RegisterRequestDto
import com.unseen.app.core.data.remote.dto.ReportRequestDto
import com.unseen.app.core.data.remote.dto.ReportResponseDto
import com.unseen.app.core.data.remote.dto.ResolveRequestDto
import com.unseen.app.core.data.remote.dto.TokenResponseDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

// Every call the app makes to the FastAPI backend.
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

    @DELETE("places/{placeId}")
    suspend fun deletePlace(@Path("placeId") placeId: String)

    // Liking returns the whole updated place, so the cache can be refreshed from the answer.
    @POST("places/{placeId}/like")
    suspend fun toggleLike(@Path("placeId") placeId: String): PlaceResponseDto

    @GET("places/{placeId}/comments")
    suspend fun getComments(@Path("placeId") placeId: String): List<CommentResponseDto>

    @POST("places/{placeId}/comments")
    suspend fun addComment(
        @Path("placeId") placeId: String,
        @Body body: CommentRequestDto
    ): CommentResponseDto

    @PATCH("places/{placeId}/comments/{commentId}")
    suspend fun editComment(
        @Path("placeId") placeId: String,
        @Path("commentId") commentId: String,
        @Body body: CommentRequestDto
    ): CommentResponseDto

    @DELETE("places/{placeId}/comments/{commentId}")
    suspend fun deleteComment(
        @Path("placeId") placeId: String,
        @Path("commentId") commentId: String
    )

    @GET("saved")
    suspend fun getSaved(): List<PlaceResponseDto>

    @POST("saved/{placeId}")
    suspend fun savePlace(@Path("placeId") placeId: String)

    @DELETE("saved/{placeId}")
    suspend fun unsavePlace(@Path("placeId") placeId: String)

    @GET("me")
    suspend fun getProfile(): ProfileResponseDto

    @PATCH("me")
    suspend fun updateProfile(@Body body: ProfileUpdateDto): ProfileResponseDto

    @Multipart
    @POST("me/avatar")
    suspend fun setAvatar(@Part file: MultipartBody.Part): ProfileResponseDto

    @POST("reports")
    suspend fun createReport(@Body body: ReportRequestDto): ReportResponseDto

    // Admin routes. The backend answers 403 unless the account's role is ADMIN.
    @GET("admin/reports")
    suspend fun getAdminReports(): List<AdminReportCardDto>

    @GET("admin/reports/{placeId}")
    suspend fun getAdminReport(@Path("placeId") placeId: String): AdminReportDetailDto

    @PATCH("admin/reports/{placeId}")
    suspend fun resolveAdminReport(
        @Path("placeId") placeId: String,
        @Body body: ResolveRequestDto
    )

    @GET("admin/users")
    suspend fun getAdminUsers(): List<AdminUserCardDto>

    @DELETE("admin/users/{userId}")
    suspend fun deleteAdminUser(@Path("userId") userId: String)
}
