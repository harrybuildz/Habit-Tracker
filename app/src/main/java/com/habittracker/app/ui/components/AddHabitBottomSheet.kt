package com.habittracker.app.ui.components

import android.view.inputmethod.InputMethodManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habittracker.app.R
import com.habittracker.app.data.model.Habit
import com.habittracker.app.ui.theme.colorToHex
import com.habittracker.app.ui.theme.HabitTrackerTheme
import com.habittracker.app.ui.theme.habitColorOptions

// ── Preset options ────────────────────────────────────────────────────────────

private val PRESET_EMOJIS = buildList {
    add("💪"); add("🏃"); add("📚"); add("🧘"); add("💧"); add("🥗"); add("😴"); add("🎯")
    add("🎸"); add("✍️"); add("🧹"); add("💊"); add("🌱"); add("🏋️"); add("🚴"); add("🧠")
    add("🎨"); add("🍎"); add("☕"); add("🌅"); add("💻"); add("🥾"); add("😌")
}

// ── Public API ────────────────────────────────────────────────────────────────

/**
 * Bottom sheet for creating a new habit.
 *
 * @param onAdd     Invoked with (name, icon, hexColor) when the user confirms.
 * @param onDismiss Called when the sheet should close.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddHabitBottomSheet(
    onAdd: (name: String, icon: String, color: String) -> Unit,
    onDismiss: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
) {
    HabitFormBottomSheet(
        title        = stringResource(R.string.add_habit_title),
        buttonLabel  = stringResource(R.string.add_habit_button),
        initialName  = "",
        initialIcon  = PRESET_EMOJIS.first(),
        initialColor = habitColorOptions.first(),
        onConfirm    = onAdd,
        onDismiss    = onDismiss,
        sheetState   = sheetState,
    )
}

/**
 * Bottom sheet for editing an existing habit's display properties.
 *
 * Streak and completion history are preserved — only name, icon, and color
 * can be changed here.
 *
 * @param habit     The habit being edited (provides initial field values).
 * @param onSave    Invoked with (name, icon, hexColor) when the user saves.
 * @param onDismiss Called when the sheet should close.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHabitBottomSheet(
    habit: Habit,
    onSave: (name: String, icon: String, color: String) -> Unit,
    onDismiss: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
) {
    HabitFormBottomSheet(
        title        = stringResource(R.string.edit_habit_title),
        buttonLabel  = stringResource(R.string.save_changes_button),
        initialName  = habit.name,
        initialIcon  = habit.icon,
        initialColor = habitColorOptions.find { colorToHex(it) == habit.color }
                           ?: habitColorOptions.first(),
        onConfirm    = onSave,
        onDismiss    = onDismiss,
        sheetState   = sheetState,
    )
}

// ── Shared form implementation ────────────────────────────────────────────────

/**
 * Internal composable that owns all the form UI shared between the Add and Edit
 * sheets. The two public composables above are thin wrappers that supply the
 * three things that differ: title, button label, and initial field values.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun HabitFormBottomSheet(
    title: String,
    buttonLabel: String,
    initialName: String,
    initialIcon: String,
    initialColor: Color,
    onConfirm: (name: String, icon: String, color: String) -> Unit,
    onDismiss: () -> Unit,
    sheetState: SheetState,
) {
    var habitName              by remember { mutableStateOf(initialName) }
    var selectedIcon           by remember { mutableStateOf(initialIcon) }
    var selectedColor          by remember { mutableStateOf(initialColor) }
    var showCustomEmojiSection by remember { mutableStateOf(false) }
    var customEmojiInput       by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState       = sheetState,
        containerColor   = MaterialTheme.colorScheme.surface,
        shape            = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        // ModalBottomSheet renders in its own popup window. LocalView.current
        // evaluated here gives the popup's host view — the one that owns the
        // active IME connection — not the Activity's view.
        val sheetView = LocalView.current

        fun hideIme() {
            focusManager.clearFocus()
            val imm = sheetView.context.getSystemService(InputMethodManager::class.java)
            imm?.hideSoftInputFromWindow(sheetView.windowToken, 0)
        }

        // FocusRequester lives inside the sheet composition so it targets a node
        // in the same composition tree as the TextField it focuses.
        val emojiFieldFocus = remember { FocusRequester() }

        LaunchedEffect(showCustomEmojiSection) {
            if (showCustomEmojiSection) emojiFieldFocus.requestFocus()
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
                .pointerInput(Unit) { detectTapGestures { hideIme() } },
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {

            // ── Title ─────────────────────────────────────────────────────
            Text(text = title, style = MaterialTheme.typography.headlineMedium)

            // ── Name field ────────────────────────────────────────────────
            OutlinedTextField(
                value         = habitName,
                onValueChange = { habitName = it },
                label         = { Text(stringResource(R.string.habit_name_label)) },
                placeholder   = { Text(stringResource(R.string.habit_name_placeholder)) },
                singleLine    = true,
                modifier      = Modifier.fillMaxWidth(),
                shape         = RoundedCornerShape(16.dp),
                trailingIcon  = {
                    IconButton(onClick = ::hideIme) {
                        Icon(
                            imageVector        = Icons.Default.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.dismiss_keyboard),
                            tint               = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction      = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { hideIme() }),
            )

            // ── Emoji picker ──────────────────────────────────────────────
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text  = stringResource(R.string.choose_icon),
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    ),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement   = Arrangement.spacedBy(8.dp),
                ) {
                    PRESET_EMOJIS.forEach { emoji ->
                        EmojiChip(
                            emoji       = emoji,
                            isSelected  = emoji == selectedIcon,
                            accentColor = selectedColor,
                            onClick     = {
                                selectedIcon = emoji
                                if (showCustomEmojiSection) {
                                    showCustomEmojiSection = false
                                    hideIme()
                                }
                            },
                        )
                    }
                }

                // ── Preview circle + Custom emoji button ──────────────────
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier         = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(selectedColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = selectedIcon, fontSize = 26.sp)
                    }
                    OutlinedButton(
                        onClick  = {
                            if (!showCustomEmojiSection) customEmojiInput = ""
                            showCustomEmojiSection = !showCustomEmojiSection
                            if (!showCustomEmojiSection) hideIme()
                        },
                        modifier = Modifier.weight(1f),
                        shape    = RoundedCornerShape(12.dp),
                    ) {
                        Icon(
                            imageVector        = Icons.Filled.Edit,
                            contentDescription = null,
                            modifier           = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.emoji_picker_custom))
                    }
                }

                // ── Inline custom emoji input ─────────────────────────────
                AnimatedVisibility(
                    visible = showCustomEmojiSection,
                    enter   = expandVertically() + fadeIn(),
                    exit    = shrinkVertically() + fadeOut(),
                ) {
                    Column(
                        modifier            = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier              = Modifier.fillMaxWidth(),
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            // Live preview — shows "?" when the field is empty.
                            Box(
                                modifier         = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(selectedColor.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text     = customEmojiInput.ifEmpty { "?" },
                                    fontSize = 28.sp,
                                )
                            }
                            OutlinedTextField(
                                value         = customEmojiInput,
                                onValueChange = { if (graphemeClusterCount(it) <= 1) customEmojiInput = it },
                                singleLine    = true,
                                modifier      = Modifier
                                    .weight(1f)
                                    .focusRequester(emojiFieldFocus),
                                shape         = RoundedCornerShape(16.dp),
                                textStyle     = MaterialTheme.typography.headlineMedium.copy(
                                    textAlign = TextAlign.Center,
                                ),
                                placeholder   = {
                                    Text(
                                        text     = "😀",
                                        modifier = Modifier.fillMaxWidth(),
                                        style    = MaterialTheme.typography.headlineMedium.copy(
                                            textAlign = TextAlign.Center,
                                            color     = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
                                        ),
                                    )
                                },
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.None,
                                    keyboardType   = KeyboardType.Text,
                                    imeAction      = ImeAction.Done,
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        val trimmed = customEmojiInput.trim()
                                        if (trimmed.isNotEmpty()) {
                                            selectedIcon = trimmed
                                            showCustomEmojiSection = false
                                        }
                                        hideIme()
                                    }
                                ),
                            )
                        }
                        Text(
                            text  = stringResource(R.string.emoji_hint),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            ),
                        )
                        Button(
                            onClick = {
                                val trimmed = customEmojiInput.trim()
                                if (trimmed.isNotEmpty()) {
                                    selectedIcon = trimmed
                                    showCustomEmojiSection = false
                                    hideIme()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape   = RoundedCornerShape(12.dp),
                            enabled = customEmojiInput.trim().isNotEmpty(),
                        ) {
                            Text(stringResource(R.string.done))
                        }
                    }
                }
            }

            // ── Color picker ──────────────────────────────────────────────
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text  = stringResource(R.string.choose_color),
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    ),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement   = Arrangement.spacedBy(10.dp),
                ) {
                    habitColorOptions.forEach { color ->
                        ColorSwatch(
                            color      = color,
                            isSelected = color == selectedColor,
                            onClick    = { selectedColor = color },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // ── Confirm button ────────────────────────────────────────────
            Button(
                onClick  = {
                    if (habitName.isNotBlank()) {
                        onConfirm(habitName.trim(), selectedIcon, colorToHex(selectedColor))
                        onDismiss()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape    = RoundedCornerShape(16.dp),
                enabled  = habitName.isNotBlank(),
                colors   = ButtonDefaults.buttonColors(
                    containerColor = selectedColor,
                    contentColor   = Color.White,
                ),
            ) {
                Text(text = buttonLabel, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

// ── Private sub-composables ──────────────────────────────────────────────────

@Composable
private fun EmojiChip(
    emoji: String,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(
                if (isSelected) accentColor.copy(alpha = 0.15f)
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) accentColor else Color.Transparent,
                shape = CircleShape,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = emoji, fontSize = 20.sp)
    }
}

@Composable
private fun ColorSwatch(
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    // Outer Box is always 44dp so FlowRow never reflows on selection change.
    // The 36dp inner circle provides a natural 4dp gap; the selection ring is
    // drawn as a border inside that gap — no layout footprint change at all.
    Box(
        modifier         = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(color),
        )
        if (isSelected) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .border(
                        width = 2.5.dp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        shape = CircleShape,
                    ),
            )
        }
    }
}

// ── Utilities ─────────────────────────────────────────────────────────────────

/**
 * Returns the number of user-perceived characters (grapheme clusters) in [text].
 * Using BreakIterator rather than String.length or codePointCount ensures that
 * multi-codepoint emojis (skin-tone variants, ZWJ sequences, flags, etc.) are
 * each counted as a single character, matching what the user sees on screen.
 */
private fun graphemeClusterCount(text: String): Int {
    if (text.isEmpty()) return 0
    val it = java.text.BreakIterator.getCharacterInstance()
    it.setText(text)
    var count = 0
    while (it.next() != java.text.BreakIterator.DONE) count++
    return count
}

// ── Previews ─────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, heightDp = 700)
@Composable
private fun AddHabitBottomSheetPreview() {
    HabitTrackerTheme {
        AddHabitBottomSheet(onAdd = { _, _, _ -> }, onDismiss = {})
    }
}
