package com.example.model

/**
 * FKG V20 - Fraktale Kausale Geometrie Reallabor-Master-Audit
 * Daten- und Kontinuums-Zustandsmodelle
 * Alle Begrifflichkeiten folgen strikt der geometrischen Ontologie
 * und der Axiomatik der erweiterten Einstein-Kurzer-Gleichung (E R Y Q).
 */

data class FktBulkState(
    val frequencyHz: Double = 7.50,
    val schumannFrequencyHz: Double = 7.83,
    val msdrValue: Double = 1.1273,
    val fleroviumEnergyMev: Double = 3.773,
    val thoriumEnergyEv: Double = 8.338,
    val myonAnomalyDelta: Double = 2.49e-9,
    val hurstExponent: Double = 0.72,
    val gravitationalDriftCompensation: Double = 0.0014,
    val bulkPressureKInf: Double = 1.000,
    val causalFidelityPercent: Double = 99.998,
    val isPhaseLocked: Boolean = true,
    val membraneTension: Double = 0.884,
    val entropyBufferEp: Double = 0.042,
    val statusText: String = "Kausale Konvergenz AKTIV (FKG V20)"
)

data class EryqParameters(
    val matterDensityOmegaM: Double = 0.315,
    val bulkCouplingKappa: Double = 0.125,
    val redshiftZ: Double = 0.85,
    val fleroviumTargetMev: Double = 3.773,
    val thoriumTargetEv: Double = 8.338,
    val externalPressureRatio: Double = 1.00
)

data class EryqCalculationResult(
    val hubbleParameterKmS: Double,
    val wXEquationOfState: Double,
    val metricStabilityMsdr: Double,
    val phaseLockPercent: Double,
    val causalCorrectionToLcdm: Double,
    val bulkTensorNorm: Double,
    val isStable: Boolean,
    val derivationNotes: String
)

data class McmcDataPoint(
    val name: String,
    val redshiftZ: Double,
    val distanceModulusMuObs: Double,
    val distanceModulusMuFkt: Double,
    val distanceModulusMuLcdm: Double,
    val errorBar: Double,
    val residualFkt: Double,
    val residualLcdm: Double
)

data class McmcInferenceResult(
    val gelmanRubinR: Double = 1.002,
    val bayesFactorLnB01: Double = 4.82,
    val wXMean: Double = -0.902,
    val wXError: Double = 0.048,
    val chiSquareFkt: Double = 562.3,
    val chiSquareLcdm: Double = 584.9,
    val degreesOfFreedom: Int = 580,
    val totalCobayaDraws: Long = 2_450_000_000L,
    val convergenceStatus: String = "Saturiert & konvergiert (Cobaya R̂ = 1.002 < 1.05)",
    val dataPoints: List<McmcDataPoint>
)

enum class AuditStatus {
    VERIFIED,
    CALIBRATED,
    WARNING
}

data class AuditCheckItem(
    val id: String,
    val axiom: String,
    val targetParameter: String,
    val measuredValue: String,
    val nominalRange: String,
    val status: AuditStatus,
    val mechanicalExplanation: String
)

data class AuditReport(
    val auditId: String,
    val timestamp: Long,
    val causalFidelity: Double,
    val inspectorRole: String = "Analytischer Kontinuum-Spezialist der Raumzeit",
    val checklist: List<AuditCheckItem>,
    val finalVerdict: String,
    val continuumChecksum: String,
    val versionTag: String = "FKG V20 Master-Audit"
)

data class OntologyTerm(
    val forbiddenTerm: String,
    val allowedTerm: String,
    val ontologyCategory: String,
    val physicalDefinition: String
)
