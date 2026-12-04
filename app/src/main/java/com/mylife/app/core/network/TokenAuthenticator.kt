
package com.mylife.app.core.network

import com.mylife.app.data.local.auth.TokenDataStore
import com.mylife.app.data.remote.auth.RefreshResponse
import com.mylife.app.data.remote.auth.RefreshTokenRequest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenAuthenticator @Inject constructor(
    private val tokenDataStore: TokenDataStore,
    private val json: Json
) : Authenticator {

    private val refreshLock = Any()

    // Separate client: no AuthInterceptor or TokenAuthenticator.
    private val refreshClient = OkHttpClient.Builder()
        .build()

    override fun authenticate(
        route: Route?,
        response: Response
    ): Request? {

        // Avoid infinite retry loops.
        if (responseCount(response) >= 2) return null

        return synchronized(refreshLock) {
            runBlocking {
                val tokens = tokenDataStore.getTokens()
                    ?: return@runBlocking null

                val currentToken = tokens.accessToken

                val failedToken = response.request
                    .header("Authorization")
                    ?.removePrefix("Bearer ")

                // Another request may already have refreshed the token.
                if (failedToken != currentToken) {
                    return@runBlocking response.request.newBuilder()
                        .header(
                            "Authorization",
                            "Bearer $currentToken"
                        )
                        .build()
                }

                try {
                    val requestBody = json.encodeToString(
                        RefreshTokenRequest(
                            refreshToken = tokens.refreshToken
                        )
                    ).toRequestBody(
                        "application/json".toMediaType()
                    )

                    val refreshRequest = Request.Builder()
                        .url("${ApiConfig.BASE_URL}auth/refresh")
                        .post(requestBody)
                        .build()

                    refreshClient.newCall(refreshRequest).execute()
                        .use { refreshResponse ->

                            if (!refreshResponse.isSuccessful) {
                                if (refreshResponse.code in 400..499) {
                                    tokenDataStore.clearTokens()
                                }
                                return@runBlocking null
                            }

                            val body = refreshResponse.body?.string()
                                ?: return@runBlocking null

                            val refreshed = json.decodeFromString<RefreshResponse>(
                                body
                            )

                            tokenDataStore.saveTokens(
                                accessToken = refreshed.accessToken,
                                refreshToken = refreshed.refreshToken
                            )

                            response.request.newBuilder()
                                .header(
                                    "Authorization",
                                    "Bearer ${refreshed.accessToken}"
                                )
                                .build()
                        }
                } catch (exception: IOException) {
                    // Preserve tokens during temporary network failures.
                    null
                } catch (exception: Exception) {
                    tokenDataStore.clearTokens()
                    null
                }
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse

        while (prior != null) {
            count++
            prior = prior.priorResponse
        }

        return count
    }
}
