package com.example.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.NennzeitSnapshot
import com.example.ui.theme.BulkPlenumDark
import com.example.ui.theme.CosmicBlack
import com.example.ui.theme.FleroviumAmber
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MetricBorder
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.ResonanceGreen
import com.example.untlcwidget.ScalingMode

@Composable
fun UniversumNennzeitBanner(
    snapshot: NennzeitSnapshot,
    onToggleScalingMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isNuclear = snapshot.scalingMode == ScalingMode.NUCLEAR_EP
    val modeColor = if (isNuclear) ResonanceGreen else FleroviumAmber
    val modeLabel = if (isNuclear) "Nuklear E_p" else "Tellurik FL-Sek (7,830000 Hz Soll)"
    val modeRateText = if (isNuclear) "0,127111 %" else "0,957854"

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(0.dp, 0.dp, 16.dp, 16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(CosmicBlack, BulkPlenumDark)
                )
            )
            .border(
                1.dp,
                Brush.horizontalGradient(
                    listOf(QuantumCyan.copy(alpha = 0.5f), MetricBorder, modeColor.copy(alpha = 0.5f))
                ),
                RoundedCornerShape(0.dp, 0.dp, 16.dp, 16.dp)
            )
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("universum_nennzeit_banner")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Zeile 1: Dual-Clock (T_Nenn & parallele Systemzeit MEZ/MESZ)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(modeColor, CircleShape)
                    )
                    Text(
                        text = snapshot.universumsJahrNullFull,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = QuantumCyan,
                            fontSize = 12.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = CosmicBlack.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, MetricBorder)
                ) {
                    Text(
                        text = snapshot.utcMezString,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 9.5.sp
                        )
                    )
                }
            }

            // Zeile 2: Kompensierte Drift + interaktiver Ebenentrennung-Umschalter (48dp Touch-Target)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Drift ($modeLabel $modeRateText): ${snapshot.driftFormatted}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = FleroviumAmber,
                            fontSize = 10.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Wechsel → ${snapshot.nextDayLabel} (${snapshot.nextDayTargetMez}) • ${snapshot.countdownFormatted}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 9.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    onClick = onToggleScalingMode,
                    shape = RoundedCornerShape(8.dp),
                    color = modeColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, modeColor.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .padding(start = 8.dp)
                        .testTag("toggle_scaling_mode_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = "Skalierungsebene umschalten",
                            tint = modeColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isNuclear) "E_p" else "FL-Sek",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = modeColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }

            // Zeile 3: Fortschrittsbalken für Tageswechsel & Bony-Puls (26,000000 s, Q_phase = 195)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Tag ${snapshot.dayProgressPct}%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = ResonanceGreen,
                            fontSize = 8.5.sp
                        )
                    )
                    LinearProgressIndicator(
                        progress = { snapshot.dayProgressPct / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = ResonanceGreen,
                        trackColor = MetricBorder
                    )
                }

                Column(modifier = Modifier.weight(1.3f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Bony-Puls: Zyklus ${snapshot.bulkCycleIndex} / 195 (7,500000 Hz)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = QuantumCyan,
                            fontSize = 8.5.sp
                        ),
                        maxLines = 1
                    )
                    LinearProgressIndicator(
                        progress = { snapshot.bonyProgressPct / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = QuantumCyan,
                        trackColor = MetricBorder
                    )
                }
            }

            // Zeile 4: Metrologie-Siegel
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Metrologie-Siegel",
                        tint = ResonanceGreen,
                        modifier = Modifier.size(10.dp)
                    )
                    Text(
                        text = "ORDER 633 v2.1 • SEKTOR 37434 • YEAR_ZERO_SEALED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = ResonanceGreen,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp
                        )
                    )
                }

                Text(
                    text = "Sync 0,330000 Hz",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = QuantumCyan,
                        fontSize = 9.sp
                    )
                )
            }
        }
    }
}
