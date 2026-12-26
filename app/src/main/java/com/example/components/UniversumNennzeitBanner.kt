package com.example.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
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

@Composable
fun UniversumNennzeitBanner(
    snapshot: NennzeitSnapshot,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(0.dp, 0.dp, 16.dp, 16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        CosmicBlack,
                        BulkPlenumDark
                    )
                )
            )
            .border(
                1.dp,
                Brush.horizontalGradient(
                    listOf(QuantumCyan.copy(alpha = 0.5f), MetricBorder, ResonanceGreen.copy(alpha = 0.5f))
                ),
                RoundedCornerShape(0.dp, 0.dp, 16.dp, 16.dp)
            )
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("universum_nennzeit_banner")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Zeile 1: Live T_Nenn, Drift und Jahr Null
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(ResonanceGreen, CircleShape)
                    )

                    Text(
                        text = "T_Nenn: ${snapshot.nennTimeString}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = QuantumCyan,
                            fontSize = 13.sp
                        )
                    )

                    Text(
                        text = "•",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )

                    Text(
                        text = snapshot.driftFormatted,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = ResonanceGreen,
                            fontSize = 12.sp
                        )
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = FleroviumAmber.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, FleroviumAmber.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "Jahr Null: ${snapshot.nennDateString}",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = FleroviumAmber,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    )
                }
            }

            // Zeile 2: Physikalische Erklärung des voreilenden Drifts
            Text(
                text = "Gravitative Auflast erzeugt voreilenden Drift | Arretiert am Bulk-Herzschlag (7,50 Hz / 7,83 Hz)",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.5.sp
                ),
                maxLines = 1
            )

            // Zeile 3: Metrologie-Siegel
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
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = "DEEP LOCK GIEBOLDEHAUSEN SEKTOR 37434 • YEAR_ZERO_SEALED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = ResonanceGreen,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    )
                }

                Text(
                    text = "Δν = 0,33 Hz",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = QuantumCyan,
                        fontSize = 9.5.sp
                    )
                )
            }
        }
    }
}
