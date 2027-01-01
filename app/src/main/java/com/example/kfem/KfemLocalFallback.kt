package com.example.kfem

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class KfemMeshNode(
    val nodeId: Int,
    val lat: Double,
    val lon: Double,
    val rawStrainRad: Double,
    val clampedStrainRad: Double,
    val bulkExportRad: Double
)

data class KfemFieldSnapshot(
    val source: String, // "LIVE_BRIDGE" | "LOCAL_FALLBACK" | "OFFLINE_FALLBACK"
    val mode: String,   // "live" | "simulate" | "offline"
    val solverName: String,
    val liveDisplayRule: String = "UNCLAMPED_RAW_FIELD",
    val mSdrLimitRad: Double = BonyPulseSeismicClient.M_SDR_LIMIT_RAD,
    val meshNodesCount: Int,
    val activeNodesCount: Int,
    val totalNodesCount: Int,
    val maxRawStrainRad: Double,
    val rmsClampedStrainRad: Double,
    val totalBulkExportRad: Double,
    val peakLat: Double,
    val peakLon: Double,
    val peakStrainRad: Double,
    val overallGate: SeismicGateStatus,
    val bridgeDataUtcIso: String,
    val bridgeDataAgeMs: Long,
    val nodes: List<SeismicNodeEvaluation>,
    val mesh: List<KfemMeshNode>
)

/**
 * Lokaler Gauß-Fallback auf 96 Fibonacci-Gitterknoten (Dämpfung 0,12),
 * wenn die 8633-Live-Bridge (162-Knoten Laplace-Beltrami) nicht erreichbar ist.
 * Rendert ausschließlich das ungeklemmte Rohfeld u (rawStrainRad).
 */
object KfemLocalFallback {
    const val FALLBACK_SOLVER_NAME = "Lokaler Gauß-Fallback (96 Knoten, Dämpfung 0,12)"
    const val BRIDGE_SOLVER_NAME = "K-FEM Laplace-Beltrami (S², 162 Knoten, κ = 0,125)"
    private const val MESH_NODES = 96
    private const val DAMPING = 0.12
    private const val SIGMA_RAD = 0.62

    private data class Vec3(val x: Double, val y: Double, val z: Double)

    private val fibonacciSphere: List<Triple<Double, Double, Vec3>> by lazy {
        val list = ArrayList<Triple<Double, Double, Vec3>>(MESH_NODES)
        val goldenAngle = PI * (3.0 - sqrt(5.0))
        for (i in 0 until MESH_NODES) {
            val y = 1.0 - (2.0 * i) / (MESH_NODES - 1).toDouble()
            val radius = sqrt(max(0.0, 1.0 - y * y))
            val theta = goldenAngle * i
            val x = cos(theta) * radius
            val z = sin(theta) * radius
            val lat = Math.toDegrees(asin(z.coerceIn(-1.0, 1.0)))
            val lon = Math.toDegrees(atan2(y, x))
            list.add(Triple(lat, lon, Vec3(x, y, z)))
        }
        list
    }

    private fun latLonToVec3(latDeg: Double, lonDeg: Double): Vec3 {
        val lat = Math.toRadians(latDeg)
        val lon = Math.toRadians(lonDeg)
        val cLat = cos(lat)
        return Vec3(cLat * cos(lon), cLat * sin(lon), sin(lat))
    }

    private fun angularDistanceRad(a: Vec3, b: Vec3): Double {
        val dot = (a.x * b.x + a.y * b.y + a.z * b.z).coerceIn(-1.0, 1.0)
        return acos(dot)
    }

