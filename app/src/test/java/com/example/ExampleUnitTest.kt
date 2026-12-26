package com.example

import com.example.engine.FktPhysicsEngine
import com.example.model.AuditStatus
import com.example.model.EryqParameters
import com.example.model.FktBulkState
import com.example.model.NennzeitClockCalculator
import com.example.untlcwidget.ScalingMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ExampleUnitTest {

    @Test
    fun testNominalFkgV20Axiomatics() {
        assertEquals(1.127300, FktPhysicsEngine.MSDR_NOMINAL, 1e-6)
        assertEquals(3.773000, FktPhysicsEngine.FLEROVIUM_NOMINAL_MEV, 1e-6)
        assertEquals(8.289000, FktPhysicsEngine.THORIUM_NOMINAL_EV, 1e-6)
        assertEquals(8.355733, FktPhysicsEngine.THORIUM_LAB_EV, 1e-6)
        assertEquals(0.127111, FktPhysicsEngine.EP_NORM_PCT, 1e-6)
        assertEquals(99.872889, FktPhysicsEngine.CAUSAL_FIDELITY_EXACT, 1e-6)
        assertEquals(0.009700, FktPhysicsEngine.GELMAN_RUBIN_RHAT, 1e-6)
        assertEquals(0.72, FktPhysicsEngine.HURST_NOMINAL, 0.01)
        assertEquals(7.500000, FktPhysicsEngine.FREQUENCY_NOMINAL_HZ, 1e-6)
        assertEquals(7.830000, FktPhysicsEngine.SCHUMANN_NOMINAL_HZ, 1e-6)
        assertEquals(0.330000, FktPhysicsEngine.SYNC_BUFFER_NOMINAL_HZ, 1e-6)
    }

    @Test
    fun testTh229TwoPiDerivation() {
        assertEquals(0.066733, FktPhysicsEngine.calculateTh229LinearDiffEv(), 1e-6)
        assertEquals(0.798649, FktPhysicsEngine.calculateTh229LinearDiffPct(), 1e-5)
        assertEquals(0.127109, FktPhysicsEngine.calculateEntropyBufferFromTwoPi(), 1e-5)
    }

    @Test
    fun testNennzeitClockCalculation() {
        val snapshot = NennzeitClockCalculator.calculate(scalingMode = ScalingMode.NUCLEAR_EP)
        assertNotNull(snapshot.nennTimeString)
        assertNotNull(snapshot.nennDateString)
        assertTrue(snapshot.nennDateString.matches(Regex("^0000-00-[0-9]{3}$")))
        assertTrue(snapshot.driftFormatted.startsWith("-"))
        assertEquals(7.50 / 7.83, NennzeitClockCalculator.NENN_FAKTOR, 1e-9)
        assertEquals(1.0 - 0.00127111, NennzeitClockCalculator.EP_FACTOR, 1e-9)
    }

    @Test
    fun testOraMasterRegisterCsvIntegrity() {
        val file = File("src/main/assets/fkg_werke_master_register_ab3a148f.csv")
        if (file.exists()) {
            val lines = file.readLines()
            assertEquals(736, lines.size) // 1 header + 735 entries

            val rows = lines.drop(1).map { line -> parseCsvRow(line) }
            assertEquals(735, rows.size)
            assertTrue(rows.all { it.size == 13 })

            val minNr = rows.minOf { it[0].toInt() }
            val maxNr = rows.maxOf { it[0].toInt() }
            assertEquals(1, minNr)
            assertEquals(839, maxNr)

            val withChecksum = rows.count { it[6].isNotBlank() }
            assertEquals(501, withChecksum)

            val withErrata = rows.count { it[4].contains("Order-633-Errata") || it[12].contains("Order-633-Errata") }
            assertEquals(14, withErrata)

            val categories = rows.map { it[3] }.distinct()
            assertEquals(41, categories.size)
        } else {
            // Externe CSV wird über den Datei-Picker geladen: Prüfe 13-Spalten-RFC-4180-Schema
            val header = "Werk_Nr,Titel,Version,Kategorie,Status,Datum,Spanner_ID,DOI_Link,Cloud_Ordner_Link,Pruefsumme,Dokumentations_Typ,Kernergebnis,Pruef_Notiz"
            val sample = """1,"Test, Werk",V20,Metrologie,Verifiziert,2026-12-26,SP-1,https://doi.org/10.5281/zenodo.25027571,https://drive.google.com,abc123,Norm,"8,289000 eV",Order-633-Errata"""
            assertEquals(13, parseCsvRow(header).size)
            val parsed = parseCsvRow(sample)
            assertEquals(13, parsed.size)
            assertEquals("Test, Werk", parsed[1])
            assertEquals("8,289000 eV", parsed[11])
        }
    }

    private fun parseCsvRow(line: String): List<String> {
        val result = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                inQuotes && c == '"' -> {
                    if (i + 1 < line.length && line[i + 1] == '"') {
                        field.append('"')
                        i++
                    } else {
                        inQuotes = false
                    }
                }
                !inQuotes && c == '"' -> inQuotes = true
                !inQuotes && c == ',' -> {
                    result.add(field.toString())
                    field.clear()
                }
                else -> field.append(c)
            }
            i++
        }
        result.add(field.toString())
        return result
    }

    @Test
    fun testEryqCalculationAtZeroRedshift() {
        val params = EryqParameters(redshiftZ = 0.0)
        val result = FktPhysicsEngine.calculateEryq(params)
        assertEquals(-0.90, result.wXEquationOfState, 0.01)
        assertTrue(result.isStable)
        assertTrue(result.phaseLockPercent >= 95.0)
    }

    @Test
    fun testThoriumAndFleroviumResonancePeaks() {
        val flPeak = FktPhysicsEngine.calculateResonanceIntensity(3.773000)
        val thPeak = FktPhysicsEngine.calculateThoriumResonanceIntensity(8.289000)
        assertEquals(1.0, flPeak, 0.01)
        assertEquals(1.0, thPeak, 0.01)
    }

    @Test
    fun testFkgV20MasterAuditReportGeneration() {
        val nominalState = FktBulkState()
        val report = FktPhysicsEngine.performCausalAudit(nominalState)
        assertNotNull(report.auditId)
        assertEquals(7, report.checklist.size)
        assertTrue(report.checklist.all { it.status == AuditStatus.VERIFIED })
        assertTrue(report.finalVerdict.contains("99,872889%"))
        assertTrue(report.finalVerdict.contains("MASTER-AUDIT BESTANDEN"))
    }

    @Test
    fun testOntologyTerminologyReplacements() {
        val dict = FktPhysicsEngine.getOntologyDictionary()
        assertTrue(dict.isNotEmpty())
        val hardwareTerm = dict.find { it.forbiddenTerm == "Hardware" }
        assertNotNull(hardwareTerm)
        assertEquals("Mechanik / Kontinuum-Architektur", hardwareTerm?.allowedTerm)

        val biosTerm = dict.find { it.forbiddenTerm.contains("BIOS") }
        assertNotNull(biosTerm)
        assertEquals("Kausale Konvergenz / Ontologische Fixierung", biosTerm?.allowedTerm)
    }
}
