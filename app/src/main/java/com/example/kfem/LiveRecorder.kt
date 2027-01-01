package com.example.kfem

import com.example.model.NennzeitSnapshot
import com.example.untlcwidget.ScalingMode
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class LiveRecordingSample(
    val utcIso: String,
    val localDe: String,
    val tNennFormatted: String,
    val driftSec: Double,
    val scalingMode: String,
    val bonyCycle: Int,
    val bridgeDataUtcIso: String,
    val bridgeDataAgeMs: Long,
    val solverName: String,
    val maxRawStrainRad: Double,
    val overallGate: String,
    val nodes: List<SeismicNodeEvaluation>
)

/**
 * Live-Aufnahme gemäß fkg-v20-order633-recording-v2:
 * Protokolliert initial_plane, planes_used, bridge_data_utc_iso, bridge_data_age_ms
 * sowie je Knoten window_start_utc_ms, window_end_utc_ms, sample_rate_hz, filter_spec und latency_ms.
 */
class LiveRecorder {
    private var startedUtcIso: String = ""
    private var initialPlane: String = ""
    private val planesUsed = LinkedHashSet<String>()
    private val samples = ArrayList<LiveRecordingSample>()
    var intervalMs: Long = 1000L
        private set

    fun start(intervalMillis: Long, initialMode: ScalingMode) {
        intervalMs = intervalMillis
        startedUtcIso = formatUtcIso(System.currentTimeMillis())
        initialPlane = initialMode.name
        planesUsed.clear()
        planesUsed.add(initialMode.name)
        samples.clear()
    }

    fun record(snapshot: NennzeitSnapshot, field: KfemFieldSnapshot, nowMs: Long = System.currentTimeMillis()) {
        planesUsed.add(snapshot.scalingMode.name)
        samples.add(
            LiveRecordingSample(
                utcIso = formatUtcIso(nowMs),
                localDe = snapshot.utcMezString,
                tNennFormatted = snapshot.universumsJahrNullFull,
                driftSec = -snapshot.driftSeconds,
                scalingMode = snapshot.scalingMode.name,
                bonyCycle = snapshot.bulkCycleIndex,
                bridgeDataUtcIso = field.bridgeDataUtcIso,
                bridgeDataAgeMs = field.bridgeDataAgeMs,
                solverName = field.solverName,
                maxRawStrainRad = field.maxRawStrainRad,
                overallGate = field.overallGate.name,
                nodes = field.nodes
            )
        )
    }

    fun sampleCount(): Int = samples.size

    fun suggestedFilename(nowMs: Long = System.currentTimeMillis()): String {
        val fmt = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return "fkg_v20_order633_live_aufnahme_${fmt.format(Date(nowMs))}.json"
    }

    fun exportJson(): String {
        val root = JSONObject()
        root.put("schema_version", "fkg-v20-order633-recording-v2")
        root.put("protocol", "fkg-v20-order633-v2")
        root.put("started_utc_iso", startedUtcIso)
        root.put("exported_utc_iso", formatUtcIso(System.currentTimeMillis()))
        root.put("interval_ms", intervalMs)
        root.put("initial_plane", initialPlane)
        root.put("planes_used", JSONArray(planesUsed.toList()))
        root.put("sample_count", samples.size)

        val entries = JSONArray()
        for (s in samples) {
            val e = JSONObject()
            e.put("utc_iso", s.utcIso)
            e.put("local_de", s.localDe)
            e.put("t_nenn_formatted", s.tNennFormatted)
            e.put("drift_s", s.driftSec)
            e.put("scaling_mode", s.scalingMode)
            e.put("bony_cycle", s.bonyCycle)
            e.put("bridge_data_utc_iso", s.bridgeDataUtcIso)
            e.put("bridge_data_age_ms", s.bridgeDataAgeMs)
            e.put("solver_name", s.solverName)
            e.put("max_raw_strain_rad", s.maxRawStrainRad)
            e.put("overall_gate", s.overallGate)

            val nArr = JSONArray()
            for (nd in s.nodes) {
                val nObj = JSONObject()
                nObj.put("id", nd.id)
                nObj.put("nslc", nd.nslc)
                nObj.put("window_start_utc_ms", nd.windowStartUtcMs)
                nObj.put("window_end_utc_ms", nd.windowEndUtcMs)
                nObj.put("sample_rate_hz", nd.sampleRateHz)
                nObj.put("filter_spec", nd.filterSpec)
                nObj.put("latency_ms", nd.latencyMs)
                nObj.put("corr_residual_signed_rad", nd.corrResidualSignedRad ?: JSONObject.NULL)
                nObj.put("corr_residual_rad", nd.corrResidualRad ?: JSONObject.NULL)
                nObj.put("gate", nd.gate.name)
                nArr.put(nObj)
            }
            e.put("nodes", nArr)
            entries.put(e)
        }
        root.put("entries", entries)
        return root.toString(2)
    }

    private fun formatUtcIso(epochMs: Long): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return fmt.format(Date(epochMs))
    }
}
