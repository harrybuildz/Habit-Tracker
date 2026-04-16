package com.habittracker.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.habittracker.app.R
import com.habittracker.app.data.model.Habit
import com.habittracker.app.ui.components.AddHabitBottomSheet
import com.habittracker.app.ui.components.EditHabitBottomSheet
import com.habittracker.app.ui.components.HabitCard
import com.habittracker.app.ui.components.StatsSection
import com.habittracker.app.ui.theme.Amber
import com.habittracker.app.ui.theme.Green
import com.habittracker.app.ui.theme.HabitTrackerTheme
import com.habittracker.app.ui.viewmodel.HabitsUiState
import com.habittracker.app.ui.viewmodel.HabitsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreen(
    viewModel: HabitsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    HabitsScreenContent(
        uiState  = uiState,
        onToggle = viewModel::toggleHabit,
        onDelete = viewModel::deleteHabit,
        onAdd    = viewModel::addHabit,
        onEdit   = viewModel::editHabit,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreenContent(
    uiState:  HabitsUiState,
    onToggle: (String) -> Unit,
    onDelete: (String) -> Unit,
    onAdd:    (name: String, icon: String, color: String) -> Unit,
    onEdit:   (habitId: String, name: String, icon: String, color: String) -> Unit,
) {
    var showAddSheet   by remember { mutableStateOf(false) }
    var editingHabit   by remember { mutableStateOf<Habit?>(null) }
    // Whether the "Completed today" section is expanded.
    var showCompleted  by remember { mutableStateOf(false) }

    val addSheetState  = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val editSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    // Split habits into active (not completed today) and completed-today buckets.
    val activeHabits    = uiState.habits.filter { !it.completedToday }
    val completedHabits = uiState.habits.filter {  it.completedToday }

    // When the completed list becomes empty (all un-completed or deleted), reset
    // the expand state to false so the section starts collapsed next time habits
    // are completed rather than reappearing already open.
    LaunchedEffect(completedHabits.isEmpty()) {
        if (completedHabits.isEmpty()) showCompleted = false
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier                = Modifier.fillMaxWidth(),
                        verticalAlignment       = Alignment.CenterVertically,
                        horizontalArrangement   = Arrangement.spacedBy(12.dp),
                    ) {
                        Image(
                            painter            = painterResource(R.drawable.ht_logo_transparent),
                            contentDescription = null,
                            modifier           = Modifier.size(48.dp),
                            contentScale       = ContentScale.Fit,
                            alignment        = Alignment.Center,
                        )
                        Text(
                            text  = stringResource(R.string.screen_subtitle),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(end = 8.dp),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            ),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor         = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface,
                ),
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddSheet = true },
                icon    = { Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.fab_add_habit_description)) },
                text    = { Text(stringResource(R.string.fab_add_habit)) },
                containerColor = Amber,
                contentColor = Color.White,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->

        when {
            uiState.isLoading -> {
                Box(
                    modifier         = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) { CircularProgressIndicator() }
            }

            // No habits created yet — show onboarding empty state.
            uiState.habits.isEmpty() -> {
                EmptyState(
                    modifier = Modifier.fillMaxSize().padding(innerPadding)
                )
            }

            else -> {
                LazyColumn(
                    modifier       = Modifier.fillMaxSize().padding(innerPadding),
                    contentPadding = PaddingValues(
                        start  = 16.dp,
                        end    = 16.dp,
                        top    = 16.dp,
                        bottom = 100.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // ── Stats ──────────────────────────────────────────────
                    item(key = "stats") {
                        StatsSection(uiState = uiState)
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // ── Active (incomplete) habits ─────────────────────────
                    // Each completing habit exits with an animateItem() animation.
                    items(
                        items = activeHabits,
                        key   = { it.id },
                    ) { habit ->
                        HabitCard(
                            habit    = habit,
                            onToggle = onToggle,
                            onDelete = onDelete,
                            onEdit   = { editingHabit = habit },
                            modifier = Modifier.animateItem(),
                        )
                    }

                    // ── Completed-today section ────────────────────────────
                    if (completedHabits.isNotEmpty()) {
                        item(key = "completed-header") {
                            CompletedSectionHeader(
                                count      = completedHabits.size,
                                isExpanded = showCompleted,
                                onClick    = { showCompleted = !showCompleted },
                                modifier   = Modifier.animateItem(),
                            )
                        }

                        // Completed habit cards — slightly dimmed to distinguish
                        // them from active habits.
                        if (showCompleted) {
                            items(
                                items = completedHabits,
                                // Distinct key prefix so Compose treats these as
                                // different items from when they were in activeHabits.
                                key   = { "c-${it.id}" },
                            ) { habit ->
                                HabitCard(
                                    habit    = habit,
                                    onToggle = onToggle,
                                    onDelete = onDelete,
                                    onEdit   = { editingHabit = habit },
                                    modifier = Modifier.animateItem(),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // ── Add sheet ─────────────────────────────────────────────────────────────
    if (showAddSheet) {
        AddHabitBottomSheet(
            sheetState = addSheetState,
            onAdd      = onAdd,
            onDismiss  = { showAddSheet = false },
        )
    }

    // ── Edit sheet ────────────────────────────────────────────────────────────
    editingHabit?.let { habit ->
        key(habit.id) {
            EditHabitBottomSheet(
                habit      = habit,
                sheetState = editSheetState,
                onSave     = { name, icon, color -> onEdit(habit.id, name, icon, color) },
                onDismiss  = { editingHabit = null },
            )
        }
    }
}

// ── Completed section header ──────────────────────────────────────────────────

@Composable
private fun CompletedSectionHeader(
    count: Int,
    isExpanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector        = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint               = Green,
                modifier           = Modifier.size(18.dp),
            )
            Text(
                text  = stringResource(R.string.completed_today_header, count),
                style = MaterialTheme.typography.labelLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                ),
            )
        }
        Icon(
            imageVector        = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
            contentDescription = if (isExpanded) stringResource(R.string.collapse_completed)
                               else stringResource(R.string.expand_completed),
            tint               = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
            modifier           = Modifier.size(20.dp),
        )
    }
}

// ── Empty state ───────────────────────────────────────────────────────────────

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Box(
        modifier         = modifier.padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text  = stringResource(R.string.empty_state_emoji),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = androidx.compose.ui.unit.TextUnit(
                        64f, androidx.compose.ui.unit.TextUnitType.Sp
                    )
                ),
            )
            Text(text = stringResource(R.string.empty_state_title), style = MaterialTheme.typography.titleLarge)
            Text(
                text  = stringResource(R.string.empty_state_body),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                ),
            )
        }
    }
}

// ── Previews ─────────────────────────────────────────────────────────────────

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HabitsScreenEmptyPreview() {
    HabitTrackerTheme {
        HabitsScreenContent(
            uiState  = HabitsUiState(habits = emptyList(), isLoading = false),
            onToggle = {},
            onDelete = {},
            onAdd    = { _, _, _ -> },
            onEdit   = { _, _, _, _ -> },
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HabitsScreenFilledPreview() {
    HabitTrackerTheme {
        HabitsScreenContent(
            uiState = HabitsUiState(
                habits = listOf(
                    Habit("1", "Morning Run", "🏃", "#3b82f6", 5,  null),
                    Habit("2", "Read 30 min", "📚", "#8b5cf6", 12, "2026-04-15"),
                    Habit("3", "Meditate",    "🧘", "#10b981", 3,  null),
                ),
                isLoading = false,
            ),
            onToggle = {},
            onDelete = {},
            onAdd    = { _, _, _ -> },
            onEdit   = { _, _, _, _ -> },
        )
    }
}
