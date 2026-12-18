package dev.deftu.helditemtweaks.editor.gizmo

import androidx.compose.ui.geometry.Offset

// Matrices are column major
class HandView(private val frame: FloatArray, private val projection: FloatArray, private val width: Float, private val height: Float) {
    private val combined = FloatArray(16)

    init {
        for (column in 0 until 4) {
            for (row in 0 until 4) {
                combined[column * 4 + row] = projection[row] * frame[column * 4] +
                    projection[4 + row] * frame[column * 4 + 1] +
                    projection[8 + row] * frame[column * 4 + 2] +
                    projection[12 + row] * frame[column * 4 + 3]
            }
        }
    }

    fun project(x: Float, y: Float, z: Float): Offset? {
        val w = combined[3] * x + combined[7] * y + combined[11] * z + combined[15]
        if (w <= 1e-4f) return null
        val clipX = combined[0] * x + combined[4] * y + combined[8] * z + combined[12]
        val clipY = combined[1] * x + combined[5] * y + combined[9] * z + combined[13]
        return Offset((clipX / w + 1f) * 0.5f * width, (1f - clipY / w) * 0.5f * height)
    }

    fun depth(x: Float, y: Float, z: Float): Float = combined[3] * x + combined[7] * y + combined[11] * z + combined[15]

    fun pixelsPerBlock(x: Float, y: Float, z: Float): Float {
        val w = depth(x, y, z)
        return if (w <= 1e-4f) 0f else height * 0.5f * projection[5] / w
    }

    fun facesViewer(x: Float, y: Float, z: Float, axisX: Float, axisY: Float, axisZ: Float): Boolean {
        val viewX = frame[0] * x + frame[4] * y + frame[8] * z + frame[12]
        val viewY = frame[1] * x + frame[5] * y + frame[9] * z + frame[13]
        val viewZ = frame[2] * x + frame[6] * y + frame[10] * z + frame[14]
        val dirX = frame[0] * axisX + frame[4] * axisY + frame[8] * axisZ
        val dirY = frame[1] * axisX + frame[5] * axisY + frame[9] * axisZ
        val dirZ = frame[2] * axisX + frame[6] * axisY + frame[10] * axisZ
        return dirX * viewX + dirY * viewY + dirZ * viewZ < 0f
    }
}
