package com.example.ui.screens

import android.net.Uri
import android.view.KeyEvent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.local.ControlLayout
import com.example.features.controls.ButtonShape
import com.example.features.controls.ControlActionType
import com.example.features.controls.ControlPreset
import com.example.features.controls.GamepadSettings
import com.example.features.controls.JoystickMode
import com.example.features.controls.TapBehavior
import com.example.features.controls.TouchButtonConfig
import com.example.features.controls.TouchControlCodec
import com.example.ui.components.IceGradientPlayButton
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
import kotlin.math.roundToInt

@Composable
fun ControlsScreen(
    viewModel: IceLauncherViewModel
) {
    val context = LocalContext.current
    val layoutsState by viewModel.controlLayouts.collectAsStateWithLifecycle()
    val savedLayouts = (layoutsState as? UiState.Success)?.data.orEmpty()

    var subTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IceVoid)
    ) {
        IceSegmentedPillBar(
            options = listOf("Touch Studio", "Hardware & Gamepad"),
            selectedIndex = subTab,
            onSelect = { subTab = it },
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag(if (subTab == 0) "controls_tab_touch" else "controls_tab_hardware")
        )

        if (subTab == 0) {
            TouchControlStudioTab(
                savedLayouts = savedLayouts,
                onSaveLayout = { viewModel.saveControlLayout(it) },
                onShowBanner = { viewModel.showBanner(it) },
                context = context
            )
        } else {
            HardwareControlsTab()
        }
    }
}

