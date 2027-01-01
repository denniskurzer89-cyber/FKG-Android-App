package com.example.kfem

import com.example.untlcwidget.ScalingMode
import com.example.untlcwidget.UntLcCalculator
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

enum class SeismicGateStatus {
    LOCKED,
    BIFURCATION_WARN,
    OFFLINE_FALLBACK
}

data class SeismicStationProfile(
    val id: String,
    val name: String,
    val region: String,
    val host: String,
    val port: Int,
    val protocol: String,
    val network: String,
    val station: String,
    val location: String, // Leerer String = fester SEED-Code "--"
    val channel: String,
    val lat: Double,
    val lon: Double,
    val suitableFor26sPhase: Boolean
) {
    val nslc: String
        get() = "$network.$station.${if (location.isBlank()) "--" else location}.$channel"
}

data class ContinentalNodeWindowInput(
    val profileId: String,
    val samples: DoubleArray = DoubleArray(0),
    val sampleRateHz: Double = 0.0,
    val windowStartUtcMs: Long = System.currentTimeMillis()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ContinentalNodeWindowInput) return false
        return profileId == other.profileId &&
            sampleRateHz == other.sampleRateHz &&
            windowStartUtcMs == other.windowStartUtcMs &&
            samples.contentEquals(other.samples)
    }

    override fun hashCode(): Int {
        var result = profileId.hashCode()
        result = 31 * result + samples.contentHashCode()
        result = 31 * result + sampleRateHz.hashCode()
        result = 31 * result + windowStartUtcMs.hashCode()
        return result
    }
}

data class SeismicNodeEvaluation(
    val id: String,
    val nslc: String,
    val region: String,
    val lat: Double,
    val lon: Double,
    val tNennFormatted: String,
    val tNennDriftS: Double,
    val windowStartUtcMs: Long,
    val windowEndUtcMs: Long,
    val latencyMs: Long,
    val sampleRateRawHz: Double,
    val sampleRateHz: Double,
    val filterSpec: String,
    val distKm: Double,
    val rayleighDelayS: Double,
    val expectedRad: Double,
    val rawPhaseRad: Double?,
    val corrPhaseRad: Double?,
    val rawResidualSignedRad: Double?,
    val corrResidualSignedRad: Double?,
    val corrResidualRad: Double?,
    val sollCycle: Int,
    val liveCycle: Int,
    val gate: SeismicGateStatus
)

object BonyPulseSeismicClient {
    const val EARTH_RADIUS_KM = 6371.000000
    const val RAYLEIGH_VELOCITY_KM_S = 3.500000
    const val BONY_PERIOD_S = 26.000000
    const val BONY_CENTER_HZ = 1.0 / BONY_PERIOD_S
    const val BANDPASS_LOW_HZ = 0.034000
    const val BANDPASS_HIGH_HZ = 0.044000
    const val Q_PHASE_CYCLES = 195
    const val M_SDR_LIMIT_RAD = 1.127300
    const val REFERENCE_NODE_ID = "epos_france_g_eda"

    /**
     * Verbindliche 5 globalen Kontinentalknoten gemäß order633_constants.json (v16).
     * GE.BKB und NL.HGN verwenden festen leeren SEED-Location-Code ("--").
     */
    val continentalNodes: List<SeismicStationProfile> = listOf(
        SeismicStationProfile(
            id = "epos_france_g_eda",
            name = "EPOS-France / RESIF (G.EDA, LHZ)",
            region = "Afrika (Golf von Guinea / Kamerun)",
            host = "rtserve.resif.fr",
            port = 18000,
            protocol = "seedlink-tcp",
            network = "G",
            station = "EDA",
            location = "00",
            channel = "LHZ",
            lat = 2.7285,
            lon = 9.8981,
            suitableFor26sPhase = true
        ),
        SeismicStationProfile(
            id = "geofon_ge_bkb",
            name = "GEOFON / GFZ Potsdam (GE.BKB, BHZ)",
            region = "Asien (Balikpapan, Indonesien)",
            host = "geofon.gfz.de",
            port = 18000,
            protocol = "seedlink-tcp",
            network = "GE",
            station = "BKB",
            location = "",
            channel = "BHZ",
            lat = -1.1073,
            lon = 116.9048,
            suitableFor26sPhase = true
        ),
        SeismicStationProfile(
            id = "orfeus_eida_ws",
            name = "ORFEUS / EIDA (NL.HGN, BHZ)",
            region = "Europa (Heimansgroeve, Niederlande)",
            host = "eida.orfeus-eu.org",
            port = 18000,
            protocol = "seedlink-ws",
            network = "NL",
            station = "HGN",
            location = "",
            channel = "BHZ",
            lat = 50.7640,
            lon = 5.9317,
            suitableFor26sPhase = true
        ),
        SeismicStationProfile(
            id = "earthscope_tls",
            name = "EarthScope / NGF (IU.ANMO, LHZ)",
            region = "Nordamerika (Albuquerque, NM, USA)",
            host = "rtserve.earthscope.org",
            port = 18500,
            protocol = "seedlink-tls",
            network = "IU",
            station = "ANMO",
            location = "00",
            channel = "LHZ",
            lat = 34.9459,
            lon = -106.4572,
            suitableFor26sPhase = true
        ),
        SeismicStationProfile(
            id = "earthscope_iu_kip",
            name = "EarthScope / NGF (IU.KIP, BHZ)",
            region = "Pazifik (Kipapa, Hawaii, USA)",
            host = "rtserve.earthscope.org",
            port = 18500,
            protocol = "seedlink-tls",
            network = "IU",
            station = "KIP",
            location = "10",
            channel = "BHZ",
            lat = 21.4200,
            lon = -158.0117,
            suitableFor26sPhase = true
        )
    )

