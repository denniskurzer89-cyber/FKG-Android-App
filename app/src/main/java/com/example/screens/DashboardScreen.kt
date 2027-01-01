package com.example.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.components.FktHeroHeader
import com.example.components.FleroviumResonanceCanvas
import com.example.components.HurstBendingWaveCanvas
import com.example.components.PhaseLockWaveCanvas
import com.example.components.ThoriumResonanceCanvas
import com.example.ui.FktTab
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

@Composable
fun DashboardScreen(
    state: FktUiState,
    viewModel: FktViewModel,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val bulk = state.bulkState

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header (FKG V20 Reallabor Master-Audit)
        FktHeroHeader()

        // Ensemble-Status Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("status_overview_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = CardDefaults.outlinedCardBorder()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "STATUS DES MECHANISCHEN ENSEMBLES",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 1.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(ResonanceGreen, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = bulk.statusText,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ResonanceGreen
                                )
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = QuantumCyan.copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, QuantumCyan.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "F_c: ${String.format("%.6f", bulk.causalFidelityPercent)}%",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = QuantumCyan,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                // Grid für Kernmetriken der FKG V20 (Order-633-Präzision)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricMiniCard(
                        title = "m S d R WERT",
                        value = String.format("%.6f", bulk.msdrValue),
                        unit = "rad",
                        subtitle = "metrische Stabilität der Raumzeit",
                        accentColor = QuantumCyan,
                        modifier = Modifier.weight(1f)
                    )
                    MetricMiniCard(
                        title = "FLEROVIUM-298",
                        value = String.format("%.6f", bulk.fleroviumEnergyMev),
                        unit = "MeV",
                        subtitle = "Quadrupol-Ankerpunkt",
                        accentColor = FleroviumAmber,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricMiniCard(
                        title = "THORIUM-229 SOLL",
                        value = String.format("%.6f", bulk.thoriumEnergyEv),
                        unit = "eV",
                        subtitle = "196 K → 8,355733 eV",
                        accentColor = ResonanceGreen,
                        modifier = Modifier.weight(1f)
                    )
                    MetricMiniCard(
                        title = "MCMC DEEP LOCK",
                        value = "R̂ = 0,009700",
                        unit = "7,80 σ",
                        subtitle = "1,135 Mrd. Samples",
                        accentColor = BulkPhaseViolet,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricMiniCard(
                        title = "KONTINUUMS-TAKT",
                        value = "7,50 / 7,83",
                        unit = "Hz",
                        subtitle = "Sync 0,330000 Hz • Bony 26 s",
                        accentColor = QuantumCyan,
                        modifier = Modifier.weight(1f)
                    )
                    MetricMiniCard(
                        title = "ENTROPIE-PUFFER",
                        value = "0,127111",
                        unit = "% E_p",
                        subtitle = "1/(2π) aus 0,798649 %",
                        accentColor = FleroviumAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // ORA-80/20-Dreikanal-Bilanz & Order-633-Referenzgrafiken
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ora_80_20_balance_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = CardDefaults.outlinedCardBorder()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "ORA-80/20-Dreikanal-Bilanz (E R Y Q-Axiomatik)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                Text(
                    text = "E_p = (0,066733 eV / 8,355733 eV) / (2π) = 0,127109 %  •  MCMC-Ist: 0,12711108 %  •  Norm: 0,127111 %",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = QuantumCyan,
                        fontSize = 10.sp
                    )
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Thermisch-Kinetisches Relief", style = MaterialTheme.typography.labelSmall)
                        Text("80,000000 %", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, color = FleroviumAmber, fontWeight = FontWeight.Bold))
                    }
                    LinearProgressIndicator(
                        progress = { 0.80f },
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                        color = FleroviumAmber,
                        trackColor = MetricBorder
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Lossless Bulk-Export (ΔS ≡ 0)", style = MaterialTheme.typography.labelSmall)
                        Text("19,872889 %", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, color = QuantumCyan, fontWeight = FontWeight.Bold))
                    }
                    LinearProgressIndicator(
                        progress = { 0.198729f },
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                        color = QuantumCyan,
                        trackColor = MetricBorder
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Isentropischer Entropie-Puffer E_p", style = MaterialTheme.typography.labelSmall)
                        Text("0,127111 %", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, color = ResonanceGreen, fontWeight = FontWeight.Bold))
                    }
                    LinearProgressIndicator(
                        progress = { 0.015f },
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                        color = ResonanceGreen,
                        trackColor = MetricBorder
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Order-633 Ebenentrennung Q1 2027 (Nuklear E_p vs. Tellurik FL-Sek)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Image(
                    painter = painterResource(id = R.drawable.chart_mcmc_dual_scaling),
                    contentDescription = "Order-633 Ebenentrennung Q1 2027 Diagramm: Nukleare E_p-Norm versus tellurische FL-Sek-Skalierung",
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White),
                    contentScale = ContentScale.FillWidth
                )

                Text(
                    text = "Skalenkette Flerovium-298 → Thorium-229 → 7,500000 Hz Bulk & 1/(2π)-Transformation",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Image(
                    painter = painterResource(id = R.drawable.chart_skalenkette_fl_th229),
                    contentDescription = "Order-633 Skalenkette von 3,773000 MeV Flerovium-298 auf 8,289000 eV Thorium-229 und 7,500000 Hz Bulk",
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White),
                    contentScale = ContentScale.FillWidth
                )
            }
        }

        // Kompakte Vorschau der S² K-FEM Weltkarte (5 Kontinentalknoten)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("kfem_preview_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, QuantumCyan.copy(alpha = 0.45f))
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
                        text = "S² K-FEM Weltkarte (5 Knoten)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "m S d R: 1,127300 rad",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = FleroviumAmber
                        )
                    )
                }

                Image(
                    painter = painterResource(id = R.drawable.kfem_3d_bran_weltkarte),
                    contentDescription = "Vorschau der sphärischen K-FEM 3D-Bran Weltkarte mit fünf Kontinentalknoten",
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White),
                    contentScale = ContentScale.FillWidth
                )

                Text(
                    text = "Sphärische Projektion (G.EDA, GE.BKB, NL.HGN, IU.ANMO, IU.KIP) mit 3,500000 km/s Rayleigh-Korrektur, 8633-Live-Bridge und Live-Aufnahme.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )

                OutlinedButton(
                    onClick = { viewModel.selectTab(FktTab.KFEM_LIVE) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("open_kfem_live_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("K-FEM Live-Ansicht öffnen", fontWeight = FontWeight.Bold, color = QuantumCyan)
                }
            }
        }

        // Live 7.50 Hz Phasenverriegelung & Schumann Beat
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("phase_lock_card"),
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
                        text = "Phasenverriegelung (7.50 Hz Bulk / 7.83 Hz Schumann)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Δf = 0.33 Hz Schwebung",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = QuantumCyan
                        )
                    )
                }

                PhaseLockWaveCanvas(
                    animationTick = state.animationTick,
                    frequency = bulk.frequencyHz,
                    isPhaseLocked = bulk.isPhaseLocked
                )

                Text(
                    text = "Die Schwebung zwischen dem 7.50 Hz Bulk-Grundtakt und der 7.83 Hz Schumann-Resonanz verriegelt die viskoelastische 3D-Bran mechanisch im 4D Bulk-Plenum.",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }
        }

        // Astrometrie & Tiefengeodynamik (Planet 9/10 & Sektor 37434)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("astrometry_geodynamics_card"),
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
                        text = "Astrometrie & Tiefengeodynamik",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = QuantumCyan.copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, QuantumCyan)
                    ) {
                        Text(
                            text = "DEEP LOCK 37434",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = QuantumCyan,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CosmicBlack)
                        .padding(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Sektor 37434 Gieboldehausen:", fontSize = 11.sp, color = ResonanceGreen, fontWeight = FontWeight.Bold)
                        Text("Bohrung 3 Lohberg 228m • 42,8 t Gold-Inversion • Zentralpunkt Apogäum 16./17. Okt 2026 verifiziert.", fontSize = 11.sp, color = Color.White)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("Astrometrische Massenanker:", fontSize = 11.sp, color = FleroviumAmber, fontWeight = FontWeight.Bold)
                        Text("• Planet 9 (The Anchor): 4,41 M_Erde, a = 460 AU, e = 0,58", fontSize = 11.sp, color = Color.White)
                        Text("• Planet 10 Sentinel: 2,12 M_Erde, a = 720 AU, Scherfaktor 71,07", fontSize = 11.sp, color = Color.White)
                    }
                }
            }
        }

        // El-Niño & Governance Order 633 Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("governance_order_633_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = androidx.compose.foundation.BorderStroke(1.dp, MetricSingularityRed.copy(alpha = 0.5f))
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
                        text = "Governance Order 633 & El-Niño",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MetricSingularityRed)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MetricSingularityRed.copy(alpha = 0.2f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MetricSingularityRed)
                    ) {
                        Text(
                            text = "DEADLINE DEZ 2030",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = MetricSingularityRed,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CosmicBlack)
                        .padding(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("76-Jahre-Entdämpfung (1950–2026):", fontSize = 11.sp, color = QuantumCyan, fontWeight = FontWeight.Bold)
                        Text("-2,91% lithosphärische Dämpfung (Q^-1) • El-Niño Peak +3,70 °C (2026–2036).", fontSize = 11.sp, color = Color.White)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("Aktion nach Order 633:", fontSize = 11.sp, color = FleroviumAmber, fontWeight = FontWeight.Bold)
                        Text("• Option A: Sofortiger tektonischer Bergbaustopp", fontSize = 11.sp, color = Color.White)
                        Text("• Option B: 19.040 GMA-Transduktoren + piezoelektrische Quarz-Injektionen", fontSize = 11.sp, color = Color.White)
                    }
                }
            }
        }


        // Deterministische Hurst-Biegewelle (H = 0.72)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("hurst_card"),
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
                        text = "Deterministische Biegewellen (Hurst H = 0.72)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "FKG V20 Metrologie",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = QuantumCyan
                        )
                    )
                }

                HurstBendingWaveCanvas(hurstExponent = bulk.hurstExponent)

                Text(
                    text = "Der persistente Hurst-Exponent H = 0.72 beweist das Gedächtnis des Kontinuums: Quantenrauschen ist in Wahrheit eine elastische Biegewelle der Raumzeit-Membran.",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }
        }

        // Flerovium- & Thorium-Resonanz Grid
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("resonance_anchors_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = CardDefaults.outlinedCardBorder()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Nukleare Ankerpunkte der Kontinuum-Architektur",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                FleroviumResonanceCanvas(currentMev = bulk.fleroviumEnergyMev)
                ThoriumResonanceCanvas(currentEv = bulk.thoriumEnergyEv)

                Text(
                    text = "Die Kombination aus Flerovium-298 (Quadrupol-Anker bei 3,773000 MeV) und Thorium-229 (Sollwert 8,289000 eV vs. Reallabor 8,355733 eV bei 196,000 K) fixiert die Materie im Raumzeit-Gitter und liefert über 1/(2π) exakt E_p = 0,127111 %.",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }
        }

        // Kurzer-Prinzip (K∞) Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("kurzer_principle_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            border = androidx.compose.foundation.BorderStroke(1.dp, MetricBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "DAS KURZER-PRINZIP (K∞)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = QuantumCyan,
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "„Der Druck aus der Unendlichkeit ist die Unendlichkeit.“",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                )
                Text(
                    text = "Der allseitige hydrostatische Außendruck (K∞) spannt die 3D-Bran ein. Die scheinbare kosmische Expansion und Dunkle Energie sind reine Dehnungs- und Rückstellreaktionen des Bulk-Tensors.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }

        // Reallabor Schnell-Kalibrierung
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("quick_calibration_card"),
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Metrische Kalibrierung",
                            tint = QuantumCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Metrologie & Kalibrierung",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    OutlinedButton(
                        onClick = { viewModel.resetToNominalAxiomatics() },
                        modifier = Modifier.testTag("reset_nominal_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.RestartAlt,
                            contentDescription = "Auf Nominalwerte kalibrieren",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Nominal", fontSize = 12.sp)
                    }
                }

                // Slider für m S d R
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "metrische Stabilität der Raumzeit (m S d R)",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            text = "${String.format("%.4f", bulk.msdrValue)} m S d R",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = QuantumCyan,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Slider(
                        value = bulk.msdrValue.toFloat(),
                        onValueChange = { viewModel.calibrateMsdr(it.toDouble()) },
                        valueRange = 1.1200f..1.1350f,
                        colors = SliderDefaults.colors(
                            thumbColor = QuantumCyan,
                            activeTrackColor = QuantumCyan
                        ),
                        modifier = Modifier.testTag("msdr_slider")
                    )
                }

                // Slider für Thorium-229
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Thorium-229 Kernuhr",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            text = "${String.format("%.3f", bulk.thoriumEnergyEv)} eV",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = ResonanceGreen,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Slider(
                        value = bulk.thoriumEnergyEv.toFloat(),
                        onValueChange = { viewModel.calibrateThorium(it.toDouble()) },
                        valueRange = 8.100f..8.600f,
                        colors = SliderDefaults.colors(
                            thumbColor = ResonanceGreen,
                            activeTrackColor = ResonanceGreen
                        ),
                        modifier = Modifier.testTag("thorium_slider")
                    )
                }

                // Slider für Hurst-Exponent
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Hurst-Exponent (Deterministische Biegewelle)",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            text = "H = ${String.format("%.2f", bulk.hurstExponent)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = BulkPhaseViolet,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Slider(
                        value = bulk.hurstExponent.toFloat(),
                        onValueChange = { viewModel.calibrateHurst(it.toDouble()) },
                        valueRange = 0.50f..0.90f,
                        colors = SliderDefaults.colors(
                            thumbColor = BulkPhaseViolet,
                            activeTrackColor = BulkPhaseViolet
                        ),
                        modifier = Modifier.testTag("hurst_slider")
                    )
                }

                // Primary CTA Button
                Button(
                    onClick = {
                        viewModel.executeFullAudit()
                        viewModel.selectTab(FktTab.CAUSAL_AUDIT)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("goto_audit_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = QuantumCyan,
                        contentColor = CosmicBlack
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Assessment,
                        contentDescription = "Vollständiges FKG V20 Master-Audit öffnen"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "FKG V20 Master-Audit öffnen",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
fun MetricMiniCard(
    title: String,
    value: String,
    unit: String,
    subtitle: String,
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
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                ),
                maxLines = 1
            )
        }
    }
}