    fun solveFallback(
        nodes: List<SeismicNodeEvaluation>,
        bridgeDataUtcIso: String,
        modeLabel: String = "offline"
    ): KfemFieldSnapshot {
        val active = nodes.filter { it.corrResidualSignedRad != null && it.gate != SeismicGateStatus.OFFLINE_FALLBACK }
        val limit = BonyPulseSeismicClient.M_SDR_LIMIT_RAD
        val nodeVecs = active.map { it to latLonToVec3(it.lat, it.lon) }

        val meshOut = ArrayList<KfemMeshNode>(MESH_NODES)
        var maxRaw = 0.0
        var sumSqClamped = 0.0
        var totalBulkExport = 0.0
        var peakLat = 0.0
        var peakLon = 0.0
        var peakStrain = 0.0

        for ((idx, point) in fibonacciSphere.withIndex()) {
            val (lat, lon, xyz) = point
            var numerator = 0.0
            var denominator = DAMPING
            for ((nd, nVec) in nodeVecs) {
                val ang = angularDistanceRad(xyz, nVec)
                val kernel = exp(-0.5 * (ang / SIGMA_RAD) * (ang / SIGMA_RAD))
                val signedVal = nd.corrResidualSignedRad ?: 0.0
                numerator += kernel * signedVal
                denominator += kernel
            }
            val raw = if (nodeVecs.isEmpty()) 0.0 else numerator / denominator
            val absRaw = abs(raw)
            val clamped = if (absRaw > limit) {
                if (raw >= 0) limit else -limit
            } else {
                raw
            }
            val overflow = (absRaw - limit).coerceAtLeast(0.0)

            if (absRaw > maxRaw) {
                maxRaw = absRaw
                peakLat = lat
                peakLon = lon
                peakStrain = raw
            }
            sumSqClamped += clamped * clamped
            totalBulkExport += overflow

            meshOut.add(
                KfemMeshNode(
                    nodeId = idx,
                    lat = lat,
                    lon = lon,
                    rawStrainRad = raw,
                    clampedStrainRad = clamped,
                    bulkExportRad = overflow
                )
            )
        }

        val rmsClamped = sqrt(sumSqClamped / MESH_NODES)
        val maxNodeRes = active.maxOfOrNull { it.corrResidualRad ?: 0.0 } ?: 0.0
        val overallGate = when {
            active.isEmpty() -> SeismicGateStatus.OFFLINE_FALLBACK
            maxRaw > limit || maxNodeRes > limit -> SeismicGateStatus.BIFURCATION_WARN
            else -> SeismicGateStatus.LOCKED
        }

        return KfemFieldSnapshot(
            source = if (active.isEmpty()) "OFFLINE_FALLBACK" else "LOCAL_FALLBACK",
            mode = modeLabel,
            solverName = FALLBACK_SOLVER_NAME,
            liveDisplayRule = "UNCLAMPED_RAW_FIELD",
            mSdrLimitRad = limit,
            meshNodesCount = MESH_NODES,
            activeNodesCount = active.size,
            totalNodesCount = nodes.size,
            maxRawStrainRad = maxRaw,
            rmsClampedStrainRad = rmsClamped,
            totalBulkExportRad = totalBulkExport,
            peakLat = peakLat,
            peakLon = peakLon,
            peakStrainRad = peakStrain,
            overallGate = overallGate,
            bridgeDataUtcIso = bridgeDataUtcIso,
            bridgeDataAgeMs = 0L,
            nodes = nodes,
            mesh = meshOut
        )
    }

    /**
     * Erzeugt den deterministischen Großkreis-Bogen auf S², aufgeteilt am Antimeridian (±180°).
     */
    fun greatCircleSegments(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double,
        steps: Int = 36
    ): List<List<Pair<Double, Double>>> {
        val p1 = latLonToVec3(lat1, lon1)
        val p2 = latLonToVec3(lat2, lon2)
        val omega = angularDistanceRad(p1, p2)
        if (omega < 1e-6) return listOf(listOf(lon1 to lat1, lon2 to lat2))

        val sinOmega = sin(omega)
        val allPts = ArrayList<Pair<Double, Double>>(steps)
        for (i in 0 until steps) {
            val t = i.toDouble() / (steps - 1).toDouble()
            val w1 = sin((1.0 - t) * omega) / sinOmega
            val w2 = sin(t * omega) / sinOmega
            val x = w1 * p1.x + w2 * p2.x
            val y = w1 * p1.y + w2 * p2.y
            val z = w1 * p1.z + w2 * p2.z
            val lat = Math.toDegrees(asin(z.coerceIn(-1.0, 1.0)))
            val lon = Math.toDegrees(atan2(y, x))
            allPts.add(lon to lat)
        }

        val segments = mutableListOf<MutableList<Pair<Double, Double>>>()
        var current = mutableListOf(allPts.first())
        for (i in 1 until allPts.size) {
            val prev = allPts[i - 1]
            val cur = allPts[i]
            if (abs(cur.first - prev.first) > 180.0) {
                segments.add(current)
                current = mutableListOf(cur)
            } else {
                current.add(cur)
            }
        }
        segments.add(current)
        return segments
    }
}
