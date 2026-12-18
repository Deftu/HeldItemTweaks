package dev.deftu.helditemtweaks.rules

// Position is in pixels. The left arm mirrors X position and Y/Z rotation.
data class Transform(
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    val scaleZ: Float = 1f,
    val positionX: Float = 0f,
    val positionY: Float = 0f,
    val positionZ: Float = 0f,
    val rotationX: Float = 0f,
    val rotationY: Float = 0f,
    val rotationZ: Float = 0f,
) {
    val isIdentity: Boolean
        get() = this == IDENTITY

    fun toArray(): FloatArray = floatArrayOf(scaleX, scaleY, scaleZ, positionX, positionY, positionZ, rotationX, rotationY, rotationZ)

    companion object {
        @JvmField
        val IDENTITY = Transform()

        const val MAX_OFFSET = 16f
        const val MAX_ANGLE = 180f
        const val MIN_SCALE = 0.1f
        const val MAX_SCALE = 3f
    }
}
