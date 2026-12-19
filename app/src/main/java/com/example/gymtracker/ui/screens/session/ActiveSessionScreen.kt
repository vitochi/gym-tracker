package com.example.gymtracker.ui.screens.session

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.UnfoldLess
import androidx.compose.material.icons.outlined.UnfoldMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gymtracker.GymApplication
import com.example.gymtracker.R
import com.example.gymtracker.data.local.entity.WorkoutSessionEntity
import com.example.gymtracker.data.local.entity.WorkoutSetEntity
import com.example.gymtracker.domain.model.EquipmentType
import com.example.gymtracker.domain.model.SetEntry
import com.example.gymtracker.domain.session.ComparisonOutcome
import com.example.gymtracker.domain.session.SessionComparison
import com.example.gymtracker.domain.session.SetComparison
import com.example.gymtracker.domain.weight.WeightCalculator
import com.example.gymtracker.ui.activeSessionViewModelFactory
import com.example.gymtracker.ui.components.ExerciseTechniqueCard
import com.example.gymtracker.ui.components.ExerciseTechniques
import com.example.gymtracker.ui.text.formatDecimal
import com.example.gymtracker.ui.text.formatDuration
import com.example.gymtracker.ui.text.formatSignedDecimal
import com.example.gymtracker.ui.text.formatSignedInt
import com.example.gymtracker.ui.text.labelText
import com.example.gymtracker.ui.text.muscleGroupsLabel
import com.example.gymtracker.ui.text.repTargetSummary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/**
 * Sesión de entrenamiento en curso: series por ejercicio, referencia de la
 * última sesión y temporizador de descanso opcional.
 */
@Composable
fun ActiveSessionScreen(
    sessionId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val application = LocalContext.current.applicationContext as GymApplication
    val viewModel: ActiveSessionViewModel = viewModel(
        key = "active-session-$sessionId",
        factory = activeSessionViewModelFactory(application, sessionId),
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val closed by viewModel.closed.collectAsStateWithLifecycle()

    var showFinishDialog by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }

    LaunchedEffect(closed) {
        if (closed) onBack()
    }

    Column(modifier = modifier.fillMaxSize()) {
        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            state.loadFailed -> {
                LoadFailed(onBack = onBack)
            }

            else -> {
                val session = state.session
                if (session != null) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(
                            start = 24.dp,
                            top = 12.dp,
                            end = 24.dp,
                            bottom = 24.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        item(key = "header") {
                            SessionHeader(
                                session = session,
                                restEnabled = state.restEnabled,
                                restPresetSeconds = state.restPresetSeconds,
                                onRestEnabledChange = viewModel::onRestEnabledChange,
                                onRestPresetChange = viewModel::onRestPresetChange,
                                onFinish = { showFinishDialog = true },
                                onDiscard = { showDiscardDialog = true },
                                onBack = onBack,
                            )
                        }

                        if (state.closeFailed) {
                            item(key = "close-failed") {
                                ErrorCard(text = stringResource(R.string.session_active_close_error))
                            }
                        }

                        if (state.exercises.isEmpty()) {
                            item(key = "no-exercises") {
                                Surface(
                                    shape = MaterialTheme.shapes.large,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                ) {
                                    Text(
                                        text = stringResource(R.string.session_active_no_exercises),
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(16.dp),
                                    )
                                }
                            }
                        } else {
                            itemsIndexed(
                                items = state.exercises,
                                key = { _, item -> item.exercise.id },
                            ) { index, item ->
                                ExerciseSessionCard(
                                    position = index,
                                    item = item,
                                    onWeightChange = viewModel::onWeightChange,
                                    onRepsChange = viewModel::onRepsChange,
                                    onRpeChange = viewModel::onRpeChange,
                                    onLogSet = viewModel::logSet,
                                    onDeleteSet = viewModel::deleteSet,
                                )
                            }
                        }
                    }

                    state.restRemainingSeconds?.let { remaining ->
                        RestTimerBar(
                            remainingSeconds = remaining,
                            onSkip = viewModel::skipRest,
                        )
                    }
                }
            }
        }
    }

    if (showFinishDialog) {
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text(stringResource(R.string.session_active_finish_title)) },
            text = {
                Text(
                    stringResource(
                        if (state.hasSets) {
                            R.string.session_active_finish_body
                        } else {
                            R.string.session_active_finish_empty_body
                        },
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showFinishDialog = false
                        viewModel.finish()
                    },
                ) {
                    Text(stringResource(R.string.session_active_finish_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) {
                    Text(stringResource(R.string.session_active_cancel))
                }
            },
        )
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text(stringResource(R.string.session_active_discard_title)) },
            text = { Text(stringResource(R.string.session_active_discard_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        viewModel.discard()
                    },
                ) {
                    Text(
                        text = stringResource(R.string.session_active_discard_confirm),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text(stringResource(R.string.session_active_cancel))
                }
            },
        )
    }
}

