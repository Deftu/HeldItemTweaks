package dev.deftu.helditemtweaks.editor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// Changes with the same group undo together, like all the frames of one drag
class EditHistory<T>(private val limit: Int = 200) {
    private val undo = ArrayDeque<T>()
    private val redo = ArrayDeque<T>()
    private var group: Any? = null
    private var groupedAt = 0L

    var canUndo by mutableStateOf(false)
        private set
    var canRedo by mutableStateOf(false)
        private set

    fun record(before: T, group: Any?, windowMillis: Long = Long.MAX_VALUE) {
        val now = System.currentTimeMillis()
        val joins = group != null && group == this.group && now - groupedAt <= windowMillis
        this.group = group
        groupedAt = now
        if (joins) return
        undo.addLast(before)
        if (undo.size > limit) undo.removeFirst()
        redo.clear()
        refresh()
    }

    fun undo(current: T): T? = step(undo, redo, current)

    fun redo(current: T): T? = step(redo, undo, current)

    private fun step(from: ArrayDeque<T>, to: ArrayDeque<T>, current: T): T? {
        val previous = from.removeLastOrNull() ?: return null
        to.addLast(current)
        group = null
        refresh()
        return previous
    }

    private fun refresh() {
        canUndo = undo.isNotEmpty()
        canRedo = redo.isNotEmpty()
    }
}
