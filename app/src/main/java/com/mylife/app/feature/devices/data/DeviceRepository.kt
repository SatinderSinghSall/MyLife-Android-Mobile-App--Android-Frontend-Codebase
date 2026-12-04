package com.mylife.app.feature.devices.data

import com.mylife.app.core.network.ApiService
import com.mylife.app.feature.devices.data.model.DeviceDto
import com.mylife.app.feature.devices.data.model.DeviceRegisterRequest
import com.mylife.app.feature.devices.data.model.DeviceUpdateRequest
import com.mylife.app.feature.devices.data.model.SessionDto
import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceRepository @Inject constructor(
    private val apiService: ApiService
) {

    suspend fun getDevices(): Result<List<DeviceDto>> =
        safeApiCall {
            val response = apiService.getDevices()
            val body = response.body()

            if (!response.isSuccessful) {
                throw Exception(
                    body?.message ?: response.errorBody()?.string()
                    ?: "Unable to load devices."
                )
            }

            body?.data ?: throw Exception("Device list was empty.")
        }

    suspend fun registerDevice(
        request: DeviceRegisterRequest
    ): Result<DeviceDto> = safeApiCall {
        val response = apiService.registerDevice(request)
        val body = response.body()

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string() ?: "Device registration failed."
            )
        }

        body?.data ?: throw Exception("Device registration returned no data.")
    }

    suspend fun updateDevice(
        id: String,
        request: DeviceUpdateRequest
    ): Result<DeviceDto> = safeApiCall {
        val response = apiService.updateDevice(id, request)
        val body = response.body()

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string() ?: "Unable to update device."
            )
        }

        body?.data ?: throw Exception("Updated device was not returned.")
    }

    suspend fun removeDevice(id: String): Result<Unit> =
        safeApiCall {
            val response = apiService.removeDevice(id)

            if (!response.isSuccessful) {
                throw Exception(
                    response.errorBody()?.string() ?: "Unable to remove device."
                )
            }

            Unit
        }

    suspend fun getSessions(): Result<List<SessionDto>> =
        safeApiCall {
            val response = apiService.getMySessions()
            val body = response.body()

            if (!response.isSuccessful) {
                throw Exception(
                    response.errorBody()?.string()
                        ?: "Unable to load sessions."
                )
            }

            body?.data ?: throw Exception("Session list was empty.")
        }

    suspend fun logoutAllSessions(): Result<Unit> =
        safeApiCall {
            val response = apiService.logoutAllSessions()

            if (!response.isSuccessful) {
                throw Exception(
                    response.errorBody()?.string()
                        ?: "Unable to log out all sessions."
                )
            }

            Unit
        }

    private suspend fun <T> safeApiCall(
        block: suspend () -> T
    ): Result<T> {
        return try {
            Result.success(block())
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}