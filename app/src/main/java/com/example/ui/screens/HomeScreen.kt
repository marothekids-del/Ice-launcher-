package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.local.AccountType
import com.example.core.local.GameInstance
import com.example.core.local.LauncherAccount
import com.example.core.local.UserProfile
import com.example.icecore.GraphicsBackend
import com.example.icecore.IceCoreEngine
import com.example.icecore.ModLoader
import com.example.icecore.PerformanceProfile
import com.example.icecore.ProcessSessionState
import com.example.ui.components.IceGradientPlayButton
import com.example.ui.components.IceMetricTile
import com.example.ui.components.IcePanelCard
import com.example.ui.components.IceSectionHeader
import com.example.ui.components.IceStatusBadge
import com.example.ui.components.ProcessSessionConsoleSheet
import com.example.ui.components.loaderAccentColor
import com.example.ui.theme.IceAmber
import com.example.ui.theme.IceAmberContainer
import com.example.ui.theme.IceCyan
import com.example.ui.theme.IceDeepBlue
import com.example.ui.theme.IceGlowCyan
import com.example.ui.theme.IceMint
import com.example.ui.theme.IceMintContainer
import com.example.ui.theme.IceOutlineSubtle
import com.example.ui.theme.IceSurface
import com.example.ui.theme.IceViolet
import com.example.ui.theme.IceVoid
import com.example.ui.viewmodel.IceLauncherViewModel
import com.example.ui.viewmodel.UiState

