package com.example.gymtracker.ui.screens.routine

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.gymtracker.R
import com.example.gymtracker.domain.model.EquipmentType
import com.example.gymtracker.domain.model.MuscleGroup
import com.example.gymtracker.domain.model.RepTargetMode
import com.example.gymtracker.domain.model.WeightLoadMode
import com.example.gymtracker.domain.model.WeightUnit
import com.example.gymtracker.domain.validation.RoutineValidator
import com.example.gymtracker.ui.text.formatDecimal
import com.example.gymtracker.ui.text.labelText
import com.example.gymtracker.ui.text.muscleGroupsLabel
import com.example.gymtracker.ui.text.parseDecimal
import java.util.UUID

/**
 * Formulario para crear o editar un ejercicio del día seleccionado.
 *
 * Se muestra a pantalla completa para que quepan todos los campos y el
 * contenido pueda desplazarse con claridad en teléfonos compactos. El modo de
 * carga solo aplica a peso libre: en máquina siempre se registra la carga total
 * de la pila.
 */
@Composable
fun ExerciseEditorDialog(
    initial: ExerciseEditorState?,
    existingNames: Set<String>,
    onDismiss: () -> Unit,
    onConfirm: (ExerciseEditorState) -> Unit,
) {
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var muscleGroups by remember(initial) {
        mutableStateOf(initial?.muscleGroups.orEmpty())
    }
    var equipment by remember(initial) {
        mutableStateOf(initial?.equipmentType ?: EquipmentType.FREE_WEIGHT)
    }
    var unit by remember(initial) { mutableStateOf(initial?.weightUnit ?: WeightUnit.KG) }
    var loadMode by remember(initial) {
        mutableStateOf(initial?.weightLoadMode ?: WeightLoadMode.TOTAL)
    }
    var repMode by remember(initial) {
        mutableStateOf(initial?.repMode ?: RepTargetMode.RANGE)
    }
    var setsText by remember(initial) { mutableStateOf(initial?.targetSets?.toString() ?: "3") }
    var repsMinText by remember(initial) {
        mutableStateOf(initial?.targetRepsMin?.toString() ?: "8")
    }
    var repsMaxText by remember(initial) {
        mutableStateOf(initial?.targetRepsMax?.toString() ?: "12")
    }
    var rpeText by remember(initial) {
        mutableStateOf(initial?.targetRpe?.let { formatDecimal(it) }.orEmpty())
    }
    var pickerOpen by remember { mutableStateOf(false) }

    val sets = setsText.toIntOrNull()
    val repsMin = repsMinText.toIntOrNull()
    val repsMax = repsMaxText.toIntOrNull()
    val rpe = if (rpeText.isBlank()) null else parseDecimal(rpeText)

    val nameError = name.isBlank()
    val duplicateError = name.trim().lowercase() in existingNames
    val muscleGroupsError = muscleGroups.isEmpty()
    val setsError = sets == null || sets !in RoutineValidator.MIN_SETS..RoutineValidator.MAX_SETS
    val repsError = if (repMode == RepTargetMode.FIXED) {
        repsMin == null || repsMin !in RoutineValidator.MIN_REPS..RoutineValidator.MAX_REPS
    } else {
        repsMin == null ||
            repsMax == null ||
            repsMin !in RoutineValidator.MIN_REPS..RoutineValidator.MAX_REPS ||
            repsMax !in RoutineValidator.MIN_REPS..RoutineValidator.MAX_REPS ||
            repsMax < repsMin
    }
    val rpeError = rpeText.isNotBlank() &&
        (rpe == null || !RoutineValidator.isValidRpe(rpe))
    val canSave = !nameError &&
        !duplicateError &&
        !muscleGroupsError &&
        !setsError &&
        !repsError &&
        !rpeError

    val submit: () -> Unit = {
        if (sets != null && repsMin != null && !muscleGroupsError) {
            onConfirm(
                ExerciseEditorState(
                    localId = initial?.localId ?: UUID.randomUUID().toString(),
                    name = name.trim(),
                    muscleGroups = muscleGroups,
                    equipmentType = equipment,
                    weightUnit = unit,
                    weightLoadMode = if (equipment == EquipmentType.MACHINE) {
                        WeightLoadMode.TOTAL
                    } else {
                        loadMode
                    },
                    targetSets = sets,
                    targetRepsMin = repsMin,
                    targetRepsMax = if (repMode == RepTargetMode.FIXED) {
                        repsMin
                    } else {
                        repsMax ?: repsMin
                    },
                    repMode = repMode,
                    targetRpe = rpe,
                    techniqueKey = initial?.techniqueKey,
                ),
            )
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, top = 8.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(
                            if (initial == null) {
                                R.string.exercise_add_title
                            } else {
                                R.string.exercise_edit_title
                            },
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.exercise_cancel),
                        )
                    }
                }

                HorizontalDivider()

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(stringResource(R.string.exercise_name_label)) },
                        placeholder = { Text(stringResource(R.string.exercise_name_placeholder)) },
                        singleLine = true,
                        isError = nameError || duplicateError,
                        supportingText = when {
                            nameError -> {
                                { Text(stringResource(R.string.exercise_name_error)) }
                            }

                            duplicateError -> {
                                { Text(stringResource(R.string.exercise_name_duplicate)) }
                            }

                            else -> null
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )

                    MuscleGroupsField(
                        selected = muscleGroups,
                        isError = muscleGroupsError,
                        onEdit = { pickerOpen = true },
                    )

                    ChipGroup(
                        label = stringResource(R.string.exercise_rep_mode_label),
                        options = RepTargetMode.entries,
                        selected = repMode,
                        onSelected = { repMode = it },
                        labelFor = { it.labelText() },
                        stacked = true,
                    )

                    if (repMode == RepTargetMode.RANGE) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NumberField(
                                value = setsText,
                                onValueChange = { setsText = it },
                                label = stringResource(R.string.exercise_sets_label),
                                isError = setsError,
                                modifier = Modifier.weight(1f),
                            )
                            NumberField(
                                value = repsMinText,
                                onValueChange = { repsMinText = it },
                                label = stringResource(R.string.exercise_reps_min_label),
                                isError = repsError,
                                modifier = Modifier.weight(1f),
                            )
                            NumberField(
                                value = repsMaxText,
                                onValueChange = { repsMaxText = it },
                                label = stringResource(R.string.exercise_reps_max_label),
                                isError = repsError,
                                imeAction = ImeAction.Done,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NumberField(
                                value = setsText,
                                onValueChange = { setsText = it },
                                label = stringResource(R.string.exercise_sets_label),
                                isError = setsError,
                                modifier = Modifier.weight(1f),
                            )
                            NumberField(
                                value = repsMinText,
                                onValueChange = { repsMinText = it },
                                label = stringResource(R.string.exercise_reps_fixed_label),
                                isError = repsError,
                                imeAction = ImeAction.Done,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    if (setsError) {
                        Text(
                            text = stringResource(R.string.exercise_sets_error),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    if (repsError) {
                        Text(
                            text = stringResource(
                                if (repMode == RepTargetMode.FIXED) {
                                    R.string.exercise_reps_fixed_error
                                } else {
                                    R.string.exercise_reps_error
                                },
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }

                    RpeField(
                        value = rpeText,
                        onValueChange = { rpeText = it },
                        isError = rpeError,
                        onPresetSelected = { preset -> rpeText = formatDecimal(preset) },
                        onClear = { rpeText = "" },
                    )

                    HorizontalDivider()

                    Text(
                        text = stringResource(R.string.exercise_details_title),
                        style = MaterialTheme.typography.titleSmall,
                    )

                    ChipGroup(
                        label = stringResource(R.string.exercise_equipment_label),
                        options = EquipmentType.entries,
                        selected = equipment,
                        onSelected = { equipment = it },
                        labelFor = { it.labelText() },
                    )

                    ChipGroup(
                        label = stringResource(R.string.exercise_weight_unit_label),
                        options = WeightUnit.entries,
                        selected = unit,
                        onSelected = { unit = it },
                        labelFor = { it.labelText() },
                    )

                    if (equipment == EquipmentType.FREE_WEIGHT) {
                        ChipGroup(
                            label = stringResource(R.string.exercise_load_mode_label),
                            options = WeightLoadMode.entries,
                            selected = loadMode,
                            onSelected = { loadMode = it },
                            labelFor = { it.labelText() },
                            stacked = true,
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.exercise_machine_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.exercise_cancel))
                    }
                    Button(
                        onClick = submit,
                        enabled = canSave,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.exercise_save))
                    }
                }
            }
        }
    }

    if (pickerOpen) {
        MuscleGroupPickerDialog(
            selected = muscleGroups,
            onToggle = { group ->
                muscleGroups = if (group in muscleGroups) {
                    muscleGroups - group
                } else {
                    muscleGroups + group
                }
            },
            onDismiss = { pickerOpen = false },
        )
    }
}

