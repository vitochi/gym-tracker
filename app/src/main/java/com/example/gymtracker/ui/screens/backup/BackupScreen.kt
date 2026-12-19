package com.example.gymtracker.ui.screens.backup

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.gymtracker.R
import com.example.gymtracker.ui.components.PlaceholderFeature
import com.example.gymtracker.ui.components.PlaceholderScreen

private val backupFeatures = listOf(
    PlaceholderFeature(
        titleRes = R.string.backup_feature_json_title,
        descriptionRes = R.string.backup_feature_json_body,
        icon = Icons.Outlined.Storage,
    ),
    PlaceholderFeature(
        titleRes = R.string.backup_feature_csv_title,
        descriptionRes = R.string.backup_feature_csv_body,
        icon = Icons.Outlined.TableChart,
    ),
    PlaceholderFeature(
        titleRes = R.string.backup_feature_offline_title,
        descriptionRes = R.string.backup_feature_offline_body,
        icon = Icons.Outlined.CloudOff,
    ),
)

@Composable
fun BackupScreen(modifier: Modifier = Modifier) {
    PlaceholderScreen(
        titleRes = R.string.backup_title,
        descriptionRes = R.string.backup_description,
        features = backupFeatures,
        footnoteRes = R.string.backup_footnote,
        modifier = modifier,
    )
}
