package com.example.data.catalog

import java.util.Locale

/**
 * 4-Hour Epoch System for Garages, Shops, .marketplace Economy, and Workbench cooldowns.
 * - 1 Epoch = 4 hours (14,400 seconds)
 * - 1 Day   = 6 Epochs (E1..E6)
 *
 * Epoch Windows (UTC / local-consistent 4h blocks):
 * - E1: 00:00 – 04:00 (Night)
 * - E2: 04:00 – 08:00 (Dawn)
 * - E3: 08:00 – 12:00 (Morning)
 * - E4: 12:00 – 16:00 (Midday)
 * - E5: 16:00 – 20:00 (Dusk)
 * - E6: 20:00 – 24:00 (Late)
 */
object EpochSystem {
    const val EPOCH_DURATION_MS: Long = 4L * 60L * 60L * 1000L // 4 hours
    const val EPOCHS_PER_DAY: Int = 6
    const val DAY_DURATION_MS: Long = EPOCH_DURATION_MS * EPOCHS_PER_DAY // 24 hours

    data class EpochSnapshot(
        val absoluteEpoch: Long,
        val dayNumber: Long,
        val epochOfDay: Int, // 1..6
        val windowLabel: String,
        val phaseName: String,
        val remainingMs: Long,
    ) {
        val shortLabel: String
            get() = "E$epochOfDay/$EPOCHS_PER_DAY"

        val fullLabel: String
            get() = "Day $dayNumber • Epoch $epochOfDay/$EPOCHS_PER_DAY ($phaseName)"

        val countdownText: String
            get() {
                val totalSec = (remainingMs / 1000L).coerceAtLeast(0L)
                val hrs = totalSec / 3600L
                val mins = (totalSec % 3600L) / 60L
                val secs = totalSec % 60L
                return String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
            }

        val progressFraction: Float
            get() = (1f - (remainingMs.toFloat() / EPOCH_DURATION_MS.toFloat())).coerceIn(0f, 1f)
    }

    fun currentSnapshot(nowMs: Long = System.currentTimeMillis(), epochOffset: Long = 0L): EpochSnapshot {
        val baseEpoch = nowMs / EPOCH_DURATION_MS
        val absEpoch = baseEpoch + epochOffset
        val dayNum = (absEpoch / EPOCHS_PER_DAY) + 1L
        val epochIndex = ((absEpoch % EPOCHS_PER_DAY) + EPOCHS_PER_DAY).toInt() % EPOCHS_PER_DAY // 0..5
        val epochOfDay = epochIndex + 1

        val msIntoCurrentEpoch = ((nowMs % EPOCH_DURATION_MS) + EPOCH_DURATION_MS) % EPOCH_DURATION_MS
        val remainingMs = EPOCH_DURATION_MS - msIntoCurrentEpoch

        val (windowLabel, phaseName) = when (epochOfDay) {
            1 -> "00:00–04:00" to "Night"
            2 -> "04:00–08:00" to "Dawn"
            3 -> "08:00–12:00" to "Morning"
            4 -> "12:00–16:00" to "Midday"
            5 -> "16:00–20:00" to "Dusk"
            else -> "20:00–24:00" to "Late"
        }

        return EpochSnapshot(
            absoluteEpoch = absEpoch,
            dayNumber = dayNum,
            epochOfDay = epochOfDay,
            windowLabel = windowLabel,
            phaseName = phaseName,
            remainingMs = remainingMs,
        )
    }
}