@Composable
private fun MuscleGroupsField(
    selected: List<MuscleGroup>,
    isError: Boolean,
    onEdit: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(R.string.exercise_muscle_groups_label),
            style = MaterialTheme.typography.labelLarge,
        )
        OutlinedButton(
            onClick = onEdit,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            Text(
                text = if (selected.isEmpty()) {
                    stringResource(R.string.exercise_muscle_groups_choose)
                } else {
                    stringResource(R.string.exercise_muscle_groups_edit, selected.size)
                },
                textAlign = TextAlign.Start,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.Outlined.ExpandMore,
                contentDescription = null,
            )
        }
        Text(
            text = when {
                isError -> stringResource(R.string.exercise_muscle_groups_error)
                selected.isEmpty() -> stringResource(R.string.exercise_muscle_groups_hint)
                else -> muscleGroupsLabel(selected)
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (isError) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}

@Composable
private fun MuscleGroupPickerDialog(
    selected: List<MuscleGroup>,
    onToggle: (MuscleGroup) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.exercise_muscle_groups_label)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MuscleGroup.entries.forEach { group ->
                        FilterChip(
                            selected = group in selected,
                            onClick = { onToggle(group) },
                            label = { Text(group.labelText()) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.exercise_muscle_groups_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.exercise_muscle_picker_done))
            }
        },
    )
}