@Composable
fun HomeScreen(
    viewModel: IceLauncherViewModel,
    activeAccount: LauncherAccount,
    onOpenLibrary: () -> Unit,
    onOpenAccountsAndSkins: () -> Unit,
    onOpenWorldsAndServers: () -> Unit,
    onOpenFileManager: () -> Unit,
    onOpenDiagnostics: (String?) -> Unit
) {
    val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val instancesState by viewModel.instances.collectAsStateWithLifecycle()
    val hardware by viewModel.hardwareSnapshot.collectAsStateWithLifecycle()
    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
    val downloadProgress by viewModel.downloadProgress.collectAsStateWithLifecycle()
    val mojangVersionsState by viewModel.mojangVersions.collectAsStateWithLifecycle()

    val userProfile: UserProfile? = (profileState as? UiState.Success)?.data
    val instances: List<GameInstance> = (instancesState as? UiState.Success)?.data.orEmpty()
    val activeInstance = remember(instances, userProfile) {
        instances.firstOrNull { it.id == userProfile?.activeInstanceId } ?: instances.firstOrNull()
    }
    val activeProfile = PerformanceProfile.fromString(userProfile?.activePerformanceProfile ?: "BALANCED")
    val localSkinBmp = remember(activeAccount.id) {
        viewModel.skinStorage.loadSkinBitmap("active_local_skin.png")
    }

    LaunchedEffect(activeInstance?.id) {
        if (activeInstance != null) {
            viewModel.refreshInstanceContents(activeInstance)
        }
    }

    val launchPlan = remember(activeInstance, activeProfile, hardware, activeAccount) {
        activeInstance?.let { viewModel.buildPlanFor(it, activeProfile) }
    }

    ProcessSessionConsoleSheet(
        sessionState = sessionState,
        onTerminate = { viewModel.iceCore.terminateActiveProcess() },
        onDismiss = { viewModel.iceCore.resetSession() },
        onOpenDiagnostics = { logs ->
            viewModel.iceCore.resetSession()
            onOpenDiagnostics(logs)
        }
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(IceGlowCyan.copy(alpha = 0.14f), IceVoid),
                    center = Offset(200f, 100f),
                    radius = 880f
                )
            ),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, IceCyan.copy(alpha = 0.5f)),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_ice_cubes_fg),
                            contentDescription = "ICE Launcher Logo",
                            modifier = Modifier.fillMaxSize().padding(5.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                    Column {
                        Text("ICE LAUNCHER", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${IceCoreEngine.ENGINE_NAME} ${IceCoreEngine.ENGINE_VERSION}",
                            style = MaterialTheme.typography.labelSmall,
                            color = IceCyan
                        )
                    }
                }

                val isMs = activeAccount.type == AccountType.MICROSOFT
                Surface(
                    color = IceSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (isMs) IceMint.copy(alpha = 0.45f) else IceOutlineSubtle),
                    modifier = Modifier
                        .clickable(onClick = onOpenAccountsAndSkins)
                        .testTag("home_account_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (localSkinBmp != null) {
                            val img = remember(localSkinBmp) { localSkinBmp.asImageBitmap() }
                            Canvas(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            ) {
                                drawImage(
                                    image = img,
                                    srcOffset = IntOffset(8, 8),
                                    srcSize = IntSize(8, 8),
                                    dstOffset = IntOffset.Zero,
                                    dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                                    filterQuality = FilterQuality.None
                                )
                            }
                        } else {
                            Icon(
                                imageVector = if (isMs) Icons.Rounded.VerifiedUser else Icons.Rounded.Person,
                                contentDescription = "Active Player",
                                tint = if (isMs) IceMint else IceAmber,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(activeAccount.username, style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = if (isMs) "Microsoft" else "Offline",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isMs) IceMint else IceAmber
                            )
                        }
                    }
                }
            }
        }

        // Sleek Hero Launch Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, IceOutlineSubtle, RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_ice_hero_banner_1797183457894),
                    contentDescription = "ICE Launcher Hero Deck",
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(IceVoid.copy(alpha = 0.50f), IceVoid.copy(alpha = 0.96f))
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (activeInstance == null) {
                        Text("Ready to Play", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "Create a Vanilla, Fabric, Forge, NeoForge, Quilt, or OptiFine profile in Library to download and launch Minecraft Java Edition.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        IceGradientPlayButton(
                            text = "Open Instance Library",
                            icon = Icons.Rounded.PlayArrow,
                            onClick = onOpenLibrary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_create_first_instance_button")
                        )
                    } else {
                        val loader = ModLoader.fromString(activeInstance.modLoader)
                        val loaderColor = loaderAccentColor(loader)
                        val effBackend = GraphicsBackend.fromString(
                            launchPlan?.effectiveBackend?.name ?: activeInstance.graphicsBackend
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(36.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(loaderColor)
                                )
                                Column {
                                    Text(
                                        text = activeInstance.name,
                                        style = MaterialTheme.typography.headlineSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "MC ${activeInstance.minecraftVersion} • ${loader.displayName} • Java ${activeInstance.javaVersion}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IceStatusBadge(
                                label = effBackend.displayName.substringBefore(" ("),
                                color = IceMint,
                                containerColor = IceMintContainer
                            )
                        }

                        if (launchPlan != null && launchPlan.preflightBlockers.isNotEmpty()) {
                            Surface(
                                color = IceAmberContainer.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, IceAmber.copy(alpha = 0.45f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Rounded.Warning, contentDescription = null, tint = IceAmber, modifier = Modifier.size(16.dp))
                                        Text("Pre-Flight Setup", style = MaterialTheme.typography.labelLarge, color = IceAmber)
                                    }
                                    launchPlan.preflightBlockers.forEach { blocker ->
                                        Text("• $blocker", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        } else if (launchPlan != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = IceMint, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Ready (${launchPlan.allocatedRamMb}MB heap)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = IceMint
                                )
                            }
                        }

                        val versions = (mojangVersionsState as? UiState.Success)?.data.orEmpty()
                        val matchingManifest = versions.firstOrNull { it.id == activeInstance.minecraftVersion }
                        val locallyInstalled = viewModel.iceCore.versionClient.isVersionInstalledLocally(
                            activeInstance.id,
                            activeInstance.minecraftVersion
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (!locallyInstalled) {
                                OutlinedButton(
                                    onClick = { viewModel.installOrRepairInstance(activeInstance, matchingManifest) },
                                    enabled = downloadProgress == null,
                                    border = BorderStroke(1.dp, IceCyan),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("home_download_client_button")
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Install")
                                }
                            }
                            IceGradientPlayButton(
                                text = if (sessionState is ProcessSessionState.Running) "Running" else "Launch Game",
                                icon = Icons.Rounded.PlayArrow,
                                enabled = sessionState !is ProcessSessionState.Running,
                                onClick = { viewModel.launchInstance(activeInstance, activeProfile) },
                                modifier = Modifier
                                    .weight(1.3f)
                                    .testTag("launch_game_button")
                            )
                        }
                    }
                }
            }
        }

        // Quick Instance Switcher Strip
        if (instances.size > 1) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(instances, key = { it.id }) { inst ->
                        val selected = inst.id == activeInstance?.id
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.selectActiveInstance(inst) },
                            label = { Text("${inst.name} (${inst.minecraftVersion})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = IceDeepBlue,
                                selectedLabelColor = IceCyan
                            )
                        )
                    }
                }
            }
        }

        if (downloadProgress != null) {
            item {
                val dp = downloadProgress!!
                IcePanelCard(borderColor = IceCyan) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(dp.stage, style = MaterialTheme.typography.titleSmall, color = IceCyan)
                            Text("${dp.completedItems}/${dp.totalItems}", style = MaterialTheme.typography.labelMedium)
                        }
                        LinearProgressIndicator(
                            progress = { dp.fraction },
                            modifier = Modifier.fillMaxWidth(),
                            color = IceCyan
                        )
                        Text(
                            text = dp.currentFile,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Performance Profile Strip
        item {
            IceSectionHeader(
                title = "Performance Profile",
                subtitle = activeProfile.description
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PerformanceProfile.entries) { profile ->
                    val selected = profile == activeProfile
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.updateGlobalPerformanceProfile(profile) },
                        label = { Text(profile.displayName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IceDeepBlue,
                            selectedLabelColor = IceCyan
                        ),
                        modifier = Modifier.testTag("perf_profile_${profile.name.lowercase()}")
                    )
                }
            }
        }

        // Hardware Telemetry Bento Grid
        item {
            IceSectionHeader(
                title = "Device Telemetry",
                subtitle = "${hardware.deviceModel} • ${hardware.gpuRenderer}"
            )
            Spacer(Modifier.height(8.dp))
            val usedFraction = if (hardware.totalRamMb > 0) {
                1f - (hardware.availableRamMb.toFloat() / hardware.totalRamMb.toFloat())
            } else 0.5f
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IceMetricTile(
                        icon = Icons.Rounded.Memory,
                        label = "Free / Total RAM",
                        value = "${hardware.availableRamMb} / ${hardware.totalRamMb} MB",
                        accent = IceCyan,
                        progress = usedFraction,
                        modifier = Modifier.weight(1f)
                    )
                    IceMetricTile(
                        icon = Icons.Rounded.Speed,
                        label = "Launcher RAM",
                        value = "${hardware.launcherProcessRamMb} MB",
                        accent = IceMint,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IceMetricTile(
                        icon = Icons.Rounded.Thermostat,
                        label = "Thermal",
                        value = hardware.thermalStatusLabel,
                        accent = if (hardware.thermalThrottling) IceAmber else IceMint,
                        modifier = Modifier.weight(1f)
                    )
                    IceMetricTile(
                        icon = Icons.Rounded.Dns,
                        label = "Graphics API",
                        value = "GLES ${hardware.glesMajorMinor.first}.${hardware.glesMajorMinor.second} • ${if (hardware.vulkanSupported) "Vulkan" else "No VK"}",
                        accent = IceViolet,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Launcher Studios Bento Grid (Zero AI references)
        item {
            IceSectionHeader(title = "Launcher Studios")
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickStudioBentoCard(
                        icon = Icons.Rounded.Face,
                        title = "Accounts & Skins",
                        subtitle = "Offline & Microsoft, 64x64 Editor, Capes",
                        accent = IceCyan,
                        testTag = "quick_accounts_skins",
                        onClick = onOpenAccountsAndSkins,
                        modifier = Modifier.weight(1f)
                    )
                    QuickStudioBentoCard(
                        icon = Icons.Rounded.Public,
                        title = "Worlds & Servers",
                        subtitle = "Backups, ZIP Export & Live SLP Ping",
                        accent = IceMint,
                        testTag = "quick_worlds_servers",
                        onClick = onOpenWorldsAndServers,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickStudioBentoCard(
                        icon = Icons.Rounded.FolderOpen,
                        title = "File Manager",
                        subtitle = "Scoped instance explorer & ZIP tools",
                        accent = IceAmber,
                        testTag = "quick_file_manager",
                        onClick = onOpenFileManager,
                        modifier = Modifier.weight(1f)
                    )
                    QuickStudioBentoCard(
                        icon = Icons.Rounded.BugReport,
                        title = "Crash & Telemetry",
                        subtitle = "Crash Log Analyzer & Hardware Probe",
                        accent = IceViolet,
                        testTag = "quick_diagnostics",
                        onClick = { onOpenDiagnostics(null) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickStudioBentoCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = IceSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, IceOutlineSubtle),
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
            }
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
