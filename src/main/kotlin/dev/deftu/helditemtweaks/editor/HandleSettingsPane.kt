@file:OptIn(ExperimentalDesignUiApi::class)

package dev.deftu.helditemtweaks.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.deftu.helditemtweaks.HeldItemTweaks
import dev.deftu.helditemtweaks.config.HeldItemTweaksConfig
import dev.deftu.helditemtweaks.editor.gizmo.MoveAxes
import dev.deftu.helditemtweaks.editor.gizmo.RingBacks
import dev.deftu.helditemtweaks.platform.Platform
import org.polyfrost.design.ui.ExperimentalDesignUiApi
import org.polyfrost.design.ui.components.ControlSize
import org.polyfrost.design.ui.components.ControlStyle
import org.polyfrost.design.ui.components.Icon
import org.polyfrost.design.ui.components.IconButton
import org.polyfrost.design.ui.components.SegmentedChips
import org.polyfrost.design.ui.components.Switch
import org.polyfrost.design.ui.components.Text
import org.polyfrost.design.ui.components.TextButton
import org.polyfrost.design.ui.theme.PolyTheme
import kotlin.reflect.KMutableProperty0

@Composable
fun HandleSettingsPane(itemAxes: Boolean, onItemAxesChange: (Boolean) -> Unit, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val theme = PolyTheme.current
    val config = HeldItemTweaksConfig
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(theme.spacing.m)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(theme.spacing.m)) {
            IconButton("left-arrow", Platform.translate("settings.back"), onBack, size = ControlSize.Compact)
            Column(Modifier.weight(1f)) {
                Text(Platform.translate("settings.title"), Modifier, theme.textColor, PolyTheme.typography.titleSmall)
                Text(Platform.translate("settings.subtitle"), Modifier, theme.textColorSecondary, PolyTheme.typography.small)
            }
            TextButton(Platform.translate("settings.all"), HeldItemTweaks::openConfig, style = ControlStyle.Ghost, size = ControlSize.Compact,
                leading = { Icon("external-link", null, Modifier.size(14.dp)) })
        }

        EditorSection(Platform.translate("config.handles.look")) {
            PercentRow("config.handle_size.title", config::handleSize, 100f, 50f..200f, 5f)
            PercentRow("config.line_width.title", config::lineWidth, 100f, 50f..300f, 10f)
            PercentRow("config.handle_opacity.title", config::handleOpacity, 100f, 20f..100f, 5f)
            ConfigChoiceRow("config.ring_backs.title", config::ringBacks, RingBacks.entries) { Platform.translate(it.labelKey.removePrefix(PREFIX)) }
            SwitchRow("config.outline.title", config::outline)
            SwitchRow("config.axis_labels.title", config::axisLabels)
            SwitchRow("config.readout.title", config::readout)
            SwitchRow("config.guides.title", config::guides)
            SwitchRow("config.fade_others.title", config::fadeOthers)
        }

        EditorSection(Platform.translate("config.handles.dragging")) {
            PercentRow("config.drag_speed.title", config::dragSpeed, 100f, 25f..300f, 5f)
            PercentRow("config.fine_speed.title", config::fineSpeed, 20f, 5f..75f, 5f)
            ChoiceRow("config.move_axes.title", if (itemAxes) MoveAxes.ITEM else MoveAxes.HAND, MoveAxes.entries, { onItemAxesChange(it == MoveAxes.ITEM) }) {
                Platform.translate(it.labelKey.removePrefix(PREFIX))
            }
        }

        EditorSection(Platform.translate("config.handles.snapping")) {
            SwitchRow("config.always_snap.title", config::alwaysSnap)
            ValueRow("config.move_snap.title", config::moveSnap, 1f, 0.25f..4f, 0.25f, 2, "")
            ValueRow("config.turn_snap.title", config::turnSnap, 15f, 1f..90f, 1f, 0, "°")
            ValueRow("config.size_snap.title", config::sizeSnap, 10f, 1f..50f, 1f, 0, "%")
        }

        EditorSection(Platform.translate("config.handles.shortcuts")) {
            SwitchRow("config.double_click_reset.title", config::doubleClickReset)
            SwitchRow("config.scroll_nudge.title", config::scrollNudge)
        }
    }
}

private const val PREFIX = "helditemtweaks."

@Composable
private fun PercentRow(key: String, property: KMutableProperty0<Float>, base: Float, range: ClosedFloatingPointRange<Float>, step: Float) {
    ValueRow(key, property, base, range, step, 0, "%")
}

@Composable
private fun ValueRow(key: String, property: KMutableProperty0<Float>, base: Float, range: ClosedFloatingPointRange<Float>, step: Float, decimals: Int, unit: String) {
    var value by remember { mutableStateOf(property.get()) }
    AxisRow(Platform.translate(key), value, base, range, step, decimals, unit, {
        value = it
        property.set(it)
    })
}

@Composable
private fun SwitchRow(key: String, property: KMutableProperty0<Boolean>) {
    val theme = PolyTheme.current
    var value by remember { mutableStateOf(property.get()) }
    val label = Platform.translate(key)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), theme.textColor, PolyTheme.typography.body, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Switch(value, {
            value = it
            property.set(it)
        }, label = label, stateLabel = false)
    }
}

@Composable
private fun <T> ConfigChoiceRow(key: String, property: KMutableProperty0<T>, options: List<T>, label: (T) -> String) {
    var value by remember { mutableStateOf(property.get()) }
    ChoiceRow(key, value, options, {
        value = it
        property.set(it)
    }, label)
}

@Composable
private fun <T> ChoiceRow(key: String, value: T, options: List<T>, onSelect: (T) -> Unit, label: (T) -> String) {
    val theme = PolyTheme.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(theme.spacing.m)) {
        Text(Platform.translate(key), Modifier.width(130.dp), theme.textColor, PolyTheme.typography.body, maxLines = 1, overflow = TextOverflow.Ellipsis)
        SegmentedChips(options, value, onSelect, label = label, size = ControlSize.Compact)
    }
}
