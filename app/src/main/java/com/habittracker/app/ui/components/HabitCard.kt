package com.habittracker.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habittracker.app.R
import com.habittracker.app.data.model.Habit
import com.habittracker.app.ui.theme.Amber
import com.habittracker.app.ui.theme.HabitTrackerTheme
import com.habittracker.app.ui.theme.Purple
import com.habittracker.app.ui.theme.Red
import com.habittracker.app.ui.theme.parseHabitColor
import com.habittracker.app.util.todayString
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// ── Layout constants ──────────────────────────────────────────────────────────

/** Combined width of the Edit + Delete action strip revealed on a left swipe. */
private val REVEAL_WIDTH = 160.dp

/** Fraction of reveal width that must be crossed to snap the card open. */
private const val SNAP_THRESHOLD = 0.35f

/** Fling velocity (px/s) that alone triggers a snap, regardless of distance. */
private const val FLING_VELOCITY = 600f

/**
 * A single habit row card with swipe-to-reveal edit and delete actions.
 *
 * **Interactions:**
 * - Tap the card or the check circle → toggle completion (or close swipe if open).
 * - Swipe left → reveals Edit (primary) and Delete (error) action buttons.
 * - Tap Edit button → closes swipe, fires [onEdit].
 * - Tap Delete button → closes swipe, fires [onDelete].
 * - Swipe right (while open) → closes swipe.
 *
 * Layout trick: The outer [Box] sizes itself to the [Card] (its only
 * non-`matchParentSize` child). A second child uses `matchParentSize()` to
 * overlay the action strip at exactly the card's height with no measurement
 * round-trip.
 */
