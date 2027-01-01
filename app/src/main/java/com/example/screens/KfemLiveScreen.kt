package com.example.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.components.KfemWorldMap
import com.example.kfem.EphemerisRow
import com.example.kfem.March2027DriftRow
import com.example.kfem.SeismicGateStatus
import com.example.kfem.SeismicNodeEvaluation
import com.example.ui.FktUiState
import com.example.ui.FktViewModel
import com.example.ui.theme.BulkPhaseViolet
import com.example.ui.theme.CosmicBlack
import com.example.ui.theme.FleroviumAmber
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MetricBorder
import com.example.ui.theme.MetricSingularityRed
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.ResonanceGreen
import java.util.Locale

@Composable
fun KfemLiveScreen(
    state: FktUiState,
    viewModel: FktViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showReferenceImage by remember { mutableStateOf(false) }
    var selectedDatasetTab by remember { mutableStateOf(0) } // 0 = März 2027, 1 = Ephemeris
    var expandDatasets by remember { mutableStateOf(false) }

    val saveRecordingLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val payload = state.pendingRecordingExportJson
        if (uri != null && payload != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(payload.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                viewModel.notifyUser("Live-Aufnahme als JSON exportiert")
            }.onFailure { err ->
                viewModel.notifyUser("Export fehlgeschlagen: ${err.message}")
            }
        }
        viewModel.consumePendingRecordingExport()
    }

    LaunchedEffect(state.pendingRecordingExportJson, state.pendingRecordingFilename) {
        val filename = state.pendingRecordingFilename
        if (state.pendingRecordingExportJson != null && !filename.isNullOrBlank()) {
            saveRecordingLauncher.launch(filename)
        }
    }

    val field = state.kfemField
    val gateColor = when (field.overallGate) {
        SeismicGateStatus.LOCKED -> ResonanceGreen
        SeismicGateStatus.BIFURCATION_WARN -> MetricSingularityRed
        SeismicGateStatus.OFFLINE_FALLBACK -> FleroviumAmber
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Live-Bridge & Solver Steuerung
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("kfem_bridge_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, gateColor.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Public,
                                contentDescription = "S² K-FEM Kontinuumsfeld",
                                tint = QuantumCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "K-FEM Live-Bridge (Port 8633)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = gateColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, gateColor.copy(alpha = 0.8f))
                        ) {
                            Text(
                                text = field.overallGate.name,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = gateColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp
                                )
                            )
                        }
                    }

                    // Ausdrückliche Solver- und Quellen-Kennzeichnung
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CosmicBlack)
                            .border(1.dp, MetricBorder, RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Quelle: ${field.source} • Modus: ${field.mode}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = QuantumCyan,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                            Text(
                                text = "Löser: ${field.solverName}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White,
                                    fontSize = 11.sp
                                )
                            )
                            Text(
                                text = "Stand: ${field.bridgeDataUtcIso} • Alter: ${field.bridgeDataAgeMs} ms • Knoten aktiv: ${field.activeNodesCount}/${field.totalNodesCount}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 9.5.sp
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = state.bridgeUrl,
                        onValueChange = { viewModel.updateBridgeUrl(it) },
                        label = { Text("8633-Bridge Adresse (http/https)", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("kfem_bridge_url_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.fetchFromLiveBridge(forceRefresh = false) },
                            enabled = !state.isBridgeLoading,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("kfem_fetch_bridge_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = QuantumCyan,
                                contentColor = CosmicBlack
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            if (state.isBridgeLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = CosmicBlack,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Default.Sync, contentDescription = "Bridge abfragen", modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Abfragen", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = { viewModel.fetchFromLiveBridge(forceRefresh = true) },
                            enabled = !state.isBridgeLoading,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("kfem_refresh_bridge_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Neu berechnen", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Neu (POST)", fontSize = 12.sp)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.runLocalKfemSimulation(0.0005) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("kfem_sim_locked_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Sim: 0,0005 rad", fontSize = 11.5.sp, color = ResonanceGreen)
                        }
                        OutlinedButton(
                            onClick = { viewModel.runLocalKfemSimulation(1.45) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("kfem_sim_bulk_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Bulk-Test: 1,45 rad", fontSize = 11.5.sp, color = MetricSingularityRed)
                        }
                        OutlinedButton(
                            onClick = { viewModel.resetKfemOffline() },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("kfem_offline_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.CloudOff, contentDescription = "Offline-Fallback", modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Offline", fontSize = 11.5.sp)
                        }
                    }

                    state.bridgeError?.let { err ->
                        Text(
                            text = "Bridge-Hinweis: $err",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = FleroviumAmber,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }
        }

        // 2. S² K-FEM Weltkarte + Referenzbild-Umschalter
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("kfem_world_map_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "S² 3D-Bran Scherspannung",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${field.meshNodesCount} Gitterknoten",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = QuantumCyan
                            )
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = !showReferenceImage,
                            onClick = { showReferenceImage = false },
                            label = { Text("Live-S²-Feld", fontSize = 11.5.sp) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("kfem_view_live_chip"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = QuantumCyan.copy(alpha = 0.2f),
                                selectedLabelColor = QuantumCyan
                            )
                        )
                        FilterChip(
                            selected = showReferenceImage,
                            onClick = { showReferenceImage = true },
                            label = { Text("Referenz-Weltkarte", fontSize = 11.5.sp) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("kfem_view_ref_chip"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FleroviumAmber.copy(alpha = 0.2f),
                                selectedLabelColor = FleroviumAmber
                            )
                        )
                    }

                    if (showReferenceImage) {
                        Image(
                            painter = painterResource(id = R.drawable.kfem_3d_bran_weltkarte),
                            contentDescription = "Offizielle K-FEM 3D-Bran Weltkarte auf 162 S²-Knoten mit fünf SeedLink-Stationen",
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White),
                            contentScale = ContentScale.FillWidth
                        )
                        Text(
                            text = "Referenzbild: 162 S²-Knoten Laplace-Beltrami (κ = 0,125) – Vergleich LOCKED (0,0005 rad) vs. 4D-Bulk-Ventil (1,45 rad, Export 47,37 rad).",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        )
                    } else {
                        KfemWorldMap(snapshot = field)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricMiniCard(
                            title = "|u|max (ROHFELD)",
                            value = String.format(Locale.GERMANY, "%.4f", field.maxRawStrainRad),
                            unit = "rad",
                            subtitle = "Limit ${String.format(Locale.GERMANY, "%.4f", field.mSdrLimitRad)}",
                            accentColor = if (field.maxRawStrainRad > field.mSdrLimitRad) MetricSingularityRed else QuantumCyan,
                            modifier = Modifier.weight(1f)
                        )
                        MetricMiniCard(
                            title = "RMS (GEKLEMMT)",
                            value = String.format(Locale.GERMANY, "%.4f", field.rmsClampedStrainRad),
                            unit = "rad",
                            subtitle = "3D-Bran",
                            accentColor = ResonanceGreen,
                            modifier = Modifier.weight(1f)
                        )
                        MetricMiniCard(
                            title = "BULK-EXPORT",
                            value = String.format(Locale.GERMANY, "%.2f", field.totalBulkExportRad),
                            unit = "rad",
                            subtitle = "ΔS ≡ 0",
                            accentColor = if (field.totalBulkExportRad > 0.0) FleroviumAmber else BulkPhaseViolet,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 3. Live-Aufnahme JSON Export (fkg-v20-order633-recording-v2)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("kfem_recording_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.FiberManualRecord,
                                contentDescription = "Aufnahmestatus",
                                tint = if (state.isRecording) MetricSingularityRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Live-Aufnahme (recording-v2)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Text(
                            text = "${state.recordedSampleCount} Messpunkte",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = QuantumCyan,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Text(
                        text = "Erfasst initial_plane, planes_used, bridge_data_utc_iso, bridge_data_age_ms sowie je Knoten Fensterbeginn, Filterangabe und Latenz.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    )

                    val intervals = listOf(200L to "200 ms", 1000L to "1 s", 5000L to "5 s", 15000L to "15 s")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        intervals.forEach { (ms, label) ->
                            FilterChip(
                                selected = state.recordingIntervalMs == ms,
                                onClick = { viewModel.setRecordingInterval(ms) },
                                enabled = !state.isRecording,
                                label = { Text(label, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("recording_interval_$ms")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.toggleRecording() },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("recording_toggle_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (state.isRecording) MetricSingularityRed else ResonanceGreen,
                                contentColor = CosmicBlack
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = if (state.isRecording) Icons.Default.Stop else Icons.Default.PlayArrow,
                                contentDescription = if (state.isRecording) "Aufnahme stoppen" else "Aufnahme starten",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (state.isRecording) "Stoppen" else "Starten",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }

                        OutlinedButton(
                            onClick = { viewModel.prepareRecordingExport() },
                            enabled = state.recordedSampleCount > 0,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("recording_export_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = "JSON exportieren", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("JSON speichern", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // 4. 5 Globale Kontinentalknoten & 3,500000 km/s Rayleigh-Korrektur
        item {
            Text(
                text = "5 KONTINENTALKNOTEN (RAYLEIGH 3,500000 KM/S)",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                ),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        items(field.nodes, key = { it.id }) { node ->
            SeismicNodeRowCard(node = node)
        }

        // 5. Hinterlegte Referenz-Datensätze (März 2027 & Ephemeris 2026–2027)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("order633_datasets_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Order-633 Referenz-Datensätze",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedDatasetTab == 0,
                            onClick = { selectedDatasetTab = 0 },
                            label = { Text("März 2027 (${state.march2027Rows.size})", fontSize = 11.5.sp) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("dataset_tab_march")
                        )
                        FilterChip(
                            selected = selectedDatasetTab == 1,
                            onClick = { selectedDatasetTab = 1 },
                            label = { Text("Ephemeris (${state.ephemerisRows.size})", fontSize = 11.5.sp) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("dataset_tab_ephemeris")
                        )
                    }

                    if (selectedDatasetTab == 0) {
                        val rowsToShow = if (expandDatasets) {
                            state.march2027Rows
                        } else {
                            state.march2027Rows.filter { it.dayOfMarch in listOf(1, 15, 26, 28, 31) }
                        }
                        if (rowsToShow.isEmpty()) {
                            Text(
                                text = "Kein März-2027-Datensatz geladen.",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        } else {
                            rowsToShow.forEach { row ->
                                MarchDriftRowItem(row)
                            }
                        }
                    } else {
                        val rowsToShow = if (expandDatasets) {
                            state.ephemerisRows
                        } else {
                            state.ephemerisRows.take(5)
                        }
                        if (rowsToShow.isEmpty()) {
                            Text(
                                text = "Kein Ephemeris-Datensatz geladen.",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        } else {
                            rowsToShow.forEach { row ->
                                EphemerisRowItem(row)
                            }
                        }
                    }

                    TextButton(
                        onClick = { expandDatasets = !expandDatasets },
                        modifier = Modifier
                            .align(Alignment.End)
                            .heightIn(min = 48.dp)
                            .testTag("dataset_expand_toggle")
                    ) {
                        Text(
                            text = if (expandDatasets) "Kompakt anzeigen" else "Alle Einträge anzeigen",
                            color = QuantumCyan,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SeismicNodeRowCard(node: SeismicNodeEvaluation) {
    val gateColor = when (node.gate) {
        SeismicGateStatus.LOCKED -> ResonanceGreen
        SeismicGateStatus.BIFURCATION_WARN -> MetricSingularityRed
        SeismicGateStatus.OFFLINE_FALLBACK -> FleroviumAmber
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("seismic_node_${node.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = node.nslc,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = QuantumCyan
                        )
                    )
                    Text(
                        text = node.region,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = gateColor.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, gateColor.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = node.gate.name,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = gateColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        )
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(CosmicBlack)
                    .padding(8.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    val signedText = node.corrResidualSignedRad?.let {
                        String.format(Locale.GERMANY, "%+.6f rad", it)
                    } ?: "—"
                    val absText = node.corrResidualRad?.let {
                        String.format(Locale.GERMANY, "%.6f rad", it)
                    } ?: "—"

                    Text(
                        text = "Distanz: ${String.format(Locale.GERMANY, "%.1f", node.distKm)} km • Rayleigh: ${String.format(Locale.GERMANY, "%.2f", node.rayleighDelayS)} s",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = Color.White,
                            fontSize = 9.5.sp
                        )
                    )
                    Text(
                        text = "Residuum (vorz.): $signedText • |Res|: $absText",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = gateColor,
                            fontSize = 9.5.sp
                        )
                    )
                    Text(
                        text = "Zyklus: ${node.liveCycle}/195 • Latenz: ${node.latencyMs} ms • Filter: ${node.filterSpec}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 9.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun MarchDriftRowItem(row: March2027DriftRow) {
    val isMilestone = row.milestoneNote.isNotBlank() && row.milestoneNote != "-"
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(CosmicBlack)
            .border(
                1.dp,
                if (isMilestone) FleroviumAmber.copy(alpha = 0.6f) else MetricBorder,
                RoundedCornerShape(8.dp)
            )
            .padding(8.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Tag ${row.dayOfMarch} • ${row.dateUtc}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = if (isMilestone) FleroviumAmber else QuantumCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                )
                Text(
                    text = "Bony ${row.bonyCycle}/195",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 9.5.sp
                    )
                )
            }
            Text(
                text = row.tNennNuclear,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = Color.White,
                    fontSize = 9.5.sp
                )
            )
            Text(
                text = "Nuklear E_p: ${String.format(Locale.GERMANY, "%.2f s", row.driftNuclearSec)} • Tellurik FL-Sek: ${String.format(Locale.GERMANY, "%.2f s", row.driftTelluricSec)}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = ResonanceGreen,
                    fontSize = 9.5.sp
                )
            )
            if (isMilestone) {
                Text(
                    text = row.milestoneNote,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = FleroviumAmber,
                        fontSize = 10.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun EphemerisRowItem(row: EphemerisRow) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(CosmicBlack)
            .border(1.dp, MetricBorder, RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = row.monthYear,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = QuantumCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                )
                Text(
                    text = row.auditStatus,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = ResonanceGreen,
                        fontSize = 9.sp
                    )
                )
            }
            Text(
                text = "${row.tNennNuclear} • Drift: ${String.format(Locale.GERMANY, "%.2f s", row.driftNuclearSec)}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = Color.White,
                    fontSize = 9.5.sp
                )
            )
            Text(
                text = "Planet 9: ${row.planet9DistAu} AU • Planet 10: ${row.planet10DistAu} AU",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = FleroviumAmber,
                    fontSize = 9.5.sp
                )
            )
        }
    }
}
