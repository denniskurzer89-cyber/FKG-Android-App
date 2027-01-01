package com.example.kfem

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.NennzeitClockCalculator
import com.example.untlcwidget.ScalingMode
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class KfemPipelineTest {

    @Test
    fun `continentalNodes enthaelt exakt 5 Knoten mit festen SEED-Codes`() {
        val nodes = BonyPulseSeismicClient.continentalNodes
        assertEquals(5, nodes.size)
        val nslcs = nodes.map { it.nslc }.toSet()
        assertTrue(nslcs.contains("G.EDA.00.LHZ"))
        assertTrue(nslcs.contains("GE.BKB.--.BHZ"))
        assertTrue(nslcs.contains("NL.HGN.--.BHZ"))
        assertTrue(nslcs.contains("IU.ANMO.00.LHZ"))
        assertTrue(nslcs.contains("IU.KIP.10.BHZ"))
    }

    @Test
    fun `deterministische Simulation gewinnt 0,0005 rad nach Rayleigh-Korrektur als LOCKED`() {
        val nowMs = 1_805_068_800_000L // 2027-03-15T00:00:00Z
        val windows = BonyPulseSeismicClient.buildDeterministicSimulationWindows(
            bulkShiftRad = 0.0005,
            nowUtcMs = nowMs
        )
        val evals = BonyPulseSeismicClient.evaluateAllContinentalNodes(
            windowsByNodeId = windows,
            nowUtcMs = nowMs
        )
        assertEquals(5, evals.size)
        evals.forEach { node ->
            assertEquals("Knoten ${node.nslc} muss LOCKED sein", SeismicGateStatus.LOCKED, node.gate)
            val signed = node.corrResidualSignedRad
            assertNotNull(signed)
            assertEquals(0.0005, signed!!, 1e-4)
        }
    }

    @Test
    fun `deterministische Simulation bei 1,45 rad triggert BIFURCATION_WARN und Bulk-Export im Rohfeld`() {
        val nowMs = 1_805_068_800_000L
        val windows = BonyPulseSeismicClient.buildDeterministicSimulationWindows(
            bulkShiftRad = 1.45,
            nowUtcMs = nowMs
        )
        val evals = BonyPulseSeismicClient.evaluateAllContinentalNodes(
            windowsByNodeId = windows,
            nowUtcMs = nowMs
        )
        evals.forEach { node ->
            assertEquals(SeismicGateStatus.BIFURCATION_WARN, node.gate)
            assertTrue((node.corrResidualRad ?: 0.0) > BonyPulseSeismicClient.M_SDR_LIMIT_RAD)
        }

        val snapshot = KfemLocalFallback.solveFallback(
            nodes = evals,
            bridgeDataUtcIso = "2027-03-15T00:00:00Z",
            modeLabel = "simulate"
        )
        assertEquals(SeismicGateStatus.BIFURCATION_WARN, snapshot.overallGate)
        assertEquals("UNCLAMPED_RAW_FIELD", snapshot.liveDisplayRule)
        assertEquals(96, snapshot.meshNodesCount)
        assertTrue(snapshot.maxRawStrainRad > BonyPulseSeismicClient.M_SDR_LIMIT_RAD)
        assertTrue(snapshot.totalBulkExportRad > 0.0)
        assertTrue(snapshot.mesh.any { abs(it.rawStrainRad) > BonyPulseSeismicClient.M_SDR_LIMIT_RAD })
        assertTrue(snapshot.mesh.all { abs(it.clampedStrainRad) <= BonyPulseSeismicClient.M_SDR_LIMIT_RAD + 1e-9 })
    }

    @Test
    fun `isValidBridgeBaseUrl akzeptiert nur http und https mit Host`() {
        assertTrue(KfemLiveBridgeClient.isValidBridgeBaseUrl("http://127.0.0.1:8633"))
        assertTrue(KfemLiveBridgeClient.isValidBridgeBaseUrl("https://bridge.example.org"))
        assertFalse(KfemLiveBridgeClient.isValidBridgeBaseUrl("ftp://127.0.0.1:8633"))
        assertFalse(KfemLiveBridgeClient.isValidBridgeBaseUrl("javascript:alert(1)"))
        assertFalse(KfemLiveBridgeClient.isValidBridgeBaseUrl("   "))
    }

    @Test
    fun `parseLiveBridgeJson parst Snapshot mit ungeklemmtem Rohfeld und Zeitstempel`() {
        val sampleJson = """
            {
              "mode": "live",
              "live_display_rule": "UNCLAMPED_RAW_FIELD",
              "m_sdr_limit_rad": 1.1273,
              "bridge_snapshot_utc_ms": 1805068799500,
              "bridge_snapshot_utc_iso": "2027-03-14T23:59:59.500Z",
              "active_nodes": 1,
              "total_nodes": 1,
              "nodes": [
                {
                  "id": "epos_france_g_eda",
                  "nslc": "G.EDA.00.LHZ",
                  "region": "Afrika",
                  "dist_km": 0.0,
                  "rayleigh_delay_s": 0.0,
                  "corr_residual_signed_rad": 0.0005,
                  "corr_residual_rad": 0.0005,
                  "gate": "LOCKED"
                }
              ],
              "kfem_field": {
                "solver_name": "K-FEM Laplace-Beltrami (S², 162 Knoten, κ = 0,125)",
                "mesh_nodes": 1,
                "max_raw_strain_rad": 1.25,
                "rms_clamped_strain_rad": 1.1273,
                "total_bulk_export_rad": 0.1227,
                "peak_location": { "lat": 2.7, "lon": 9.9, "strain_rad": 1.25 },
                "mesh": [
                  { "node_id": 0, "lat": 2.7, "lon": 9.9, "raw_strain_rad": 1.25, "clamped_strain_rad": 1.1273, "bulk_export_rad": 0.1227 }
                ]
              }
            }
        """.trimIndent()

        val parsed = KfemLiveBridgeClient.parseLiveBridgeJson(sampleJson, nowUtcMs = 1805068800000L)
        assertEquals("LIVE_BRIDGE", parsed.source)
        assertEquals(500L, parsed.bridgeDataAgeMs)
        assertEquals("2027-03-14T23:59:59.500Z", parsed.bridgeDataUtcIso)
        assertEquals(1.25, parsed.maxRawStrainRad, 1e-6)
        assertEquals(SeismicGateStatus.BIFURCATION_WARN, parsed.overallGate)
    }

    @Test
    fun `LiveRecorder exportiert schema fkg-v20-order633-recording-v2 mit Ebenenwechsel`() {
        val recorder = LiveRecorder()
        recorder.start(intervalMillis = 1000L, initialMode = ScalingMode.NUCLEAR_EP)

        val field = KfemLocalFallback.solveFallback(
            nodes = BonyPulseSeismicClient.evaluateAllContinentalNodes(),
            bridgeDataUtcIso = "2027-03-15T00:00:00Z",
            modeLabel = "offline"
        )
        val snapNuclear = NennzeitClockCalculator.calculate(1805068800000L, ScalingMode.NUCLEAR_EP)
        val snapTelluric = NennzeitClockCalculator.calculate(1805068801000L, ScalingMode.TELLURIC_FL_SEK)
        recorder.record(snapNuclear, field, 1805068800000L)
        recorder.record(snapTelluric, field, 1805068801000L)

        val json = JSONObject(recorder.exportJson())
        assertEquals("fkg-v20-order633-recording-v2", json.getString("schema_version"))
        assertEquals("NUCLEAR_EP", json.getString("initial_plane"))
        assertEquals(2, json.getJSONArray("planes_used").length())
        assertEquals(2, json.getInt("sample_count"))
        val firstEntry = json.getJSONArray("entries").getJSONObject(0)
        assertEquals("2027-03-15T00:00:00Z", firstEntry.getString("bridge_data_utc_iso"))
        assertTrue(firstEntry.has("bridge_data_age_ms"))
        assertEquals(5, firstEntry.getJSONArray("nodes").length())
    }

    @Test
    fun `Order633DatasetsRepository laedt Maerz 2027 und Ephemeris CSVs`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val marchRows = Order633DatasetsRepository.loadMarch2027Drift(context)
        val ephRows = Order633DatasetsRepository.loadEphemeris2026_2027(context)

        assertEquals(31, marchRows.size)
        assertTrue(marchRows.all { it.driftNuclearSec <= 0.0 })
        assertEquals(15, ephRows.size)
    }
}