@Composable
fun HabitCard(
    habit: Habit,
    onToggle: (String) -> Unit,
    onDelete: (String) -> Unit,
    onEdit: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density  = LocalDensity.current
    val revealPx = with(density) { REVEAL_WIDTH.toPx() }
    val scope    = rememberCoroutineScope()

    // Horizontal drag offset: 0f = closed, -revealPx = fully open.
    // Keyed on habit.id so the animation resets if this slot is reused.
    val offsetX = remember(habit.id) { Animatable(0f) }
    val isOpen  = offsetX.value < -4f

    // Snap helpers — shared by card tap and drag onDragStopped.
    fun snapOpen()  { scope.launch { offsetX.animateTo(-revealPx, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium)) } }
    fun snapClose() { scope.launch { offsetX.animateTo(0f,        spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium)) } }

    val accentColor = parseHabitColor(habit.color)

    val cardColor by animateColorAsState(
        targetValue = if (habit.completedToday) accentColor.copy(alpha = 0.08f)
                      else MaterialTheme.colorScheme.surface,
        label       = "cardColor",
    )

    val checkScale by animateFloatAsState(
        targetValue   = if (habit.completedToday) 1.0f else 0.9f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label         = "checkScale",
    )

    // 0→1 as card slides from closed to fully open; drives action button animation.
    val revealProgress = (-offsetX.value / revealPx).coerceIn(0f, 1f)

    Box(modifier = modifier.fillMaxWidth()) {

        // ── Action strip (drawn FIRST = behind the card in Z order) ──────
        //
        // matchParentSize() fills the dimensions the Box derived from the Card
        // (its only non-matchParentSize child), so the action strip is always
        // exactly as tall as the card — no onSizeChanged round-trip needed.
        Box(Modifier.matchParentSize()) {
            Row(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(REVEAL_WIDTH)
                    .fillMaxHeight()
                    // Inset the buttons so they float with breathing room on all sides.
                    // This means no edge of a button ever touches the card boundary,
                    // eliminating any sharp-corner artefact during the swipe.
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    // Fade + scale in as the card is dragged open.
                    .graphicsLayer {
                        alpha  = revealProgress
                        scaleX = 0.85f + 0.15f * revealProgress
                        scaleY = 0.85f + 0.15f * revealProgress
                    },
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {

                // ── Edit action ──────────────────────────────────────────
                // Each button is its own fully-rounded pill — no shared
                // background strip — so there are no sharp corners exposed
                // at any point during the swipe animation.
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Purple.copy(alpha = 0.15f))
                        .clickable {
                            snapClose()
                            onEdit(habit.id)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector        = Icons.Filled.Edit,
                            contentDescription = stringResource(R.string.edit_habit_description, habit.name),
                            tint               = Purple,
                            modifier           = Modifier.size(20.dp),
                        )
                        Text(
                            text  = stringResource(R.string.action_edit),
                            color = Purple,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }

                // ── Delete action ────────────────────────────────────────
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Red.copy(alpha = 0.15f))
                        .clickable {
                            snapClose()
                            onDelete(habit.id)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector        = Icons.Filled.Delete,
                            contentDescription = stringResource(R.string.delete_habit_description, habit.name),
                            tint               = Red,
                            modifier           = Modifier.size(20.dp),
                        )
                        Text(
                            text  = stringResource(R.string.action_delete),
                            color = Red,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        }

        // ── Sliding card (drawn SECOND = on top in Z order) ──────────────
        Card(
            // Tap the card: close swipe if open, otherwise toggle completion.
            onClick = { if (isOpen) snapClose() else onToggle(habit.id) },
            modifier = Modifier
                .fillMaxWidth()
                // Translate the card horizontally by the swipe offset.
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                // Horizontal drag gesture — constrained to [−revealPx, 0].
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        scope.launch {
                            offsetX.snapTo(
                                (offsetX.value + delta).coerceIn(-revealPx, 0f)
                            )
                        }
                    },
                    onDragStopped = { velocity ->
                        scope.launch {
                            val target = when {
                                velocity < -FLING_VELOCITY                         -> -revealPx // fast swipe left  → open
                                velocity >  FLING_VELOCITY                         -> 0f         // fast swipe right → close
                                -offsetX.value > revealPx * SNAP_THRESHOLD         -> -revealPx // past threshold   → open
                                else                                               -> 0f         // below threshold  → close
                            }
                            offsetX.animateTo(
                                target,
                                spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
                            )
                        }
                    },
                ),
            shape     = RoundedCornerShape(20.dp),
            colors    = CardDefaults.cardColors(containerColor = cardColor),
            // Completed cards use a near-transparent background, so a drop
            // shadow would render as a visible dark ring. Remove it entirely
            // for completed state; keep it for active cards.
            elevation = CardDefaults.cardElevation(
                defaultElevation = if (habit.completedToday) 0.dp else 2.dp
            ),
        ) {
            Row(
                modifier          = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {

                // ── Emoji icon circle ────────────────────────────────────
                Box(
                    modifier         = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = habit.icon, fontSize = 22.sp)
                }

                Spacer(modifier = Modifier.width(14.dp))

                // ── Name + streak ────────────────────────────────────────
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text  = habit.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color          = MaterialTheme.colorScheme.onSurface
                                .copy(alpha = if (habit.completedToday) 0.45f else 1f),
                            fontWeight     = FontWeight.SemiBold,
                            textDecoration = if (habit.completedToday) TextDecoration.LineThrough
                                             else TextDecoration.None,
                        ),
                    )
                    if (habit.streak > 0) {
                        Row(
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            modifier              = Modifier.padding(top = 2.dp),
                        ) {
                            Icon(
                                imageVector        = Icons.Filled.LocalFireDepartment,
                                contentDescription = stringResource(R.string.streak_description),
                                tint               = Amber,
                                modifier           = Modifier.size(14.dp),
                            )
                            Text(
                                text  = stringResource(R.string.day_streak, habit.streak),
                                style = MaterialTheme.typography.labelSmall.copy(color = Amber),
                            )
                        }
                    }
                }

                // ── Check / complete button ──────────────────────────────
                // The IconButton captures its own tap (closes the card's onClick
                // propagation), so it always directly toggles completion. When
                // the card is open, tapping the check circle still toggles —
                // an intentional affordance for quick marking while swiped.
                Box(
                    modifier = Modifier
                        .scale(checkScale)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (habit.completedToday) accentColor
                            else accentColor.copy(alpha = 0.15f)
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    IconButton(
                        onClick  = { onToggle(habit.id) },
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            imageVector        = Icons.Filled.Check,
                            contentDescription = if (habit.completedToday) stringResource(R.string.mark_incomplete)
                                                 else stringResource(R.string.mark_complete),
                            tint               = if (habit.completedToday) Color.White else accentColor,
                            modifier           = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

// ── Previews ─────────────────────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
private fun HabitCardPreview() {
    HabitTrackerTheme {
        Column(
            modifier            = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HabitCard(
                habit    = Habit("1", "Morning Run", "🏃", "#3b82f6", streak = 5, lastCompletedDate = null),
                onToggle = {},
                onDelete = {},
                onEdit   = {},
            )
            HabitCard(
                habit    = Habit("2", "Read 30 min", "📚", "#8b5cf6", streak = 12,
                    lastCompletedDate = todayString()),
                onToggle = {},
                onDelete = {},
                onEdit   = {},
            )
        }
    }
}
