package com.mylife.app.core.network

import com.mylife.app.data.local.auth.TokenDataStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenDataStore: TokenDataStore
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        val path = originalRequest.url.encodedPath

        val isPublicEndpoint = path.contains("/auth/login") ||
                path.contains("/auth/register") ||
                path.contains("/auth/verify-email") ||
                path.contains("/auth/resend-otp") ||
                path.contains("/auth/forgot-password") ||
                path.contains("/auth/reset-password") ||
                path.contains("/auth/refresh")

        if (isPublicEndpoint) {
            return chain.proceed(originalRequest)
        }

        val accessToken = runBlocking {
            tokenDataStore.getAccessToken()
        }

        val authenticatedRequest = originalRequest.newBuilder()
            .apply {
                if (!accessToken.isNullOrBlank()) {
                    header(
                        "Authorization",
                        "Bearer $accessToken"
                    )
                }
            }
            .build()

        return chain.proceed(authenticatedRequest)
    }
}