@Composable
private fun RpeField(
    value: String,
    onValueChange: (String) -> Unit,
    isError: Boolean,
    onPresetSelected: (Double) -> Unit,
    onClear: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = { input ->
                val normalized = input.replace('.', ',')
                if (normalized.length <= 4 &&
                    normalized.all { it.isDigit() || it == ',' } &&
                    normalized.count { it == ',' } <= 1
                ) {
                    onValueChange(normalized)
                }
            },
            label = { Text(stringResource(R.string.exercise_rpe_label), maxLines = 2) },
            placeholder = { Text(stringResource(R.string.exercise_rpe_placeholder)) },
            singleLine = true,
            isError = isError,
            supportingText = {
                Text(
                    stringResource(
                        if (isError) R.string.exercise_rpe_error else R.string.exercise_rpe_hint,
                    ),
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Done,
            ),
            trailingIcon = if (value.isNotBlank()) {
                {
                    TextButton(onClick = onClear) {
                        Text(stringResource(R.string.exercise_rpe_remove))
                    }
                }
            } else {
                null
            },
            modifier = Modifier.fillMaxWidth(),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RPE_PRESETS.forEach { preset ->
                val presetText = formatDecimal(preset)
                FilterChip(
                    selected = value == presetText,
                    onClick = { onPresetSelected(preset) },
                    label = { Text(presetText) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }
    }
}

private val RPE_PRESETS = listOf(6.0, 7.0, 7.5, 8.0, 8.5, 9.0, 10.0)

@Composable
private fun <T> ChipGroup(
    label: String,
    options: List<T>,
    selected: T,
    onSelected: (T) -> Unit,
    labelFor: @Composable (T) -> String,
    stacked: Boolean = false,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
        )
        if (stacked) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEach { option ->
                    FilterChip(
                        selected = option == selected,
                        onClick = { onSelected(option) },
                        label = { Text(labelFor(option)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                options.forEach { option ->
                    FilterChip(
                        selected = option == selected,
                        onClick = { onSelected(option) },
                        label = { Text(labelFor(option)) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isError: Boolean,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Next,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            if (input.length <= 3 && input.all { it.isDigit() }) onValueChange(input)
        },
        label = { Text(label, maxLines = 1) },
        singleLine = true,
        isError = isError,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = imeAction,
        ),
        modifier = modifier,
    )
}
