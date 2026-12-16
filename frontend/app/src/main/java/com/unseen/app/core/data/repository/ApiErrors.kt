package com.unseen.app.core.data.repository

import com.unseen.app.core.data.remote.dto.ErrorResponseDto
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

// Every repository turns a failed call into one sentence a screen can show, so the wording
// lives in one place instead of being repeated in each of them.
fun readableMessage(error: Throwable, json: Json): String = when (error) {
    is IOException -> "No internet connection. Please try again."
    is HttpException -> backendDetail(error, json) ?: "Something went wrong. Please try again."
    else -> "Something went wrong. Please try again."
}

private fun backendDetail(error: HttpException, json: Json): String? = try {
    val body = error.response()?.errorBody()?.string()
    if (body.isNullOrBlank()) null else json.decodeFromString<ErrorResponseDto>(body).detail
} catch (parseError: Exception) {
    // FastAPI's own validation errors put a list in "detail", which does not parse here.
    println("[api] could not read the error body: $parseError")
    null
}
