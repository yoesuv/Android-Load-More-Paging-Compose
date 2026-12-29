package com.yoesuv.infinitescroll.core.networks

import android.util.Log
import com.yoesuv.infinite_scroll.compose.BuildConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.accept
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Singleton object that provides a configured Ktor HttpClient instance
 */
object AppHttpClient {
    private const val TIME_OUT = 60_000L

    /**
     * Creates and returns a configured Ktor HttpClient instance
     */
    val client =
        HttpClient(Android) {
            // Configure timeout
            install(HttpTimeout) {
                requestTimeoutMillis = TIME_OUT
                connectTimeoutMillis = TIME_OUT
                socketTimeoutMillis = TIME_OUT
            }

            // Configure content negotiation with JSON serialization
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                    },
                )
            }

            // Configure logging for debugging (debug builds only)
            if (BuildConfig.DEBUG) {
                install(Logging) {
                    logger =
                        object : Logger {
                            override fun log(message: String) {
                                Log.d("Ktor", message)
                            }
                        }
                    level = LogLevel.ALL
                }
            }

            // Configure default request headers
            defaultRequest {
                contentType(ContentType.Application.Json)
                accept(ContentType.Application.Json)
            }

            // Throw exceptions for non-2xx responses
            expectSuccess = true
        }
}
