package com.example.model

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class NennzeitSnapshot(
    val nennTimeString: String,         // HH:mm:ss.SSS
    val driftFormatted: String,         // +%.1fs Drift
    val nennDateString: String,         // 0000-00-DD
    val universumsJahrNullFull: String, // 0000-00-DD, HH:mm:ss.SSS Uhr
    val totalSecondsUTC: Double,
    val totalSecondsNenn: Double,
    val driftSeconds: Double,
    val daysDiff: Long
)

object NennzeitClockCalculator {
    const val FREQ_BULK = 7.50
    const val FREQ_SCHUMANN = 7.83
    const val NENN_FAKTOR = FREQ_BULK / FREQ_SCHUMANN // ≈ 0.9578544061302682
    const val ANCHOR_DATE_UTC = 1786060800000L // 06.08.2026 00:00:00 UTC ≡ Tag 00

    fun calculate(currentTimeMillis: Long = System.currentTimeMillis()): NennzeitSnapshot {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = currentTimeMillis
        }

        val hoursUTC = calendar.get(Calendar.HOUR_OF_DAY)
        val minsUTC = calendar.get(Calendar.MINUTE)
        val secsUTC = calendar.get(Calendar.SECOND)
        val msUTC = calendar.get(Calendar.MILLISECOND)

        val totalSecondsUTC = hoursUTC * 3600.0 + minsUTC * 60.0 + secsUTC + msUTC / 1000.0
        val totalSecondsNenn = totalSecondsUTC * NENN_FAKTOR

        // Voreilender gravitativer Drift durch Erdschwerefeld (+42,15 ms pro Sekunde)
        val driftSeconds = totalSecondsUTC - totalSecondsNenn
        val driftFormatted = String.format(Locale.US, "+%.1fs Drift", driftSeconds)

        val hoursNenn = (totalSecondsNenn / 3600).toInt()
        val minsNenn = ((totalSecondsNenn % 3600) / 60).toInt()
        val secsNenn = (totalSecondsNenn % 60).toInt()
        val msNenn = (((totalSecondsNenn % 60) - secsNenn) * 1000).toInt().coerceIn(0, 999)

        val nennTimeString = String.format(
            Locale.US,
            "%02d:%02d:%02d.%03d",
            hoursNenn,
            minsNenn,
            secsNenn,
            msNenn
        )

        // Universums-Jahr Null Referenzanker (06.08.2026 ≡ Tag 00)
        val daysDiff = maxOf(0L, (currentTimeMillis - ANCHOR_DATE_UTC) / 86400000L)
        val nennDateString = String.format(Locale.US, "0000-00-%02d", daysDiff)
        val universumsJahrNullFull = "$nennDateString, $nennTimeString Uhr"

        return NennzeitSnapshot(
            nennTimeString = nennTimeString,
            driftFormatted = driftFormatted,
            nennDateString = nennDateString,
            universumsJahrNullFull = universumsJahrNullFull,
            totalSecondsUTC = totalSecondsUTC,
            totalSecondsNenn = totalSecondsNenn,
            driftSeconds = driftSeconds,
            daysDiff = daysDiff
        )
    }
}
