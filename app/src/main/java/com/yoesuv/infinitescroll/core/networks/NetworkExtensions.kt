package com.yoesuv.infinitescroll.core.networks

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.RedirectResponseException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.statement.HttpResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.SerializationException
import java.io.IOException

/**
 * Extension function to safely execute a network request and return the result as a Flow of NetworkResult
 */
inline fun <reified T> HttpClient.safeRequest(crossinline block: suspend HttpClient.() -> HttpResponse): Flow<NetworkResult<T>> =
    flow {
        try {
            // Emit loading state
            emit(NetworkResult.loading())

            // Execute the request
            val response = block()

            // Check if the response is successful
            if (response.status.value in 200..299) {
                // Parse the response body
                val body: T = response.body()
                emit(NetworkResult.success(body))
            } else {
                // Handle HTTP error
                emit(NetworkResult.error("HTTP Error ${response.status.value}: ${response.status.description}"))
            }
        } catch (e: Exception) {
            throw e
        }
    }.catch { e ->
        // Propagate cancellation so structured concurrency is preserved
        if (e is CancellationException) {
            throw e
        }
        // Handle exceptions outside the main flow to avoid transparency violations
        when (e) {
            is RedirectResponseException -> {
                // 3xx responses
                emit(NetworkResult.error("Redirect error: ${e.message}"))
            }

            is ClientRequestException -> {
                // 4xx responses
                emit(NetworkResult.error("Client request error: ${e.message}"))
            }

            is ServerResponseException -> {
                // 5xx responses
                emit(NetworkResult.error("Server response error: ${e.message}"))
            }

            is IOException -> {
                // Network error
                emit(NetworkResult.error("Network error: ${e.message}"))
            }

            else -> {
                if (e is SerializationException || e.message?.contains("Failed to parse") == true) {
                    emit(NetworkResult.error("Failed to parse response: ${e.message}"))
                } else {
                    // Generic errors
                    emit(NetworkResult.error(Exception("Generic error: ${e.message}")))
                }
            }
        }
    }
