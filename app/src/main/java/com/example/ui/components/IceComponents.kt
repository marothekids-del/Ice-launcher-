package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.icecore.CrashDiagnosis
import com.example.icecore.ModLoader
import com.example.icecore.ProcessSessionState
import com.example.ui.theme.IceAmber
import com.example.ui.theme.IceAmberContainer
import com.example.ui.theme.IceCrimson
import com.example.ui.theme.IceCrimsonContainer
import com.example.ui.theme.IceCyan
import com.example.ui.theme.IceDeepBlue
import com.example.ui.theme.IceGlacier
import com.example.ui.theme.IceLoaderFabric
import com.example.ui.theme.IceLoaderForge
import com.example.ui.theme.IceLoaderNeoForge
import com.example.ui.theme.IceLoaderOptiFine
import com.example.ui.theme.IceLoaderQuilt
import com.example.ui.theme.IceLoaderVanilla
import com.example.ui.theme.IceMint
import com.example.ui.theme.IceMintContainer
import com.example.ui.theme.IceOutline
import com.example.ui.theme.IceOutlineSubtle
import com.example.ui.theme.IceSurface
import com.example.ui.theme.IceSurfaceElevated
import com.example.ui.theme.IceVoid

@Composable
fun IceSectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

/**
 * Sleek dark obsidian panel card with subtle hairline border.
 */
@Composable
fun IcePanelCard(
    modifier: Modifier = Modifier,
    borderColor: Color = IceOutlineSubtle,
    containerColor: Color = IceSurface,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = MaterialTheme.shapes.large
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, borderColor.copy(alpha = 0.72f), shape),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        content = content
    )
}

@Composable
fun IceGradientPlayButton(
    text: String,
    icon: ImageVector,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgBrush = if (enabled) {
        Brush.horizontalGradient(listOf(IceCyan, IceGlacier))
    } else {
        Brush.horizontalGradient(listOf(IceSurfaceElevated, IceSurfaceElevated))
    }
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bgBrush)
            .border(
                1.dp,
                if (enabled) IceCyan.copy(alpha = 0.65f) else IceOutline,
                RoundedCornerShape(16.dp)
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) IceVoid else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) IceVoid else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun IceStatusBadge(
    label: String,
    color: Color = IceCyan,
    containerColor: Color = IceDeepBlue.copy(alpha = 0.7f),
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.28f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

fun loaderAccentColor(loader: ModLoader): Color = when (loader) {
    ModLoader.FABRIC -> IceLoaderFabric
    ModLoader.FORGE -> IceLoaderForge
    ModLoader.NEOFORGE -> IceLoaderNeoForge
    ModLoader.QUILT -> IceLoaderQuilt
    ModLoader.OPTIFINE -> IceLoaderOptiFine
    ModLoader.VANILLA -> IceLoaderVanilla
}

@Composable
fun IceSegmentedPillBar(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = IceSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, IceOutlineSubtle)
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEachIndexed { idx, label ->
                val selected = idx == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected) Brush.horizontalGradient(listOf(IceDeepBlue, IceGlacier.copy(alpha = 0.55f)))
                            else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                        )
                        .border(
                            width = if (selected) 1.dp else 0.dp,
                            color = if (selected) IceCyan.copy(alpha = 0.45f) else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelect(idx) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) IceCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun IceMetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color = IceCyan,
    progress: Float? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = IceSurface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, IceOutlineSubtle)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (progress != null) {
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape),
                    color = accent,
                    trackColor = IceOutline
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IceSubScreenTopBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit
) {
    TopAppBar(
        title = {
            Column {
                Text(title, style = MaterialTheme.typography.titleLarge)
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        navigationIcon = {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("subscreen_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Navigate back"
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = IceVoid,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
            navigationIconContentColor = IceCyan
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProcessSessionConsoleSheet(
    sessionState: ProcessSessionState,
    onTerminate: () -> Unit,
    onDismiss: () -> Unit,
    onOpenDiagnostics: (String) -> Unit
) {
    if (sessionState is ProcessSessionState.Idle) return

    ModalBottomSheet(
        onDismissRequest = {
            if (sessionState !is ProcessSessionState.Running) onDismiss()
        },
        containerColor = IceSurface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Terminal, contentDescription = null, tint = IceCyan)
                    Text("ICE Core Runtime Console", style = MaterialTheme.typography.titleMedium)
                }
                if (sessionState !is ProcessSessionState.Running) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close console")
                    }
                }
            }

            when (sessionState) {
                is ProcessSessionState.Preparing -> {
                    Text(sessionState.step, style = MaterialTheme.typography.bodyMedium, color = IceCyan)
                    LinearProgressIndicator(
                        progress = { sessionState.progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = IceCyan
                    )
                }
                is ProcessSessionState.Running -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(IceMint)
                            )
                            Text(
                                text = "${sessionState.instanceName} • ${sessionState.backend.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = IceMint
                            )
                        }
                        Button(
                            onClick = onTerminate,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = IceCrimsonContainer,
                                contentColor = IceCrimson
                            ),
                            modifier = Modifier.testTag("terminate_process_button")
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Stop")
                        }
                    }
                    LogListBox(sessionState.logLines)
                }
                is ProcessSessionState.Exited -> {
                    val isOk = sessionState.exitCode == 0
                    IceStatusBadge(
                        label = if (isOk) "Exited cleanly (0)" else "Process exited with code ${sessionState.exitCode}",
                        color = if (isOk) IceMint else IceCrimson,
                        containerColor = if (isOk) IceMintContainer else IceCrimsonContainer
                    )
                    sessionState.diagnosis?.let { diag ->
                        CrashDiagnosisCard(diagnosis = diag)
                    }
                    LogListBox(sessionState.logLines)
                    if (!isOk) {
                        Button(
                            onClick = { onOpenDiagnostics(sessionState.logLines.joinToString("\n")) },
                            colors = ButtonDefaults.buttonColors(containerColor = IceCyan, contentColor = IceVoid),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("console_diagnose_button")
                        ) {
                            Text("Analyze Crash Logs in Diagnostics")
                        }
                    }
                }
                ProcessSessionState.Idle -> Unit
            }
        }
    }
}

@Composable
private fun LogListBox(lines: List<String>) {
    Surface(
        color = IceVoid,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, IceOutline),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 140.dp, max = 260.dp)
    ) {
        if (lines.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                Text("Waiting for JVM stdout/stderr...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(lines) { line ->
                    Text(
                        text = line,
                        style = MaterialTheme.typography.labelMedium,
                        color = when {
                            line.contains("[BLOCKER]") || line.contains("[ERROR]") || line.contains("[EXCEPTION]") -> IceCrimson
                            line.contains("[ICE Core") -> IceCyan
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CrashDiagnosisCard(diagnosis: CrashDiagnosis) {
    Surface(
        color = IceAmberContainer.copy(alpha = 0.55f),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, IceAmber.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "${diagnosis.category.displayName}: ${diagnosis.headline}",
                style = MaterialTheme.typography.titleSmall,
                color = IceAmber
            )
            Text(
                text = diagnosis.rootCause,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            diagnosis.repairSteps.forEachIndexed { idx, step ->
                Text(
                    text = "${idx + 1}. $step",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
