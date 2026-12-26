package com.example.repository

import android.content.Context
import android.net.Uri
import com.example.model.FkgWerkEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.InputStream
import java.io.InputStreamReader

class OraMasterRegisterRepository(private val context: Context) {

    private val customCsvFileName = "fkg_custom_master_register.csv"
    private val bundledAssetFileName = "fkg_werke_master_register_ab3a148f.csv"

    suspend fun loadEntries(): List<FkgWerkEntry> = withContext(Dispatchers.IO) {
        val customFile = File(context.filesDir, customCsvFileName)
        val inputStream: InputStream = if (customFile.exists() && customFile.length() > 0) {
            customFile.inputStream()
        } else {
            runCatching { context.assets.open(bundledAssetFileName) }.getOrNull()
                ?: return@withContext emptyList()
        }

        inputStream.use { parseCsv(it) }
    }

    suspend fun importCsvFromUri(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val content = context.contentResolver.openInputStream(uri)?.use { stream ->
                stream.bufferedReader(Charsets.UTF_8).readText()
            } ?: return@withContext Result.failure(Exception("Datei konnte nicht gelesen werden"))

            val entries = parseCsvString(content)
            if (entries.isEmpty()) {
                return@withContext Result.failure(Exception("Keine gültigen Einträge in CSV gefunden"))
            }

            // Save to persistent file
            val customFile = File(context.filesDir, customCsvFileName)
            customFile.writeText(content, Charsets.UTF_8)

            Result.success(entries.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resetToBundledRegister(): List<FkgWerkEntry> = withContext(Dispatchers.IO) {
        val customFile = File(context.filesDir, customCsvFileName)
        if (customFile.exists()) {
            customFile.delete()
        }
        val stream = runCatching { context.assets.open(bundledAssetFileName) }.getOrNull()
            ?: return@withContext emptyList()
        stream.use { parseCsv(it) }
    }

    fun isCustomFileActive(): Boolean {
        val customFile = File(context.filesDir, customCsvFileName)
        return customFile.exists() && customFile.length() > 0
    }

    private fun parseCsv(inputStream: InputStream): List<FkgWerkEntry> {
        val text = inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        return parseCsvString(text)
    }

    private fun parseCsvString(csvContent: String): List<FkgWerkEntry> {
        val entries = mutableListOf<FkgWerkEntry>()
        val lines = parseCsvLines(csvContent)

        if (lines.isEmpty()) return entries

        // Determine column indexes from header
        val header = lines.first()
        val werkNrIdx = header.indexOfFirst { it.trim().equals("Werk_Nr", ignoreCase = true) }
        val titelIdx = header.indexOfFirst { it.trim().equals("Titel", ignoreCase = true) }
        val versionIdx = header.indexOfFirst { it.trim().equals("Version", ignoreCase = true) }
        val kategorieIdx = header.indexOfFirst { it.trim().equals("Kategorie", ignoreCase = true) }
        val statusIdx = header.indexOfFirst { it.trim().equals("Status", ignoreCase = true) }
        val datumIdx = header.indexOfFirst { it.trim().equals("Datum", ignoreCase = true) }
        val spannerIdIdx = header.indexOfFirst { it.trim().equals("Spanner_ID", ignoreCase = true) }
        val doiLinkIdx = header.indexOfFirst { it.trim().equals("DOI_Link", ignoreCase = true) }
        val cloudOrdnerLinkIdx = header.indexOfFirst { it.trim().equals("Cloud_Ordner_Link", ignoreCase = true) }
        val pruefsummeIdx = header.indexOfFirst { it.trim().equals("Pruefsumme", ignoreCase = true) }
        val dokuTypIdx = header.indexOfFirst { it.trim().equals("Dokumentations_Typ", ignoreCase = true) }
        val kernergebnisIdx = header.indexOfFirst { it.trim().equals("Kernergebnis", ignoreCase = true) }
        val pruefNotizIdx = header.indexOfFirst { it.trim().equals("Pruef_Notiz", ignoreCase = true) }

        for (i in 1 until lines.size) {
            val cols = lines[i]
            if (cols.isEmpty() || cols.all { it.isBlank() }) continue

            fun getCol(idx: Int): String = if (idx in cols.indices) cols[idx].trim() else ""

            val rawNr = getCol(if (werkNrIdx != -1) werkNrIdx else 0)
            val nr = rawNr.toIntOrNull() ?: continue

            entries.add(
                FkgWerkEntry(
                    werkNr = nr,
                    titel = getCol(if (titelIdx != -1) titelIdx else 1),
                    version = getCol(if (versionIdx != -1) versionIdx else 2),
                    kategorie = getCol(if (kategorieIdx != -1) kategorieIdx else 3),
                    status = getCol(if (statusIdx != -1) statusIdx else 4),
                    datum = getCol(if (datumIdx != -1) datumIdx else 5),
                    spannerId = getCol(if (spannerIdIdx != -1) spannerIdIdx else 6),
                    doiLink = getCol(if (doiLinkIdx != -1) doiLinkIdx else 7),
                    cloudOrdnerLink = getCol(if (cloudOrdnerLinkIdx != -1) cloudOrdnerLinkIdx else 8),
                    pruefsumme = getCol(if (pruefsummeIdx != -1) pruefsummeIdx else 9),
                    dokumentationsTyp = getCol(if (dokuTypIdx != -1) dokuTypIdx else 10),
                    kernergebnis = getCol(if (kernergebnisIdx != -1) kernergebnisIdx else 11),
                    pruefNotiz = getCol(if (pruefNotizIdx != -1) pruefNotizIdx else 12)
                )
            )
        }

        return entries.sortedBy { it.werkNr }
    }

    /**
     * Standard RFC-4180 CSV Parser (unterstützt Anführungszeichen und Kommas in Feldern)
     */
    private fun parseCsvLines(csvText: String): List<List<String>> {
        val result = mutableListOf<List<String>>()
        val currentField = StringBuilder()
        val currentRow = mutableListOf<String>()
        var inQuotes = false
        var i = 0

        while (i < csvText.length) {
            val c = csvText[i]
            when {
                inQuotes -> {
                    if (c == '"') {
                        if (i + 1 < csvText.length && csvText[i + 1] == '"') {
                            currentField.append('"')
                            i++ // skip escaped quote
                        } else {
                            inQuotes = false
                        }
                    } else {
                        currentField.append(c)
                    }
                }
                c == '"' -> {
                    inQuotes = true
                }
                c == ',' -> {
                    currentRow.add(currentField.toString())
                    currentField.clear()
                }
                c == '\r' -> {
                    if (i + 1 < csvText.length && csvText[i + 1] == '\n') {
                        i++
                    }
                    currentRow.add(currentField.toString())
                    currentField.clear()
                    result.add(ArrayList(currentRow))
                    currentRow.clear()
                }
                c == '\n' -> {
                    currentRow.add(currentField.toString())
                    currentField.clear()
                    result.add(ArrayList(currentRow))
                    currentRow.clear()
                }
                else -> {
                    currentField.append(c)
                }
            }
            i++
        }

        if (currentField.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(currentField.toString())
            result.add(currentRow)
        }

        return result
    }
}
