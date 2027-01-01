package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.components.UniversumNennzeitBanner
import com.example.screens.CausalAuditScreen
import com.example.screens.DashboardScreen
import com.example.screens.EryqCalculatorScreen
import com.example.screens.KfemLiveScreen
import com.example.screens.McmcInferenceScreen
import com.example.screens.OntologyScreen
import com.example.screens.OraRegisterScreen
import com.example.screens.SubstackRoadmapScreen
import com.example.screens.ZenodoCloudScreen
import com.example.ui.FktTab
import com.example.ui.FktViewModel
import com.example.ui.theme.CosmicBlack
import com.example.ui.theme.FleroviumAmber
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.ResonanceGreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                FktAppRoot()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FktAppRoot(
    viewModel: FktViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(state.userNotification) {
        state.userNotification?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.dismissNotification()
        }
    }

    // Handle back button on sub-screens to return to the Dashboard
    if (state.currentTab != FktTab.DASHBOARD) {
        BackHandler {
            viewModel.selectTab(FktTab.DASHBOARD)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = when (state.currentTab) {
                                FktTab.DASHBOARD -> "FKG V20 REALLABOR"
                                FktTab.KFEM_LIVE -> "K-FEM S² WELTKARTE"
                                FktTab.REGISTER -> "ORA MASTER-REGISTER"
                                FktTab.ERYQ_CALCULATOR -> "E R Y Q RECHNER"
                                FktTab.ZENODO_CLOUD -> "ZENODO & CLOUD"
                                FktTab.SUBSTACK_ROADMAP -> "SUBSTACK & ROADMAP"
                                FktTab.CAUSAL_AUDIT -> "FKG MASTER-AUDIT"
                                FktTab.ONTOLOGY -> "AXIOMATIK & ONTOLOGIE"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                if (state.currentTab == FktTab.CAUSAL_AUDIT) {
                                    viewModel.selectTab(FktTab.DASHBOARD)
                                } else {
                                    viewModel.selectTab(FktTab.CAUSAL_AUDIT)
                                }
                            },
                            modifier = Modifier.testTag("appbar_audit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = "Master-Audit",
                                tint = if (state.currentTab == FktTab.CAUSAL_AUDIT) ResonanceGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                if (state.currentTab == FktTab.SUBSTACK_ROADMAP) {
                                    viewModel.selectTab(FktTab.DASHBOARD)
                                } else {
                                    viewModel.selectTab(FktTab.SUBSTACK_ROADMAP)
                                }
                            },
                            modifier = Modifier.testTag("appbar_roadmap_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Article,
                                contentDescription = "Substack & Roadmap",
                                tint = if (state.currentTab == FktTab.SUBSTACK_ROADMAP) FleroviumAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                if (state.currentTab == FktTab.ONTOLOGY) {
                                    viewModel.selectTab(FktTab.DASHBOARD)
                                } else {
                                    viewModel.selectTab(FktTab.ONTOLOGY)
                                }
                            },
                            modifier = Modifier.testTag("appbar_ontology_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = "Axiomatik & Ontologie",
                                tint = if (state.currentTab == FktTab.ONTOLOGY) QuantumCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        IconButton(
                            onClick = { viewModel.resetToNominalAxiomatics() },
                            modifier = Modifier.testTag("appbar_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = "Auf Nominalwerte kalibrieren",
                                tint = QuantumCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = CosmicBlack
                    )
                )

                // Persistentes Universum-Nennzeit Dual-Clock Banner (Order 633 v2.1)
                UniversumNennzeitBanner(
                    snapshot = state.nennzeitSnapshot,
                    onToggleScalingMode = { viewModel.toggleScalingMode() }
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = CosmicBlack,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("bottom_navigation_bar")
            ) {
                NavigationBarItem(
                    selected = state.currentTab == FktTab.DASHBOARD,
                    onClick = { viewModel.selectTab(FktTab.DASHBOARD) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Dashboard,
                            contentDescription = "Reallabor",
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Reallabor",
                            fontSize = 11.sp,
                            fontWeight = if (state.currentTab == FktTab.DASHBOARD) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CosmicBlack,
                        selectedTextColor = QuantumCyan,
                        indicatorColor = QuantumCyan,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("nav_dashboard")
                )

                NavigationBarItem(
                    selected = state.currentTab == FktTab.KFEM_LIVE,
                    onClick = { viewModel.selectTab(FktTab.KFEM_LIVE) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Public,
                            contentDescription = "K-FEM Weltkarte",
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "K-FEM",
                            fontSize = 11.sp,
                            fontWeight = if (state.currentTab == FktTab.KFEM_LIVE) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CosmicBlack,
                        selectedTextColor = QuantumCyan,
                        indicatorColor = QuantumCyan,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("nav_kfem_live")
                )

                NavigationBarItem(
                    selected = state.currentTab == FktTab.REGISTER,
                    onClick = { viewModel.selectTab(FktTab.REGISTER) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = "ORA Register",
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Register",
                            fontSize = 11.sp,
                            fontWeight = if (state.currentTab == FktTab.REGISTER) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CosmicBlack,
                        selectedTextColor = ResonanceGreen,
                        indicatorColor = ResonanceGreen,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("nav_register")
                )

                NavigationBarItem(
                    selected = state.currentTab == FktTab.ERYQ_CALCULATOR,
                    onClick = { viewModel.selectTab(FktTab.ERYQ_CALCULATOR) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Calculate,
                            contentDescription = "E R Y Q Rechner",
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "E R Y Q",
                            fontSize = 11.sp,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = if (state.currentTab == FktTab.ERYQ_CALCULATOR) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CosmicBlack,
                        selectedTextColor = QuantumCyan,
                        indicatorColor = QuantumCyan,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("nav_eryq")
                )

                NavigationBarItem(
                    selected = state.currentTab == FktTab.ZENODO_CLOUD,
                    onClick = { viewModel.selectTab(FktTab.ZENODO_CLOUD) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.CloudDownload,
                            contentDescription = "Zenodo & Cloud",
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Zenodo",
                            fontSize = 11.sp,
                            fontWeight = if (state.currentTab == FktTab.ZENODO_CLOUD) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CosmicBlack,
                        selectedTextColor = FleroviumAmber,
                        indicatorColor = FleroviumAmber,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("nav_zenodo")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(CosmicBlack),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 750.dp)
            ) {
                AnimatedContent(
                    targetState = state.currentTab,
                    transitionSpec = {
                        fadeIn(animationSpec = androidx.compose.animation.core.tween(180)) togetherWith
                                fadeOut(animationSpec = androidx.compose.animation.core.tween(120))
                    },
                    label = "TabContentAnimation"
                ) { targetTab ->
                    when (targetTab) {
                        FktTab.DASHBOARD -> DashboardScreen(state = state, viewModel = viewModel)
                        FktTab.KFEM_LIVE -> KfemLiveScreen(state = state, viewModel = viewModel)
                        FktTab.REGISTER -> OraRegisterScreen(state = state, viewModel = viewModel)
                        FktTab.ERYQ_CALCULATOR -> EryqCalculatorScreen(state = state, viewModel = viewModel)
                        FktTab.ZENODO_CLOUD -> ZenodoCloudScreen()
                        FktTab.SUBSTACK_ROADMAP -> SubstackRoadmapScreen()
                        FktTab.CAUSAL_AUDIT -> CausalAuditScreen(state = state, viewModel = viewModel)
                        FktTab.ONTOLOGY -> OntologyScreen(state = state, viewModel = viewModel)
                    }
                }
            }
        }
    }
}
