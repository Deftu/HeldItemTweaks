package dev.deftu.helditemtweaks.rules

import kotlin.math.roundToInt

class ResolvedRule(val target: RuleTarget, stored: Rule) {
    private val rule = if (stored.enabled) stored else Rule.DEFAULT

    @JvmField val firstPersonMain: FloatArray? = rule.firstPerson(false).orNull()

    @JvmField val firstPersonOff: FloatArray? = rule.firstPerson(true).orNull()

    @JvmField val armMain: FloatArray? = rule.arm(false).orNull()

    @JvmField val armOff: FloatArray? = rule.arm(true).orNull()

    @JvmField val thirdPersonMain: FloatArray? = if (rule.thirdPersonEnabled) rule.thirdPerson(false).orNull() else null

    @JvmField val thirdPersonOff: FloatArray? = if (rule.thirdPersonEnabled) rule.thirdPerson(true).orNull() else null

    private val opacityStepMain = opacityStepOf(false)

    private val opacityStepOff = opacityStepOf(true)

    @JvmField val swingSpeed: Float = rule.swingSpeed.coerceIn(Rule.MIN_SWING_SPEED, Rule.MAX_SWING_SPEED)

    @JvmField val swingSize: Float = rule.swingSize.coerceIn(0f, Rule.MAX_SWING_SIZE)

    @JvmField val hasteSwing: Float = rule.hasteSwing.coerceIn(0f, Rule.MAX_HASTE_SWING)

    @JvmField val equipDrop: Float = rule.equipDrop.coerceIn(0f, 1f)

    @JvmField val useAnimation: Float = rule.useAnimation.coerceIn(0f, 1f)

    @JvmField val idleSway: Float = rule.idleSway.coerceIn(0f, 1f)

    fun opacityStep(offhand: Boolean): Int = if (offhand) opacityStepOff else opacityStepMain

    private fun opacityStepOf(offhand: Boolean): Int = (rule.opacity(offhand).coerceIn(0f, 1f) * Rule.OPACITY_STEPS).roundToInt()

    private fun Transform.orNull(): FloatArray? = if (isIdentity) null else toArray()
}
