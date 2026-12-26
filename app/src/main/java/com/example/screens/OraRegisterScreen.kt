package com.example.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FkgWerkEntry
import com.example.ui.FktUiState
import com.example.ui.FktViewModel
import com.example.ui.theme.BulkPlenumDark
import com.example.ui.theme.CosmicBlack
import com.example.ui.theme.FleroviumAmber
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MetricBorder
import com.example.ui.theme.MetricSingularityRed
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.ResonanceGreen

@Composable
fun OraRegisterScreen(
    state: FktUiState,
    viewModel: FktViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var showCategoryDropdown by remember { mutableStateOf(false) }

    val csvPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.importCsvFromUri(uri)
        }
    }

    val entries = state.filteredRegisterEntries

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Register Header & Meta Info
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ora_register_header_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ORA MASTER-REGISTER (FKG V19/V20)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = QuantumCyan,
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (state.isCustomCsvActive) FleroviumAmber.copy(alpha = 0.2f) else ResonanceGreen.copy(alpha = 0.2f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (state.isCustomCsvActive) FleroviumAmber else ResonanceGreen)
                        ) {
                            Text(
                                text = when {
                                    state.allRegisterEntries.isEmpty() -> "CSV LADEN"
                                    state.isCustomCsvActive -> "EIGENE CSV (${state.allRegisterEntries.size})"
                                    else -> "${state.allRegisterEntries.size} WERKE"
                                },
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = if (state.allRegisterEntries.isEmpty() || state.isCustomCsvActive) FleroviumAmber else ResonanceGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }

                    Text(
                        text = "Offizieller ORA Werkkatalog",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Text(
                        text = if (state.allRegisterEntries.isEmpty()) {
                            "Keine Register-CSV lokal geladen. Bitte die offizielle Datei fkg_werke_master_register_ab3a148f.csv über „Neue CSV einlesen“ importieren (13 Pflichtspalten)."
                        } else {
                            "Geladen: ${state.allRegisterEntries.size} Einträge (Referenz: 735 Werke, Nummernkreis 1–839 mit 104 Lücken, 501 mit Prüfsumme, 14 Order-633-Errata)."
                        },
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )

                    // CSV Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { csvPickerLauncher.launch("*/*") },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(42.dp)
                                .testTag("import_csv_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = QuantumCyan,
                                contentColor = CosmicBlack
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.FileUpload, contentDescription = "CSV laden", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Neue CSV einlesen", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        if (state.isCustomCsvActive) {
                            OutlinedButton(
                                onClick = { viewModel.resetRegisterToBundled() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .testTag("reset_csv_button"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(imageVector = Icons.Default.RestartAlt, contentDescription = "Standard-CSV", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Master-CSV", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // Volltextsuche Input
        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_text_field"),
                placeholder = {
                    Text(
                        text = "Werk_Nr, Titel, Spanner_ID, Prüfsumme, Errata...",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = "Suche", tint = QuantumCyan)
                },
                trailingIcon = {
                    if (state.searchQuery.isNotBlank()) {
                        IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Löschen", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = QuantumCyan,
                    unfocusedBorderColor = MetricBorder,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
        }

        // Filter Bar 1: Versionen & Toggles
        item {
            val versions = listOf("Alle", "V20", "V19", "V18", "V17", "FKT V4.x")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                versions.forEach { ver ->
                    FilterChip(
                        selected = state.selectedVersion == ver,
                        onClick = { viewModel.setVersionFilter(ver) },
                        label = { Text(ver, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = QuantumCyan.copy(alpha = 0.2f),
                            selectedLabelColor = QuantumCyan
                        ),
                        modifier = Modifier.testTag("filter_version_$ver")
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                FilterChip(
                    selected = state.onlyErrata,
                    onClick = { viewModel.toggleErrataFilter() },
                    label = { Text("Nur Errata (14)", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MetricSingularityRed.copy(alpha = 0.2f),
                        selectedLabelColor = MetricSingularityRed
                    ),
                    modifier = Modifier.testTag("filter_only_errata")
                )

                FilterChip(
                    selected = state.onlyWithChecksum,
                    onClick = { viewModel.toggleChecksumFilter() },
                    label = { Text("Mit Prüfsumme (501)", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ResonanceGreen.copy(alpha = 0.2f),
                        selectedLabelColor = ResonanceGreen
                    ),
                    modifier = Modifier.testTag("filter_only_checksum")
                )
            }
        }

        // Filter Bar 2: Kategorie-Auswahl
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { showCategoryDropdown = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("select_category_dropdown"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.FilterList, contentDescription = "Kategorie wählen", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Kategorie: ${state.selectedCategory} (41 Fachkategorien)",
                        fontSize = 12.sp,
                        color = if (state.selectedCategory != "Alle") QuantumCyan else MaterialTheme.colorScheme.onSurface
                    )
                }

                DropdownMenu(
                    expanded = showCategoryDropdown,
                    onDismissRequest = { showCategoryDropdown = false },
                    modifier = Modifier
                        .background(CosmicBlack)
                        .border(1.dp, MetricBorder)
                ) {
                    state.distinctCategories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat, fontSize = 13.sp, color = if (state.selectedCategory == cat) QuantumCyan else Color.White) },
                            onClick = {
                                viewModel.setCategoryFilter(cat)
                                showCategoryDropdown = false
                            }
                        )
                    }
                }
            }
        }

        // Ergebnis-Zähler
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${entries.size} WERKE GEFUNDEN",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 1.sp
                    )
                )

                if (entries.size < state.allRegisterEntries.size) {
                    TextButton(onClick = {
                        viewModel.updateSearchQuery("")
                        viewModel.setCategoryFilter("Alle")
                        viewModel.setVersionFilter("Alle")
                        if (state.onlyErrata) viewModel.toggleErrataFilter()
                        if (state.onlyWithChecksum) viewModel.toggleChecksumFilter()
                    }) {
                        Text("Filter zurücksetzen", fontSize = 11.sp, color = QuantumCyan)
                    }
                }
            }
        }

        // Werk Items
        items(entries, key = { it.werkNr }) { werk ->
            WerkCard(
                werk = werk,
                onClick = { viewModel.selectWerkDetail(werk) }
            )
        }
    }

    // Detail-Ansicht Dialog
    if (state.selectedWerkDetail != null) {
        WerkDetailDialog(
            werk = state.selectedWerkDetail,
            onDismiss = { viewModel.selectWerkDetail(null) }
        )
    }
}

