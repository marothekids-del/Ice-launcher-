package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.local.GameInstance
import com.example.icecore.GraphicsBackend
import com.example.icecore.GraphicsProfile
import com.example.icecore.MinecraftVersionEntry
import com.example.icecore.ModLoader
import com.example.icecore.PerformanceProfile
import com.example.ui.components.IcePanelCard
import com.example.ui.components.IceSectionHeader
import com.example.ui.components.IceStatusBadge
import com.example.ui.components.loaderAccentColor
import com.example.ui.theme.IceAmber
import com.example.ui.theme.IceAmberContainer
import com.example.ui.theme.IceCrimson
import com.example.ui.theme.IceCyan
import com.example.ui.theme.IceDeepBlue
import com.example.ui.theme.IceMint
import com.example.ui.theme.IceMintContainer
import com.example.ui.theme.IceOutline
import com.example.ui.theme.IceOutlineSubtle
import com.example.ui.theme.IceSurface
import com.example.ui.theme.IceSurfaceElevated
import com.example.ui.theme.IceVoid
import com.example.ui.viewmodel.IceLauncherViewModel
import com.example.ui.viewmodel.UiState
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class VersionFilterType(val label: String) {
    ALL("All"),
    RELEASE("Releases"),
    SNAPSHOT("Snapshots"),
    HISTORICAL("Beta / Alpha")
}