@Composable
private fun SessionHeader(
    session: WorkoutSessionEntity,
    restEnabled: Boolean,
    restPresetSeconds: Int,
    onRestEnabledChange: (Boolean) -> Unit,
    onRestPresetChange: (Int) -> Unit,
    onFinish: () -> Unit,
    onDiscard: () -> Unit,
    onBack: () -> Unit,
) {
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.forLanguageTag("es")) }
    val startedAt = remember(session.startedAt) {
        timeFormatter.format(Date(session.startedAt))
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.session_active_back),
                )
            }
            Spacer(Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.routineName,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = session.dayName,
                    style = MaterialTheme.typography.headlineSmall,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.session_active_started_at, startedAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(12.dp))
            FilledTonalButton(
                onClick = onFinish,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.session_active_finish))
            }
        }

        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Timer,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.session_rest_title),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = restEnabled,
                        onCheckedChange = onRestEnabledChange,
                    )
                }
                if (restEnabled) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(60, 90, 120).forEach { seconds ->
                            FilterChip(
                                selected = seconds == restPresetSeconds,
                                onClick = { onRestPresetChange(seconds) },
                                label = {
                                    Text(
                                        stringResource(
                                            R.string.session_rest_preset,
                                            seconds,
                                        ),
                                    )
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }
                }
            }
        }

        TextButton(
            onClick = onDiscard,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text(
                text = stringResource(R.string.session_active_discard),
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun ExerciseSessionCard(
    position: Int,
    item: SessionExerciseState,
    onWeightChange: (String, Int, String) -> Unit,
    onRepsChange: (String, Int, String) -> Unit,
    onRpeChange: (String, Int, String) -> Unit,
    onLogSet: (String, Int) -> Unit,
    onDeleteSet: (String) -> Unit,
) {
    val exercise = item.exercise
    val technique = remember(exercise.name, exercise.techniqueKey) {
        ExerciseTechniques.forExercise(exercise)
    }
    var techniqueExpanded by rememberSaveable(exercise.id) { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(32.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = (position + 1).toString(),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = exerciseMeta(item),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (technique != null) {
                    IconButton(
                        onClick = { techniqueExpanded = !techniqueExpanded },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = if (techniqueExpanded) {
                                Icons.Outlined.UnfoldLess
                            } else {
                                Icons.Outlined.UnfoldMore
                            },
                            contentDescription = stringResource(
                                if (techniqueExpanded) {
                                    R.string.session_technique_hide
                                } else {
                                    R.string.session_technique_show
                                },
                            ),
                        )
                    }
                }
            }

            val repsSummary = repTargetSummary(
                mode = exercise.repMode,
                repsMin = exercise.targetRepsMin,
                repsMax = exercise.targetRepsMax,
            )
            val summary = stringResource(
                R.string.routine_exercise_summary_value,
                exercise.targetSets,
                repsSummary,
            )
            val rpeSummary = exercise.targetRpe?.let { rpe ->
                stringResource(R.string.routine_exercise_rpe, formatDecimal(rpe))
            }
            Text(
                text = listOfNotNull(summary, rpeSummary).joinToString(" · "),
                style = MaterialTheme.typography.labelLarge,
            )
            Text(
                text = loadSummary(item),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (technique != null && techniqueExpanded) {
                ExerciseTechniqueCard(
                    title = exercise.name,
                    cue = stringResource(technique.cueRes),
                    assetPath = technique.assetPath,
                    contentDescription = stringResource(technique.contentDescriptionRes),
                )
            }

            val previousReference = item.comparison
                ?.takeIf { item.loggedSets.size >= exercise.targetSets }
            previousReference?.let { comparison ->
                ComparisonSummary(comparison = comparison)
            }

            val comparisonBySet = item.comparison?.sets.orEmpty().associateBy { it.setNumber }
            for (setNumber in 1..exercise.targetSets) {
                val logged = item.loggedBySetNumber[setNumber]
                if (logged != null) {
                    LoggedSetRow(
                        setNumber = setNumber,
                        logged = logged,
                        comparison = comparisonBySet[setNumber],
                        onDelete = { onDeleteSet(logged.id) },
                    )
                } else {
                    SetInputRow(
                        exerciseId = exercise.id,
                        setNumber = setNumber,
                        input = item.inputs.getOrNull(setNumber - 1) ?: SetInputState(),
                        previous = item.previousBySetNumber[setNumber],
                        unitLabel = exercise.weightUnit.labelText(),
                        targetRpe = exercise.targetRpe,
                        onWeightChange = onWeightChange,
                        onRepsChange = onRepsChange,
                        onRpeChange = onRpeChange,
                        onLog = onLogSet,
                    )
                }
            }
        }
    }
}

@Composable
private fun exerciseMeta(item: SessionExerciseState): String {
    val muscles = muscleGroupsLabel(item.exercise.muscleGroups)
    return if (muscles.isNotEmpty()) {
        "$muscles · ${item.exercise.equipmentType.labelText()}"
    } else {
        item.exercise.equipmentType.labelText()
    }
}

@Composable
private fun loadSummary(item: SessionExerciseState): String = when (item.exercise.equipmentType) {
    EquipmentType.MACHINE -> stringResource(
        R.string.routine_exercise_machine_load,
        item.exercise.weightUnit.labelText(),
    )

    EquipmentType.FREE_WEIGHT -> stringResource(
        R.string.routine_exercise_load,
        item.exercise.weightUnit.labelText(),
        item.exercise.weightLoadMode.labelText(),
    )
}

@Composable
private fun ComparisonSummary(comparison: SessionComparison) {
    val volume = comparison.volumeKilogramsDelta
    val text = when (comparison.outcome) {
        ComparisonOutcome.IMPROVED -> stringResource(
            R.string.session_comparison_improved,
            formatDecimal(volume?.let { abs(it) } ?: 0.0),
        )

        ComparisonOutcome.WORSE -> stringResource(
            R.string.session_comparison_worse,
            formatDecimal(volume?.let { abs(it) } ?: 0.0),
        )

        ComparisonOutcome.EQUAL -> stringResource(R.string.session_comparison_equal)
        ComparisonOutcome.NO_REFERENCE -> stringResource(R.string.session_comparison_first)
    }
    val (tint, icon) = when (comparison.outcome) {
        ComparisonOutcome.IMPROVED -> MaterialTheme.colorScheme.primary to Icons.Outlined.TrendingUp
        ComparisonOutcome.WORSE -> MaterialTheme.colorScheme.error to Icons.Outlined.TrendingDown
        ComparisonOutcome.EQUAL -> MaterialTheme.colorScheme.onSurfaceVariant to Icons.Outlined.Remove
        ComparisonOutcome.NO_REFERENCE -> MaterialTheme.colorScheme.onSurfaceVariant to Icons.Outlined.Info
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = tint,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun LoggedSetRow(
    setNumber: Int,
    logged: WorkoutSetEntity,
    comparison: SetComparison?,
    onDelete: () -> Unit,
) {
    val previousDisplayWeight = comparison?.previous?.let {
        WeightCalculator.displayWeight(
            totalKilograms = it.totalKilograms,
            unit = logged.weightUnit,
            mode = logged.weightLoadMode,
        )
    }
    val displayWeightDelta = previousDisplayWeight?.let { logged.weight - it }
    val syntheticComparison = previousDisplayWeight != null &&
        displayWeightDelta != null &&
        abs(displayWeightDelta) < 0.005 &&
        comparison?.repsDelta == 0

    val deltaText: String
    val deltaTint: androidx.compose.ui.graphics.Color
    when {
        comparison == null || comparison.previous == null || displayWeightDelta == null -> {
            deltaText = stringResource(R.string.session_set_delta_none)
            deltaTint = MaterialTheme.colorScheme.onSurfaceVariant
        }

        syntheticComparison -> {
            deltaText = stringResource(R.string.session_set_delta_equal)
            deltaTint = MaterialTheme.colorScheme.onSurfaceVariant
        }

        else -> {
            val weightPart = if (abs(displayWeightDelta) >= 0.005) {
                stringResource(
                    R.string.session_set_delta_weight,
                    formatSignedDecimal(displayWeightDelta),
                    logged.weightUnit.labelText(),
                )
            } else {
                null
            }
            val repsPart = if (comparison.repsDelta != 0) {
                stringResource(
                    R.string.session_set_delta_reps,
                    formatSignedInt(comparison.repsDelta),
                )
            } else {
                null
            }
            deltaText = stringResource(
                R.string.session_set_delta,
                listOfNotNull(weightPart, repsPart).joinToString(" · "),
            )
            deltaTint = when (comparison.outcome) {
                ComparisonOutcome.IMPROVED -> MaterialTheme.colorScheme.primary
                ComparisonOutcome.WORSE -> MaterialTheme.colorScheme.error
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
        }
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 10.dp, end = 4.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.session_set_number, setNumber),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(
                            R.string.session_set_logged_value,
                            formatDecimal(logged.weight),
                            logged.weightUnit.labelText(),
                            logged.reps,
                        ),
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = deltaText,
                    style = MaterialTheme.typography.bodySmall,
                    color = deltaTint,
                    modifier = Modifier.padding(start = 24.dp),
                )
                logged.rpe?.let { rpe ->
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(
                            R.string.session_set_logged_rpe,
                            formatDecimal(rpe),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 24.dp),
                    )
                }
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(
                        R.string.session_set_delete,
                        setNumber,
                    ),
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun SetInputRow(
    exerciseId: String,
    setNumber: Int,
    input: SetInputState,
    previous: SetEntry?,
    unitLabel: String,
    targetRpe: Double?,
    onWeightChange: (String, Int, String) -> Unit,
    onRepsChange: (String, Int, String) -> Unit,
    onRpeChange: (String, Int, String) -> Unit,
    onLog: (String, Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.session_set_number, setNumber),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = if (previous != null) {
                    stringResource(
                        R.string.session_set_previous,
                        formatDecimal(previous.weight) + " " + previous.unit.labelText(),
                        previous.reps,
                    )
                } else {
                    stringResource(R.string.session_set_no_previous)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = input.weightText,
                onValueChange = { onWeightChange(exerciseId, setNumber, it) },
                label = { Text(stringResource(R.string.session_set_weight_label)) },
                suffix = { Text(unitLabel) },
                singleLine = true,
                isError = input.weightError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next,
                ),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = input.repsText,
                onValueChange = { onRepsChange(exerciseId, setNumber, it) },
                label = { Text(stringResource(R.string.session_set_reps_label)) },
                singleLine = true,
                isError = input.repsError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                modifier = Modifier.weight(1f),
            )
            FilledIconButton(
                onClick = { onLog(exerciseId, setNumber) },
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = stringResource(
                        R.string.session_set_log,
                        setNumber,
                    ),
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = input.rpeText,
                onValueChange = { onRpeChange(exerciseId, setNumber, it) },
                label = {
                    Text(
                        text = stringResource(R.string.session_set_rpe_label),
                        maxLines = 1,
                    )
                },
                singleLine = true,
                isError = input.rpeError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done,
                ),
                modifier = Modifier.weight(1f),
            )
            if (targetRpe != null) {
                Text(
                    text = stringResource(
                        R.string.session_set_rpe_target,
                        formatDecimal(targetRpe),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        when {
            input.weightError -> FieldError(stringResource(R.string.session_set_weight_error))
            input.repsError -> FieldError(stringResource(R.string.session_set_reps_error))
            input.rpeError -> FieldError(stringResource(R.string.session_set_rpe_error))
            input.saveFailed -> FieldError(stringResource(R.string.session_set_save_error))
        }
    }
}

@Composable
private fun FieldError(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
    )
}

@Composable
private fun RestTimerBar(
    remainingSeconds: Int,
    onSkip: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 3.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Timer,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.session_rest_running),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = formatDuration(remainingSeconds),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            TextButton(
                onClick = onSkip,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.session_rest_skip))
            }
        }
    }
}

@Composable
private fun ErrorCard(text: String) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Composable
private fun LoadFailed(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.session_active_load_error),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onBack,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.session_active_back))
        }
    }
}
