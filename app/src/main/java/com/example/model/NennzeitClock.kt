package com.example.model

import com.example.untlcwidget.ScalingMode
import com.example.untlcwidget.UntLcCalculator
import com.example.untlcwidget.UntLcState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class NennzeitSnapshot(
    val nennTimeString: String,         // HH:mm:ss
    val driftFormatted: String,         // -XX.XXX,XX s (kompensierte Drift)
    val nennDateString: String,         // 0000-00-DDD
    val universumsJahrNullFull: String, // 0000-00-DDD, HH:mm:ss Uhr
    val utcMezString: String,           // dd.MM.yyyy HH:mm:ss MEZ/MESZ
    val nextDayLabel: String,
    val nextDayTargetMez: String,
    val countdownFormatted: String,
    val dayProgressPct: Int,
    val bonyPhaseSec: Double,
    val bulkCycleIndex: Int,
    val bonyProgressPct: Int,
    val scalingMode: ScalingMode,
    val totalSecondsUTC: Double,
    val driftSeconds: Double,
    val daysDiff: Long
)

object NennzeitClockCalculator {
    const val FREQ_BULK = UntLcCalculator.F_BULK_HZ
    const val FREQ_SCHUMANN = UntLcCalculator.F_SCHUMANN_HZ
    const val NENN_FAKTOR = UntLcCalculator.FL_SEK_FACTOR // 0.95785440613
    const val EP_FACTOR = 1.0 - UntLcCalculator.ENTROPY_BUFFER_EP // 0.99872889
    const val ANCHOR_DATE_UTC = UntLcCalculator.ANCHOR_UTC_MS // 2026-08-06T19:24:30Z

    fun calculate(
        currentTimeMillis: Long = System.currentTimeMillis(),
        scalingMode: ScalingMode = ScalingMode.NUCLEAR_EP
    ): NennzeitSnapshot {
        val state: UntLcState = UntLcCalculator.compute(currentTimeMillis, scalingMode)
        val nennParts = state.nennzeitFormatted.split(", ")
        val nennDateString = nennParts.getOrNull(0) ?: String.format(Locale.GERMANY, "0000-00-%03d", state.days)
        val nennTimeString = (nennParts.getOrNull(1) ?: "00:00:00 Uhr").removeSuffix(" Uhr")

        val berlinTz = TimeZone.getTimeZone("Europe/Berlin")
        val nowDate = Date(currentTimeMillis)
        val tzLabel = if (berlinTz.inDaylightTime(nowDate)) "MESZ" else "MEZ"
        val mezFmt = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.GERMANY).apply {
            timeZone = berlinTz
        }
        val utcMezString = "${mezFmt.format(nowDate)} $tzLabel"

        val driftFormatted = String.format(
            Locale.GERMANY,
            "-%,.2f s",
            state.driftCompensatedSec
        )

        return NennzeitSnapshot(
            nennTimeString = nennTimeString,
            driftFormatted = driftFormatted,
            nennDateString = nennDateString,
            universumsJahrNullFull = state.nennzeitFormatted,
            utcMezString = utcMezString,
            nextDayLabel = state.nextDayLabel,
            nextDayTargetMez = state.nextDayTargetMez,
            countdownFormatted = UntLcCalculator.formatCountdown(state.countdownMillisRemaining),
            dayProgressPct = state.dayProgressPct,
            bonyPhaseSec = state.bonyPhaseSec,
            bulkCycleIndex = state.bulkCycleIndex,
            bonyProgressPct = state.bonyProgressPct,
            scalingMode = scalingMode,
            totalSecondsUTC = state.deltaUtcSec,
            driftSeconds = state.driftCompensatedSec,
            daysDiff = state.days
        )
    }
}
