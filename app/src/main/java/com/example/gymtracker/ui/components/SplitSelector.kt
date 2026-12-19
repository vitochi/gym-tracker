package com.example.gymtracker.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.gymtracker.R
import com.example.gymtracker.domain.model.TrainingSplit

/** Selector de 3, 4 o 5 días con etiquetas que nunca se recortan. */
@Composable
fun SplitSelector(
    selected: TrainingSplit,
    onSelect: (TrainingSplit) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TrainingSplit.entries.forEach { split ->
            FilterChip(
                selected = split == selected,
                onClick = { onSelect(split) },
                label = {
                    Text(
                        text = stringResource(R.string.split_days, split.days),
                        maxLines = 1,
                    )
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}