@Composable
private fun TouchControlStudioTab(
    savedLayouts: List<ControlLayout>,
    onSaveLayout: (ControlLayout) -> Unit,
    onShowBanner: (String) -> Unit,
    context: android.content.Context
) {
    var activeLayoutId by remember { mutableStateOf("") }
    var layoutName by remember { mutableStateOf("Default Layout") }
    var leftHanded by remember { mutableStateOf(false) }
    var joystickMode by remember { mutableStateOf(JoystickMode.FIXED) }
    var cameraSens by remember { mutableFloatStateOf(1.0f) }
    var mouseSens by remember { mutableFloatStateOf(1.0f) }
    var touchAccel by remember { mutableStateOf(true) }
    var gridSnap by remember { mutableStateOf(true) }
    var testMode by remember { mutableStateOf(false) }
    var testedButtonId by remember { mutableStateOf<String?>(null) }

    var buttons by remember { mutableStateOf(TouchControlCodec.presetButtons(ControlPreset.DEFAULT, false)) }
    val undoStack = remember { mutableStateListOf<List<TouchButtonConfig>>() }
    val redoStack = remember { mutableStateListOf<List<TouchButtonConfig>>() }
    var selectedButtonId by remember { mutableStateOf<String?>(buttons.firstOrNull()?.id) }

    fun pushUndo(next: List<TouchButtonConfig>) {
        if (undoStack.size >= 25) undoStack.removeAt(0)
        undoStack.add(buttons)
        redoStack.clear()
        buttons = next
    }

    LaunchedEffect(savedLayouts) {
        if (activeLayoutId.isBlank() && savedLayouts.isNotEmpty()) {
            val first = savedLayouts.first()
            activeLayoutId = first.id
            layoutName = first.name
            leftHanded = first.leftHanded
            joystickMode = JoystickMode.entries.firstOrNull { it.name == first.joystickMode } ?: JoystickMode.FIXED
            cameraSens = first.cameraSensitivity.toFloat()
            mouseSens = first.mouseSensitivity.toFloat()
            touchAccel = first.touchAcceleration
            buttons = TouchControlCodec.decodeButtons(first.buttonsJson)
            selectedButtonId = buttons.firstOrNull()?.id
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText().orEmpty()
            }.onSuccess { raw ->
                if (raw.isNotBlank()) {
                    pushUndo(TouchControlCodec.decodeButtons(raw))
                    onShowBanner("Imported Touch Control JSON")
                }
            }.onFailure { onShowBanner("Import failed: ${it.localizedMessage}") }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                    it.write(TouchControlCodec.encodeButtons(buttons))
                }
            }.onSuccess { onShowBanner("Exported Touch Control JSON") }
                .onFailure { onShowBanner("Export failed: ${it.localizedMessage}") }
        }
    }

    val selectedBtn = buttons.firstOrNull { it.id == selectedButtonId }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            IceSectionHeader(
                title = "Visual HUD Canvas",
                subtitle = if (testMode) "Test Mode active — tap buttons to verify touch actions" else "Drag controls to move; select a button below to customize",
                trailing = {
                    Row {
                        IconButton(
                            onClick = {
                                val prev = undoStack.removeLastOrNull() ?: return@IconButton
                                redoStack.add(buttons)
                                buttons = prev
                            },
                            enabled = undoStack.isNotEmpty()
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo")
                        }
                        IconButton(
                            onClick = {
                                val next = redoStack.removeLastOrNull() ?: return@IconButton
                                undoStack.add(buttons)
                                buttons = next
                            },
                            enabled = redoStack.isNotEmpty()
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Redo, contentDescription = "Redo")
                        }
                    }
                }
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = gridSnap,
                    onClick = { gridSnap = !gridSnap },
                    leadingIcon = { Icon(Icons.Rounded.GridOn, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Snap") }
                )
                FilterChip(
                    selected = testMode,
                    onClick = {
                        testMode = !testMode
                        testedButtonId = null
                    },
                    leadingIcon = { Icon(Icons.Rounded.TouchApp, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Test") },
                    modifier = Modifier.testTag("touch_studio_test_toggle")
                )
                FilterChip(
                    selected = leftHanded,
                    onClick = {
                        leftHanded = !leftHanded
                        pushUndo(buttons.map { it.copy(xFraction = (1f - it.xFraction).coerceIn(0.06f, 0.94f)) })
                    },
                    leadingIcon = { Icon(Icons.Rounded.Flip, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(if (leftHanded) "Left-Hand" else "Right-Hand") }
                )
            }
        }

        item {
            val density = LocalDensity.current
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(MaterialTheme.shapes.large)
                    .background(IceSurface)
                    .border(1.5.dp, if (testMode) IceMint else IceCyan.copy(alpha = 0.5f), MaterialTheme.shapes.large)
                    .testTag("touch_studio_canvas")
            ) {
                val canvasW = with(density) { maxWidth.toPx() }
                val canvasH = with(density) { maxHeight.toPx() }

                if (gridSnap) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stepX = size.width / 10f
                        val stepY = size.height / 6f
                        for (i in 1..9) {
                            drawLine(IceOutline.copy(alpha = 0.45f), Offset(i * stepX, 0f), Offset(i * stepX, size.height), 1f)
                        }
                        for (j in 1..5) {
                            drawLine(IceOutline.copy(alpha = 0.45f), Offset(0f, j * stepY), Offset(size.width, j * stepY), 1f)
                        }
                    }
                }

                buttons.forEach { btn ->
                    val btnPx = with(density) { (btn.sizeDp * 0.65f).dp.toPx() }
                    val xPx = (btn.xFraction * canvasW - btnPx / 2f).roundToInt()
                    val yPx = (btn.yFraction * canvasH - btnPx / 2f).roundToInt()
                    val isSelected = btn.id == selectedButtonId
                    val isPressed = testMode && testedButtonId == btn.id
                    val shape = when (btn.shape) {
                        ButtonShape.CIRCLE -> CircleShape
                        ButtonShape.ROUNDED -> RoundedCornerShape(10.dp)
                        ButtonShape.DIAMOND -> RoundedCornerShape(4.dp)
                    }

                    Box(
                        modifier = Modifier
                            .offset { IntOffset(xPx, yPx) }
                            .size((btn.sizeDp * 0.65f).dp)
                            .alpha(btn.opacity)
                            .clip(shape)
                            .background(
                                if (isPressed) IceMint.copy(alpha = 0.45f)
                                else Color(btn.colorHex).copy(alpha = 0.24f)
                            )
                            .border(
                                width = if (isSelected && !testMode) 2.dp else 1.dp,
                                color = if (isSelected && !testMode) IceCyan else Color(btn.colorHex),
                                shape = shape
                            )
                            .clickable {
                                if (testMode) testedButtonId = btn.id
                                else selectedButtonId = btn.id
                            }
                            .pointerInput(btn.id, testMode, gridSnap) {
                                if (!testMode) {
                                    detectDragGestures(
                                        onDragStart = { selectedButtonId = btn.id },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            buttons = buttons.map { item ->
                                                if (item.id != btn.id) item else {
                                                    var nx = (item.xFraction + dragAmount.x / canvasW).coerceIn(0.06f, 0.94f)
                                                    var ny = (item.yFraction + dragAmount.y / canvasH).coerceIn(0.08f, 0.92f)
                                                    if (gridSnap) {
                                                        nx = (nx * 20f).roundToInt() / 20f
                                                        ny = (ny * 12f).roundToInt() / 12f
                                                    }
                                                    item.copy(xFraction = nx, yFraction = ny)
                                                }
                                            }
                                        }
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = btn.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Presets & Add/Import/Export
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    OutlinedButton(
                        onClick = {
                            val id = "custom_${System.currentTimeMillis()}"
                            val newBtn = TouchButtonConfig(
                                id = id,
                                action = ControlActionType.JUMP,
                                label = "NEW",
                                xFraction = 0.5f,
                                yFraction = 0.5f,
                                sizeDp = 56f,
                                opacity = 0.85f,
                                colorHex = 0xFF38BDF8L,
                                shape = ButtonShape.ROUNDED,
                                tapBehavior = TapBehavior.TAP
                            )
                            pushUndo(buttons + newBtn)
                            selectedButtonId = id
                        },
                        border = BorderStroke(1.dp, IceCyan),
                        modifier = Modifier.testTag("add_touch_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Button")
                    }
                }
                items(ControlPreset.entries.filter { it != ControlPreset.CUSTOM }) { preset ->
                    FilterChip(
                        selected = false,
                        onClick = {
                            pushUndo(TouchControlCodec.presetButtons(preset, leftHanded))
                            layoutName = preset.label
                            selectedButtonId = buttons.firstOrNull()?.id
                        },
                        label = { Text(preset.label) }
                    )
                }
            }
        }

        // Selected Button Inspector
        if (selectedBtn != null) {
            item {
                IcePanelCard(borderColor = IceCyan.copy(alpha = 0.5f)) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Selected Button: ${selectedBtn.label}", style = MaterialTheme.typography.titleSmall, color = IceCyan)
                            IconButton(
                                onClick = {
                                    pushUndo(buttons.filterNot { it.id == selectedBtn.id })
                                    selectedButtonId = buttons.firstOrNull { it.id != selectedBtn.id }?.id
                                }
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Remove button", tint = IceCrimson)
                            }
                        }

                        OutlinedTextField(
                            value = selectedBtn.label,
                            onValueChange = { txt ->
                                buttons = buttons.map { if (it.id == selectedBtn.id) it.copy(label = txt.take(8)) else it }
                            },
                            label = { Text("Button Label") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Action Mapping", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ControlActionType.entries) { act ->
                                FilterChip(
                                    selected = selectedBtn.action == act,
                                    onClick = {
                                        buttons = buttons.map {
                                            if (it.id == selectedBtn.id) it.copy(action = act, label = act.defaultKeyLabel) else it
                                        }
                                    },
                                    label = { Text(act.label) }
                                )
                            }
                        }

                        Text("Size: ${selectedBtn.sizeDp.roundToInt()} dp", style = MaterialTheme.typography.labelMedium)
                        Slider(
                            value = selectedBtn.sizeDp,
                            onValueChange = { sz -> buttons = buttons.map { if (it.id == selectedBtn.id) it.copy(sizeDp = sz) else it } },
                            valueRange = 48f..140f
                        )

                        Text("Opacity: ${(selectedBtn.opacity * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
                        Slider(
                            value = selectedBtn.opacity,
                            onValueChange = { op -> buttons = buttons.map { if (it.id == selectedBtn.id) it.copy(opacity = op) else it } },
                            valueRange = 0.2f..1f
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ButtonShape.entries.forEach { shp ->
                                FilterChip(
                                    selected = selectedBtn.shape == shp,
                                    onClick = { buttons = buttons.map { if (it.id == selectedBtn.id) it.copy(shape = shp) else it } },
                                    label = { Text(shp.label) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TapBehavior.entries.forEach { tb ->
                                FilterChip(
                                    selected = selectedBtn.tapBehavior == tb,
                                    onClick = { buttons = buttons.map { if (it.id == selectedBtn.id) it.copy(tapBehavior = tb) else it } },
                                    label = { Text(tb.label) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Layout Settings, Save, Import/Export
        item {
            IcePanelCard {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = layoutName,
                        onValueChange = { layoutName = it },
                        label = { Text("Layout Profile Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Joystick Mode", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        JoystickMode.entries.forEach { jm ->
                            FilterChip(
                                selected = joystickMode == jm,
                                onClick = { joystickMode = jm },
                                label = { Text(jm.label) }
                            )
                        }
                    }
                    Text("Camera Sensitivity: ${"%.2f".format(cameraSens)}x", style = MaterialTheme.typography.labelMedium)
                    Slider(value = cameraSens, onValueChange = { cameraSens = it }, valueRange = 0.2f..3.0f)

                    Text("Mouse Sensitivity: ${"%.2f".format(mouseSens)}x", style = MaterialTheme.typography.labelMedium)
                    Slider(value = mouseSens, onValueChange = { mouseSens = it }, valueRange = 0.2f..3.0f)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Touch Acceleration", style = MaterialTheme.typography.bodySmall)
                        Switch(checked = touchAccel, onCheckedChange = { touchAccel = it })
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Import")
                        }
                        OutlinedButton(
                            onClick = { exportLauncher.launch("${layoutName.replace(" ", "_")}.json") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Export")
                        }
                    }

                    IceGradientPlayButton(
                        text = "Save Layout Profile",
                        icon = Icons.Rounded.Save,
                        onClick = {
                            onSaveLayout(
                                ControlLayout(
                                    id = activeLayoutId,
                                    name = layoutName,
                                    presetType = ControlPreset.CUSTOM.name,
                                    leftHanded = leftHanded,
                                    joystickMode = joystickMode.name,
                                    cameraSensitivity = cameraSens.toDouble(),
                                    mouseSensitivity = mouseSens.toDouble(),
                                    touchAcceleration = touchAccel,
                                    buttonsJson = TouchControlCodec.encodeButtons(buttons)
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_control_layout_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun HardwareControlsTab() {
    var bindings by remember { mutableStateOf(TouchControlCodec.defaultHardwareBindings()) }
    var gamepadSettings by remember { mutableStateOf(GamepadSettings()) }
    var captureMouse by remember { mutableStateOf(true) }
    var remappingAction by remember { mutableStateOf<ControlActionType?>(null) }

    val duplicates = remember(bindings) {
        bindings.groupBy { it.androidKeyCode }.filter { it.value.size > 1 }.keys
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            IcePanelCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Gamepad & Mouse Tuning", style = MaterialTheme.typography.titleSmall, color = IceCyan)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Mouse Pointer Capture (Android O+)", style = MaterialTheme.typography.bodySmall)
                        Switch(checked = captureMouse, onCheckedChange = { captureMouse = it })
                    }
                    Text("Stick Dead-Zone: ${(gamepadSettings.deadZone * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = gamepadSettings.deadZone,
                        onValueChange = { gamepadSettings = gamepadSettings.copy(deadZone = it) },
                        valueRange = 0.05f..0.35f
                    )
                    Text("Gamepad Look Sensitivity: ${"%.2f".format(gamepadSettings.lookSensitivity)}x", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = gamepadSettings.lookSensitivity,
                        onValueChange = { gamepadSettings = gamepadSettings.copy(lookSensitivity = it) },
                        valueRange = 0.5f..3.0f
                    )
                }
            }
        }

        item {
            IceSectionHeader(
                title = "Physical Key Bindings",
                subtitle = "Tap any row to bind a physical keyboard or controller key"
            )
        }

        items(bindings, key = { it.action.name }) { binding ->
            val hasConflict = binding.androidKeyCode in duplicates
            IcePanelCard(borderColor = if (hasConflict) IceAmber else IceOutline) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { remappingAction = binding.action }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(binding.action.label, style = MaterialTheme.typography.titleSmall)
                        if (hasConflict) {
                            Text("Duplicate key binding detected", style = MaterialTheme.typography.labelSmall, color = IceAmber)
                        }
                    }
                    IceStatusBadge(
                        label = binding.keyLabel,
                        color = if (hasConflict) IceAmber else IceCyan,
                        containerColor = if (hasConflict) IceAmberContainer else IceDeepBlue
                    )
                }
            }
        }
    }

    remappingAction?.let { action ->
        AlertDialog(
            onDismissRequest = { remappingAction = null },
            containerColor = IceSurface,
            title = { Text("Bind ${action.label}") },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(IceSurfaceElevated)
                        .onKeyEvent { event ->
                            val code = event.nativeKeyEvent.keyCode
                            if (code != KeyEvent.KEYCODE_UNKNOWN) {
                                val label = KeyEvent.keyCodeToString(code).removePrefix("KEYCODE_")
                                bindings = bindings.map {
                                    if (it.action == action) it.copy(androidKeyCode = code, keyLabel = label) else it
                                }
                                remappingAction = null
                                true
                            } else false
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Press any physical key or gamepad button now...",
                        style = MaterialTheme.typography.bodySmall,
                        color = IceCyan
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { remappingAction = null }) { Text("Cancel") }
            }
        )
    }
}
