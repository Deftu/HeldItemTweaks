@file:OptIn(ExperimentalDesignUiApi::class)

package dev.deftu.helditemtweaks.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.deftu.helditemtweaks.platform.Platform
import org.polyfrost.design.ui.ExperimentalDesignUiApi
import org.polyfrost.design.ui.components.ControlSize
import org.polyfrost.design.ui.components.IconButton
import org.polyfrost.design.ui.components.NumberField
import org.polyfrost.design.ui.components.Slider
import org.polyfrost.design.ui.components.Text
import org.polyfrost.design.ui.theme.PolyTheme
import kotlin.math.abs

@Composable
fun AxisRow(
    label: String,
    value: Float,
    base: Float,
    range: ClosedFloatingPointRange<Float>,
    step: Float,
    decimals: Int,
    unit: String,
    onChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = PolyTheme.current
    val changed = abs(value - base) > step / 4f
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(theme.spacing.m)) {
        Text(
            label, Modifier.width(130.dp), if (changed) PolyTheme.accent else theme.textColor, PolyTheme.typography.body,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        Slider(value, onChange, Modifier.weight(1f), range = range, step = step, contentDescription = label)
        NumberField(value, onChange, range = range, step = step, decimals = decimals, unit = unit, size = ControlSize.Compact, width = 76.dp)
        Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) {
            if (changed) IconButton("undo", Platform.translate("value.reset", label), { onChange(base) }, size = ControlSize.Compact)
        }
    }
}