@Composable
fun WerkCard(
    werk: FkgWerkEntry,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("werk_card_${werk.werkNr}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = QuantumCyan.copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, QuantumCyan.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "Werk ${werk.werkNr}",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = QuantumCyan,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = werk.version,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = FleroviumAmber,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }

                if (werk.isErrata) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MetricSingularityRed.copy(alpha = 0.2f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MetricSingularityRed)
                    ) {
                        Text(
                            text = "ORDER 633 ERRATA",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = MetricSingularityRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            )
                        )
                    }
                } else if (werk.hasPruefsumme) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ResonanceGreen.copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ResonanceGreen.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "GEPRÜFT",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = ResonanceGreen,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            Text(
                text = werk.titel,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 2
            )

            Text(
                text = werk.kernergebnis,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                ),
                maxLines = 2
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = werk.kategorie,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                )

                Text(
                    text = werk.datum,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                )
            }
        }
    }
}

@Composable
fun WerkDetailDialog(
    werk: FkgWerkEntry,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Werk ${werk.werkNr}", fontWeight = FontWeight.Bold, color = QuantumCyan)
                Text(werk.version, color = FleroviumAmber, fontSize = 12.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = werk.titel,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CosmicBlack)
                        .padding(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Kategorie:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(werk.kategorie, fontSize = 11.sp, color = Color.White)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Datum:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(werk.datum, fontSize = 11.sp, color = Color.White)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Dokumentation:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(werk.dokumentationsTyp, fontSize = 11.sp, color = Color.White)
                        }
                        if (werk.spannerId.isNotBlank()) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Spanner-ID:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(werk.spannerId, fontSize = 11.sp, fontFamily = JetBrainsMonoFontFamily, color = ResonanceGreen)
                            }
                        }
                        if (werk.pruefsumme.isNotBlank()) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Prüfsumme:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(werk.pruefsumme, fontSize = 11.sp, fontFamily = JetBrainsMonoFontFamily, color = FleroviumAmber)
                            }
                        }
                    }
                }

                Text("Kernergebnis:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = QuantumCyan)
                Text(werk.kernergebnis, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)

                Text("Prüf-Notiz:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (werk.isErrata) MetricSingularityRed else ResonanceGreen)
                Text(werk.pruefNotiz, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                // Klickbare Links
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (werk.doiLink.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(werk.doiLink))
                                context.startActivity(intent)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(imageVector = Icons.Default.OpenInBrowser, contentDescription = "DOI öffnen", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("DOI", fontSize = 11.sp)
                        }
                    }

                    if (werk.cloudOrdnerLink.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(werk.cloudOrdnerLink))
                                context.startActivity(intent)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(imageVector = Icons.Default.CloudDownload, contentDescription = "Drive öffnen", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Drive", fontSize = 11.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    clipboardManager.setText(AnnotatedString(werk.toCitationText()))
                    Toast.makeText(context, "Zitation für Werk ${werk.werkNr} kopiert", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = QuantumCyan, contentColor = CosmicBlack)
            ) {
                Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Zitation kopieren", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Zitation kopieren", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Schließen", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        containerColor = BulkPlenumDark,
        shape = RoundedCornerShape(16.dp)
    )
}
