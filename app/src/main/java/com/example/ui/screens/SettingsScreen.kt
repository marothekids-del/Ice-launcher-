package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.local.AccountType
import com.example.icecore.GraphicsBackend
import com.example.icecore.IceCoreEngine
import com.example.icecore.PerformanceProfile
import com.example.ui.components.IcePanelCard
import com.example.ui.components.IceSectionHeader
import com.example.ui.components.IceStatusBadge
import com.example.ui.theme.IceAmber
import com.example.ui.theme.IceAmberContainer
import com.example.ui.theme.IceCrimson
import com.example.ui.theme.IceCrimsonContainer
import com.example.ui.theme.IceCyan
import com.example.ui.theme.IceFrostBorder
import com.example.ui.theme.IceMint
import com.example.ui.theme.IceMintContainer
import com.example.ui.theme.IceOutline
import com.example.ui.theme.IceVoid
import com.example.ui.viewmodel.IceLauncherViewModel
import com.example.ui.viewmodel.UiState

@Composable
fun SettingsScreen(
    viewModel: IceLauncherViewModel
) {
    val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val activeAccount by viewModel.activeAccount.collectAsStateWithLifecycle()
    val runtimes by viewModel.javaRuntimes.collectAsStateWithLifecycle()
    val hardware by viewModel.hardwareSnapshot.collectAsStateWithLifecycle()

    val userProfile = (profileState as? UiState.Success)?.data
    val globalBackend = GraphicsBackend.fromString(userProfile?.preferredGraphicsBackend ?: "AUTO")
    val globalProfile = PerformanceProfile.fromString(userProfile?.activePerformanceProfile ?: "BALANCED")

    var pendingRuntimeMajor by remember { mutableIntStateOf(21) }
    val runtimeZipPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.importJavaRuntime(pendingRuntimeMajor, uri)
        }
    }

    val memPlan = remember(hardware, globalProfile) {
        viewModel.iceCore.memoryAdvisor.calculatePlan(hardware, globalProfile)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(IceVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            IceSectionHeader(
                title = "Java Runtime Manager",
                subtitle = "OpenJDK 8 / 17 / 21 / 25 for ${hardware.primaryAbi}"
            )
        }

        items(runtimes, key = { it.majorVersion }) { rt ->
            IcePanelCard(borderColor = if (rt.integrityVerified) IceMint.copy(alpha = 0.5f) else IceOutline) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Java ${rt.majorVersion}", style = MaterialTheme.typography.titleMedium)
                            IceStatusBadge(
                                label = when {
                                    rt.integrityVerified -> "Verified"
                                    rt.installed -> "Incomplete"
                                    else -> "Missing"
                                },
                                color = when {
                                    rt.integrityVerified -> IceMint
                                    rt.installed -> IceAmber
                                    else -> IceCrimson
                                },
                                containerColor = when {
                                    rt.integrityVerified -> IceMintContainer
                                    rt.installed -> IceAmberContainer
                                    else -> IceCrimsonContainer
                                }
                            )
                        }
                        Text(rt.label, style = MaterialTheme.typography.bodySmall)
                        Text(rt.sourceNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OutlinedButton(
                        onClick = {
                            pendingRuntimeMajor = rt.majorVersion
                            runtimeZipPicker.launch(arrayOf("application/zip", "*/*"))
                        },
                        border = BorderStroke(1.dp, IceCyan),
                        modifier = Modifier.testTag("import_java_${rt.majorVersion}_button")
                    ) {
                        Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Import")
                    }
                    if (rt.installed) {
                        IconButton(onClick = { viewModel.removeJavaRuntime(rt.majorVersion) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Remove Java ${rt.majorVersion}", tint = IceCrimson)
                        }
                    }
                }
            }
        }

        item {
            IceSectionHeader(
                title = "Default Graphics & Performance",
                subtitle = "Applied to new instances and Smart Select routing"
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(GraphicsBackend.entries) { b ->
                    FilterChip(
                        selected = globalBackend == b,
                        onClick = { viewModel.updateGlobalGraphicsBackend(b) },
                        label = { Text(b.displayName.substringBefore(" (")) }
                    )
                }
            }
        }

        item {
            IcePanelCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Memory, contentDescription = null, tint = IceCyan)
                        Text("Memory & Storage Budget", style = MaterialTheme.typography.titleSmall)
                    }
                    Text(
                        text = "Recommended Heap: ${memPlan.recommendedHeapMb}MB • Max Safe: ${memPlan.maxSafeHeapMb}MB • OS Headroom: ${memPlan.osHeadroomMb}MB",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "App Storage Free: ${hardware.freeStorageMb / 1024} GB / ${hardware.totalStorageMb / 1024} GB",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Flags: ${memPlan.recommendedJvmArgs}",
                        style = MaterialTheme.typography.labelSmall,
                        color = IceMint
                    )
                }
            }
        }

        item {
            val isMs = activeAccount?.type == AccountType.MICROSOFT
            IcePanelCard(borderColor = if (isMs) IceMint.copy(alpha = 0.5f) else IceFrostBorder.copy(alpha = 0.55f)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = if (isMs) Icons.Rounded.VerifiedUser else Icons.Rounded.Person,
                                contentDescription = null,
                                tint = if (isMs) IceMint else IceCyan
                            )
                            Text("Active Player Session", style = MaterialTheme.typography.titleSmall)
                        }
                        if (activeAccount != null) {
                            IceStatusBadge(
                                label = activeAccount!!.type.label,
                                color = if (isMs) IceMint else IceAmber,
                                containerColor = if (isMs) IceMintContainer else IceAmberContainer
                            )
                        }
                    }
                    Text(
                        text = "${activeAccount?.username ?: userProfile?.displayName ?: "Player"} • UUID ${activeAccount?.uuid ?: "N/A"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { viewModel.signOutToAccountGate() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = IceCrimsonContainer,
                            contentColor = IceCrimson
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Switch / Sign Out Account")
                    }
                }
            }
        }

        item {
            IcePanelCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Engine & Open-Source Attributions", style = MaterialTheme.typography.titleSmall, color = IceCyan)
                    Text(
                        text = "${IceCoreEngine.ENGINE_NAME} ${IceCoreEngine.ENGINE_VERSION} incorporates architectural research and attribution for MojoLauncher, Fold Craft Launcher, PojavLauncher, Amethyst-Android, HMCL, ZalithLauncher2, MobileGlues (LGPL-2.1), GL4ES (MIT), Mesa/Zink (MIT), ANGLE (BSD-3-Clause), and VirGL (MIT).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "See ICE_THIRD_PARTY_LICENSES.md & ICE_OPEN_SOURCE_ATTRIBUTIONS.md in the project documentation.",
                        style = MaterialTheme.typography.labelSmall,
                        color = IceCyan.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}
