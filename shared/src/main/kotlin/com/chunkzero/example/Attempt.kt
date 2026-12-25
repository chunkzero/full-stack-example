package com.chunkzero.example

import kotlinx.coroutines.CancellationException
import org.slf4j.Logger

/** Runs [block], or logs that [action] failed and returns null. */
inline fun <T> Logger.attempt(
    action: String,
    block: () -> T,
): T? =
    try {
        block()
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        warn("{} failed", action, error)
        null
    }
