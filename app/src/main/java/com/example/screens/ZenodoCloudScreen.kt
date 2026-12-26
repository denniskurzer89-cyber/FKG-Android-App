package com.example.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CosmicBlack
import com.example.ui.theme.FleroviumAmber
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.ResonanceGreen

data class ZenodoRelease(
    val title: String,
    val date: String,
    val scope: String,
    val doi: String,
    val description: String,
    val badge: String
)

@Composable
fun ZenodoCloudScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val releases = listOf(
        ZenodoRelease(
            title = "V19 Gesamtwerk",
            date = "09.12.2026",
            scope = "828 Werke • 1,17 GB • Order 633",
            doi = "https://doi.org/10.5281/zenodo.25027571",
            description = "Vollständiges FKG Master-Archiv inklusive der Governance Order 633 und der 1,135 Mrd. Cobaya-MCMC-Inferenz-Ziehungen.",
            badge = "MASTER V19"
        ),
        ZenodoRelease(
            title = "V18 Referenz-Gesamtwerk",
            date = "28.10.2026",
            scope = "497 Werke • 800 Seiten",
            doi = "https://doi.org/10.5281/zenodo.23737090",
            description = "Kanonische Gesamtdarstellung der Fraktalen Kausalen Geometrie mit vollständigem mathematischen Beweisapparat.",
            badge = "REFERENZ V18"
        ),
        ZenodoRelease(
            title = "V19 Kurzer-Modell",
            date = "31.10.2026",
            scope = "10-fach Reallabor",
            doi = "https://doi.org/10.5281/zenodo.23828017",
            description = "Reallabor-Master-Validierung der 10 tellurischen und geodynamischen Stationen inklusive Sektor 37434 Gieboldehausen.",
            badge = "REALLABOR"
        ),
        ZenodoRelease(
            title = "V17 Gesamtwerk",
            date = "Frühjahr 2026",
            scope = "310 Werke",
            doi = "https://doi.org/10.5281/zenodo.22866917",
            description = "Fundament der viskoelastischen 3D-Bran-Mechanik und erste E R Y Q Tensor-Herleitung.",
            badge = "BASIS V17"
        ),
        ZenodoRelease(
            title = "Universum-Nennzeit Register v2.1",
            date = "26.12.2026",
            scope = "Order-633 Norm • E_p 0,127111 % • 1/(2π)",
            doi = "https://doi.org/10.5281/zenodo.23043631",
            description = "Bereinigte Norm v2.1, verknüpft mit Master-Release 10.5281/zenodo.25027571. Fixiert Th-229 auf 8,289000 eV vs. 8,355733(2) eV (196,000 K), ORA-80/20-Bilanz und strikte Ebenentrennung (Nuklear E_p vs. Tellurik FL-Sek).",
            badge = "ORDER 633 v2.1"
        ),
        ZenodoRelease(
            title = "Konzept-Stamm-DOI",
            date = "Fortlaufend",
            scope = "Kanonische Stamm-Referenz",
            doi = "https://doi.org/10.5281/zenodo.22135920",
            description = "Stamm-DOI zur Zitation der Fraktalen Kausalen Theorie und Geometrie in wissenschaftlichen Veröffentlichungen.",
            badge = "STAMM-DOI"
        )
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Kopfzeile
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("zenodo_header_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "ZENTRALE ZENODO-DOIS & CLOUD-ARCHIV",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = QuantumCyan,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Text(
                        text = "Offizielle Veröffentlichungen & Open-Science",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Text(
                        text = "Alle Referenz-Links verweisen auf die unumstößlichen, kryptographisch gesicherten Zenodo-Dossiers von Dennis Kurzer.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }
        }

        // Google Drive Master Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("drive_master_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = androidx.compose.foundation.BorderStroke(1.dp, ResonanceGreen.copy(alpha = 0.5f))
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
                            Icon(imageVector = Icons.Default.Folder, contentDescription = "Google Drive", tint = ResonanceGreen, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("GOOGLE DRIVE MASTER", fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = ResonanceGreen.copy(alpha = 0.15f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ResonanceGreen)
                        ) {
                            Text(
                                text = "31 ORDNER",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = ResonanceGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }

                    Text(
                        text = "2.496 verifizierte Rohdaten-Dateien, Spektrogramme, Bohrkerndaten und MCMC-Ketten bestätigt.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface)
                    )

                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://drive.google.com/drive/folders/1A_FKG_V20_Master_Archive_37434"))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = ResonanceGreen, contentColor = CosmicBlack),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Cloud, contentDescription = "Drive öffnen", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Google Drive Master-Verzeichnis öffnen", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // Release Items
        items(releases) { release ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("zenodo_card_${release.badge}"),
                shape = RoundedCornerShape(14.dp),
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
                        Text(
                            text = release.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = QuantumCyan.copy(alpha = 0.15f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, QuantumCyan.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = release.badge,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = QuantumCyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Text(
                        text = "${release.date} • ${release.scope}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = FleroviumAmber
                        )
                    )

                    Text(
                        text = release.description,
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(release.doi))
                                context.startActivity(intent)
                            },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(40.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = QuantumCyan, contentColor = CosmicBlack),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.OpenInBrowser, contentDescription = "DOI öffnen", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Zenodo öffnen", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(release.doi))
                                Toast.makeText(context, "DOI kopiert: ${release.doi}", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "DOI kopieren", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("DOI kopieren", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
