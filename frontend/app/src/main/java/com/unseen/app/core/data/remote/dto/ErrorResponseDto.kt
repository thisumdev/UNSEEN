package com.unseen.app.core.data.remote.dto

import kotlinx.serialization.Serializable

// FastAPI returns {"detail": "Invalid email or password"} for the errors we raise ourselves.
// Its own validation errors put a list in "detail" instead, so parsing can fail and the caller falls back.
@Serializable
data class ErrorResponseDto(
    val detail: String
)
