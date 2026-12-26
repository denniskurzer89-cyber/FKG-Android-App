package com.example.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.EryqParameters
import com.example.ui.FktUiState
import com.example.ui.FktViewModel
import com.example.ui.theme.BulkPhaseViolet
import com.example.ui.theme.CosmicBlack
import com.example.ui.theme.FleroviumAmber
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MetricBorder
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.ResonanceGreen

@Composable
fun EryqCalculatorScreen(
    state: FktUiState,
    viewModel: FktViewModel,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val params = state.eryqParameters
    val result = state.eryqResult

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Gleichungs-Kopfzeile
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("eryq_formula_card"),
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
                        text = "ERWEITERTE EINSTEIN-KURZER-GLEICHUNG (E R Y Q)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = QuantumCyan,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ResonanceGreen.copy(alpha = 0.2f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ResonanceGreen.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "K∞ KERNEL",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = ResonanceGreen,
                                fontSize = 10.sp
                            )
                        )
                    }
                }

                // Mathematische Gleichung
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CosmicBlack)
                        .border(1.dp, MetricBorder, RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = "G_μν + Λ g_μν + κ T^Bulk_μν = (8πG / c⁴) T_μν",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = QuantumCyan,
                                fontSize = 15.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "mit Bulk-Tensor T^Bulk_μν gekoppelt über K∞ und Flerovium-Resonanz (3,773 MeV)",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                Text(
                    text = "Die erweiterte Einstein-Kurzer-Gleichung (stets buchstabiert als E R Y Q) schließt die kausale Lücke zwischen allgemeiner Relativitätstheorie und dem 4D Bulk-Plenum ohne hypothetische Dunkle Energie.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }

        // Berechnungsergebnisse Dashboard
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("eryq_results_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = CardDefaults.outlinedCardBorder()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "KONTINUUM-BERECHNUNGSERGEBNISSE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 1.sp
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ResultBox(
                        title = "EXPANSION H(z)",
                        value = "${String.format("%.2f", result.hubbleParameterKmS)}",
                        unit = "km/s/Mpc",
                        accentColor = QuantumCyan,
                        modifier = Modifier.weight(1f)
                    )
                    ResultBox(
                        title = "ZUSTANDSGLEICHUNG wX",
                        value = "${String.format("%.3f", result.wXEquationOfState)}",
                        unit = "FKT V4.4.4",
                        accentColor = ResonanceGreen,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ResultBox(
                        title = "m S d R WERT",
                        value = "${String.format("%.4f", result.metricStabilityMsdr)}",
                        unit = "metr. Stabilität",
                        accentColor = FleroviumAmber,
                        modifier = Modifier.weight(1f)
                    )
                    ResultBox(
                        title = "PHASENVERRIEGELUNG",
                        value = "${String.format("%.2f", result.phaseLockPercent)}%",
                        unit = "Causal Fidelity",
                        accentColor = QuantumCyan,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Kausale Korrektur-Differenz zum Standardmodell (Lambda-CDM)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CosmicBlack)
                        .border(1.dp, MetricBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Kausale Korrektur zu ΛCDM (w = -1.0):",
                                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                            Text(
                                text = "ΔH = ${String.format("%+.2f", result.causalCorrectionToLcdm)} km/s/Mpc",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = if (result.causalCorrectionToLcdm >= 0) ResonanceGreen else FleroviumAmber,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Text(
                            text = "FKT löst die Hubble-Spannung mechanisch: Statt einer Krise der Kosmologie ergibt sich der Unterschied als exakte geometrische Korrektur des Bulk-Tensors.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }

        // Interaktive Parameter-Steuerung
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("eryq_parameters_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = CardDefaults.outlinedCardBorder()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kontinuums-Parameter",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    OutlinedButton(
                        onClick = { viewModel.updateEryqParameters(EryqParameters()) },
                        modifier = Modifier.testTag("reset_eryq_params_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.RestartAlt,
                            contentDescription = "Standard-Parameter wiederherstellen",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset", fontSize = 12.sp)
                    }
                }

                // Slider Rotverschiebung z
                ParameterSlider(
                    label = "Rotverschiebung z (Epoche)",
                    value = params.redshiftZ,
                    formattedValue = "z = ${String.format("%.2f", params.redshiftZ)}",
                    valueRange = 0.0f..4.0f,
                    accentColor = QuantumCyan,
                    onValueChange = { viewModel.updateEryqParameters(params.copy(redshiftZ = it)) }
                )

                // Slider Materiedichte Omega_M
                ParameterSlider(
                    label = "Materiedichte Ω_m",
                    value = params.matterDensityOmegaM,
                    formattedValue = "Ω_m = ${String.format("%.3f", params.matterDensityOmegaM)}",
                    valueRange = 0.15f..0.45f,
                    accentColor = ResonanceGreen,
                    onValueChange = { viewModel.updateEryqParameters(params.copy(matterDensityOmegaM = it)) }
                )

                // Slider Bulk-Kopplung Kappa
                ParameterSlider(
                    label = "Bulk-Tensor Kopplung κ_Bulk",
                    value = params.bulkCouplingKappa,
                    formattedValue = "κ = ${String.format("%.3f", params.bulkCouplingKappa)}",
                    valueRange = 0.02f..0.30f,
                    accentColor = BulkPhaseViolet,
                    onValueChange = { viewModel.updateEryqParameters(params.copy(bulkCouplingKappa = it)) }
                )

                // Slider Flerovium-Kopplung
                ParameterSlider(
                    label = "Flerovium-Resonanz Energie",
                    value = params.fleroviumTargetMev,
                    formattedValue = "${String.format("%.3f", params.fleroviumTargetMev)} MeV",
                    valueRange = 3.700f..3.850f,
                    accentColor = FleroviumAmber,
                    onValueChange = { viewModel.updateEryqParameters(params.copy(fleroviumTargetMev = it)) }
                )

                // Slider Thorium-229 Kernuhr
                ParameterSlider(
                    label = "Thorium-229 Kernuhr Energie",
                    value = params.thoriumTargetEv,
                    formattedValue = "${String.format("%.3f", params.thoriumTargetEv)} eV",
                    valueRange = 8.100f..8.600f,
                    accentColor = ResonanceGreen,
                    onValueChange = { viewModel.updateEryqParameters(params.copy(thoriumTargetEv = it)) }
                )
            }
        }

        // Physikalische Erläuterungskarte
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("eryq_explanation_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = CardDefaults.outlinedCardBorder()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Physikalischer Befund",
                        tint = QuantumCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Physikalischer Befund der Kontinuum-Architektur",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Text(
                    text = result.derivationNotes,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )

                Text(
                    text = "Axiomatische Referenz (Order 633 v2.1): Das Kurzer-Prinzip (K∞) schließt die Kausalität über die ORA-80/20-Dreikanal-Bilanz (80,000000 % Thermisch-Kinetisches Relief, 19,872889 % Lossless Bulk-Export ΔS ≡ 0, 0,127111 % Entropie-Puffer E_p aus Th-229 8,289000 eV / 8,355733 eV bei 196,000 K über 1/(2π)). Bei z = 0 konvergiert wX exakt gegen -0,90.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                )
            }
        }
    }
}

@Composable
fun ResultBox(
    title: String,
    value: String,
    unit: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CosmicBlack)
            .border(1.dp, MetricBorder, RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            )
            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
fun ParameterSlider(
    label: String,
    value: Double,
    formattedValue: String,
    valueRange: ClosedFloatingPointRange<Float>,
    accentColor: Color,
    onValueChange: (Double) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp)
            )
            Text(
                text = formattedValue,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toDouble()) },
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor
            )
        )
    }
}
