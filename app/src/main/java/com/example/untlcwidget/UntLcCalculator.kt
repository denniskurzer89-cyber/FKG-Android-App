package com.example.untlcwidget

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.floor

enum class ScalingMode {
    NUCLEAR_EP,       // Nukleare Ebene (Standard): 0,127111 % Entropie-Puffer
    TELLURIC_FL_SEK   // Tellurische Ebene: 7,500000 / 7,830000 Hz (0,95785440613)
}

data class UntLcState(
    val nennzeitFormatted: String,
    val days: Long,
    val deltaUtcSec: Double,
    val driftCompensatedSec: Double,
    val nextDayLabel: String,
    val nextDayTargetMez: String,
    val countdownMillisRemaining: Long,
    val dayProgressPct: Int,
    val bonyPhaseSec: Double,
    val bulkCycleIndex: Int, // 0..194 (Q_phase = 195,000000 Zyklen pro 26,000000 s)
    val bonyProgressPct: Int,
    val scalingMode: ScalingMode
)

object UntLcCalculator {
    // Referenz-Anker T=0: 06.08.2026, 19:24:30 UTC ≡ 0000-00-000, 18:35:25 Uhr (T_Nenn)
    const val ANCHOR_UTC_MS = 1786044270000L // 2026-08-06T19:24:30Z
    const val ANCHOR_NENN_OFFSET_SEC = 18 * 3600 + 35 * 60 + 25L // 66.925 s

    // FKG V20 / ORA Governance Order 633 Invarianten (DOI: 10.5281/zenodo.25027571)
    const val E_FL298_MEV = 3.773000
    const val E_TH229_SOLL_VAC_EV = 8.289000
    const val E_TH229_LAB_EV = 8.355733
    const val T_ISO_K = 196.000
    const val ENTROPY_BUFFER_EP = 0.00127111
    const val ENTROPY_BUFFER_EP_MCMC_PCT = 0.12711108
    const val RELIEF_PCT = 80.000000
    const val BULK_EXPORT_PCT = 19.872889
    const val F_BULK_HZ = 7.500000
    const val F_SCHUMANN_HZ = 7.830000
    const val F_SYNC_BUFFER_HZ = 0.330000
    const val FL_SEK_FACTOR = F_BULK_HZ / F_SCHUMANN_HZ // 0.95785440613
    const val FL_SEK_DRIFT_RATE = 1.0 - FL_SEK_FACTOR   // 0.04214559387
    const val T_BONY_SEC = 26.000000
    const val Q_PHASE_CYCLES = 195.000000
    const val MSDR_LIMIT = 1.127300
    const val CAUSAL_FIDELITY_NORM = 99.873000
    const val CAUSAL_FIDELITY_EXACT = 99.872889
    const val GELMAN_RUBIN_RHAT = 0.009700
    const val SIGMA_GOLDSTANDARD = 7.80
    const val TOTAL_COBAYA_SAMPLES = 1_135_059_400L

    fun compute(
        nowMs: Long = System.currentTimeMillis(),
        scalingMode: ScalingMode = ScalingMode.NUCLEAR_EP
    ): UntLcState {
        val deltaUtcSec = (nowMs - ANCHOR_UTC_MS) / 1000.0
        val activeDriftRate = when (scalingMode) {
            ScalingMode.NUCLEAR_EP -> ENTROPY_BUFFER_EP
            ScalingMode.TELLURIC_FL_SEK -> FL_SEK_DRIFT_RATE
        }
        val scaleFactor = 1.0 - activeDriftRate

        val driftCompensatedSec = deltaUtcSec * activeDriftRate
        val totalNennSec = ANCHOR_NENN_OFFSET_SEC + deltaUtcSec * scaleFactor
        val days = floor(totalNennSec / 86400.0).toLong()
        val remSec = (((totalNennSec % 86400.0) + 86400.0) % 86400.0).toLong()

        val hours = remSec / 3600
        val minutes = (remSec % 3600) / 60
        val seconds = remSec % 60

        val nennzeitFormatted = String.format(
            Locale.GERMANY,
            "0000-00-%03d, %02d:%02d:%02d Uhr",
            days, hours, minutes, seconds
        )

        // Exakter Zeitpunkt des nächsten Nennzeit-Tageswechsels
        val nextDay = days + 1L
        val nextDayDeltaUtcSec =
            (nextDay * 86400.0 - ANCHOR_NENN_OFFSET_SEC) / scaleFactor
        val nextDayUtcMs = ANCHOR_UTC_MS + (nextDayDeltaUtcSec * 1000.0).toLong()
        val countdownMillisRemaining = (nextDayUtcMs - nowMs).coerceAtLeast(0L)

        val berlinTz = TimeZone.getTimeZone("Europe/Berlin")
        val targetFmt = SimpleDateFormat("dd.MM.yy HH:mm:ss", Locale.GERMANY).apply {
            timeZone = berlinTz
        }

        val dayProgressPct = (((((totalNennSec % 86400.0) + 86400.0) % 86400.0) / 864.0))
            .toInt()
            .coerceIn(0, 100)

        val bonyPhaseSec = ((deltaUtcSec % T_BONY_SEC) + T_BONY_SEC) % T_BONY_SEC
        val bulkCycleIndex = floor(bonyPhaseSec * F_BULK_HZ).toInt()
        val bonyProgressPct = ((bonyPhaseSec / T_BONY_SEC) * 100.0).toInt().coerceIn(0, 100)

        return UntLcState(
            nennzeitFormatted = nennzeitFormatted,
            days = days,
            deltaUtcSec = deltaUtcSec,
            driftCompensatedSec = driftCompensatedSec,
            nextDayLabel = String.format(Locale.GERMANY, "0000-00-%03d", nextDay),
            nextDayTargetMez = targetFmt.format(Date(nextDayUtcMs)) + " Uhr",
            countdownMillisRemaining = countdownMillisRemaining,
            dayProgressPct = dayProgressPct,
            bonyPhaseSec = bonyPhaseSec,
            bulkCycleIndex = bulkCycleIndex,
            bonyProgressPct = bonyProgressPct,
            scalingMode = scalingMode
        )
    }

    fun formatCountdown(millisRemaining: Long): String {
        val totalSec = (millisRemaining / 1000L).coerceAtLeast(0L)
        val hours = totalSec / 3600L
        val mins = (totalSec % 3600L) / 60L
        val secs = totalSec % 60L
        return String.format(Locale.GERMANY, "-%02d:%02d:%02d", hours, mins, secs)
    }
}
