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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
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
        startNennzeitAndPhaseOscillator()
        loadRegisterEntries()
    }

    private fun startNennzeitAndPhaseOscillator() {
        viewModelScope.launch {
            var timeStep = 0.0
            while (isActive) {
                delay(60L) // Hochpräziser 60ms-Tick für flüssige Nennzeit & Wellen
                timeStep += 0.06
                val snapshot = NennzeitClockCalculator.calculate()
                val currentMsdr = _uiState.value.bulkState.msdrValue
                val microFluctuation = 0.00015 * sin(2.0 * Math.PI * 7.50 * timeStep)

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
                    userNotification = "ORA Master-Register auf 735 Standard-Werke zurückgesetzt"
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
}
