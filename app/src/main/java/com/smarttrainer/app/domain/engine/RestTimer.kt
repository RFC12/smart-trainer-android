package com.smarttrainer.app.domain.engine

import kotlinx.serialization.Serializable

enum class TimerPhase { RED, YELLOW, GREEN }

/**
 * Wall-clock based rest timer. Survives rotation, process death and screen-off because it only
 * stores absolute timestamps; the remaining time is always derived from the current clock.
 */
@Serializable
data class RestTimerState(
    val totalMs: Long,
    /** Epoch millis when the rest ends; null while paused. */
    val endAtMs: Long?,
    /** Remaining millis captured when paused. */
    val pausedRemainingMs: Long = 0,
) {
    val isPaused: Boolean get() = endAtMs == null

    fun remainingMs(now: Long): Long =
        if (endAtMs == null) pausedRemainingMs else (endAtMs - now).coerceAtLeast(0)

    fun progress(now: Long): Float =
        if (totalMs <= 0) 0f else (remainingMs(now).toFloat() / totalMs).coerceIn(0f, 1f)

    fun phase(now: Long): TimerPhase {
        val rem = remainingMs(now)
        return when {
            rem <= 0 -> TimerPhase.GREEN
            rem <= yellowThresholdMs(totalMs) -> TimerPhase.YELLOW
            else -> TimerPhase.RED
        }
    }

    fun pause(now: Long) = if (isPaused) this else copy(endAtMs = null, pausedRemainingMs = remainingMs(now))
    fun resume(now: Long) = if (!isPaused) this else copy(endAtMs = now + pausedRemainingMs, pausedRemainingMs = 0)

    fun add(now: Long, deltaMs: Long): RestTimerState {
        val newRemaining = (remainingMs(now) + deltaMs).coerceAtLeast(0)
        val newTotal = (totalMs + deltaMs).coerceAtLeast(newRemaining).coerceAtLeast(1000)
        return if (isPaused) copy(totalMs = newTotal, pausedRemainingMs = newRemaining)
        else copy(totalMs = newTotal, endAtMs = now + newRemaining)
    }

    fun restart(now: Long) = copy(endAtMs = now + totalMs, pausedRemainingMs = 0)
    fun skip(now: Long) = copy(endAtMs = now, pausedRemainingMs = 0)

    companion object {
        fun start(now: Long, seconds: Int) = RestTimerState(seconds * 1000L, now + seconds * 1000L)

        /** Yellow starts in the last 10 s, or the last 25 % for short rests, never under 3 s. */
        fun yellowThresholdMs(totalMs: Long): Long = minOf(10_000L, (totalMs / 4).coerceAtLeast(3_000L))
    }
}
