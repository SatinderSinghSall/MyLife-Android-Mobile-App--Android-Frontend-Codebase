package com.mylife.app.data.repository

import com.mylife.app.data.local.auth.TokenDataStore
import com.mylife.app.data.remote.auth.*
import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val authApi: AuthApi,
    private val tokenDataStore: TokenDataStore
) {

    suspend fun register(
        request: RegisterRequest
    ): Result<RegisterResponse> = safeApiCall {
        authApi.register(request)
    }

    suspend fun verifyEmail(
        request: VerifyEmailRequest
    ): Result<VerifyEmailResponse> = safeApiCall {
        authApi.verifyEmail(request)
    }

    suspend fun resendOtp(
        request: ResendOtpRequest
    ): Result<MessageResponse> = safeApiCall {
        authApi.resendOtp(request)
    }

    suspend fun login(
        request: LoginRequest
    ): Result<LoginResponse> {
        return safeApiCall {
            authApi.login(request)
        }.onSuccess { response ->
            tokenDataStore.saveTokens(
                accessToken = response.accessToken,
                refreshToken = response.refreshToken
            )
        }
    }

    suspend fun refreshToken(): Result<RefreshResponse> {
        val refreshToken = tokenDataStore.getRefreshToken()
            ?: return Result.failure(
                IllegalStateException("No refresh token available")
            )

        return safeApiCall {
            authApi.refresh(RefreshTokenRequest(refreshToken))
        }.onSuccess { response ->
            tokenDataStore.saveTokens(
                accessToken = response.accessToken,
                refreshToken = response.refreshToken
            )
        }
    }

    /**
     * Logs out the current device.
     * Local tokens are cleared even if the server request fails.
     */
    suspend fun logout(): Result<MessageResponse> {
        return try {
            val refreshToken = tokenDataStore.getRefreshToken()

            val result = if (refreshToken != null) {
                safeApiCall {
                    authApi.logout(LogoutRequest(refreshToken))
                }
            } else {
                Result.success(
                    MessageResponse(
                        success = true,
                        message = "No active session"
                    )
                )
            }

            tokenDataStore.clearTokens()
            result

        } catch (exception: CancellationException) {
            throw exception

        } catch (exception: Exception) {
            tokenDataStore.clearTokens()
            Result.failure(exception)
        }
    }

    /**
     * Logs out all active sessions for this account.
     * Clears the current device's local tokens regardless of API outcome.
     */
    suspend fun logoutAll(): Result<MessageResponse> {
        return try {
            val result = safeApiCall {
                authApi.logoutAll()
            }

            tokenDataStore.clearTokens()
            result

        } catch (exception: CancellationException) {
            throw exception

        } catch (exception: Exception) {
            tokenDataStore.clearTokens()
            Result.failure(exception)
        }
    }

    suspend fun forgotPassword(
        request: ForgotPasswordRequest
    ): Result<MessageResponse> = safeApiCall {
        authApi.forgotPassword(request)
    }

    suspend fun resetPassword(
        request: ResetPasswordRequest
    ): Result<MessageResponse> = safeApiCall {
        authApi.resetPassword(request)
    }

    private suspend fun <T : Any> safeApiCall(
        apiCall: suspend () -> retrofit2.Response<T>
    ): Result<T> {
        return try {
            val response = apiCall()

            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(
                    Exception("Empty server response")
                )
            } else {
                val errorMessage = response.errorBody()
                    ?.string()
                    ?: "Request failed (${response.code()})"

                Result.failure(Exception(errorMessage))
            }

        } catch (exception: CancellationException) {
            throw exception

        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}
