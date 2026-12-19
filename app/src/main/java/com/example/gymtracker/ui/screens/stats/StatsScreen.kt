package com.example.gymtracker.ui.screens.stats

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.History
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.gymtracker.R
import com.example.gymtracker.ui.components.PlaceholderFeature
import com.example.gymtracker.ui.components.PlaceholderScreen

private val statsFeatures = listOf(
    PlaceholderFeature(
        titleRes = R.string.stats_feature_top_title,
        descriptionRes = R.string.stats_feature_top_body,
        icon = Icons.AutoMirrored.Outlined.TrendingUp,
    ),
    PlaceholderFeature(
        titleRes = R.string.stats_feature_volume_title,
        descriptionRes = R.string.stats_feature_volume_body,
        icon = Icons.Outlined.BarChart,
    ),
    PlaceholderFeature(
        titleRes = R.string.stats_feature_history_title,
        descriptionRes = R.string.stats_feature_history_body,
        icon = Icons.Outlined.History,
    ),
)

@Composable
fun StatsScreen(modifier: Modifier = Modifier) {
    PlaceholderScreen(
        titleRes = R.string.stats_title,
        descriptionRes = R.string.stats_description,
        features = statsFeatures,
        footnoteRes = R.string.stats_footnote,
        modifier = modifier,
    )
}
