package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.core.local.GameInstance
import com.example.features.packs.ShaderQualityPreset
import com.example.icecore.GraphicsBackend
import com.example.icecore.ModLoader
import com.example.icecore.ModrinthProjectHit
import com.example.icecore.ModrinthProjectType
import com.example.ui.components.IcePanelCard
import com.example.ui.components.IceSectionHeader
import com.example.ui.components.IceSegmentedPillBar
import com.example.ui.components.IceStatusBadge
import com.example.ui.theme.IceAmber
import com.example.ui.theme.IceAmberContainer
import com.example.ui.theme.IceCrimson
import com.example.ui.theme.IceCyan
import com.example.ui.theme.IceDeepBlue
import com.example.ui.theme.IceMint
import com.example.ui.theme.IceOutline
import com.example.ui.theme.IceSurface
import com.example.ui.theme.IceSurfaceElevated
import com.example.ui.theme.IceVoid
import com.example.ui.viewmodel.IceLauncherViewModel
import com.example.ui.viewmodel.UiState

@Composable
fun ModsScreen(
    viewModel: IceLauncherViewModel
) {
    val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val instancesState by viewModel.instances.collectAsStateWithLifecycle()
    val modrinthResults by viewModel.modrinthResults.collectAsStateWithLifecycle()
    val selectedVersionsState by viewModel.selectedProjectVersions.collectAsStateWithLifecycle()
    val installedMods by viewModel.installedMods.collectAsStateWithLifecycle()
    val installedResourcePacks by viewModel.installedResourcePacks.collectAsStateWithLifecycle()
    val installedShaderPacks by viewModel.installedShaderPacks.collectAsStateWithLifecycle()

    val activeId = (profileState as? UiState.Success)?.data?.activeInstanceId
    val instances = (instancesState as? UiState.Success)?.data.orEmpty()
    val activeInstance: GameInstance? = instances.firstOrNull { it.id == activeId } ?: instances.firstOrNull()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        ModrinthProjectType.MOD,
        ModrinthProjectType.MODPACK,
        ModrinthProjectType.RESOURCE_PACK,
        ModrinthProjectType.SHADER
    )
    val activeType = tabs[selectedTab]
    var query by remember { mutableStateOf("") }
    var filterByInstance by remember { mutableStateOf(true) }
    var selectedHit by remember { mutableStateOf<ModrinthProjectHit?>(null) }

    LaunchedEffect(activeInstance?.id) {
        if (activeInstance != null) viewModel.refreshInstanceContents(activeInstance)
    }

    LaunchedEffect(activeType) {
        viewModel.searchModrinth(
            query = query,
            type = activeType,
            mcVersion = if (filterByInstance) activeInstance?.minecraftVersion else null,
            loader = if (filterByInstance && activeInstance != null) ModLoader.fromString(activeInstance.modLoader) else null
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IceVoid)
    ) {
        IceSegmentedPillBar(
            options = tabs.map { it.label },
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it },
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("mods_tab_${activeType.facetValue}")
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                IceSectionHeader(
                    title = "${activeType.label} Manager",
                    subtitle = activeInstance?.let {
                        "Target: ${it.name} (${it.minecraftVersion} ${ModLoader.fromString(it.modLoader).displayName})"
                    } ?: "Create an instance in Library to install content"
                )
            }

            if (activeType == ModrinthProjectType.SHADER && activeInstance != null) {
                item {
                    val backend = GraphicsBackend.fromString(activeInstance.graphicsBackend)
                    IcePanelCard(
                        borderColor = if (backend == GraphicsBackend.GL4ES || backend == GraphicsBackend.VIRGL) IceAmber else IceOutline
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Iris / Shader Quality Preset", style = MaterialTheme.typography.titleSmall)
                            if (backend == GraphicsBackend.GL4ES || backend == GraphicsBackend.VIRGL) {
                                Text(
                                    text = "Warning: ${backend.displayName} has limited shader support. Switch instance to MobileGlues or Zink+Turnip for Iris shaders.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = IceAmber
                                )
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(ShaderQualityPreset.entries) { preset ->
                                    OutlinedButton(
                                        onClick = { viewModel.applyShaderPreset(activeInstance, preset) },
                                        border = BorderStroke(1.dp, IceCyan.copy(alpha = 0.5f))
                                    ) {
                                        Text(preset.displayName)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Local Installed Content Section
            if (activeInstance != null) {
                when (activeType) {
                    ModrinthProjectType.MOD -> if (installedMods.isNotEmpty()) {
                        item {
                            Text("Installed Mods (${installedMods.size})", style = MaterialTheme.typography.titleSmall, color = IceCyan)
                        }
                        items(installedMods, key = { it.absolutePath }) { mod ->
                            IcePanelCard(borderColor = if (mod.isDuplicate) IceAmber else IceOutline) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(mod.displayName, style = MaterialTheme.typography.titleSmall)
                                            if (mod.isDuplicate) {
                                                IceStatusBadge("Duplicate ID", color = IceAmber, containerColor = IceAmberContainer)
                                            }
                                        }
                                        Text("${mod.modId} • v${mod.version}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Switch(
                                        checked = mod.enabled,
                                        onCheckedChange = {
                                            viewModel.packManager.toggleModEnabled(mod)
                                            viewModel.refreshInstanceContents(activeInstance)
                                        }
                                    )
                                    IconButton(onClick = {
                                        viewModel.packManager.deleteFile(mod.absolutePath)
                                        viewModel.refreshInstanceContents(activeInstance)
                                    }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete mod", tint = IceCrimson)
                                    }
                                }
                            }
                        }
                    }
                    ModrinthProjectType.RESOURCE_PACK -> if (installedResourcePacks.isNotEmpty()) {
                        item { Text("Installed Resource Packs (${installedResourcePacks.size})", style = MaterialTheme.typography.titleSmall, color = IceCyan) }
                        items(installedResourcePacks, key = { it.absolutePath }) { pack ->
                            LocalPackRow(
                                title = pack.displayName,
                                subtitle = "#${pack.priorityOrder} • ${pack.description}",
                                enabled = pack.enabled,
                                warning = pack.warning,
                                onToggle = {
                                    viewModel.packManager.togglePackEnabled(pack)
                                    viewModel.refreshInstanceContents(activeInstance)
                                },
                                onDelete = {
                                    viewModel.packManager.deleteFile(pack.absolutePath)
                                    viewModel.refreshInstanceContents(activeInstance)
                                }
                            )
                        }
                    }
                    ModrinthProjectType.SHADER -> if (installedShaderPacks.isNotEmpty()) {
                        item { Text("Installed Shaders (${installedShaderPacks.size})", style = MaterialTheme.typography.titleSmall, color = IceCyan) }
                        items(installedShaderPacks, key = { it.absolutePath }) { pack ->
                            LocalPackRow(
                                title = pack.displayName,
                                subtitle = pack.description,
                                enabled = pack.enabled,
                                warning = pack.warning,
                                onToggle = {
                                    viewModel.packManager.togglePackEnabled(pack)
                                    viewModel.refreshInstanceContents(activeInstance)
                                },
                                onDelete = {
                                    viewModel.packManager.deleteFile(pack.absolutePath)
                                    viewModel.refreshInstanceContents(activeInstance)
                                }
                            )
                        }
                    }
                    ModrinthProjectType.MODPACK -> Unit
                }
            }

            // Modrinth Search Section
            item {
                IcePanelCard {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = query,
                                onValueChange = { query = it },
                                label = { Text("Search Modrinth ${activeType.label}") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("modrinth_search_input")
                            )
                            Button(
                                onClick = {
                                    viewModel.searchModrinth(
                                        query = query,
                                        type = activeType,
                                        mcVersion = if (filterByInstance) activeInstance?.minecraftVersion else null,
                                        loader = if (filterByInstance && activeInstance != null) ModLoader.fromString(activeInstance.modLoader) else null
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = IceCyan, contentColor = IceVoid),
                                modifier = Modifier.height(52.dp).testTag("modrinth_search_button")
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = "Search Modrinth")
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Filter by active instance MC & loader", style = MaterialTheme.typography.bodySmall)
                            Switch(checked = filterByInstance, onCheckedChange = { filterByInstance = it })
                        }
                    }
                }
            }

            when (val res = modrinthResults) {
                UiState.Loading -> item {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = IceCyan)
                    }
                }
                is UiState.Error -> item {
                    Text(res.message, style = MaterialTheme.typography.bodySmall, color = IceCrimson)
                }
                is UiState.Success -> {
                    items(res.data, key = { it.projectId }) { hit ->
                        IcePanelCard {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (hit.iconUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = hit.iconUrl,
                                        contentDescription = hit.title,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(IceSurfaceElevated),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(hit.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("by ${hit.author} • ${hit.downloads} downloads", style = MaterialTheme.typography.labelSmall, color = IceMint)
                                    Text(hit.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                                Button(
                                    onClick = {
                                        selectedHit = hit
                                        viewModel.loadProjectVersions(
                                            projectId = hit.projectId,
                                            mcVersion = if (filterByInstance) activeInstance?.minecraftVersion else null,
                                            loader = if (filterByInstance && activeInstance != null) ModLoader.fromString(activeInstance.modLoader) else null
                                        )
                                    },
                                    enabled = activeInstance != null,
                                    colors = ButtonDefaults.buttonColors(containerColor = IceDeepBlue, contentColor = IceCyan)
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = "Install ${hit.title}", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedHit?.let { hit ->
        AlertDialog(
            onDismissRequest = { selectedHit = null },
            containerColor = IceSurface,
            title = { Text("Install ${hit.title}") },
            text = {
                when (val vers = selectedVersionsState) {
                    UiState.Loading -> Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = IceCyan)
                    }
                    is UiState.Error -> Text(vers.message, color = IceCrimson)
                    is UiState.Success -> {
                        if (vers.data.isEmpty()) {
                            Text("No compatible files matched this instance version/loader.")
                        } else {
                            LazyColumn(
                                modifier = Modifier.heightIn(max = 320.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(vers.data.take(12), key = { it.id }) { ver ->
                                    Surface(
                                        color = IceSurfaceElevated,
                                        shape = MaterialTheme.shapes.medium,
                                        border = BorderStroke(1.dp, IceOutline)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(ver.versionNumber, style = MaterialTheme.typography.titleSmall)
                                                Text(
                                                    text = "${ver.primaryFileName} (${ver.fileSizeBytes / 1024} KB)",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                val reqDeps = ver.dependencies.count { it.dependencyType == "required" }
                                                if (reqDeps > 0) {
                                                    Text(
                                                        text = "$reqDeps required dependency mod(s)",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = IceAmber
                                                    )
                                                }
                                            }
                                            Button(
                                                onClick = {
                                                    if (activeInstance != null) {
                                                        viewModel.installModrinthVersion(activeInstance, activeType, ver)
                                                    }
                                                    selectedHit = null
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = IceCyan, contentColor = IceVoid)
                                            ) {
                                                Text("Get")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedHit = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun LocalPackRow(
    title: String,
    subtitle: String,
    enabled: Boolean,
    warning: String?,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    IcePanelCard(borderColor = if (warning != null) IceAmber else IceOutline) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Switch(checked = enabled, onCheckedChange = { onToggle() })
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete pack", tint = IceCrimson)
                }
            }
            if (!warning.isNullOrBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = IceAmber, modifier = Modifier.size(14.dp))
                    Text(warning, style = MaterialTheme.typography.labelSmall, color = IceAmber)
                }
            }
        }
    }
}
