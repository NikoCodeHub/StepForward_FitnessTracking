package com.tracking.stepforward.presentation.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tracking.stepforward.domain.model.DailyActivity
import com.tracking.stepforward.presentation.theme.CalorieOrange
import com.tracking.stepforward.presentation.theme.DistanceBlue
import com.tracking.stepforward.presentation.theme.StepGreen
import java.text.SimpleDateFormat
import java.util.*

/**
 * History Screen zeigt historische Aktivitätsdaten.
 */
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HistoryContent(
        uiState = uiState,
        onPeriodChanged = viewModel::loadActivities,
        modifier = modifier
    )
}

@Composable
private fun HistoryContent(
    uiState: HistoryUiState,
    onPeriodChanged: (Period) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Text(
            text = "Verlauf",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Period Selector
        PeriodSelector(
            selectedPeriod = uiState.selectedPeriod,
            onPeriodSelected = onPeriodChanged
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Summary Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SummaryCard(
                title = "Schritte",
                value = uiState.totalSteps.toString(),
                color = StepGreen,
                modifier = Modifier.weight(1f)
            )
            SummaryCard(
                title = "Kalorien",
                value = String.format("%.0f", uiState.totalCalories),
                color = CalorieOrange,
                modifier = Modifier.weight(1f)
            )
            SummaryCard(
                title = "Distanz",
                value = String.format("%.1f km", uiState.totalDistance),
                color = DistanceBlue,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Activity List
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (uiState.activities.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Keine Aktivitäten gefunden",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.activities) { activity ->
                    ActivityItem(activity = activity)
                }
            }
        }
    }
}

@Composable
private fun PeriodSelector(
    selectedPeriod: Period,
    onPeriodSelected: (Period) -> Unit,
    modifier: Modifier = Modifier
) {
    ScrollableTabRow(
        selectedTabIndex = Period.values().indexOf(selectedPeriod),
        modifier = modifier
    ) {
        Period.values().forEach { period ->
            Tab(
                selected = period == selectedPeriod,
                onClick = { onPeriodSelected(period) },
                text = { Text(period.displayName) }
            )
        }
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun ActivityItem(
    activity: DailyActivity,
    modifier: Modifier = Modifier
) {
    val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.GERMAN)
    val date = dateFormat.format(Date(activity.timestamp))

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = date,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${activity.steps} Schritte",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = String.format("%.1f km", activity.distance),
                    style = MaterialTheme.typography.bodyMedium,
                    color = DistanceBlue
                )
                Text(
                    text = String.format("%.0f kcal", activity.calories),
                    style = MaterialTheme.typography.bodySmall,
                    color = CalorieOrange
                )
            }
        }
    }
}