@Composable
fun LibraryScreen(
    viewModel: IceLauncherViewModel
) {
    val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val instancesState by viewModel.instances.collectAsStateWithLifecycle()
    val mojangVersionsState by viewModel.mojangVersions.collectAsStateWithLifecycle()
    val downloadProgress by viewModel.downloadProgress.collectAsStateWithLifecycle()
    val hardware by viewModel.hardwareSnapshot.collectAsStateWithLifecycle()

    val activeInstanceId = (profileState as? UiState.Success)?.data?.activeInstanceId
    val instances = (instancesState as? UiState.Success)?.data.orEmpty()
    val versions = (mojangVersionsState as? UiState.Success)?.data.orEmpty()

    var editingInstance by remember { mutableStateOf<GameInstance?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<GameInstance?>(null) }

    val mrpackPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) viewModel.importMrpackUri(uri)
    }

    Scaffold(
        containerColor = IceVoid,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingInstance = null
                    showCreateDialog = true
                },
                containerColor = IceCyan,
                contentColor = IceVoid,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("create_instance_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Create new instance")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                IceSectionHeader(
                    title = "Instance Library",
                    subtitle = "Isolated Minecraft profiles • ${versions.size} versions indexed",
                    trailing = {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(onClick = { viewModel.loadMojangVersions(includeSnapshots = true, includeHistorical = true) }) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh Mojang versions", tint = IceCyan)
                            }
                            OutlinedButton(
                                onClick = { mrpackPicker.launch(arrayOf("application/zip", "application/x-modrinth-modpack+zip", "*/*")) },
                                border = BorderStroke(1.dp, IceCyan.copy(alpha = 0.65f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("import_mrpack_button")
                            ) {
                                Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(".mrpack")
                            }
                        }
                    }
                )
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

            if (mojangVersionsState is UiState.Error) {
                item {
                    IcePanelCard(borderColor = IceAmber.copy(alpha = 0.5f)) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Version list offline: ${(mojangVersionsState as UiState.Error).message}",
                                style = MaterialTheme.typography.bodySmall,
                                color = IceAmber,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { viewModel.loadMojangVersions(true, true) }) {
                                Text("Retry")
                            }
                        }
                    }
                }
            }

            if (instancesState is UiState.Loading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = IceCyan)
                    }
                }
            } else if (instances.isEmpty()) {
                item {
                    IcePanelCard(borderColor = IceOutline) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("No instances yet", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Tap + to create a Vanilla, Fabric, Forge, NeoForge, Quilt, or OptiFine instance, or import a .mrpack modpack.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(instances, key = { it.id }) { inst ->
                    val isActive = inst.id == activeInstanceId
                    val isLocallyInstalled = viewModel.iceCore.versionClient.isVersionInstalledLocally(
                        inst.id,
                        inst.minecraftVersion
                    )
                    val manifestEntry = versions.firstOrNull { it.id == inst.minecraftVersion }
                    val loader = ModLoader.fromString(inst.modLoader)
                    val loaderAccent = loaderAccentColor(loader)

                    IcePanelCard(
                        borderColor = if (isActive) IceCyan else IceOutlineSubtle,
                        modifier = Modifier
                            .clickable { viewModel.selectActiveInstance(inst) }
                            .testTag("instance_card_${inst.id}")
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(4.dp)
                                            .height(34.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(loaderAccent)
                                    )
                                    Column {
                                        Text(inst.name, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = "MC ${inst.minecraftVersion} • ${loader.displayName}${if (inst.loaderVersion.isNotBlank()) " ${inst.loaderVersion}" else ""}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IceStatusBadge(
                                    label = if (isActive) "Active" else if (isLocallyInstalled) "Ready" else "Not Downloaded",
                                    color = if (isActive) IceCyan else if (isLocallyInstalled) IceMint else IceAmber,
                                    containerColor = if (isActive) IceDeepBlue else if (isLocallyInstalled) IceMintContainer else IceAmberContainer
                                )
                            }

                            Text(
                                text = "Java ${inst.javaVersion} • ${GraphicsBackend.fromString(inst.graphicsBackend).displayName.substringBefore(" (")} • ${inst.allocatedRamMb}MB RAM",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.installOrRepairInstance(inst, manifestEntry) },
                                    enabled = downloadProgress == null,
                                    border = BorderStroke(1.dp, IceCyan.copy(alpha = 0.6f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("install_instance_${inst.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isLocallyInstalled) Icons.Rounded.Refresh else Icons.Rounded.Download,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isLocallyInstalled) "Verify Files" else "Download MC")
                                }
                                Row {
                                    IconButton(onClick = {
                                        editingInstance = inst
                                        showCreateDialog = true
                                    }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit instance", tint = IceCyan)
                                    }
                                    IconButton(onClick = { viewModel.duplicateInstance(inst) }) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate instance", tint = IceMint)
                                    }
                                    IconButton(onClick = { pendingDelete = inst }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete instance", tint = IceCrimson)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        InstanceEditorDialog(
            initial = editingInstance,
            versions = versions,
            maxSafeRamMb = viewModel.iceCore.memoryAdvisor.calculatePlan(hardware, PerformanceProfile.BALANCED).maxSafeHeapMb,
            onFetchFabricLoader = { mcVer -> viewModel.iceCore.modrinthClient.fetchLatestFabricLoaderVersion(mcVer) },
            suggestedOptiFine = { mcVer -> viewModel.iceCore.modrinthClient.suggestedOptiFineVersion(mcVer) },
            requiredJavaForMc = { mcVer -> viewModel.iceCore.javaRuntimeManager.requiredJavaMajorForMinecraft(mcVer) },
            onDismiss = { showCreateDialog = false },
            onSave = { saved, autoDownload ->
                viewModel.createOrUpdateInstance(saved, autoDownloadIfMissing = autoDownload)
                showCreateDialog = false
            }
        )
    }

    pendingDelete?.let { inst ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = IceSurface,
            title = { Text("Delete '${inst.name}'?") },
            text = { Text("This removes the saved profile configuration and all local instance worlds, mods, and configs.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteInstance(inst)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IceCrimson, contentColor = IceVoid)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun InstanceEditorDialog(
    initial: GameInstance?,
    versions: List<MinecraftVersionEntry>,
    maxSafeRamMb: Int,
    onFetchFabricLoader: suspend (String) -> Result<String>,
    suggestedOptiFine: (String) -> String,
    requiredJavaForMc: (String) -> Int,
    onDismiss: () -> Unit,
    onSave: (GameInstance, Boolean) -> Unit
) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var mcVersion by remember { mutableStateOf(initial?.minecraftVersion ?: versions.firstOrNull { it.type == "release" }?.id ?: "1.21.4") }
    var modLoader by remember { mutableStateOf(ModLoader.fromString(initial?.modLoader ?: "VANILLA")) }
    var loaderVersion by remember { mutableStateOf(initial?.loaderVersion ?: "") }
    var javaMajor by remember { mutableStateOf(initial?.javaVersion?.toInt() ?: requiredJavaForMc(mcVersion)) }
    var backend by remember { mutableStateOf(GraphicsBackend.fromString(initial?.graphicsBackend ?: "AUTO")) }
    var gfxProfile by remember { mutableStateOf(GraphicsProfile.fromString(initial?.graphicsProfile ?: "BALANCED")) }
    var ramSlider by remember { mutableFloatStateOf((initial?.allocatedRamMb ?: 2048L).toFloat().coerceIn(768f, maxSafeRamMb.coerceAtLeast(2048).toFloat())) }
    var jvmArgs by remember { mutableStateOf(initial?.jvmArgs ?: "-XX:+UseG1GC -XX:MaxGCPauseMillis=30") }
    var showVersionPicker by remember { mutableStateOf(false) }

    val availableVersions = remember(versions) {
        if (versions.isNotEmpty()) versions else listOf(
            MinecraftVersionEntry("1.21.4", "release", "", "", ""),
            MinecraftVersionEntry("1.21.1", "release", "", "", ""),
            MinecraftVersionEntry("1.20.4", "release", "", "", ""),
            MinecraftVersionEntry("1.20.1", "release", "", "", ""),
            MinecraftVersionEntry("1.19.4", "release", "", "", ""),
            MinecraftVersionEntry("1.18.2", "release", "", "", ""),
            MinecraftVersionEntry("1.16.5", "release", "", "", ""),
            MinecraftVersionEntry("1.12.2", "release", "", "", ""),
            MinecraftVersionEntry("1.8.9", "release", "", "", ""),
            MinecraftVersionEntry("1.7.10", "release", "", "", "")
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = IceSurface,
        title = { Text(if (initial == null) "New Minecraft Instance" else "Edit Instance") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Instance Name") },
                    placeholder = { Text("Survival $mcVersion") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("instance_name_input")
                )

                OutlinedButton(
                    onClick = { showVersionPicker = true },
                    border = BorderStroke(1.dp, IceCyan.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth().testTag("open_version_picker_button")
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Version: $mcVersion (${availableVersions.size} total)")
                }

                Text("Mod Loader", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ModLoader.entries) { loader ->
                        FilterChip(
                            selected = modLoader == loader,
                            onClick = {
                                modLoader = loader
                                when (loader) {
                                    ModLoader.FABRIC -> {
                                        scope.launch {
                                            onFetchFabricLoader(mcVersion).onSuccess { loaderVersion = it }
                                        }
                                    }
                                    ModLoader.OPTIFINE -> {
                                        loaderVersion = suggestedOptiFine(mcVersion)
                                    }
                                    ModLoader.VANILLA -> {
                                        loaderVersion = ""
                                    }
                                    else -> Unit
                                }
                            },
                            label = { Text(loader.displayName) }
                        )
                    }
                }
                if (modLoader != ModLoader.VANILLA) {
                    OutlinedTextField(
                        value = loaderVersion,
                        onValueChange = { loaderVersion = it },
                        label = { Text("${modLoader.displayName} Build Version") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (modLoader == ModLoader.OPTIFINE) {
                        Text(
                            text = "OptiFine runs best with GL4ES or MobileGlues; for modern Sodium/Iris shaders use Fabric.",
                            style = MaterialTheme.typography.labelSmall,
                            color = IceAmber
                        )
                    }
                }

                Text("Java Runtime", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf(8, 17, 21, 25)) { ver ->
                        FilterChip(
                            selected = javaMajor == ver,
                            onClick = { javaMajor = ver },
                            label = { Text("Java $ver") }
                        )
                    }
                }

                Text("Graphics Backend", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(GraphicsBackend.entries) { b ->
                        FilterChip(
                            selected = backend == b,
                            onClick = { backend = b },
                            label = { Text(b.displayName.substringBefore(" (")) }
                        )
                    }
                }

                Text("Graphics Profile", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(GraphicsProfile.entries) { p ->
                        FilterChip(
                            selected = gfxProfile == p,
                            onClick = { gfxProfile = p },
                            label = { Text(p.displayName) }
                        )
                    }
                }

                Text(
                    text = "JVM Heap: ${ramSlider.roundToInt()} MB (Safe ceiling: $maxSafeRamMb MB)",
                    style = MaterialTheme.typography.labelLarge
                )
                Slider(
                    value = ramSlider,
                    onValueChange = { ramSlider = (it / 128f).roundToInt() * 128f },
                    valueRange = 768f..maxSafeRamMb.coerceAtLeast(2048).toFloat()
                )

                OutlinedTextField(
                    value = jvmArgs,
                    onValueChange = { jvmArgs = it },
                    label = { Text("JVM Flags") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = {
                        val result = (initial ?: GameInstance()).copy(
                            name = name.ifBlank { "Minecraft $mcVersion" },
                            minecraftVersion = mcVersion,
                            modLoader = modLoader.name,
                            loaderVersion = loaderVersion,
                            javaVersion = javaMajor.toLong(),
                            graphicsBackend = backend.name,
                            graphicsProfile = gfxProfile.name,
                            allocatedRamMb = ramSlider.roundToInt().toLong(),
                            resolutionScalePercent = gfxProfile.defaultScalePercent.toLong(),
                            jvmArgs = jvmArgs
                        )
                        onSave(result, false)
                    }
                ) {
                    Text("Save")
                }
                Button(
                    onClick = {
                        val result = (initial ?: GameInstance()).copy(
                            name = name.ifBlank { "Minecraft $mcVersion" },
                            minecraftVersion = mcVersion,
                            modLoader = modLoader.name,
                            loaderVersion = loaderVersion,
                            javaVersion = javaMajor.toLong(),
                            graphicsBackend = backend.name,
                            graphicsProfile = gfxProfile.name,
                            allocatedRamMb = ramSlider.roundToInt().toLong(),
                            resolutionScalePercent = gfxProfile.defaultScalePercent.toLong(),
                            jvmArgs = jvmArgs
                        )
                        onSave(result, true)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IceCyan, contentColor = IceVoid),
                    modifier = Modifier.testTag("save_instance_button")
                ) {
                    Text(if (initial == null) "Create & Install" else "Save & Verify")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    if (showVersionPicker) {
        AllVersionsPickerDialog(
            versions = availableVersions,
            selectedVersion = mcVersion,
            onSelect = { chosen ->
                mcVersion = chosen.id
                javaMajor = requiredJavaForMc(chosen.id)
                if (modLoader == ModLoader.OPTIFINE) {
                    loaderVersion = suggestedOptiFine(chosen.id)
                }
                showVersionPicker = false
            },
            onDismiss = { showVersionPicker = false }
        )
    }
}

@Composable
private fun AllVersionsPickerDialog(
    versions: List<MinecraftVersionEntry>,
    selectedVersion: String,
    onSelect: (MinecraftVersionEntry) -> Unit,
    onDismiss: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf(VersionFilterType.ALL) }

    val filtered = remember(versions, search, filterType) {
        val q = search.trim().lowercase()
        versions.filter { entry ->
            val typeMatches = when (filterType) {
                VersionFilterType.ALL -> true
                VersionFilterType.RELEASE -> entry.type == "release"
                VersionFilterType.SNAPSHOT -> entry.type == "snapshot"
                VersionFilterType.HISTORICAL -> entry.type == "old_beta" || entry.type == "old_alpha"
            }
            typeMatches && (q.isEmpty() || entry.id.lowercase().contains(q) || entry.type.lowercase().contains(q))
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = IceSurface,
        title = { Text("Select Minecraft Version (${filtered.size})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text("Search version (e.g. 1.21.4, 1.12.2, 24w)") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("version_search_input")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(VersionFilterType.entries) { ft ->
                        FilterChip(
                            selected = filterType == ft,
                            onClick = { filterType = ft },
                            label = { Text(ft.label) }
                        )
                    }
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 200.dp, max = 340.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.id }) { entry ->
                        val isSelected = entry.id == selectedVersion
                        val typeColor = when (entry.type) {
                            "release" -> IceMint
                            "snapshot" -> IceCyan
                            else -> IceAmber
                        }
                        Surface(
                            color = if (isSelected) IceDeepBlue else IceSurfaceElevated,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (isSelected) IceCyan else IceOutlineSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(entry) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(entry.id, style = MaterialTheme.typography.titleSmall)
                                    if (entry.releaseTime.isNotBlank()) {
                                        Text(
                                            text = entry.releaseTime.take(10),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IceStatusBadge(
                                    label = entry.type.replace("old_", ""),
                                    color = typeColor,
                                    containerColor = IceVoid
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
