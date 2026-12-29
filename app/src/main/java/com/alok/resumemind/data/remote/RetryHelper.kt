package com.alok.resumemind.data.remote

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import retrofit2.HttpException
import java.io.IOException

object RetryHelper {

    suspend fun <T> executeWithRetry(
        maxRetries: Int = 3,
        initialDelay: Long = 1000L,
        maxDelay: Long = 4000L,
        factor: Double = 2.0,
        block: suspend () -> T
    ): T {

        var currentDelay = initialDelay

        for (attempt in 0..maxRetries) {

            try {
                return block()

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                val shouldRetry = when (e) {
                    is IOException -> true

                    is HttpException -> {
                        e.code() == 408 ||
                                e.code() == 429 ||
                                e.code() in 500..599
                    }

                    else -> false
                }

                if (!shouldRetry || attempt == maxRetries) {
                    throw e
                }

                delay(currentDelay)

                currentDelay = (
                        currentDelay * factor
                        ).toLong().coerceAtMost(maxDelay)
            }
        }

        throw IllegalStateException("Unexpected retry state")
    }
}

