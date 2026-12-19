package com.example.gymtracker.ui.screens.routine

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gymtracker.GymApplication
import com.example.gymtracker.R
import com.example.gymtracker.domain.model.EquipmentType
import com.example.gymtracker.ui.components.SplitSelector
import com.example.gymtracker.ui.routineEditorViewModelFactory
import com.example.gymtracker.ui.text.formatDecimal
import com.example.gymtracker.ui.text.labelText
import com.example.gymtracker.ui.text.muscleGroupsLabel
import com.example.gymtracker.ui.text.repTargetSummary

/**
 * Editor de una rutina: nombre, división, días y ejercicios de cada día.
 *
 * El estado vive en [RoutineEditorViewModel]; esta pantalla solo pinta y envía
 * eventos. Al guardar correctamente se vuelve a la lista.
 */
@Composable
fun RoutineEditorScreen(
    routineId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val application = LocalContext.current.applicationContext as GymApplication
    val viewModel: RoutineEditorViewModel = viewModel(
        key = "routine-editor-$routineId",
        factory = routineEditorViewModelFactory(application, routineId),
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var dialogTarget by remember { mutableStateOf<ExerciseDialogTarget?>(null) }

    LaunchedEffect(state.saved) {
        if (state.saved) onBack()
    }

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 24.dp, top = 12.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "header") {
                EditorHeader(onBack = onBack)
            }

            when {
                state.isLoading -> item(key = "loading") {
                    LoadingBlock()
                }

                state.loadFailed -> item(key = "load-failed") {
                    LoadFailedBlock()
                }

                else -> {
                    item(key = "routine-name") {
                        OutlinedTextField(
                            value = state.routineName,
                            onValueChange = viewModel::onRoutineNameChange,
                            label = { Text(stringResource(R.string.routine_editor_name_label)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    item(key = "split") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.routine_editor_split_label),
                                style = MaterialTheme.typography.labelLarge,
                            )
                            SplitSelector(
                                selected = state.split,
                                onSelect = viewModel::onSplitChange,
                            )
                        }
                    }

                    if (state.days.isNotEmpty()) {
                        item(key = "day-tabs") {
                            PrimaryScrollableTabRow(
                                selectedTabIndex = state.selectedDayPosition.coerceIn(state.days.indices),
                                edgePadding = 0.dp,
                            ) {
                                state.days.forEachIndexed { index, day ->
                                    Tab(
                                        selected = index == state.selectedDayPosition,
                                        onClick = { viewModel.onSelectDay(index) },
                                        text = {
                                            Text(
                                                text = day.name.ifBlank {
                                                    stringResource(R.string.routine_editor_unnamed_day)
                                                },
                                                maxLines = 1,
                                                softWrap = false,
                                            )
                                        },
                                    )
                                }
                            }
                        }
                    }

                    val day = state.selectedDay
                    if (day != null) {
                        item(key = "day-fields-${day.dayIndex}") {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = day.name,
                                    onValueChange = {
                                        viewModel.onDayNameChange(state.selectedDayPosition, it)
                                    },
                                    label = {
                                        Text(stringResource(R.string.routine_editor_day_name_label))
                                    },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                OutlinedTextField(
                                    value = day.focus,
                                    onValueChange = {
                                        viewModel.onDayFocusChange(state.selectedDayPosition, it)
                                    },
                                    label = {
                                        Text(stringResource(R.string.routine_editor_day_focus_label))
                                    },
                                    placeholder = {
                                        Text(stringResource(R.string.routine_editor_day_focus_placeholder))
                                    },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }

                        item(key = "exercise-header-${day.dayIndex}") {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = stringResource(R.string.routine_editor_exercises_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = day.exercises.size.toString(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }

                        if (day.exercises.isEmpty()) {
                            item(key = "exercise-empty-${day.dayIndex}") {
                                Text(
                                    text = stringResource(R.string.routine_editor_empty_exercises),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            items(items = day.exercises, key = { it.localId }) { exercise ->
                                ExerciseCard(
                                    exercise = exercise,
                                    position = day.exercises.indexOfFirst {
                                        it.localId == exercise.localId
                                    },
                                    onEdit = { dialogTarget = ExerciseDialogTarget.Edit(exercise) },
                                    onDelete = { viewModel.removeExercise(exercise.localId) },
                                )
                            }
                        }

                        item(key = "add-exercise-${day.dayIndex}") {
                            OutlinedButton(
                                onClick = { dialogTarget = ExerciseDialogTarget.Add },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.routine_editor_add_exercise))
                            }
                        }
                    }

                    if (state.issues.isNotEmpty() || state.saveFailed) {
                        item(key = "issues") {
                            IssuesCard(
                                issues = state.issues.map { it.message },
                                saveFailed = state.saveFailed,
                            )
                        }
                    }
                }
            }
        }

        if (!state.isLoading && !state.loadFailed) {
            SaveBar(isSaving = state.isSaving, onSave = viewModel::save)
        }
    }

    val activeTarget = dialogTarget
    val selectedDay = state.selectedDay
    if (activeTarget != null && selectedDay != null) {
        val initial = (activeTarget as? ExerciseDialogTarget.Edit)?.exercise
        val existingNames = selectedDay.exercises
            .filter { it.localId != initial?.localId }
            .map { it.name.trim().lowercase() }
            .toSet()

        ExerciseEditorDialog(
            initial = initial,
            existingNames = existingNames,
            onDismiss = { dialogTarget = null },
            onConfirm = { exercise ->
                when (activeTarget) {
                    is ExerciseDialogTarget.Edit ->
                        viewModel.updateExercise(exercise.localId, exercise)

                    ExerciseDialogTarget.Add -> viewModel.addExercise(exercise)
                }
                dialogTarget = null
            },
        )
    }

    state.pendingSplit?.let { pending ->
        AlertDialog(
            onDismissRequest = viewModel::cancelSplitChange,
            title = { Text(stringResource(R.string.routine_editor_split_confirm_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.routine_editor_split_confirm_body,
                        pending.days,
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmSplitChange) {
                    Text(stringResource(R.string.routine_editor_split_confirm_action))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelSplitChange) {
                    Text(stringResource(R.string.routine_editor_split_confirm_cancel))
                }
            },
        )
    }
}

@Composable
private fun EditorHeader(onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = stringResource(R.string.routine_editor_back),
            )
        }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = stringResource(R.string.routine_editor_title),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = stringResource(R.string.routine_editor_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ExerciseCard(
    exercise: ExerciseEditorState,
    position: Int,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 12.dp, end = 4.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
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
                    text = "${muscleGroupsLabel(exercise.muscleGroups)} · ${exercise.equipmentType.labelText()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(2.dp))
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
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = loadSummary(exercise),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column {
                IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = stringResource(
                            R.string.routine_editor_edit_exercise,
                            exercise.name,
                        ),
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(
                            R.string.routine_editor_delete_exercise,
                            exercise.name,
                        ),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Composable
private fun loadSummary(exercise: ExerciseEditorState): String = when (exercise.equipmentType) {
    EquipmentType.MACHINE -> stringResource(
        R.string.routine_exercise_machine_load,
        exercise.weightUnit.labelText(),
    )

    EquipmentType.FREE_WEIGHT -> stringResource(
        R.string.routine_exercise_load,
        exercise.weightUnit.labelText(),
        exercise.weightLoadMode.labelText(),
    )
}

@Composable
private fun IssuesCard(issues: List<String>, saveFailed: Boolean) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = stringResource(R.string.routine_editor_issues_title),
                style = MaterialTheme.typography.titleSmall,
            )
            issues.forEach { issue ->
                Text(text = issue, style = MaterialTheme.typography.bodySmall)
            }
            if (saveFailed) {
                Text(
                    text = stringResource(R.string.routine_editor_save_error),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun SaveBar(isSaving: Boolean, onSave: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 3.dp,
    ) {
        Button(
            onClick = onSave,
            enabled = !isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .heightIn(min = 52.dp),
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = LocalContentColor.current,
                )
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = stringResource(
                    if (isSaving) R.string.routine_editor_saving else R.string.routine_editor_save,
                ),
            )
        }
    }
}

@Composable
private fun LoadingBlock() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun LoadFailedBlock() {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
    ) {
        Text(
            text = stringResource(R.string.routine_editor_load_error),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(16.dp),
        )
    }
}

private sealed interface ExerciseDialogTarget {
    data object Add : ExerciseDialogTarget

    data class Edit(val exercise: ExerciseEditorState) : ExerciseDialogTarget
}
