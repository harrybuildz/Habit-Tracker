package com.habittracker.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habittracker.app.R
import com.habittracker.app.ui.theme.Amber
import com.habittracker.app.ui.theme.Blue
import com.habittracker.app.ui.theme.Green
import com.habittracker.app.ui.theme.HabitTrackerTheme
import com.habittracker.app.ui.theme.Purple
import com.habittracker.app.ui.viewmodel.HabitsUiState

/**
 * Three stat cards (Habits count, Today %, Total streak) and the
 * "All done!" celebration banner — exactly matching the original web layout.
 *
 * Fully stateless: receives a [HabitsUiState] snapshot, no ViewModel reference.
 */
@Composable
fun StatsSection(
    uiState: HabitsUiState,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {

        // ── Three stat cards side by side ────────────────────────────────
        Row(
            modifier            = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StatCard(
                modifier    = Modifier.weight(1f),
                value       = uiState.habits.size.toString(),
                label       = stringResource(R.string.stat_habits),
                accentColor = Blue,
            )
            StatCard(
                modifier    = Modifier.weight(1f),
                value       = "${uiState.completionRate}%",
                label       = stringResource(R.string.stat_completed),
                accentColor = Green,
            )
            StatCard(
                modifier    = Modifier.weight(1f),
                value       = uiState.totalStreak.toString(),
                label       = stringResource(R.string.stat_streak),
                accentColor = Amber,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = Amber,
                        modifier = Modifier.size(18.dp),
                    )
                },
            )
        }

        // ── "All done!" celebration banner ───────────────────────────────
        AnimatedVisibility(
            visible = uiState.allDone,
            enter   = fadeIn() + slideInVertically { it / 2 },
            exit    = fadeOut(),
        ) {
            CelebrationBanner()
        }
    }
}

// ── Private sub-composables ──────────────────────────────────────────────────

@Composable
private fun StatCard(
    value: String,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    Card(
        modifier  = modifier,
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier              = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment   = Alignment.CenterHorizontally,
            verticalArrangement   = Arrangement.spacedBy(4.dp),
        ) {
            // Value row (optional leading icon + number/text)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                leadingIcon?.invoke()
                Text(
                    text       = value,
                    style      = MaterialTheme.typography.headlineMedium.copy(
                        color      = accentColor,
                        fontSize   = 26.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
            Text(
                text  = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                ),
            )
        }
    }
}

@Composable
private fun CelebrationBanner() {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(containerColor = Blue),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment     = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector        = Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint               = Color.White,
                modifier           = Modifier
                    .padding(end = 8.dp)
                    .size(24.dp),
            )
            Text(
                text  = stringResource(R.string.all_done_message),
                style = MaterialTheme.typography.titleMedium.copy(color = Color.White),
            )
        }
    }
}

// ── Previews ─────────────────────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
private fun StatsSectionPreview() {
    HabitTrackerTheme {
        Box(Modifier.padding(16.dp)) {
            StatsSection(
                uiState = HabitsUiState(habits = emptyList()),
            )
        }
    }
}
