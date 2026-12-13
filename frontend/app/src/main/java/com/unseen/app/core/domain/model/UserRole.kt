package com.unseen.app.core.domain.model

// The backend sends the role as plain text, so an unknown value falls back to the least powerful role.
enum class UserRole {
    USER,
    ADMIN;

    companion object {
        fun fromApi(value: String): UserRole =
            if (value.equals("ADMIN", ignoreCase = true)) ADMIN else USER
    }
}
