package dev.deftu.helditemtweaks.rules

import dev.deftu.helditemtweaks.platform.Platform
import kotlin.math.abs
import kotlin.math.roundToInt

object RuleSummary {
    private const val EPSILON = 0.001f

    fun describe(rule: Rule): String {
        if (!rule.enabled) return Platform.translate("summary.off")
        val parts = ArrayList<String>()
        describe(rule.firstPerson, parts)
        if (rule.opacity < EPSILON) parts += Platform.translate("summary.hidden")
        else if (changed(rule.opacity, 1f)) parts += Platform.translate("summary.opacity", (rule.opacity * 100f).roundToInt())
        if (!rule.arm.isIdentity || (rule.splitOffhand && !rule.armOffhand.isIdentity)) parts += Platform.translate("summary.arm")
        if (rule.splitOffhand) parts += Platform.translate("summary.own_offhand")
        if (rule.changesThirdPerson) parts += Platform.translate("summary.third_person")
        if (rule.swingSpeed < 1f - EPSILON) parts += Platform.translate("summary.slower_swing")
        if (rule.swingSpeed > 1f + EPSILON) parts += Platform.translate("summary.faster_swing")
        if (rule.swingSize < EPSILON) parts += Platform.translate("summary.swing_off")
        else if (changed(rule.swingSize, 1f)) parts += Platform.translate("summary.swing_size", (rule.swingSize * 100f).roundToInt())
        if (rule.hasteSwing < EPSILON) parts += Platform.translate("summary.haste_off")
        else if (changed(rule.hasteSwing, 1f)) parts += Platform.translate("summary.haste_swing", (rule.hasteSwing * 100f).roundToInt())
        if (rule.equipDrop < 1f - EPSILON) parts += Platform.translate("summary.softer_switch")
        if (rule.useAnimation < 1f - EPSILON) parts += Platform.translate("summary.softer_use")
        if (rule.idleSway < EPSILON) parts += Platform.translate("summary.sway_off")
        else if (changed(rule.idleSway, 1f)) parts += Platform.translate("summary.sway", (rule.idleSway * 100f).roundToInt())
        if (parts.isEmpty()) return Platform.translate("summary.none")
        return parts.joinToString(Platform.translate("summary.separator")).replaceFirstChar(Char::titlecase)
    }

    private fun describe(t: Transform, parts: MutableList<String>) {
        val uniform = abs(t.scaleX - t.scaleY) < EPSILON && abs(t.scaleY - t.scaleZ) < EPSILON
        if (uniform && changed(t.scaleX, 1f)) parts += Platform.translate("summary.size", (t.scaleX * 100f).roundToInt())
        if (!uniform) parts += Platform.translate("summary.stretched")

        val moves = ArrayList<String>(3)
        if (changed(t.positionX, 0f)) moves += Platform.translate(if (t.positionX < 0f) "summary.left" else "summary.right")
        if (changed(t.positionY, 0f)) moves += Platform.translate(if (t.positionY < 0f) "summary.down" else "summary.up")
        if (changed(t.positionZ, 0f)) moves += Platform.translate(if (t.positionZ < 0f) "summary.further" else "summary.closer")
        if (moves.isNotEmpty()) parts += Platform.translate("summary.moved", join(moves))

        if (changed(t.rotationX, 0f)) parts += Platform.translate("summary.tilted", t.rotationX.roundToInt())
        if (changed(t.rotationY, 0f)) parts += Platform.translate("summary.turned", t.rotationY.roundToInt())
        if (changed(t.rotationZ, 0f)) parts += Platform.translate("summary.rolled", t.rotationZ.roundToInt())
    }

    private fun changed(value: Float, base: Float) = abs(value - base) > EPSILON

    private fun join(words: List<String>): String {
        if (words.size == 1) return words[0]
        val head = words.dropLast(1).joinToString(Platform.translate("summary.separator"))
        return Platform.translate("summary.and", head, words.last())
    }
}
