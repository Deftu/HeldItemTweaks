package dev.deftu.helditemtweaks.rules

data class Rule(
    val enabled: Boolean = true,
    val firstPerson: Transform = Transform.IDENTITY,
    val splitOffhand: Boolean = false,
    val firstPersonOffhand: Transform = Transform.IDENTITY,
    val arm: Transform = Transform.IDENTITY,
    val armOffhand: Transform = Transform.IDENTITY,
    val thirdPersonEnabled: Boolean = false,
    val thirdPerson: Transform = Transform.IDENTITY,
    val thirdPersonOffhand: Transform = Transform.IDENTITY,
    val opacity: Float = 1f,
    val opacityOffhand: Float = 1f,
    val swingSpeed: Float = 1f,
    val swingSize: Float = 1f,
    val hasteSwing: Float = 1f,
    val equipDrop: Float = 1f,
    val useAnimation: Float = 1f,
    val idleSway: Float = 1f,
) {
    val changesThirdPerson: Boolean
        get() = thirdPersonEnabled && (!thirdPerson(false).isIdentity || !thirdPerson(true).isIdentity)

    fun firstPerson(offhand: Boolean): Transform = if (offhand && splitOffhand) firstPersonOffhand else firstPerson

    fun arm(offhand: Boolean): Transform = if (offhand && splitOffhand) armOffhand else arm

    fun thirdPerson(offhand: Boolean): Transform = if (offhand && splitOffhand) thirdPersonOffhand else thirdPerson

    fun transform(third: Boolean, offhand: Boolean, arm: Boolean): Transform = when {
        arm -> arm(offhand)
        third && !thirdPersonEnabled -> Transform.IDENTITY
        third -> thirdPerson(offhand)
        else -> firstPerson(offhand)
    }

    fun withTransform(third: Boolean, offhand: Boolean, arm: Boolean, next: Transform): Rule {
        var rule = this
        if (third && !arm && !rule.thirdPersonEnabled) {
            rule = rule.copy(thirdPersonEnabled = true, thirdPerson = Transform.IDENTITY, thirdPersonOffhand = Transform.IDENTITY)
        }
        if (offhand) rule = rule.withOwnOffhand()
        return when {
            arm && offhand -> rule.copy(armOffhand = next)
            arm -> rule.copy(arm = next)
            third && offhand -> rule.copy(thirdPersonOffhand = next)
            third -> rule.copy(thirdPerson = next)
            offhand -> rule.copy(firstPersonOffhand = next)
            else -> rule.copy(firstPerson = next)
        }
    }

    fun opacity(offhand: Boolean): Float = if (offhand && splitOffhand) opacityOffhand else opacity

    fun withOpacity(offhand: Boolean, next: Float): Rule =
        if (offhand) withOwnOffhand().copy(opacityOffhand = next) else copy(opacity = next)

    private fun withOwnOffhand(): Rule =
        if (splitOffhand) this
        else copy(splitOffhand = true, firstPersonOffhand = firstPerson, armOffhand = arm, thirdPersonOffhand = thirdPerson, opacityOffhand = opacity)

    fun withThirdPersonOf(source: Rule): Rule {
        val main = source.thirdPerson(false)
        val off = source.thirdPerson(true)
        val filled = copy(thirdPersonEnabled = true, thirdPerson = main, thirdPersonOffhand = off)
        if (splitOffhand || main == off) return filled
        return filled.copy(splitOffhand = true, firstPersonOffhand = firstPerson, armOffhand = arm, opacityOffhand = opacity)
    }

    companion object {
        @JvmField
        val DEFAULT = Rule()

        // Each step gets its own render types, so keep this low
        const val OPACITY_STEPS = 20
        const val MIN_SWING_SPEED = 0.25f
        const val MAX_SWING_SPEED = 3f
        const val MAX_SWING_SIZE = 2f
        const val MAX_HASTE_SWING = 2f
    }
}
