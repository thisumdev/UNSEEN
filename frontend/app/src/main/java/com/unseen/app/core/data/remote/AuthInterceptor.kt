package com.unseen.app.core.data.remote

import com.unseen.app.core.session.SessionManager
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

// Adds the login token to every request that needs one.
@Singleton
class AuthInterceptor @Inject constructor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        // Register, login and refresh happen before there is a token, so they go out untouched.
        if (request.url.encodedPath.startsWith("/auth/")) {
            return chain.proceed(request)
        }

        val token = sessionManager.accessTokenBlocking()
        if (token.isNullOrBlank()) {
            println("[network] no token for ${request.url.encodedPath}, sending without it")
            return chain.proceed(request)
        }

        val authorised = request.newBuilder()
            .addHeader("Authorization", "Bearer $token")
            .build()
        return chain.proceed(authorised)
    }
}
