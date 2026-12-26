package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.engine.FktPhysicsEngine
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
    private val _uiState = MutableStateFlow(FktUiState())
    val uiState: StateFlow<FktUiState> = _uiState.asStateFlow()

    init {
        _uiState.update { it.copy(hasWebhookSecret = FkgWebhookSecretStore.hasSecret(application.applicationContext)) }
        startNennzeitAndPhaseOscillator()
        loadRegisterEntries()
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
        val utcFmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val utcIso = utcFmt.format(Date(nowMs))
        val modePlane = if (mode == ScalingMode.NUCLEAR_EP) "NUCLEAR_METROLOGY" else "TELLURIC_RESONANCE"
        val factor = if (mode == ScalingMode.NUCLEAR_EP) {
            1.0 - UntLcCalculator.ENTROPY_BUFFER_EP
        } else {
            UntLcCalculator.FL_SEK_FACTOR
        }

        val digestInput = "FKG_V20_O633_${untState.nennzeitFormatted}_${mode.name}_$nowSec"
        val sha256Seal = MessageDigest.getInstance("SHA-256")
            .digest(digestInput.toByteArray(StandardCharsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

        val rawPayload = buildString {
            append("{")
            append("\"schema_version\":\"fkg-v20-order633-v2\",")
            append("\"event_type\":\"TEST_ALERT\",")
            append("\"timestamp_utc\":\"$utcIso\",")
            append("\"timestamp_t_nenn\":\"${untState.nennzeitFormatted}\",")
            append("\"scaling_mode\":{\"id\":\"${mode.name}\",\"plane\":\"$modePlane\",\"factor\":$factor,\"ep_percent\":0.127111},")
            append("\"audit_result\":{\"overall_status\":\"PASS\",\"sha256_seal\":\"$sha256Seal\",\"raw_outlier_count\":0,\"sample_count\":1135059400},")
            append("\"violated_gates\":[],")
            append("\"invariants\":{")
            append("\"msdr_limit_rad\":1.1273,")
            append("\"causal_fidelity_norm_pct\":99.873,")
            append("\"causal_fidelity_exact_pct\":99.872889,")
            append("\"gelman_rubin_r_hat\":0.0097,")
            append("\"f_bulk_hz\":7.5,")
            append("\"f_schumann_hz\":7.83,")
            append("\"f_sync_buffer_hz\":0.33,")
            append("\"t_bony_sec\":26.0,")
            append("\"e_fl298_mev\":3.773,")
            append("\"e_th229_soll_vac_ev\":8.289,")
            append("\"e_th229_lab_ev\":8.355733,")
            append("\"t_iso_k\":196.0,")
            append("\"doi_reference\":\"10.5281/zenodo.25027571\"")
            append("}}")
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
