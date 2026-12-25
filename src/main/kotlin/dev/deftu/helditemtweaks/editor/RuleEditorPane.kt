@file:OptIn(ExperimentalOneConfigUiApi::class, ExperimentalDesignUiApi::class)

package dev.deftu.helditemtweaks.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import dev.deftu.helditemtweaks.platform.Platform
import dev.deftu.helditemtweaks.rules.Rule
import dev.deftu.helditemtweaks.rules.RuleTarget
import dev.deftu.helditemtweaks.rules.Transform
import org.polyfrost.design.ui.ExperimentalDesignUiApi
import org.polyfrost.design.ui.components.ControlSize
import org.polyfrost.design.ui.components.ControlStyle
import org.polyfrost.design.ui.components.Icon
import org.polyfrost.design.ui.components.SegmentedChips
import org.polyfrost.design.ui.components.Switch
import org.polyfrost.design.ui.components.Text
import org.polyfrost.design.ui.components.TextButton
import org.polyfrost.design.ui.theme.PolyTheme
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.catalog.ItemIcon
import kotlin.math.roundToInt

@Composable
fun RuleEditorPane(
    target: RuleTarget,
    title: String,
    icon: String?,
    subtitle: String,
    rule: Rule,
    shownRule: Rule,
    thirdPersonFrom: String?,
    canTurnOff: Boolean,
    third: Boolean,
    offhand: Boolean,
    onOffhandChange: (Boolean) -> Unit,
    arm: Boolean,
    canPickPart: Boolean,
    onArmChange: (Boolean) -> Unit,
    onChange: (Rule) -> Unit,
    startExact: Boolean,
    modifier: Modifier = Modifier,
) {
    val theme = PolyTheme.current
    val spacing = theme.spacing
    val editingOffhand = Platform.HAS_OFFHAND && offhand
    var exact by remember { mutableStateOf(startExact) }
    val emptyHand = target == RuleTarget.EmptyHand

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.m)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.m)) {
            if (icon != null) ItemIcon(icon, Modifier.size(32.dp), framed = false)
            Column(Modifier.weight(1f)) {
                Text(title, Modifier, theme.textColor, PolyTheme.typography.titleSmall)
                Text(subtitle, Modifier, theme.textColorSecondary, PolyTheme.typography.small)
            }
            if (canTurnOff) {
                Text(Platform.translate(if (rule.enabled) "rule.on" else "rule.off"), Modifier, theme.textColorSecondary, PolyTheme.typography.body)
                Switch(rule.enabled, { onChange(rule.copy(enabled = it)) }, label = Platform.translate("rule.enabled"), stateLabel = false)
            }
        }

        if (Platform.HAS_OFFHAND) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.m)) {
                SegmentedChips(listOf(false, true), offhand, onOffhandChange, label = { Platform.translate(if (it) "hand.offhand" else "hand.main") })
                if (!rule.splitOffhand) {
                    Note(Platform.translate("hand.offhand.follows"))
                } else {
                    TextButton(Platform.translate("hand.offhand.reset"), { onChange(rule.copy(splitOffhand = false)) }, style = ControlStyle.Ghost, size = ControlSize.Compact)
                }
            }
        }

        if (canPickPart && !third) {
            SegmentedChips(listOf(false, true), arm, onArmChange, label = { Platform.translate(if (it) "part.arm" else "part.item") })
        }

        if (emptyHand && third) {
            Note(Platform.translate("rule.empty_hand.third_person"))
        } else if (third) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.m)) {
                if (thirdPersonFrom != null && !rule.thirdPersonEnabled) {
                    Note(Platform.translate("third_person.shared", thirdPersonFrom), Modifier.weight(1f, fill = false))
                    TextButton(Platform.translate("third_person.keep_normal"), {
                        onChange(rule.copy(thirdPersonEnabled = true, thirdPerson = Transform.IDENTITY, thirdPersonOffhand = Transform.IDENTITY))
                    }, style = ControlStyle.Ghost, size = ControlSize.Compact)
                } else if (thirdPersonFrom == null && !rule.changesThirdPerson) {
                    Note(Platform.translate("third_person.unchanged"))
                } else {
                    Note(Platform.translate(if (rule.changesThirdPerson) "third_person.changed" else "third_person.normal"), Modifier.weight(1f, fill = false))
                    val clear = if (thirdPersonFrom != null) Platform.translate("third_person.share", thirdPersonFrom) else Platform.translate("third_person.clear")
                    TextButton(clear, { onChange(rule.copy(thirdPersonEnabled = false)) }, style = ControlStyle.Ghost, size = ControlSize.Compact)
                }
            }
        }

        Column(Modifier.fillMaxWidth().alpha(if (rule.enabled) 1f else 0.5f), verticalArrangement = Arrangement.spacedBy(spacing.l)) {
            if (!(emptyHand && third)) {
                val partArm = arm && !third
                if (!third) {
                    TextButton(
                        Platform.translate(if (exact) "section.exact.hide" else "section.exact.show"),
                        { exact = !exact },
                        style = ControlStyle.Ghost,
                        size = ControlSize.Compact,
                        leading = { Icon(if (exact) "up" else "down", null, Modifier.size(14.dp)) },
                    )
                }
                if (exact || third) {
                    // Number boxes hold on to their text, so make new ones when any of these change
                    key(target, third, editingOffhand, partArm) {
                        TransformSections(shownRule.transform(third, editingOffhand, partArm), listOf(target, third, editingOffhand, partArm), {
                            onChange((if (third) shownRule else rule).withTransform(third, editingOffhand, partArm, it))
                        })
                    }
                }
            }

            key(target) {
                if (!third && !emptyHand && !arm) {
                    EditorSection(Platform.translate("section.look")) {
                        key(editingOffhand) {
                            AxisRow(Platform.translate("value.opacity"), rule.opacity(editingOffhand) * 100f, 100f, 0f..100f, 5f, 0, "%", {
                                onChange(rule.withOpacity(editingOffhand, (it / 100f * Rule.OPACITY_STEPS).roundToInt() / Rule.OPACITY_STEPS.toFloat()))
                            })
                        }
                    }
                }
                EditorSection(Platform.translate("section.animation")) {
                    AxisRow(Platform.translate("value.swing_speed"), rule.swingSpeed, 1f, Rule.MIN_SWING_SPEED..Rule.MAX_SWING_SPEED, 0.05f, 2, "x", {
                        onChange(rule.copy(swingSpeed = it))
                    })
                    // These do nothing with Punchy!, which has its own animations
                    if (!third && !Platform.HAS_PUNCHY) {
                        AxisRow(Platform.translate("value.swing_size"), rule.swingSize * 100f, 100f, 0f..Rule.MAX_SWING_SIZE * 100f, 5f, 0, "%", {
                            onChange(rule.copy(swingSize = (it / 100f * 20f).roundToInt() / 20f))
                        })
                    }
                    AxisRow(Platform.translate("value.haste_swing"), rule.hasteSwing * 100f, 100f, 0f..Rule.MAX_HASTE_SWING * 100f, 5f, 0, "%", {
                        onChange(rule.copy(hasteSwing = (it / 100f * 20f).roundToInt() / 20f))
                    })
                    AxisRow(Platform.translate("value.switch_animation"), rule.equipDrop * 100f, 100f, 0f..100f, 5f, 0, "%", {
                        onChange(rule.copy(equipDrop = (it / 100f * 20f).roundToInt() / 20f))
                    })
                    if (!third && !emptyHand && !Platform.HAS_PUNCHY) {
                        AxisRow(Platform.translate("value.use_animation"), rule.useAnimation * 100f, 100f, 0f..100f, 5f, 0, "%", {
                            onChange(rule.copy(useAnimation = (it / 100f * 20f).roundToInt() / 20f))
                        })
                    }
                    if (third) {
                        AxisRow(Platform.translate("value.idle_sway"), rule.idleSway * 100f, 100f, 0f..100f, 5f, 0, "%", {
                            onChange(rule.copy(idleSway = (it / 100f * 20f).roundToInt() / 20f))
                        })
                    }
                }
            }
        }
    }
}

@Composable
private fun Note(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, PolyTheme.current.textColorSecondary, PolyTheme.typography.small)
}
