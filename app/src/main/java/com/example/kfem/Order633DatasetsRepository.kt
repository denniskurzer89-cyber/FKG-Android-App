package com.example.kfem

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class March2027DriftRow(
    val dayOfMarch: Int,
    val dateUtc: String,
    val tNennNuclear: String,
    val driftNuclearSec: Double,
    val driftTelluricSec: Double,
    val bonyCycle: Int,
    val milestoneNote: String
)

data class EphemerisRow(
    val monthYear: String,
    val tNennNuclear: String,
    val driftNuclearSec: Double,
    val planet9DistAu: String,
    val planet10DistAu: String,
    val auditStatus: String
)

object Order633DatasetsRepository {
    private const val MARCH_CSV = "fkg_v20_maerz_2027_tagesdrift_order633.csv"
    private const val EPHEMERIS_CSV = "fkg_v20_ephemeris_orbit_data_2026_2027_order633_v2.csv"

    suspend fun loadMarch2027Drift(context: Context): List<March2027DriftRow> = withContext(Dispatchers.IO) {
        runCatching {
            val text = context.assets.open(MARCH_CSV).bufferedReader(Charsets.UTF_8).readText()
            parseCsvLines(text).drop(1).mapNotNull { cols ->
                if (cols.size < 18) return@mapNotNull null
                val day = cols[0].trim().removePrefix("\uFEFF").toIntOrNull() ?: return@mapNotNull null
                March2027DriftRow(
                    dayOfMarch = day,
                    dateUtc = cols[1].trim(),
                    tNennNuclear = cols[4].trim(),
                    driftNuclearSec = cols[6].trim().toDoubleOrNull() ?: 0.0,
                    driftTelluricSec = cols[9].trim().toDoubleOrNull() ?: 0.0,
                    bonyCycle = cols[10].trim().toIntOrNull() ?: 0,
                    milestoneNote = cols[17].trim()
                )
            }
        }.getOrDefault(emptyList())
    }

    suspend fun loadEphemeris2026_2027(context: Context): List<EphemerisRow> = withContext(Dispatchers.IO) {
        runCatching {
            val text = context.assets.open(EPHEMERIS_CSV).bufferedReader(Charsets.UTF_8).readText()
            parseCsvLines(text).drop(1).mapNotNull { cols ->
                if (cols.size < 36) return@mapNotNull null
                EphemerisRow(
                    monthYear = cols[1].trim(),
                    tNennNuclear = cols[33].trim(),
                    driftNuclearSec = cols[35].trim().toDoubleOrNull() ?: 0.0,
                    planet9DistAu = cols[18].trim(),
                    planet10DistAu = cols[21].trim(),
                    auditStatus = cols[27].trim()
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun parseCsvLines(csvText: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val field = StringBuilder()
        val row = mutableListOf<String>()
        var inQuotes = false
        var i = 0
        while (i < csvText.length) {
            val c = csvText[i]
            when {
                inQuotes && c == '"' -> {
                    if (i + 1 < csvText.length && csvText[i + 1] == '"') {
                        field.append('"')
                        i++
                    } else inQuotes = false
                }
                !inQuotes && c == '"' -> inQuotes = true
                !inQuotes && c == ',' -> {
                    row.add(field.toString())
                    field.clear()
                }
                !inQuotes && (c == '\n' || c == '\r') -> {
                    if (c == '\r' && i + 1 < csvText.length && csvText[i + 1] == '\n') i++
                    row.add(field.toString())
                    field.clear()
                    if (row.any { it.isNotBlank() }) rows.add(ArrayList(row))
                    row.clear()
                }
                else -> field.append(c)
            }
            i++
        }
        if (field.isNotEmpty() || row.isNotEmpty()) {
            row.add(field.toString())
            if (row.any { it.isNotBlank() }) rows.add(row)
        }
        return rows
    }
}
