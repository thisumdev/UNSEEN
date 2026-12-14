package com.unseen.app.core.data.repository

import android.content.Context
import android.net.Uri
import com.unseen.app.core.data.local.dao.PlaceDao
import com.unseen.app.core.data.remote.UnseenApi
import com.unseen.app.core.data.remote.dto.ErrorResponseDto
import com.unseen.app.core.data.remote.dto.PlaceRequestDto
import com.unseen.app.core.data.remote.dto.PlaceResponseDto
import com.unseen.app.core.domain.model.Place
import com.unseen.app.core.domain.model.PlaceForm
import com.unseen.app.core.domain.repository.PlaceRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaceRepositoryImpl @Inject constructor(
    private val api: UnseenApi,
    private val placeDao: PlaceDao,
    private val json: Json,
    @param:ApplicationContext private val context: Context
) : PlaceRepository {

    override fun observePlaces(province: String?, category: String?): Flow<List<Place>> =
        placeDao.observeFiltered(province, category).map { rows -> rows.map { it.toPlace() } }

    override fun observePlace(placeId: String): Flow<Place?> =
        placeDao.observePlace(placeId).map { it?.toPlace() }

    override suspend fun refreshPlaces(province: String?, category: String?): Result<Unit> {
        println("[places] refreshing province=$province category=$category")
        return try {
            val places = api.getPlaces(province, category).map { it.toEntity() }
            // A filtered refresh only knows about part of the feed, so it must not wipe the rest.
            if (province == null && category == null) {
                placeDao.replaceAll(places)
            } else {
                placeDao.upsertAll(places)
            }
            println("[places] cached ${places.size} places")
            Result.success(Unit)
        } catch (error: Exception) {
            println("[places] refresh failed: ${error.javaClass.simpleName}")
            Result.failure(Exception(readableMessage(error)))
        }
    }

    override suspend fun refreshPlace(placeId: String): Result<Unit> = try {
        placeDao.upsertAll(listOf(api.getPlace(placeId).toEntity()))
        Result.success(Unit)
    } catch (error: Exception) {
        println("[places] could not refresh $placeId: ${error.javaClass.simpleName}")
        Result.failure(Exception(readableMessage(error)))
    }

    override suspend fun createPlace(form: PlaceForm, photoUris: List<String>): Result<String> {
        println("[places] creating '${form.title}' with ${photoUris.size} photos")
        return try {
            // The backend creates the row first and takes its photos on a second call.
            var saved = api.createPlace(form.toRequest())
            if (photoUris.isNotEmpty()) {
                saved = api.addPhotos(saved.id, buildPhotoParts(photoUris))
            }
            cache(saved)
            println("[places] created ${saved.id}")
            Result.success(saved.id)
        } catch (error: Exception) {
            println("[places] create failed: ${error.javaClass.simpleName}")
            Result.failure(Exception(readableMessage(error)))
        }
    }

    override suspend fun updatePlace(
        placeId: String,
        form: PlaceForm,
        newPhotoUris: List<String>,
        removedPhotoUrls: List<String>
    ): Result<String> {
        println("[places] updating $placeId, +${newPhotoUris.size} photos, -${removedPhotoUrls.size}")
        return try {
            var saved = api.updatePlace(placeId, form.toRequest())
            for (url in removedPhotoUrls) {
                saved = api.deletePhoto(placeId, storagePathOf(url))
            }
            if (newPhotoUris.isNotEmpty()) {
                saved = api.addPhotos(placeId, buildPhotoParts(newPhotoUris))
            }
            cache(saved)
            println("[places] updated $placeId")
            Result.success(placeId)
        } catch (error: Exception) {
            println("[places] update failed for $placeId: ${error.javaClass.simpleName}")
            Result.failure(Exception(readableMessage(error)))
        }
    }

    private suspend fun cache(place: PlaceResponseDto) {
        try {
            placeDao.upsertAll(listOf(place.toEntity()))
        } catch (error: Exception) {
            // The post is already saved on the server, so a cache write failure is not fatal.
            println("[places] could not cache ${place.id}: $error")
        }
    }

    private fun PlaceForm.toRequest() = PlaceRequestDto(
        title = title.trim(),
        province = province,
        exactLocation = exactLocation.trim(),
        category = category,
        description = description.trim()
    )

    // Reads each picked photo out of the gallery and wraps it as one multipart file.
    private fun buildPhotoParts(photoUris: List<String>): List<MultipartBody.Part> {
        val parts = mutableListOf<MultipartBody.Part>()
        for ((index, uriText) in photoUris.withIndex()) {
            val uri = Uri.parse(uriText)
            val type = context.contentResolver.getType(uri) ?: "image/jpeg"
            val bytes = try {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            } catch (error: Exception) {
                println("[places] could not read the picked photo: $error")
                null
            } ?: throw IOException("Could not read one of the selected photos")

            val body = bytes.toRequestBody(type.toMediaTypeOrNull())
            val extension = type.substringAfter('/', "jpeg")
            parts.add(MultipartBody.Part.createFormData("files", "photo_$index.$extension", body))
        }
        return parts
    }

    // The API returns public URLs but deletes by stored path, which is the last two URL segments.
    private fun storagePathOf(url: String): String =
        url.trimEnd('/').split('/').takeLast(2).joinToString("/")

    // Turns whatever went wrong into one sentence a screen can show.
    private fun readableMessage(error: Exception): String = when (error) {
        is IOException -> "No internet connection. Please try again."
        is HttpException -> backendDetail(error) ?: "Something went wrong. Please try again."
        else -> "Something went wrong. Please try again."
    }

    private fun backendDetail(error: HttpException): String? = try {
        val body = error.response()?.errorBody()?.string()
        if (body.isNullOrBlank()) null else json.decodeFromString<ErrorResponseDto>(body).detail
    } catch (parseError: Exception) {
        // FastAPI's own validation errors put a list in "detail", which does not parse here.
        println("[places] could not read the error body: $parseError")
        null
    }
}
