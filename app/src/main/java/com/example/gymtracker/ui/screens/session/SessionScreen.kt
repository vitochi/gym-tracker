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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gymtracker.GymApplication
import com.example.gymtracker.R
import com.example.gymtracker.ui.sessionHomeViewModelFactory
import com.example.gymtracker.ui.text.labelText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Pestaña Entrenar: elige rutina y día para abrir una sesión, o continúa la que
 * quedó abierta. El registro de series vive en la pantalla de sesión activa.
 */
@Composable
fun SessionScreen(
    onOpenSession: (String) -> Unit,
    onOpenRoutines: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val application = LocalContext.current.applicationContext as GymApplication
    val viewModel: SessionHomeViewModel = viewModel(
        factory = sessionHomeViewModelFactory(application),
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val startedSessionId by viewModel.startedSessionId.collectAsStateWithLifecycle()

    LaunchedEffect(startedSessionId) {
        val sessionId = startedSessionId ?: return@LaunchedEffect
        viewModel.consumeStartedSession()
        onOpenSession(sessionId)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "header") {
            Column {
                Text(
                    text = stringResource(R.string.session_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.session_home_description),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        state.unfinishedSession?.let { unfinished ->
            item(key = "unfinished") {
                UnfinishedSessionCard(
                    summary = unfinished,
                    onContinue = { onOpenSession(unfinished.sessionId) },
                )
            }
        }

        if (state.startFailed) {
            item(key = "start-failed") {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                ) {
                    Text(
                        text = stringResource(R.string.session_home_start_error),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }

        if (state.isLoading) {
            item(key = "loading") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
        } else if (!state.hasRoutines) {
            item(key = "empty") {
                EmptySessionState(onOpenRoutines = onOpenRoutines)
            }
        } else {
            state.routines.forEach { routine ->
                item(key = "routine-${routine.id}") {
                    RoutineHeader(routine = routine)
                }
                items(items = routine.days, key = { day -> "day-${day.id}" }) { day ->
                    SessionDayCard(
                        day = day,
                        starting = state.startingDayId == day.id,
                        enabled = state.startingDayId == null && state.unfinishedSession == null,
                        onStart = { viewModel.startSession(routine, day) },
                    )
                }
            }
        }
    }
}

@Composable
private fun RoutineHeader(routine: SessionRoutineSummary) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
    ) {
        Text(
            text = routine.name,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f),
        )
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ) {
            Text(
                text = routine.split.labelText(),
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun SessionDayCard(
    day: SessionDaySummary,
    starting: Boolean,
    enabled: Boolean,
    onStart: () -> Unit,
) {
    val dateFormatter = remember { SimpleDateFormat("d MMM", Locale.forLanguageTag("es")) }
    val lastSession = remember(day.lastSessionAt) {
        day.lastSessionAt?.let { dateFormatter.format(Date(it)) }
    }
    val hasExercises = day.exerciseCount > 0
    val exercisesLabel = pluralStringResource(
        R.plurals.session_home_day_exercises,
        day.exerciseCount,
        day.exerciseCount,
    )
    val lastSessionLabel = lastSession?.let {
        stringResource(R.string.session_home_last_session, it)
    }
    val metaLabel = if (lastSessionLabel != null) {
        "$exercisesLabel · $lastSessionLabel"
    } else {
        exercisesLabel
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = day.name,
                    style = MaterialTheme.typography.titleMedium,
                )
                if (day.focus.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = day.focus,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = metaLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (hasExercises) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
                if (!hasExercises) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.session_home_day_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            FilledTonalButton(
                onClick = onStart,
                enabled = enabled && hasExercises,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                if (starting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.session_home_start))
                }
            }
        }
    }
}

@Composable
private fun UnfinishedSessionCard(
    summary: UnfinishedSessionSummary,
    onContinue: () -> Unit,
) {
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.forLanguageTag("es")) }
    val startedTime = remember(summary.startedAt) {
        timeFormatter.format(Date(summary.startedAt))
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.History,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.session_home_unfinished_title),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(
                    R.string.session_home_unfinished_body,
                    summary.routineName,
                    summary.dayName,
                    startedTime,
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.session_home_unfinished_note),
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(12.dp))
            FilledTonalButton(
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.session_home_continue))
            }
        }
    }
}

@Composable
private fun EmptySessionState(onOpenRoutines: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.FitnessCenter,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.session_home_empty_title),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.session_home_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onOpenRoutines,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.session_home_empty_action))
            }
        }
    }
}
