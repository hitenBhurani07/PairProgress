package com.hiten.pairprogress.ui.screens.habit

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hiten.pairprogress.domain.model.HabitCategory
import com.hiten.pairprogress.domain.model.HabitColorTheme
import com.hiten.pairprogress.domain.model.HabitCreationStep
import com.hiten.pairprogress.domain.model.HabitDraft
import com.hiten.pairprogress.domain.model.HabitGoalType
import com.hiten.pairprogress.domain.model.HabitIcon
import com.hiten.pairprogress.domain.model.HabitTrackingType
import com.hiten.pairprogress.domain.model.Reminder
import com.hiten.pairprogress.domain.model.ReminderType
import com.hiten.pairprogress.domain.model.TargetCondition
import com.hiten.pairprogress.domain.model.UnitCatalog
import com.hiten.pairprogress.domain.model.UnitType
import com.hiten.pairprogress.domain.validation.ValidationState
import com.hiten.pairprogress.ui.components.habit.composeColor
import com.hiten.pairprogress.ui.components.habit.imageVector
import com.hiten.pairprogress.ui.components.habit.quitHabitIcon
import com.hiten.pairprogress.ui.components.habit.trackingTypeIcon
import com.hiten.pairprogress.ui.screens.habit.components.AmoledBlack
import com.hiten.pairprogress.ui.screens.habit.components.DisciplineRed
import com.hiten.pairprogress.ui.screens.habit.components.GlassPanel
import com.hiten.pairprogress.ui.screens.habit.components.GlowChip
import com.hiten.pairprogress.ui.screens.habit.components.NeonCyan
import com.hiten.pairprogress.ui.screens.habit.components.NeonGreen
import com.hiten.pairprogress.ui.screens.habit.components.PremiumButton
import com.hiten.pairprogress.ui.screens.habit.components.SelectableGlowCard
import com.hiten.pairprogress.ui.screens.habit.components.StepHeader
import com.hiten.pairprogress.viewmodel.AddHabitViewModel
import java.time.DayOfWeek
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddHabitScreen(
    onFinished: () -> Unit,
    viewModel: AddHabitViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> viewModel.onEvent(AddHabitEvent.NotificationPermissionResult(granted)) }
    )

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                AddHabitEffect.NavigateBack -> onFinished()
                AddHabitEffect.RequestNotificationPermission -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.onEvent(AddHabitEvent.NotificationPermissionResult(true))
                    }
                }
                is AddHabitEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { snackbarHostState.showSnackbar(it) }
    }

    BackHandler { viewModel.onEvent(AddHabitEvent.Back) }

    if (state.showDiscardDialog) {
        DiscardDraftDialog(
            onDiscard = { viewModel.onEvent(AddHabitEvent.ConfirmDiscard) },
            onDismiss = { viewModel.onEvent(AddHabitEvent.DismissDiscard) }
        )
    }

    if (state.showCustomUnitSheet) {
        CustomUnitSheet(
            onSave = { viewModel.onEvent(AddHabitEvent.SaveCustomUnit(it)) },
            onDismiss = { viewModel.onEvent(AddHabitEvent.DismissCustomUnitSheet) }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = AmoledBlack
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AmoledBlack)
                .padding(padding)
                .navigationBarsPadding()
                .imePadding()
        ) {
            AddHabitTopBar(
                onBack = { viewModel.onEvent(AddHabitEvent.Back) },
                onClose = { viewModel.onEvent(AddHabitEvent.Exit) }
            )

            state.draft?.let { draft ->
                AnimatedContent(
                    targetState = state.currentStep,
                    transitionSpec = {
                        val forward = targetState.isAfter(initialState)
                        val direction = if (forward) 1 else -1
                        (
                            slideInHorizontally(tween(220)) { width -> width * direction } + fadeIn(tween(160))
                        ).togetherWith(
                            slideOutHorizontally(tween(180)) { width -> -width * direction } + fadeOut(tween(140))
                        )
                    },
                    label = "habitStepTransition",
                    modifier = Modifier.weight(1f)
                ) { step ->
                    StepContent(
                        step = step,
                        draft = draft,
                        validationState = state.validationState,
                        onEvent = viewModel::onEvent
                    )
                }

                BottomActionBar(
                    step = state.currentStep,
                    enabled = state.canContinue && !state.isSaving,
                    isSaving = state.isSaving,
                    accent = draft.colorTheme.composeColor(),
                    onClick = {
                        if (state.currentStep == HabitCreationStep.REMINDERS) {
                            viewModel.onEvent(AddHabitEvent.RequestSave(hasNotificationPermission(context)))
                        } else {
                            viewModel.onEvent(AddHabitEvent.Continue)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun AddHabitTopBar(
    onBack: () -> Unit,
    onClose: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
        Text(
            "New Habit",
            color = Color.White.copy(alpha = 0.78f),
            fontWeight = FontWeight.Bold
        )
        IconButton(onClick = onClose) {
            Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
        }
    }
}

@Composable
private fun StepContent(
    step: HabitCreationStep,
    draft: HabitDraft,
    validationState: ValidationState,
    onEvent: (AddHabitEvent) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            when (step) {
                HabitCreationStep.TYPE -> HabitTypeStep(draft, onEvent)
                HabitCreationStep.DETAILS -> HabitDetailsStep(draft, validationState, onEvent)
                HabitCreationStep.TRACKING -> TrackingStep(draft, validationState, onEvent)
                HabitCreationStep.REMINDERS -> ReminderStep(draft, validationState, onEvent)
            }
        }
    }
}

@Composable
private fun HabitTypeStep(
    draft: HabitDraft,
    onEvent: (AddHabitEvent) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        StepHeader(
            step = HabitCreationStep.TYPE,
            title = "What kind of habit?",
            subtitle = "Choose the data shape first. Everything downstream depends on this."
        )
        SelectableGlowCard(
            title = "Checkmark Habit",
            description = "Simple yes or no tracking for actions like meditate, wake early, or no sugar.",
            icon = trackingTypeIcon(binary = true),
            selected = draft.trackingType == HabitTrackingType.BINARY,
            accent = NeonGreen,
            onClick = { onEvent(AddHabitEvent.SelectTrackingType(HabitTrackingType.BINARY)) }
        )
        SelectableGlowCard(
            title = "Measurable Habit",
            description = "Track values like hours, distance, reps, water, calories, money, and more.",
            icon = trackingTypeIcon(binary = false),
            selected = draft.trackingType == HabitTrackingType.QUANTITATIVE,
            accent = NeonCyan,
            onClick = { onEvent(AddHabitEvent.SelectTrackingType(HabitTrackingType.QUANTITATIVE)) }
        )
        if (draft.trackingType == HabitTrackingType.BINARY) {
            Text("Direction", color = Color.White, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SelectableGlowCard(
                    title = "Build Habit",
                    description = "For behaviors you want to reinforce.",
                    icon = trackingTypeIcon(binary = true),
                    selected = draft.goalType == HabitGoalType.BUILD,
                    accent = NeonGreen,
                    modifier = Modifier.weight(1f),
                    onClick = { onEvent(AddHabitEvent.SelectGoalType(HabitGoalType.BUILD)) }
                )
                SelectableGlowCard(
                    title = "Quit Habit",
                    description = "For patterns you want to resist.",
                    icon = quitHabitIcon(),
                    selected = draft.goalType == HabitGoalType.QUIT,
                    accent = DisciplineRed,
                    warning = true,
                    modifier = Modifier.weight(1f),
                    onClick = { onEvent(AddHabitEvent.SelectGoalType(HabitGoalType.QUIT)) }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HabitDetailsStep(
    draft: HabitDraft,
    validationState: ValidationState,
    onEvent: (AddHabitEvent) -> Unit
) {
    var iconSearch by remember { mutableStateOf("") }
    var tagText by remember(draft.tags) { mutableStateOf(draft.tags.joinToString(", ")) }
    val accent = draft.colorTheme.composeColor()
    val icons = HabitIcon.values().filter {
        val query = iconSearch.trim()
        query.isBlank() ||
            it.displayName.contains(query, ignoreCase = true) ||
            it.group.displayName.contains(query, ignoreCase = true)
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        StepHeader(
            step = HabitCreationStep.DETAILS,
            title = "Give it identity",
            subtitle = "Make the habit clear, searchable, and analytics-ready."
        )

        OutlinedTextField(
            value = draft.name,
            onValueChange = { onEvent(AddHabitEvent.UpdateName(it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Habit name") },
            singleLine = true,
            colors = textFieldColors(accent),
            shape = RoundedCornerShape(16.dp),
            supportingText = { ValidationText(validationState) }
        )

        HabitPreview(draft)

        OutlinedTextField(
            value = iconSearch,
            onValueChange = { iconSearch = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search icons") },
            singleLine = true,
            colors = textFieldColors(accent),
            shape = RoundedCornerShape(16.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.height(220.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(icons) { icon ->
                IconCell(
                    icon = icon,
                    selected = draft.icon == icon,
                    accent = accent,
                    onClick = { onEvent(AddHabitEvent.SelectIcon(icon)) }
                )
            }
        }

        Text("Color theme", color = Color.White, fontWeight = FontWeight.Bold)
        ChipFlowRow {
            HabitColorTheme.values().forEach { theme ->
                GlowChip(
                    text = theme.displayName,
                    selected = draft.colorTheme == theme,
                    accent = theme.composeColor(),
                    onClick = { onEvent(AddHabitEvent.SelectColorTheme(theme)) }
                )
            }
        }

        Text("Primary category", color = Color.White, fontWeight = FontWeight.Bold)
        ChipFlowRow {
            HabitCategory.values().forEach { category ->
                GlowChip(
                    text = category.displayName,
                    selected = draft.primaryCategory == category,
                    accent = accent,
                    onClick = { onEvent(AddHabitEvent.SelectCategory(category)) }
                )
            }
        }

        OutlinedTextField(
            value = tagText,
            onValueChange = {
                tagText = it
                onEvent(AddHabitEvent.UpdateTags(it.split(",")))
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Optional tags") },
            placeholder = { Text("morning, focus, weekday") },
            colors = textFieldColors(accent),
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
private fun TrackingStep(
    draft: HabitDraft,
    validationState: ValidationState,
    onEvent: (AddHabitEvent) -> Unit
) {
    val accent = draft.colorTheme.composeColor()
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        StepHeader(
            step = HabitCreationStep.TRACKING,
            title = "Define the engine",
            subtitle = "This is how PairProgress will measure completion, streaks, and future insights."
        )

        if (draft.trackingType == HabitTrackingType.QUANTITATIVE) {
            Text("Unit type", color = Color.White, fontWeight = FontWeight.Bold)
            ChipFlowRow {
                UnitType.values().forEach { type ->
                    GlowChip(
                        text = type.name.lowercase().replaceFirstChar { it.titlecase(Locale.getDefault()) },
                        selected = draft.unitType == type,
                        accent = accent,
                        onClick = {
                            if (type == UnitType.CUSTOM) {
                                onEvent(AddHabitEvent.OpenCustomUnitSheet)
                            } else {
                                onEvent(AddHabitEvent.SelectUnitType(type))
                            }
                        }
                    )
                }
            }

            val units = draft.unitType?.let(UnitCatalog::unitsFor).orEmpty()
            if (units.isNotEmpty()) {
                Text("Display unit", color = Color.White, fontWeight = FontWeight.Bold)
                ChipFlowRow {
                    units.forEach { unit ->
                        GlowChip(
                            text = unit,
                            selected = draft.displayUnit == unit,
                            accent = accent,
                            onClick = { onEvent(AddHabitEvent.SelectDisplayUnit(unit)) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = draft.targetValue?.toString().orEmpty(),
                onValueChange = { onEvent(AddHabitEvent.UpdateTargetValue(it)) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Target value") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = textFieldColors(accent),
                shape = RoundedCornerShape(16.dp),
                supportingText = { ValidationText(validationState) }
            )

            Text("Target condition", color = Color.White, fontWeight = FontWeight.Bold)
            ChipFlowRow {
                TargetCondition.values().forEach { condition ->
                    GlowChip(
                        text = when (condition) {
                            TargetCondition.AT_LEAST -> "At least"
                            TargetCondition.AT_MOST -> "At most"
                            TargetCondition.EXACTLY -> "Exactly"
                        },
                        selected = draft.targetCondition == condition,
                        accent = accent,
                        onClick = { onEvent(AddHabitEvent.SelectTargetCondition(condition)) }
                    )
                }
            }
        } else {
            GlassPanel {
                BinarySettingRow(
                    title = "Daily note",
                    description = "Allow a short note when this habit is checked.",
                    checked = draft.dailyNoteEnabled,
                    onCheckedChange = { onEvent(AddHabitEvent.ToggleDailyNote(it)) }
                )
                Spacer(modifier = Modifier.height(18.dp))
                Text("Skip allowance", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (0..3).forEach { count ->
                        GlowChip(
                            text = count.toString(),
                            selected = draft.skipAllowance == count,
                            accent = accent,
                            onClick = { onEvent(AddHabitEvent.UpdateSkipAllowance(count)) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Stored now for future streak freeze support.",
                    color = Color.White.copy(alpha = 0.52f)
                )
            }
        }
    }
}

@Composable
private fun ReminderStep(
    draft: HabitDraft,
    validationState: ValidationState,
    onEvent: (AddHabitEvent) -> Unit
) {
    var showReminderDialog by remember { mutableStateOf(false) }
    val accent = draft.colorTheme.composeColor()

    if (showReminderDialog) {
        ReminderEditorDialog(
            accent = accent,
            onDismiss = { showReminderDialog = false },
            onSave = {
                onEvent(AddHabitEvent.AddReminder(it))
                showReminderDialog = false
            }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        StepHeader(
            step = HabitCreationStep.REMINDERS,
            title = "Reinforce the loop",
            subtitle = "Add local reminders now. Smart nudges and partner prompts can attach later."
        )

        GlassPanel {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Reminders", color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        "Permissions are requested only after you confirm the setup.",
                        color = Color.White.copy(alpha = 0.58f)
                    )
                }
                IconButton(onClick = { showReminderDialog = true }) {
                    Icon(Icons.Filled.Add, contentDescription = "Add reminder", tint = accent)
                }
            }
        }

        if (draft.reminders.isEmpty()) {
            EmptyReminderState(accent = accent, onAdd = { showReminderDialog = true })
        } else {
            draft.reminders.forEach { reminder ->
                ReminderRow(
                    reminder = reminder,
                    accent = accent,
                    onToggle = { onEvent(AddHabitEvent.ToggleReminder(reminder, it)) },
                    onDelete = { onEvent(AddHabitEvent.RemoveReminder(reminder)) }
                )
            }
        }

        ValidationText(validationState)
    }
}

@Composable
private fun HabitPreview(draft: HabitDraft) {
    val accent = draft.colorTheme.composeColor()
    GlassPanel {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(accent.copy(alpha = 0.16f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(draft.icon.imageVector(), contentDescription = null, tint = accent)
            }
            Column {
                Text(draft.normalizedName.ifBlank { "Habit preview" }, color = Color.White, fontWeight = FontWeight.Bold)
                Text(draft.primaryCategory.displayName, color = Color.White.copy(alpha = 0.58f))
            }
        }
    }
}

@Composable
private fun IconCell(
    icon: HabitIcon,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .border(1.dp, if (selected) accent else Color.White.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
            .background(if (selected) accent.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.04f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
            .semantics { contentDescription = icon.displayName },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon.imageVector(), contentDescription = null, tint = if (selected) accent else Color.White.copy(alpha = 0.72f))
        Spacer(modifier = Modifier.height(6.dp))
        Text(icon.displayName, color = Color.White.copy(alpha = 0.72f), textAlign = TextAlign.Center)
    }
}

@Composable
private fun BinarySettingRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold)
            Text(description, color = Color.White.copy(alpha = 0.58f))
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ReminderEditorDialog(
    accent: Color,
    onDismiss: () -> Unit,
    onSave: (Reminder) -> Unit
) {
    var hour by remember { mutableStateOf("8") }
    var minute by remember { mutableStateOf("00") }
    var selectedDays by remember { mutableStateOf(defaultReminderDays()) }
    var reminderType by remember { mutableStateOf(ReminderType.STANDARD) }
    var snooze by remember { mutableStateOf<Int?>(10) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF050505),
        titleContentColor = Color.White,
        textContentColor = Color.White,
        title = { Text("Add reminder") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = hour,
                        onValueChange = { hour = it.filter(Char::isDigit).take(2) },
                        label = { Text("Hour") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = textFieldColors(accent),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minute,
                        onValueChange = { minute = it.filter(Char::isDigit).take(2) },
                        label = { Text("Min") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = textFieldColors(accent),
                        modifier = Modifier.weight(1f)
                    )
                }
                Text("Days", color = Color.White, fontWeight = FontWeight.Bold)
                ChipFlowRow {
                    DayOfWeek.values().forEach { day ->
                        GlowChip(
                            text = day.name.take(3).lowercase().replaceFirstChar { it.titlecase(Locale.getDefault()) },
                            selected = day in selectedDays,
                            accent = accent,
                            onClick = {
                                selectedDays = if (day in selectedDays) {
                                    selectedDays - day
                                } else {
                                    selectedDays + day
                                }
                            }
                        )
                    }
                }
                Text("Type", color = Color.White, fontWeight = FontWeight.Bold)
                ChipFlowRow {
                    listOf(ReminderType.STANDARD, ReminderType.SILENT, ReminderType.MOTIVATIONAL).forEach { type ->
                        GlowChip(
                            text = type.name.lowercase().replaceFirstChar { it.titlecase(Locale.getDefault()) },
                            selected = reminderType == type,
                            accent = accent,
                            onClick = { reminderType = type }
                        )
                    }
                }
                Text("Snooze", color = Color.White, fontWeight = FontWeight.Bold)
                ChipFlowRow {
                    listOf(null, 5, 10, 15, 30).forEach { value ->
                        GlowChip(
                            text = value?.let { "$it min" } ?: "Off",
                            selected = snooze == value,
                            accent = accent,
                            onClick = { snooze = value }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        Reminder(
                            hour = hour.toIntOrNull()?.coerceIn(0, 23) ?: 8,
                            minute = minute.toIntOrNull()?.coerceIn(0, 59) ?: 0,
                            days = selectedDays.ifEmpty { defaultReminderDays() },
                            enabled = true,
                            reminderType = reminderType,
                            snoozeMinutes = snooze
                        )
                    )
                }
            ) {
                Text("Save", color = accent, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.White.copy(alpha = 0.7f))
            }
        }
    )
}

@Composable
private fun ReminderRow(
    reminder: Reminder,
    accent: Color,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    GlassPanel {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Icon(Icons.Filled.Notifications, contentDescription = null, tint = accent)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "%02d:%02d".format(reminder.hour, reminder.minute),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = reminder.days.joinToString { it.name.take(3).lowercase().replaceFirstChar { char -> char.titlecase(Locale.getDefault()) } },
                    color = Color.White.copy(alpha = 0.58f)
                )
            }
            Switch(checked = reminder.enabled, onCheckedChange = onToggle)
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Remove reminder", tint = Color.White.copy(alpha = 0.5f))
            }
        }
    }
}

@Composable
private fun EmptyReminderState(accent: Color, onAdd: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.035f), RoundedCornerShape(24.dp))
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("No reminders yet", color = Color.White, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            "You can save without reminders or add one local schedule.",
            color = Color.White.copy(alpha = 0.56f),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(14.dp))
        GlowChip(text = "Add reminder", selected = true, accent = accent, onClick = onAdd)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomUnitSheet(
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var unit by remember { mutableStateOf("") }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF050505),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Custom unit", color = Color.White, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = unit,
                onValueChange = { unit = it.lowercase().filter(Char::isLetterOrDigit).take(10) },
                label = { Text("Unit") },
                placeholder = { Text("pomodoros") },
                singleLine = true,
                colors = textFieldColors(NeonCyan),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            PremiumButton(
                text = "Save unit",
                enabled = unit.isNotBlank(),
                accent = NeonCyan,
                onClick = { onSave(unit) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun DiscardDraftDialog(
    onDiscard: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF050505),
        title = { Text("Discard habit draft?", color = Color.White) },
        text = {
            Text("Your current habit setup will be removed from local draft storage.", color = Color.White.copy(alpha = 0.68f))
        },
        confirmButton = {
            TextButton(onClick = onDiscard) {
                Text("Discard", color = DisciplineRed, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Keep editing", color = NeonCyan)
            }
        }
    )
}

@Composable
private fun BottomActionBar(
    step: HabitCreationStep,
    enabled: Boolean,
    isSaving: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .padding(horizontal = 22.dp, vertical = 14.dp)
    ) {
        PremiumButton(
            text = when {
                isSaving -> "Saving..."
                step == HabitCreationStep.REMINDERS -> "Save Habit"
                else -> "Continue"
            },
            enabled = enabled,
            accent = accent,
            onClick = onClick
        )
    }
}

@Composable
private fun ValidationText(validationState: ValidationState) {
    val message = (validationState as? ValidationState.Invalid)?.issues?.firstOrNull()?.message
    if (message != null) {
        Text(message, color = DisciplineRed, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ChipFlowRow(
    modifier: Modifier = Modifier,
    horizontalSpacing: Dp = 8.dp,
    verticalSpacing: Dp = 8.dp,
    content: @Composable () -> Unit
) {
    Layout(
        content = content,
        modifier = modifier.fillMaxWidth()
    ) { measurables, constraints ->
        val horizontalGap = horizontalSpacing.roundToPx()
        val verticalGap = verticalSpacing.roundToPx()
        val placeables = measurables.map { measurable ->
            measurable.measure(constraints.copy(minWidth = 0))
        }
        val positions = ArrayList<Pair<Int, Int>>(placeables.size)

        var rowX = 0
        var rowY = 0
        var rowHeight = 0
        var contentWidth = 0

        placeables.forEach { placeable ->
            val shouldWrap = rowX > 0 && rowX + placeable.width > constraints.maxWidth
            if (shouldWrap) {
                contentWidth = maxOf(contentWidth, rowX - horizontalGap)
                rowX = 0
                rowY += rowHeight + verticalGap
                rowHeight = 0
            }

            positions += rowX to rowY
            rowX += placeable.width + horizontalGap
            rowHeight = maxOf(rowHeight, placeable.height)
        }

        contentWidth = maxOf(contentWidth, (rowX - horizontalGap).coerceAtLeast(0))
        val layoutWidth = if (constraints.hasBoundedWidth) {
            constraints.maxWidth
        } else {
            contentWidth.coerceIn(constraints.minWidth, constraints.maxWidth)
        }
        val layoutHeight = (rowY + rowHeight).coerceIn(constraints.minHeight, constraints.maxHeight)

        layout(layoutWidth, layoutHeight) {
            placeables.forEachIndexed { index, placeable ->
                val (x, y) = positions[index]
                placeable.placeRelative(x, y)
            }
        }
    }
}

@Composable
private fun textFieldColors(accent: Color) = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedLabelColor = accent,
    unfocusedLabelColor = Color.White.copy(alpha = 0.58f),
    focusedBorderColor = accent,
    unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
    cursorColor = accent,
    focusedContainerColor = Color.White.copy(alpha = 0.05f),
    unfocusedContainerColor = Color.White.copy(alpha = 0.035f),
    focusedPlaceholderColor = Color.White.copy(alpha = 0.35f),
    unfocusedPlaceholderColor = Color.White.copy(alpha = 0.35f)
)

private fun hasNotificationPermission(context: android.content.Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
