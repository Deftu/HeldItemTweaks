@file:OptIn(ExperimentalDesignUiApi::class)

package dev.deftu.helditemtweaks.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.deftu.helditemtweaks.platform.Platform
import dev.deftu.helditemtweaks.rules.Transform
import org.polyfrost.design.ui.ExperimentalDesignUiApi
import org.polyfrost.design.ui.components.Switch
import org.polyfrost.design.ui.components.Text
import org.polyfrost.design.ui.theme.PolyTheme

private val OFFSETS = -Transform.MAX_OFFSET..Transform.MAX_OFFSET
private val ANGLES = -Transform.MAX_ANGLE..Transform.MAX_ANGLE
private val PERCENTAGES = Transform.MIN_SCALE * 100f..Transform.MAX_SCALE * 100f

@Composable
fun TransformSections(transform: Transform, key: Any, onChange: (Transform) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(PolyTheme.current.spacing.l)) {
        EditorSection(Platform.translate("section.position"), trailing = { Hint(Platform.translate("section.position.unit")) }) {
            AxisRow(Platform.translate("value.left_right"), transform.positionX, 0f, OFFSETS, 0.25f, 2, "", { onChange(transform.copy(positionX = it)) })
            AxisRow(Platform.translate("value.down_up"), transform.positionY, 0f, OFFSETS, 0.25f, 2, "", { onChange(transform.copy(positionY = it)) })
            AxisRow(Platform.translate("value.further_closer"), transform.positionZ, 0f, OFFSETS, 0.25f, 2, "", { onChange(transform.copy(positionZ = it)) })
        }

        EditorSection(Platform.translate("section.rotation"), trailing = { Hint(Platform.translate("section.rotation.unit")) }) {
            AxisRow(Platform.translate("value.tilt"), transform.rotationX, 0f, ANGLES, 1f, 0, "°", { onChange(transform.copy(rotationX = it)) })
            AxisRow(Platform.translate("value.turn"), transform.rotationY, 0f, ANGLES, 1f, 0, "°", { onChange(transform.copy(rotationY = it)) })
            AxisRow(Platform.translate("value.roll"), transform.rotationZ, 0f, ANGLES, 1f, 0, "°", { onChange(transform.copy(rotationZ = it)) })
        }

        var uniform by remember(key) { mutableStateOf(transform.scaleX == transform.scaleY && transform.scaleY == transform.scaleZ) }
        EditorSection(Platform.translate("section.size"), trailing = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(PolyTheme.current.spacing.s)) {
                Hint(Platform.translate("section.size.uniform"))
                Switch(uniform, { on ->
                    uniform = on
                    if (on) onChange(transform.copy(scaleY = transform.scaleX, scaleZ = transform.scaleX))
                }, label = Platform.translate("section.size.uniform"), stateLabel = false)
            }
        }) {
            if (uniform) {
                AxisRow(Platform.translate("value.size"), transform.scaleX * 100f, 100f, PERCENTAGES, 5f, 0, "%", {
                    val scale = it / 100f
                    onChange(transform.copy(scaleX = scale, scaleY = scale, scaleZ = scale))
                })
            } else {
                AxisRow(Platform.translate("value.width"), transform.scaleX * 100f, 100f, PERCENTAGES, 5f, 0, "%", { onChange(transform.copy(scaleX = it / 100f)) })
                AxisRow(Platform.translate("value.height"), transform.scaleY * 100f, 100f, PERCENTAGES, 5f, 0, "%", { onChange(transform.copy(scaleY = it / 100f)) })
                AxisRow(Platform.translate("value.depth"), transform.scaleZ * 100f, 100f, PERCENTAGES, 5f, 0, "%", { onChange(transform.copy(scaleZ = it / 100f)) })
            }
        }
    }
}

@Composable
private fun Hint(text: String) {
    Text(text, Modifier, PolyTheme.current.textColorSecondary, PolyTheme.typography.small)
}