    val referenceNode: SeismicStationProfile
        get() = continentalNodes.first { it.id == REFERENCE_NODE_ID }

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val phi1 = Math.toRadians(lat1)
        val lam1 = Math.toRadians(lon1)
        val phi2 = Math.toRadians(lat2)
        val lam2 = Math.toRadians(lon2)
        val dPhi = phi2 - phi1
        val dLam = lam2 - lam1
        val a = sin(dPhi / 2.0) * sin(dPhi / 2.0) +
            cos(phi1) * cos(phi2) * sin(dLam / 2.0) * sin(dLam / 2.0)
        return 2.0 * EARTH_RADIUS_KM * asin(min(1.0, sqrt(a)))
    }

    fun wrapDiffRad(a: Double, b: Double): Double {
        val twoPi = 2.0 * PI
        return ((((a - b + PI) % twoPi) + twoPi) % twoPi) - PI
    }

    fun expectedBonyPhaseRad(utcMs: Long): Double {
        val dtSec = (utcMs - UntLcCalculator.ANCHOR_UTC_MS) / 1000.0
        val modPeriod = ((dtSec % BONY_PERIOD_S) + BONY_PERIOD_S) % BONY_PERIOD_S
        return (2.0 * PI * (modPeriod / BONY_PERIOD_S)) % (2.0 * PI)
    }

    fun detrendLinear(samples: DoubleArray): DoubleArray {
        val n = samples.size
        if (n < 2) return samples.copyOf()
        val xMean = (n - 1) / 2.0
        var ySum = 0.0
        for (v in samples) ySum += v
        val yMean = ySum / n
        var num = 0.0
        var den = 0.0
        for (i in 0 until n) {
            val dx = i - xMean
            num += dx * (samples[i] - yMean)
            den += dx * dx
        }
        val slope = if (den > 0.0) num / den else 0.0
        val intercept = yMean - slope * xMean
        return DoubleArray(n) { i -> samples[i] - (slope * i + intercept) }
    }

    fun tukeyWindow(n: Int, alpha: Double = 0.10): DoubleArray {
        val w = DoubleArray(n) { 1.0 }
        if (n <= 1 || alpha <= 0.0) return w
        val edge = floor(alpha * (n - 1) / 2.0).toInt()
        if (edge <= 0) return w
        for (i in 0 until edge) {
            val v = 0.5 * (1.0 - cos(PI * i / edge))
            w[i] = v
            w[n - 1 - i] = v
        }
        return w
    }

    fun raisedCosineBandGain(
        freqHz: Double,
        lowHz: Double = BANDPASS_LOW_HZ,
        highHz: Double = BANDPASS_HIGH_HZ,
        transHz: Double = 0.004
    ): Double {
        val stopLow = (lowHz - transHz).coerceAtLeast(0.0)
        val stopHigh = highHz + transHz
        if (freqHz <= stopLow || freqHz >= stopHigh) return 0.0
        if (freqHz in lowHz..highHz) return 1.0
        return if (freqHz < lowHz) {
            0.5 * (1.0 - cos(PI * (freqHz - stopLow) / (lowHz - stopLow).coerceAtLeast(1e-9)))
        } else {
            0.5 * (1.0 + cos(PI * (freqHz - highHz) / (stopHigh - highHz).coerceAtLeast(1e-9)))
        }
    }

    private fun quadrature26sPhaseRad(samples: DoubleArray, fs: Double): Double {
        val n = samples.size
        val omega = (2.0 * PI * BONY_CENTER_HZ) / fs
        val xMean = (n - 1) / 2.0
        val xScale = (n / 2.0).coerceAtLeast(1.0)

        // Normalgleichungen A * beta = rhs für [cos(omega*i), sin(omega*i), 1, t_norm]
        val mat = Array(4) { DoubleArray(4) }
        val rhs = DoubleArray(4)
        val basis = DoubleArray(4)
        for (i in 0 until n) {
            val ang = omega * i
            basis[0] = cos(ang)
            basis[1] = sin(ang)
            basis[2] = 1.0
            basis[3] = (i - xMean) / xScale
            val y = samples[i]
            for (r in 0 until 4) {
                rhs[r] += basis[r] * y
                for (c in 0 until 4) {
                    mat[r][c] += basis[r] * basis[c]
                }
            }
        }

        // Gauß-Elimination mit Spaltenpivotsuche
        val sol = solveLinear4x4(mat, rhs)
        val twoPi = 2.0 * PI
        return if (sol != null) {
            // cos(ang - phi) = cos(phi)*cos(ang) + sin(phi)*sin(ang) => phi = atan2(sinCoeff, cosCoeff)
            ((atan2(sol[1], sol[0]) % twoPi) + twoPi) % twoPi
        } else {
            var mean = 0.0
            for (v in samples) mean += v
            mean /= n
            var re = 0.0
            var im = 0.0
            for (i in 0 until n) {
                val x = samples[i] - mean
                val ang = omega * i
                re += x * cos(ang)
                im -= x * sin(ang)
            }
            ((atan2(-im, re) % twoPi) + twoPi) % twoPi
        }
    }

    private fun solveLinear4x4(a: Array<DoubleArray>, b: DoubleArray): DoubleArray? {
        val n = 4
        val m = Array(n) { r -> DoubleArray(n + 1) { c -> if (c < n) a[r][c] else b[r] } }
        for (col in 0 until n) {
            var pivot = col
            var maxAbs = abs(m[col][col])
            for (r in col + 1 until n) {
                val v = abs(m[r][col])
                if (v > maxAbs) {
                    maxAbs = v
                    pivot = r
                }
            }
            if (maxAbs < 1e-12) return null
            if (pivot != col) {
                val tmp = m[col]
                m[col] = m[pivot]
                m[pivot] = tmp
            }
            val diag = m[col][col]
            for (r in col + 1 until n) {
                val factor = m[r][col] / diag
                for (c in col..n) {
                    m[r][c] -= factor * m[col][c]
                }
            }
        }
        val x = DoubleArray(n)
        for (r in n - 1 downTo 0) {
            var sum = m[r][n]
            for (c in r + 1 until n) {
                sum -= m[r][c] * x[c]
            }
            x[r] = sum / m[r][r]
        }
        return x
    }

    /**
     * Wertet alle 5 Kontinentalknoten zeitgleich mit T_Nenn-Kopplung (NUCLEAR_EP),
     * exaktem t0-Fensterbezug und 3,5-km/s-Rayleigh-Laufzeitkorrektur aus.
     */
    fun evaluateAllContinentalNodes(
        windowsByNodeId: Map<String, ContinentalNodeWindowInput> = emptyMap(),
        nowUtcMs: Long = System.currentTimeMillis()
    ): List<SeismicNodeEvaluation> {
        val ref = referenceNode
        val twoPi = 2.0 * PI

        return continentalNodes.map { profile ->
            val input = windowsByNodeId[profile.id]
            val t0Ms = input?.windowStartUtcMs ?: nowUtcMs
            val fs = input?.sampleRateHz ?: 0.0
            val samples = input?.samples ?: DoubleArray(0)
            val durationS = if (fs > 0.0) samples.size / fs else 0.0
            val tEndMs = t0Ms + (durationS * 1000.0).toLong()
            val latencyMs = (nowUtcMs - tEndMs).coerceAtLeast(0L)

            val tNenn = UntLcCalculator.compute(t0Ms, ScalingMode.NUCLEAR_EP)
            val distKm = haversineKm(ref.lat, ref.lon, profile.lat, profile.lon)
            val rayleighDelayS = distKm / RAYLEIGH_VELOCITY_KM_S
            val rayleighPhaseRad = (twoPi * (rayleighDelayS / BONY_PERIOD_S)) % twoPi

            val expectedRad = expectedBonyPhaseRad(t0Ms)
            val sollCycle = floor(((expectedRad / twoPi) * BONY_PERIOD_S) * UntLcCalculator.F_BULK_HZ).toInt() % Q_PHASE_CYCLES

            if (durationS < BONY_PERIOD_S || fs <= 0.0) {
                SeismicNodeEvaluation(
                    id = profile.id,
                    nslc = profile.nslc,
                    region = profile.region,
                    lat = profile.lat,
                    lon = profile.lon,
                    tNennFormatted = tNenn.nennzeitFormatted,
                    tNennDriftS = -tNenn.driftCompensatedSec,
                    windowStartUtcMs = t0Ms,
                    windowEndUtcMs = tEndMs,
                    latencyMs = latencyMs,
                    sampleRateRawHz = fs,
                    sampleRateHz = fs,
                    filterSpec = "offline_fallback",
                    distKm = distKm,
                    rayleighDelayS = rayleighDelayS,
                    expectedRad = expectedRad,
                    rawPhaseRad = null,
                    corrPhaseRad = null,
                    rawResidualSignedRad = null,
                    corrResidualSignedRad = null,
                    corrResidualRad = null,
                    sollCycle = sollCycle,
                    liveCycle = sollCycle,
                    gate = SeismicGateStatus.OFFLINE_FALLBACK
                )
            } else {
                val filterSpec = if (fs <= 2.5) "joint_lsq_detrend_direct_${fs}Hz" else "linear_detrend_tukey10_rc_${fs}Hz"
                val proc = if (fs <= 2.5) {
                    samples
                } else {
                    val detrended = detrendLinear(samples)
                    val taper = tukeyWindow(detrended.size, 0.10)
                    DoubleArray(detrended.size) { i -> detrended[i] * taper[i] }
                }

                val rawPhaseRad = quadrature26sPhaseRad(proc, fs)
                val corrPhaseRad = ((rawPhaseRad + rayleighPhaseRad) % twoPi + twoPi) % twoPi
                val rawSigned = wrapDiffRad(rawPhaseRad, expectedRad)
                val corrSigned = wrapDiffRad(corrPhaseRad, expectedRad)
                val absCorr = abs(corrSigned)
                val liveCycle = floor(((corrPhaseRad / twoPi) * BONY_PERIOD_S) * UntLcCalculator.F_BULK_HZ).toInt() % Q_PHASE_CYCLES
                val gate = if (absCorr <= M_SDR_LIMIT_RAD) SeismicGateStatus.LOCKED else SeismicGateStatus.BIFURCATION_WARN

                SeismicNodeEvaluation(
                    id = profile.id,
                    nslc = profile.nslc,
                    region = profile.region,
                    lat = profile.lat,
                    lon = profile.lon,
                    tNennFormatted = tNenn.nennzeitFormatted,
                    tNennDriftS = -tNenn.driftCompensatedSec,
                    windowStartUtcMs = t0Ms,
                    windowEndUtcMs = tEndMs,
                    latencyMs = latencyMs,
                    sampleRateRawHz = fs,
                    sampleRateHz = fs,
                    filterSpec = filterSpec,
                    distKm = distKm,
                    rayleighDelayS = rayleighDelayS,
                    expectedRad = expectedRad,
                    rawPhaseRad = rawPhaseRad,
                    corrPhaseRad = corrPhaseRad,
                    rawResidualSignedRad = rawSigned,
                    corrResidualSignedRad = corrSigned,
                    corrResidualRad = absCorr,
                    sollCycle = sollCycle,
                    liveCycle = liveCycle,
                    gate = gate
                )
            }
        }
    }

    /**
     * Erzeugt deterministische Simulationsfenster über 4 volle 26-s-Zyklen (104 s)
     * inklusive physikalischer 3,5-km/s-Rayleigh-Laufzeit ab G.EDA für lokale Verifikation.
     */
    fun buildDeterministicSimulationWindows(
        bulkShiftRad: Double = 0.0005,
        nowUtcMs: Long = System.currentTimeMillis()
    ): Map<String, ContinentalNodeWindowInput> {
        val durationS = 104.0
        val t0Ms = nowUtcMs - (durationS * 1000.0).toLong()
        val expectedRad = expectedBonyPhaseRad(t0Ms)
        val ref = referenceNode
        val twoPi = 2.0 * PI

        return continentalNodes.associate { profile ->
            val fs = 1.0
            val n = (durationS * fs).toInt()
            val distKm = haversineKm(ref.lat, ref.lon, profile.lat, profile.lon)
            val delayRad = (twoPi * ((distKm / RAYLEIGH_VELOCITY_KM_S) / BONY_PERIOD_S)) % twoPi
            val phiSignal = ((expectedRad - delayRad + bulkShiftRad) % twoPi + twoPi) % twoPi
            val samples = DoubleArray(n) { i ->
                cos((twoPi * BONY_CENTER_HZ * i) / fs - phiSignal)
            }
            profile.id to ContinentalNodeWindowInput(
                profileId = profile.id,
                samples = samples,
                sampleRateHz = fs,
                windowStartUtcMs = t0Ms
            )
        }
    }
}
