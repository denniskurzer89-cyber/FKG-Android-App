package com.example.kfem

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.util.concurrent.TimeUnit
import kotlin.math.abs

object KfemLiveBridgeClient {
    const val DEFAULT_BRIDGE_URL = "http://127.0.0.1:8633"

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(3, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()

    fun isValidBridgeBaseUrl(url: String): Boolean {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return false
        return runCatching {
            val uri = URI(trimmed)
            val scheme = uri.scheme?.lowercase()
            (scheme == "http" || scheme == "https") && !uri.host.isNullOrBlank()
        }.getOrDefault(false)
    }

    suspend fun fetchLiveField(
        baseUrl: String = DEFAULT_BRIDGE_URL,
        forceRefresh: Boolean = false
    ): Result<KfemFieldSnapshot> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanBase = baseUrl.trim().trimEnd('/')
            require(isValidBridgeBaseUrl(cleanBase)) { "Ungültige Bridge-Adresse (nur http/https erlaubt)." }

            val request = if (forceRefresh) {
                Request.Builder()
                    .url("$cleanBase/api/kfem/refresh")
                    .post(ByteArray(0).toRequestBody(null))
                    .build()
            } else {
                Request.Builder()
                    .url("$cleanBase/api/kfem/live")
                    .get()
                    .build()
            }

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("Bridge-Antwort HTTP ${response.code}")
                }
                val body = response.body?.string() ?: error("Leere Bridge-Antwort")
                parseLiveBridgeJson(body)
            }
        }
    }

    fun parseLiveBridgeJson(jsonString: String, nowUtcMs: Long = System.currentTimeMillis()): KfemFieldSnapshot {
        val root = JSONObject(jsonString)
        val snapshotUtcMs = root.optLong("bridge_snapshot_utc_ms", nowUtcMs)
        val snapshotUtcIso = root.optString(
            "bridge_snapshot_utc_iso",
            root.optString("updated_utc_iso", "-")
        )
        val ageMs = (nowUtcMs - snapshotUtcMs).coerceAtLeast(0L)
        val mode = root.optString("mode", "live")
        val limit = root.optDouble("m_sdr_limit_rad", BonyPulseSeismicClient.M_SDR_LIMIT_RAD)

        val nodesArr = root.optJSONArray("nodes") ?: JSONArray()
        val parsedNodes = ArrayList<SeismicNodeEvaluation>(nodesArr.length())
        for (i in 0 until nodesArr.length()) {
            val o = nodesArr.getJSONObject(i)
            val profile = BonyPulseSeismicClient.continentalNodes.find { it.id == o.optString("id") }
            val gateStr = o.optString("gate", "OFFLINE_FALLBACK")
            val gate = runCatching { SeismicGateStatus.valueOf(gateStr) }.getOrDefault(SeismicGateStatus.OFFLINE_FALLBACK)
            val latencyS = o.optDouble("latency_s", 0.0)
            parsedNodes.add(
                SeismicNodeEvaluation(
                    id = o.optString("id"),
                    nslc = o.optString("nslc", profile?.nslc ?: "-"),
                    region = o.optString("region", profile?.region ?: "-"),
                    lat = profile?.lat ?: 0.0,
                    lon = profile?.lon ?: 0.0,
                    tNennFormatted = o.optString("t_nenn_formatted", "-"),
                    tNennDriftS = o.optDouble("t_nenn_drift_s", 0.0),
                    windowStartUtcMs = o.optLong("window_start_utc_ms", snapshotUtcMs),
                    windowEndUtcMs = o.optLong("window_end_utc_ms", snapshotUtcMs),
                    latencyMs = (latencyS * 1000.0).toLong(),
                    sampleRateRawHz = o.optDouble("fs_raw", o.optDouble("fs", 0.0)),
                    sampleRateHz = o.optDouble("fs", 0.0),
                    filterSpec = o.optString("filter_spec", "-"),
                    distKm = o.optDouble("dist_km", 0.0),
                    rayleighDelayS = o.optDouble("rayleigh_delay_s", 0.0),
                    expectedRad = o.optDouble("expected_rad", 0.0),
                    rawPhaseRad = o.optDoubleOrNull("raw_phase_rad"),
                    corrPhaseRad = o.optDoubleOrNull("corr_phase_rad"),
                    rawResidualSignedRad = o.optDoubleOrNull("raw_residual_signed_rad"),
                    corrResidualSignedRad = o.optDoubleOrNull("corr_residual_signed_rad"),
                    corrResidualRad = o.optDoubleOrNull("corr_residual_rad"),
                    sollCycle = o.optInt("soll_cycle", 0),
                    liveCycle = o.optInt("live_cycle", 0),
                    gate = gate
                )
            )
        }

        val fieldObj = root.optJSONObject("kfem_field") ?: JSONObject()
        val meshArr = fieldObj.optJSONArray("mesh") ?: JSONArray()
        val meshNodes = ArrayList<KfemMeshNode>(meshArr.length())
        var maxRaw = fieldObj.optDouble("max_raw_strain_rad", 0.0)
        for (i in 0 until meshArr.length()) {
            val m = meshArr.getJSONObject(i)
            val raw = m.optDouble("raw_strain_rad", 0.0)
            if (abs(raw) > maxRaw) maxRaw = abs(raw)
            meshNodes.add(
                KfemMeshNode(
                    nodeId = m.optInt("node_id", i),
                    lat = m.optDouble("lat", 0.0),
                    lon = m.optDouble("lon", 0.0),
                    rawStrainRad = raw,
                    clampedStrainRad = m.optDouble("clamped_strain_rad", 0.0),
                    bulkExportRad = m.optDouble("bulk_export_rad", 0.0)
                )
            )
        }

        val pkObj = fieldObj.optJSONObject("peak_location")
        val maxNodeRes = parsedNodes.mapNotNull { it.corrResidualRad }.maxOrNull() ?: 0.0
        val overallGate = when {
            parsedNodes.none { it.corrResidualRad != null } -> SeismicGateStatus.OFFLINE_FALLBACK
            maxRaw > limit || maxNodeRes > limit -> SeismicGateStatus.BIFURCATION_WARN
            else -> SeismicGateStatus.LOCKED
        }

        return KfemFieldSnapshot(
            source = "LIVE_BRIDGE",
            mode = mode,
            solverName = fieldObj.optString("solver_name", KfemLocalFallback.BRIDGE_SOLVER_NAME),
            liveDisplayRule = root.optString("live_display_rule", "UNCLAMPED_RAW_FIELD"),
            mSdrLimitRad = limit,
            meshNodesCount = fieldObj.optInt("mesh_nodes", meshNodes.size),
            activeNodesCount = root.optInt("active_nodes", parsedNodes.count { it.corrResidualRad != null }),
            totalNodesCount = root.optInt("total_nodes", parsedNodes.size),
            maxRawStrainRad = maxRaw,
            rmsClampedStrainRad = fieldObj.optDouble("rms_clamped_strain_rad", 0.0),
            totalBulkExportRad = fieldObj.optDouble("total_bulk_export_rad", 0.0),
            peakLat = pkObj?.optDouble("lat", 0.0) ?: 0.0,
            peakLon = pkObj?.optDouble("lon", 0.0) ?: 0.0,
            peakStrainRad = pkObj?.optDouble("strain_rad", 0.0) ?: 0.0,
            overallGate = overallGate,
            bridgeDataUtcIso = snapshotUtcIso,
            bridgeDataAgeMs = ageMs,
            nodes = parsedNodes,
            mesh = meshNodes
        )
    }

    private fun JSONObject.optDoubleOrNull(key: String): Double? {
        if (!has(key) || isNull(key)) return null
        val v = optDouble(key, Double.NaN)
        return if (v.isNaN()) null else v
    }
}
