package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.engine.FktPhysicsEngine
import com.example.kfem.BonyPulseSeismicClient
import com.example.kfem.EphemerisRow
import com.example.kfem.KfemFieldSnapshot
import com.example.kfem.KfemLiveBridgeClient
import com.example.kfem.KfemLocalFallback
import com.example.kfem.LiveRecorder
import com.example.kfem.March2027DriftRow
import com.example.kfem.Order633DatasetsRepository
import com.example.model.AuditReport
import com.example.model.EryqCalculationResult
import com.example.model.EryqParameters
import com.example.model.FkgWerkEntry
import com.example.model.FktBulkState
import com.example.model.McmcInferenceResult
import com.example.model.NennzeitClockCalculator
import com.example.model.NennzeitSnapshot
import com.example.model.OntologyTerm
import com.example.repository.OraMasterRegisterRepository
import com.example.untlcwidget.ScalingMode
import com.example.untlcwidget.UntLcCalculator
import com.example.untlcwidget.security.FkgSignedHeaders
import com.example.untlcwidget.security.FkgWebhookHmac
import com.example.untlcwidget.security.FkgWebhookSecretStore
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.sin

enum class FktTab {
    DASHBOARD,
    KFEM_LIVE,
    REGISTER,
    ERYQ_CALCULATOR,
    ZENODO_CLOUD,
    SUBSTACK_ROADMAP,
    CAUSAL_AUDIT,
    ONTOLOGY
}

data class FktUiState(
    val currentTab: FktTab = FktTab.DASHBOARD,
    val bulkState: FktBulkState = FktBulkState(),
    val eryqParameters: EryqParameters = EryqParameters(),
    val eryqResult: EryqCalculationResult = FktPhysicsEngine.calculateEryq(EryqParameters()),
    val mcmcResult: McmcInferenceResult = FktPhysicsEngine.getMcmcInferenceResult(),
    val currentAuditReport: AuditReport = FktPhysicsEngine.performCausalAudit(FktBulkState()),
    val ontologyTerms: List<OntologyTerm> = FktPhysicsEngine.getOntologyDictionary(),
    val nennzeitSnapshot: NennzeitSnapshot = NennzeitClockCalculator.calculate(),
    val allRegisterEntries: List<FkgWerkEntry> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = "Alle",
    val selectedVersion: String = "Alle",
    val onlyErrata: Boolean = false,
    val onlyWithChecksum: Boolean = false,
    val selectedWerkDetail: FkgWerkEntry? = null,
    val isCustomCsvActive: Boolean = false,
    val isRegisterLoading: Boolean = true,
    val animationTick: Double = 0.0,
    val isSimulationActive: Boolean = true,
    val scalingMode: ScalingMode = ScalingMode.NUCLEAR_EP,
    val hasWebhookSecret: Boolean = false,
    val lastSignedHeaders: FkgSignedHeaders? = null,
    val lastSignedPayloadJson: String? = null,
    val lastWebhookVerifyResult: Boolean? = null,
    val kfemField: KfemFieldSnapshot = KfemLocalFallback.solveFallback(
        nodes = BonyPulseSeismicClient.evaluateAllContinentalNodes(),
        bridgeDataUtcIso = "-",
        modeLabel = "offline"
    ),
    val bridgeUrl: String = KfemLiveBridgeClient.DEFAULT_BRIDGE_URL,
    val isBridgeLoading: Boolean = false,
    val bridgeError: String? = null,
    val isRecording: Boolean = false,
    val recordingIntervalMs: Long = 1000L,
    val recordedSampleCount: Int = 0,
    val pendingRecordingExportJson: String? = null,
    val pendingRecordingFilename: String? = null,
    val march2027Rows: List<March2027DriftRow> = emptyList(),
    val ephemerisRows: List<EphemerisRow> = emptyList(),
    val userNotification: String? = null
) {
    val filteredRegisterEntries: List<FkgWerkEntry> get() {
        return allRegisterEntries.filter { entry ->
            val matchesQuery = if (searchQuery.isBlank()) true else {
                val q = searchQuery.trim()
                entry.werkNr.toString().contains(q) ||
                        entry.titel.contains(q, ignoreCase = true) ||
                        entry.spannerId.contains(q, ignoreCase = true) ||
                        entry.pruefsumme.contains(q, ignoreCase = true) ||
                        entry.kernergebnis.contains(q, ignoreCase = true) ||
                        entry.pruefNotiz.contains(q, ignoreCase = true)
            }

            val matchesCategory = if (selectedCategory == "Alle") true else entry.kategorie == selectedCategory

            val matchesVersion = when (selectedVersion) {
                "Alle" -> true
                "V20" -> entry.version.startsWith("V20", ignoreCase = true)
                "V19" -> entry.version.startsWith("V19", ignoreCase = true)
                "V18" -> entry.version.startsWith("V18", ignoreCase = true)
                "V17" -> entry.version.startsWith("V17", ignoreCase = true)
                "FKT V4.x" -> entry.version.contains("FKT", ignoreCase = true)
                else -> true
            }

            val matchesErrata = if (onlyErrata) entry.isErrata else true
            val matchesChecksum = if (onlyWithChecksum) entry.hasPruefsumme else true

            matchesQuery && matchesCategory && matchesVersion && matchesErrata && matchesChecksum
        }
    }

    val distinctCategories: List<String> get() = listOf("Alle") + allRegisterEntries.map { it.kategorie }.distinct().sorted()
}

class FktViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = OraMasterRegisterRepository(application.applicationContext)
    private val liveRecorder = LiveRecorder()
    private var recordingJob: Job? = null
    private val _uiState = MutableStateFlow(FktUiState())
    val uiState: StateFlow<FktUiState> = _uiState.asStateFlow()

    init {
        _uiState.update { it.copy(hasWebhookSecret = FkgWebhookSecretStore.hasSecret(application.applicationContext)) }
        startNennzeitAndPhaseOscillator()
        loadRegisterEntries()
        loadOrder633Datasets()
    }

    private fun loadOrder633Datasets() {
        viewModelScope.launch {
            val ctx = getApplication<Application>().applicationContext
            val march = Order633DatasetsRepository.loadMarch2027Drift(ctx)
            val eph = Order633DatasetsRepository.loadEphemeris2026_2027(ctx)
            _uiState.update {
                it.copy(
                    march2027Rows = march,
                    ephemerisRows = eph
                )
            }
        }
    }

    private fun startNennzeitAndPhaseOscillator() {
        viewModelScope.launch {
            var timeStep = 0.0
            while (isActive) {
                delay(120L) // Gleichmäßiger Takt für Nennzeit & Wellen-Phasenraum
                timeStep += 0.12
                val activeMode = _uiState.value.scalingMode
                val snapshot = NennzeitClockCalculator.calculate(scalingMode = activeMode)
                val currentMsdr = _uiState.value.bulkState.msdrValue
                val microFluctuation = 0.00012 * sin(2.0 * Math.PI * 7.50 * timeStep)

                _uiState.update { state ->
                    state.copy(
                        nennzeitSnapshot = snapshot,
                        animationTick = timeStep,
                        bulkState = state.bulkState.copy(
                            msdrValue = if (state.isSimulationActive) {
                                (currentMsdr + microFluctuation).coerceIn(1.1250, 1.1300)
                            } else currentMsdr
                        )
                    )
                }
            }
        }
    }

    fun loadRegisterEntries() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRegisterLoading = true) }
            val entries = repository.loadEntries()
            val isCustom = repository.isCustomFileActive()
            _uiState.update {
                it.copy(
                    allRegisterEntries = entries,
                    isCustomCsvActive = isCustom,
                    isRegisterLoading = false
                )
            }
        }
    }

    fun importCsvFromUri(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRegisterLoading = true) }
            val result = repository.importCsvFromUri(uri)
            if (result.isSuccess) {
                val entries = repository.loadEntries()
                _uiState.update {
                    it.copy(
                        allRegisterEntries = entries,
                        isCustomCsvActive = true,
                        isRegisterLoading = false,
                        userNotification = "${entries.size} Werke erfolgreich aus CSV importiert"
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isRegisterLoading = false,
                        userNotification = "Fehler beim Einlesen: ${result.exceptionOrNull()?.message}"
                    )
                }
            }
        }
    }

    fun resetRegisterToBundled() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRegisterLoading = true) }
            val entries = repository.resetToBundledRegister()
            _uiState.update {
                it.copy(
                    allRegisterEntries = entries,
                    isCustomCsvActive = false,
                    isRegisterLoading = false,
                    userNotification = if (entries.isEmpty()) {
                        "Kein internes Register vorhanden – bitte CSV einlesen"
                    } else {
                        "ORA Master-Register auf ${entries.size} Standard-Werke zurückgesetzt"
                    }
                )
            }
        }
    }

    fun selectTab(tab: FktTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setCategoryFilter(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun setVersionFilter(version: String) {
        _uiState.update { it.copy(selectedVersion = version) }
    }

    fun toggleErrataFilter() {
        _uiState.update { it.copy(onlyErrata = !it.onlyErrata) }
    }

    fun toggleChecksumFilter() {
        _uiState.update { it.copy(onlyWithChecksum = !it.onlyWithChecksum) }
    }

    fun selectWerkDetail(entry: FkgWerkEntry?) {
        _uiState.update { it.copy(selectedWerkDetail = entry) }
    }

    fun dismissNotification() {
        _uiState.update { it.copy(userNotification = null) }
    }

    fun notifyUser(message: String) {
        _uiState.update { it.copy(userNotification = message) }
    }

    fun updateBridgeUrl(url: String) {
        _uiState.update { it.copy(bridgeUrl = url, bridgeError = null) }
    }

    fun fetchFromLiveBridge(forceRefresh: Boolean = false) {
        val url = _uiState.value.bridgeUrl.trim()
        if (!KfemLiveBridgeClient.isValidBridgeBaseUrl(url)) {
            _uiState.update {
                it.copy(
                    bridgeError = "Ungültige Bridge-Adresse (nur http/https mit Host erlaubt).",
                    userNotification = "Ungültige Bridge-Adresse"
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isBridgeLoading = true, bridgeError = null) }
            val result = KfemLiveBridgeClient.fetchLiveField(baseUrl = url, forceRefresh = forceRefresh)
            result.onSuccess { snapshot ->
                _uiState.update {
                    it.copy(
                        kfemField = snapshot,
                        isBridgeLoading = false,
                        bridgeError = null,
                        userNotification = "8633 Live-Bridge synchronisiert (${snapshot.activeNodesCount}/${snapshot.totalNodesCount})"
                    )
                }
            }.onFailure { err ->
                val offlineNodes = BonyPulseSeismicClient.evaluateAllContinentalNodes()
                val fallback = KfemLocalFallback.solveFallback(
                    nodes = offlineNodes,
                    bridgeDataUtcIso = utcIsoNow(),
                    modeLabel = "offline"
                )
                _uiState.update {
                    it.copy(
                        kfemField = fallback,
                        isBridgeLoading = false,
                        bridgeError = "${err.message ?: "Bridge nicht erreichbar"} – lokaler Offline-Fallback aktiv.",
                        userNotification = "Bridge nicht erreichbar – lokaler Fallback aktiv"
                    )
                }
            }
        }
    }

    fun runLocalKfemSimulation(bulkShiftRad: Double = 0.0005) {
        val nowMs = System.currentTimeMillis()
        val windows = BonyPulseSeismicClient.buildDeterministicSimulationWindows(
            bulkShiftRad = bulkShiftRad,
            nowUtcMs = nowMs
        )
        val evaluated = BonyPulseSeismicClient.evaluateAllContinentalNodes(
            windowsByNodeId = windows,
            nowUtcMs = nowMs
        )
        val snapshot = KfemLocalFallback.solveFallback(
            nodes = evaluated,
            bridgeDataUtcIso = utcIsoNow(nowMs),
            modeLabel = "simulate"
        )
        _uiState.update {
            it.copy(
                kfemField = snapshot,
                bridgeError = null,
                userNotification = "Lokale 5-Knoten-Simulation (${String.format(Locale.GERMANY, "%.4f", bulkShiftRad)} rad) berechnet"
            )
        }
    }

    fun resetKfemOffline() {
        val nowMs = System.currentTimeMillis()
        val nodes = BonyPulseSeismicClient.evaluateAllContinentalNodes(nowUtcMs = nowMs)
        val fallback = KfemLocalFallback.solveFallback(
            nodes = nodes,
            bridgeDataUtcIso = utcIsoNow(nowMs),
            modeLabel = "offline"
        )
        _uiState.update {
            it.copy(
                kfemField = fallback,
                bridgeError = null,
                userNotification = "Offline-Fallback aktiv"
            )
        }
    }

    fun setRecordingInterval(intervalMs: Long) {
        if (!_uiState.value.isRecording) {
            _uiState.update { it.copy(recordingIntervalMs = intervalMs) }
        }
    }

    fun toggleRecording() {
        if (_uiState.value.isRecording) {
            recordingJob?.cancel()
            recordingJob = null
            _uiState.update {
                it.copy(
                    isRecording = false,
                    recordedSampleCount = liveRecorder.sampleCount(),
                    userNotification = "Live-Aufnahme beendet (${liveRecorder.sampleCount()} Messpunkte)"
                )
            }
        } else {
            val interval = _uiState.value.recordingIntervalMs
            liveRecorder.start(interval, _uiState.value.scalingMode)
            _uiState.update {
                it.copy(
                    isRecording = true,
                    recordedSampleCount = 0,
                    userNotification = "Live-Aufnahme gestartet (${interval} ms)"
                )
            }
            recordingJob?.cancel()
            recordingJob = viewModelScope.launch {
                while (isActive) {
                    val snap = _uiState.value
                    liveRecorder.record(snap.nennzeitSnapshot, snap.kfemField)
                    _uiState.update { it.copy(recordedSampleCount = liveRecorder.sampleCount()) }
                    delay(interval)
                }
            }
        }
    }

    fun prepareRecordingExport() {
        if (liveRecorder.sampleCount() <= 0) return
        val json = liveRecorder.exportJson()
        val filename = liveRecorder.suggestedFilename()
        _uiState.update {
            it.copy(
                pendingRecordingExportJson = json,
                pendingRecordingFilename = filename
            )
        }
    }

    fun consumePendingRecordingExport() {
        _uiState.update {
            it.copy(
                pendingRecordingExportJson = null,
                pendingRecordingFilename = null
            )
        }
    }

    private fun utcIsoNow(epochMs: Long = System.currentTimeMillis()): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return fmt.format(Date(epochMs))
    }

    fun updateEryqParameters(params: EryqParameters) {
        val result = FktPhysicsEngine.calculateEryq(params)
        _uiState.update {
            it.copy(
                eryqParameters = params,
                eryqResult = result
            )
        }
    }

    fun calibrateMsdr(newValue: Double) {
        _uiState.update { state ->
            val updatedBulk = state.bulkState.copy(msdrValue = newValue)
            val updatedAudit = FktPhysicsEngine.performCausalAudit(updatedBulk)
            state.copy(
                bulkState = updatedBulk,
                currentAuditReport = updatedAudit
            )
        }
    }

    fun calibrateFlerovium(newMev: Double) {
        _uiState.update { state ->
            val updatedBulk = state.bulkState.copy(fleroviumEnergyMev = newMev)
            val updatedAudit = FktPhysicsEngine.performCausalAudit(updatedBulk)
            state.copy(
                bulkState = updatedBulk,
                currentAuditReport = updatedAudit
            )
        }
    }

    fun calibrateThorium(newEv: Double) {
        _uiState.update { state ->
            val updatedBulk = state.bulkState.copy(thoriumEnergyEv = newEv)
            val updatedAudit = FktPhysicsEngine.performCausalAudit(updatedBulk)
            state.copy(
                bulkState = updatedBulk,
                currentAuditReport = updatedAudit
            )
        }
    }

    fun calibrateHurst(newHurst: Double) {
        _uiState.update { state ->
            val updatedBulk = state.bulkState.copy(hurstExponent = newHurst)
            val updatedAudit = FktPhysicsEngine.performCausalAudit(updatedBulk)
            state.copy(
                bulkState = updatedBulk,
                currentAuditReport = updatedAudit
            )
        }
    }

    fun calibrateBulkPressure(newPressure: Double) {
        _uiState.update { state ->
            val updatedBulk = state.bulkState.copy(bulkPressureKInf = newPressure)
            val updatedAudit = FktPhysicsEngine.performCausalAudit(updatedBulk)
            state.copy(
                bulkState = updatedBulk,
                currentAuditReport = updatedAudit
            )
        }
    }

    fun resetToNominalAxiomatics() {
        val nominalBulk = FktBulkState()
        val nominalEryqParams = EryqParameters()
        val nominalEryq = FktPhysicsEngine.calculateEryq(nominalEryqParams)
        val nominalAudit = FktPhysicsEngine.performCausalAudit(nominalBulk)

        _uiState.update {
            it.copy(
                bulkState = nominalBulk,
                eryqParameters = nominalEryqParams,
                eryqResult = nominalEryq,
                currentAuditReport = nominalAudit
            )
        }
    }

    fun executeFullAudit() {
        val report = FktPhysicsEngine.performCausalAudit(_uiState.value.bulkState)
        _uiState.update { it.copy(currentAuditReport = report) }
    }

    fun toggleScalingMode() {
        _uiState.update { state ->
            val nextMode = if (state.scalingMode == ScalingMode.NUCLEAR_EP) {
                ScalingMode.TELLURIC_FL_SEK
            } else {
                ScalingMode.NUCLEAR_EP
            }
            state.copy(
                scalingMode = nextMode,
                nennzeitSnapshot = NennzeitClockCalculator.calculate(scalingMode = nextMode)
            )
        }
    }

    fun setScalingMode(mode: ScalingMode) {
        _uiState.update { state ->
            state.copy(
                scalingMode = mode,
                nennzeitSnapshot = NennzeitClockCalculator.calculate(scalingMode = mode)
            )
        }
    }

    fun saveWebhookSecret(secret: String) {
        val ctx = getApplication<Application>().applicationContext
        val result = FkgWebhookSecretStore.saveSecret(ctx, secret)
        if (result.isSuccess) {
            val has = FkgWebhookSecretStore.hasSecret(ctx)
            _uiState.update {
                it.copy(
                    hasWebhookSecret = has,
                    lastSignedHeaders = null,
                    lastSignedPayloadJson = null,
                    lastWebhookVerifyResult = null,
                    userNotification = if (has) {
                        "HMAC-Schlüssel verschlüsselt hinterlegt"
                    } else {
                        "HMAC-Schlüssel entfernt"
                    }
                )
            }
        } else {
            _uiState.update {
                it.copy(userNotification = "Schlüsselspeicher nicht verfügbar")
            }
        }
    }

    fun clearWebhookSecret() {
        val ctx = getApplication<Application>().applicationContext
        FkgWebhookSecretStore.clearSecret(ctx)
        _uiState.update {
            it.copy(
                hasWebhookSecret = false,
                lastSignedHeaders = null,
                lastSignedPayloadJson = null,
                lastWebhookVerifyResult = null,
                userNotification = "HMAC-Schlüssel entfernt"
            )
        }
    }

    fun signOrder633WebhookSample() {
        val ctx = getApplication<Application>().applicationContext
        val secretBytes = FkgWebhookSecretStore.loadSecretBytes(ctx)
        if (secretBytes == null) {
            _uiState.update {
                it.copy(userNotification = "Bitte zuerst ein HMAC-Geheimnis speichern")
            }
            return
        }

        val nowMs = System.currentTimeMillis()
        val nowSec = nowMs / 1000L
        val mode = _uiState.value.scalingMode
        val untState = UntLcCalculator.compute(nowMs, mode)
        val utcIso = utcIsoNow(nowMs)
        val modePlane = if (mode == ScalingMode.NUCLEAR_EP) "NUCLEAR_METROLOGY" else "TELLURIC_RESONANCE"
        val msdrVal = _uiState.value.bulkState.msdrValue
        val gateStatus = if (msdrVal <= BonyPulseSeismicClient.M_SDR_LIMIT_RAD) "PASS" else "FAIL"
        val msdrRounded = String.format(Locale.US, "%.6f", msdrVal).trimEnd('0').trimEnd('.')

        val digestInput = "FKG_V20_O633_${untState.nennzeitFormatted}_${modePlane}_$nowSec"
        val sha256Checksum = MessageDigest.getInstance("SHA-256")
            .digest(digestInput.toByteArray(StandardCharsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

        val rawPayload = buildString {
            append("{")
            append("\"schema_version\":\"fkg-v20-order633-v2\",")
            append("\"plane\":\"$modePlane\",")
            append("\"utc_timestamp\":\"$utcIso\",")
            append("\"t_nenn\":\"${untState.nennzeitFormatted}\",")
            append("\"gate_status\":\"$gateStatus\",")
            append("\"m_sdr_rad\":$msdrRounded,")
            append("\"causal_fidelity_percent\":99.872889,")
            append("\"sha256_checksum\":\"$sha256Checksum\"")
            append("}")
        }

        val rawBytes = rawPayload.toByteArray(StandardCharsets.UTF_8)
        val headers = FkgWebhookHmac.sign(rawBytes, secretBytes, nowSec)
        val verified = FkgWebhookHmac.verify(
            rawBody = rawBytes,
            signatureHeader = headers.signature256,
            timestampHeader = headers.timestamp,
            secret = secretBytes,
            nowEpochSec = nowSec
        )

        _uiState.update {
            it.copy(
                lastSignedHeaders = headers,
                lastSignedPayloadJson = rawPayload,
                lastWebhookVerifyResult = verified,
                userNotification = if (verified) {
                    "Order-633-v2-Botschaft signiert & verifiziert"
                } else {
                    "Signatur-Prüfung fehlgeschlagen"
                }
            )
        }
    }
}
