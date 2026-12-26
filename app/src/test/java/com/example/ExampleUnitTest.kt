package com.example

import com.example.engine.FktPhysicsEngine
import com.example.model.AuditStatus
import com.example.model.EryqParameters
import com.example.model.FktBulkState
import com.example.model.NennzeitClockCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ExampleUnitTest {

    @Test
    fun testNominalFkgV20Axiomatics() {
        assertEquals(1.1273, FktPhysicsEngine.MSDR_NOMINAL, 0.0001)
        assertEquals(3.773, FktPhysicsEngine.FLEROVIUM_NOMINAL_MEV, 0.001)
        assertEquals(8.338, FktPhysicsEngine.THORIUM_NOMINAL_EV, 0.001)
        assertEquals(0.72, FktPhysicsEngine.HURST_NOMINAL, 0.01)
        assertEquals(7.50, FktPhysicsEngine.FREQUENCY_NOMINAL_HZ, 0.01)
        assertEquals(7.83, FktPhysicsEngine.SCHUMANN_NOMINAL_HZ, 0.01)
    }

    @Test
    fun testNennzeitClockCalculation() {
        val snapshot = NennzeitClockCalculator.calculate()
        assertNotNull(snapshot.nennTimeString)
        assertNotNull(snapshot.nennDateString)
        assertTrue(snapshot.driftFormatted.startsWith("+"))
        assertTrue(snapshot.nennTimeString.contains("."))
        assertEquals(7.50 / 7.83, NennzeitClockCalculator.NENN_FAKTOR, 0.0001)
    }

    @Test
    fun testOraMasterRegisterCsvIntegrity() {
        val file = File("src/main/assets/fkg_werke_master_register_ab3a148f.csv")
        assertTrue(file.exists())
        val lines = file.readLines()
        assertEquals(736, lines.size) // 1 header + 735 entries

        val rows = lines.drop(1).map { line -> parseCsvRow(line) }
        assertEquals(735, rows.size)
        assertTrue(rows.all { it.size == 13 })

        // Nummernkreis 1 bis 839 (104 offene Lücken)
        val minNr = rows.minOf { it[0].toInt() }
        val maxNr = rows.maxOf { it[0].toInt() }
        assertEquals(1, minNr)
        assertEquals(839, maxNr)

        // Exactly 501 with Prüfsumme/Spanner_ID
        val withChecksum = rows.count { it[6].isNotBlank() }
        assertEquals(501, withChecksum)

        // Exactly 14 with Errata
        val withErrata = rows.count { it[4].contains("Order-633-Errata") || it[12].contains("Order-633-Errata") }
        assertEquals(14, withErrata)

        // Exactly 41 categories
        val categories = rows.map { it[3] }.distinct()
        assertEquals(41, categories.size)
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
        val flPeak = FktPhysicsEngine.calculateResonanceIntensity(3.773)
        val thPeak = FktPhysicsEngine.calculateThoriumResonanceIntensity(8.338)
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
