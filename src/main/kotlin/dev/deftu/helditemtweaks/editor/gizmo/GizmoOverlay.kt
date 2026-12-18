@file:OptIn(ExperimentalDesignUiApi::class)

package dev.deftu.helditemtweaks.editor.gizmo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.isShiftPressed as isShiftHeld
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.deftu.helditemtweaks.config.HeldItemTweaksConfig
import dev.deftu.helditemtweaks.editor.ActionKey
import dev.deftu.helditemtweaks.platform.Platform
import dev.deftu.helditemtweaks.render.HandFrames
import dev.deftu.helditemtweaks.rules.Rule
import dev.deftu.helditemtweaks.rules.Transform
import org.polyfrost.design.ui.ExperimentalDesignUiApi
import org.polyfrost.design.ui.components.EscapeCloses
import org.polyfrost.design.ui.components.SurfaceKind
import org.polyfrost.design.ui.components.Text
import org.polyfrost.design.ui.components.themedSurface
import org.polyfrost.design.ui.theme.PolyTheme
import org.polyfrost.oneconfig.api.ui.v1.keybind.KeybindUtils
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.sign
import kotlin.math.sin

private val PARTS = arrayOf(false to false, false to true, true to false, true to true)
private const val DOUBLE_CLICK_MILLIS = 450L
private const val NUDGE_WINDOW_MILLIS = 700L
private const val FADED = 0.2f

@Composable
fun GizmoOverlay(
    rule: Rule,
    arm: Boolean,
    offhand: Boolean,
    modes: Set<GizmoMode>,
    hidden: Boolean,
    itemAxes: Boolean,
    canPick: (arm: Boolean, offhand: Boolean) -> Boolean,
    onPick: (arm: Boolean, offhand: Boolean) -> Unit,
    focus: FocusRequester,
    onVisibleChange: (Boolean) -> Unit,
    onDraggingChange: (Boolean) -> Unit,
    onChange: (transform: Transform, group: Any, windowMillis: Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val geometry = remember { GizmoGeometry() }
    val front = remember { Path() }
    val back = remember { Path() }
    val head = remember { Path() }
    val highlight = remember { FloatArray(GizmoHandle.COUNT) }
    val nudgeGroup = remember { Any() }
    var frameTime by remember { mutableLongStateOf(0L) }
    var lastDrawn by remember { mutableLongStateOf(0L) }
    var hovered by remember { mutableStateOf<GizmoHandle?>(null) }
    var drag by remember { mutableStateOf<GizmoDrag?>(null) }
    var cursor by remember { mutableStateOf(Offset.Zero) }
    var readout by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var lastPress by remember { mutableStateOf<Pair<GizmoHandle, Long>?>(null) }
    val currentRule by rememberUpdatedState(rule)
    val currentArm by rememberUpdatedState(arm)
    val currentOffhand by rememberUpdatedState(offhand)
    val currentModes by rememberUpdatedState(modes)
    val currentHidden by rememberUpdatedState(hidden)
    val currentCanPick by rememberUpdatedState(canPick)
    val currentOnPick by rememberUpdatedState(onPick)
    val currentOnChange by rememberUpdatedState(onChange)
    val currentOnVisibleChange by rememberUpdatedState(onVisibleChange)
    val currentOnDraggingChange by rememberUpdatedState(onDraggingChange)
    val density = LocalDensity.current
    val currentDensity by rememberUpdatedState(density)

    fun handleScale(): Float = HeldItemTweaksConfig.handleSize / 100f

    fun reach(): Float = with(currentDensity) { 9.dp.toPx() } * handleScale().coerceAtLeast(0.8f)

    fun transform(): Transform = currentRule.transform(false, currentOffhand, currentArm)

    fun describe(handle: GizmoHandle?) {
        val active = drag
        readout = when {
            active != null -> if (HeldItemTweaksConfig.readout) HandleEdits.readout(active.handle, active.from, active.current) else emptyList()
            handle != null && HeldItemTweaksConfig.readout -> HandleEdits.readout(handle, transform(), transform())
            else -> emptyList()
        }
    }

    fun update(active: GizmoDrag, point: Offset, fine: Boolean, snapKey: Boolean) {
        val next = active.dragTo(point, fine, snapKey != HeldItemTweaksConfig.alwaysSnap, DragTuning.current())
        currentOnChange(next, active, Long.MAX_VALUE)
        describe(active.handle)
    }

    fun finish(cancel: Boolean) {
        val active = drag ?: return
        if (cancel) currentOnChange(active.from, active, Long.MAX_VALUE)
        drag = null
        currentOnDraggingChange(false)
        describe(hovered)
    }

    LaunchedEffect(Unit) {
        focus.requestFocus()
        while (true) {
            withFrameNanos { frameTime = it }
            currentOnVisibleChange(HandFrames.frame(HandFrames.slot(currentArm, currentOffhand)) != null)
        }
    }

    Box(modifier) {
        Canvas(
            Modifier.matchParentSize()
                .focusRequester(focus)
                .focusable()
                .onPreviewKeyEvent { event ->
                    val active = drag ?: return@onPreviewKeyEvent false
                    if (event.key == Key.ShiftLeft || event.key == Key.ShiftRight || ActionKey.matches(event.key)) {
                        update(active, cursor, event.isShiftPressed, ActionKey.isPressed(event))
                    }
                    false
                }
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull() ?: continue
                            val point = change.position
                            val keys = event.keyboardModifiers
                            when (event.type) {
                                PointerEventType.Press -> {
                                    focus.requestFocus()
                                    if (drag != null) {
                                        if (event.buttons.isSecondaryPressed) finish(cancel = true)
                                        change.consume()
                                        continue
                                    }
                                    if (!event.buttons.isPrimaryPressed) continue
                                    val handle = if (currentHidden) null else geometry.hit(point.x, point.y, currentModes, reach(), HeldItemTweaksConfig.ringBacks)
                                    if (handle == null) {
                                        pick(point, size.width.toFloat(), size.height.toFloat(), currentRule, currentCanPick)?.let { (pickedArm, pickedOffhand) ->
                                            currentOnPick(pickedArm, pickedOffhand)
                                        }
                                        continue
                                    }
                                    change.consume()
                                    val now = System.currentTimeMillis()
                                    val previous = lastPress
                                    if (HeldItemTweaksConfig.doubleClickReset && previous != null && previous.first == handle && now - previous.second < DOUBLE_CLICK_MILLIS) {
                                        lastPress = null
                                        currentOnChange(HandleEdits.reset(handle, transform()), Any(), 0L)
                                        continue
                                    }
                                    lastPress = handle to now
                                    cursor = point
                                    drag = GizmoDrag(handle, point, transform(), geometry, Platform.armDirection(currentOffhand))
                                    currentOnDraggingChange(true)
                                    describe(handle)
                                }

                                PointerEventType.Move -> {
                                    cursor = point
                                    val active = drag
                                    if (active != null && change.pressed) {
                                        update(active, point, keys.isShiftHeld, KeybindUtils.isActionModifierPressed(keys))
                                        change.consume()
                                    } else if (active == null) {
                                        val handle = if (currentHidden) null else geometry.hit(point.x, point.y, currentModes, reach(), HeldItemTweaksConfig.ringBacks)
                                        if (handle != hovered) {
                                            hovered = handle
                                            describe(handle)
                                        }
                                    }
                                }

                                PointerEventType.Release -> if (drag != null && !event.buttons.isPrimaryPressed) finish(cancel = false)

                                PointerEventType.Scroll -> {
                                    val handle = hovered
                                    if (drag != null || handle == null || !HeldItemTweaksConfig.scrollNudge) continue
                                    val delta = change.scrollDelta.y.takeIf { it != 0f } ?: change.scrollDelta.x
                                    if (delta == 0f) continue
                                    val tuning = DragTuning.current()
                                    val steps = -sign(delta) * if (keys.isShiftHeld) tuning.fineSpeed else 1f
                                    val next = HandleEdits.nudge(handle, transform(), steps, tuning)
                                    currentOnChange(next, nudgeGroup, NUDGE_WINDOW_MILLIS)
                                    if (HeldItemTweaksConfig.readout) readout = HandleEdits.readout(handle, next, next)
                                    change.consume()
                                }

                                PointerEventType.Exit -> if (drag == null) {
                                    hovered = null
                                    describe(null)
                                }
                            }
                        }
                    }
                },
        ) {
            val now = frameTime
            val slot = HandFrames.slot(arm, offhand)
            val frame = HandFrames.frame(slot)
            if (frame == null || hidden) {
                geometry.clear()
                return@Canvas
            }
            val view = HandView(frame, HandFrames.projection(size.width / size.height), size.width, size.height)
            val mirror = Platform.armDirection(offhand)
            val handleScale = handleScale()
            val targetPx = 72.dp.toPx() * handleScale
            val line = 2.dp.toPx() * HeldItemTweaksConfig.lineWidth / 100f
            geometry.update(view, rule.transform(false, offhand, arm), mirror, slot, targetPx, itemAxes)
            if (!geometry.valid) return@Canvas

            val config = HeldItemTweaksConfig
            val active = drag
            val focused = active?.handle ?: hovered
            val dt = if (lastDrawn == 0L) 0f else ((now - lastDrawn) / 1e9f).coerceIn(0f, 0.1f)
            lastDrawn = now
            val ease = 1f - exp(-dt * 18f)
            for (i in highlight.indices) highlight[i] += ((if (focused?.index == i) 1f else 0f) - highlight[i]) * ease

            val opacity = config.handleOpacity / 100f
            val axisColours = arrayOf(Color(config.xColour.argb), Color(config.yColour.argb), Color(config.zColour.argb))
            val highlightColour = Color(config.highlightColour.argb)
            val outline = if (config.outline) Color(config.outlineColour.argb) else null
            val centre = Offset(geometry.centreX, geometry.centreY)

            fun alphaOf(handle: GizmoHandle): Float =
                opacity * if (config.fadeOthers && active != null && active.handle != handle) FADED else 1f

            fun colourOf(handle: GizmoHandle, base: Color): Color =
                lerp(base, highlightColour, highlight[handle.index]).let { it.copy(alpha = it.alpha * alphaOf(handle)) }

            fun widthOf(handle: GizmoHandle): Float = line * (1f + 0.6f * highlight[handle.index])

            if (active != null && config.guides) {
                drawGuides(active, geometry, centre, axisColours, highlightColour, line, opacity)
            }

            if (GizmoMode.TURN in modes) {
                for (ring in 0 until 3) {
                    if (!geometry.ringVisible[ring]) continue
                    val handle = GizmoHandle.of(GizmoMode.TURN, ring)
                    ringPaths(geometry, ring, front, back)
                    val colour = colourOf(handle, axisColours[ring])
                    val width = widthOf(handle)
                    val backAlpha = when (config.ringBacks) {
                        RingBacks.DIMMED -> 0.3f
                        RingBacks.SHOWN -> 1f
                        RingBacks.HIDDEN -> 0f
                    }
                    if (backAlpha > 0f) strokePath(back, colour.copy(alpha = colour.alpha * backAlpha), width, outline?.let { it.copy(alpha = it.alpha * backAlpha * alphaOf(handle)) })
                    strokePath(front, colour, width, outline?.let { it.copy(alpha = it.alpha * alphaOf(handle)) })
                }
            }

            if (GizmoMode.SIZE in modes) {
                val box = line * 3.5f * handleScale.coerceAtLeast(0.75f)
                for (axis in 0 until 3) {
                    if (!geometry.sizeVisible[axis]) continue
                    val handle = GizmoHandle.of(GizmoMode.SIZE, axis)
                    val at = geometry.sizeBox(axis)
                    val colour = colourOf(handle, axisColours[axis])
                    val half = box * (1f + 0.3f * highlight[handle.index])
                    if (GizmoMode.MOVE !in modes) segment(centre, at, colour.copy(alpha = colour.alpha * 0.6f), line * 0.75f, outline?.let { it.copy(alpha = it.alpha * alphaOf(handle)) })
                    if (outline != null) {
                        val pad = line
                        drawRoundRect(outline.copy(alpha = outline.alpha * alphaOf(handle)), Offset(at.x - half - pad, at.y - half - pad), Size((half + pad) * 2f, (half + pad) * 2f), CornerRadius(half * 0.5f))
                    }
                    drawRoundRect(colour, Offset(at.x - half, at.y - half), Size(half * 2f, half * 2f), CornerRadius(half * 0.4f))
                }
                val uniform = GizmoHandle.of(GizmoMode.SIZE, 3)
                val colour = colourOf(uniform, Color(config.centreColour.argb))
                if (outline != null) drawCircle(outline.copy(alpha = outline.alpha * alphaOf(uniform)), geometry.uniformRadius(), centre, style = Stroke(widthOf(uniform) * 2.5f))
                drawCircle(colour, geometry.uniformRadius(), centre, style = Stroke(widthOf(uniform)))
            }

            if (GizmoMode.MOVE in modes) {
                for (axis in 0 until 3) {
                    if (geometry.movePxPerUnit[axis] <= 0f) continue
                    val handle = GizmoHandle.of(GizmoMode.MOVE, axis)
                    val tip = geometry.moveTip(axis)
                    val colour = colourOf(handle, axisColours[axis])
                    val width = widthOf(handle)
                    val shaftStart = centre + (tip - centre) * (geometry.centreRadius() * 1.6f / geometry.lengthPx)
                    val edge = outline?.let { it.copy(alpha = it.alpha * alphaOf(handle)) }
                    segment(shaftStart, tip, colour, width, edge)
                    arrowHead(head, centre, tip, colour, line * 5f * (1f + 0.2f * highlight[handle.index]), edge)
                }
                val free = GizmoHandle.of(GizmoMode.MOVE, 3)
                val colour = colourOf(free, Color(config.centreColour.argb))
                val radius = geometry.centreRadius() * (1f + 0.25f * highlight[free.index])
                if (outline != null) drawCircle(outline.copy(alpha = outline.alpha * alphaOf(free)), radius, centre, style = Stroke(widthOf(free) * 2.5f))
                drawCircle(colour.copy(alpha = colour.alpha * (0.15f + 0.25f * highlight[free.index])), radius, centre)
                drawCircle(colour, radius, centre, style = Stroke(widthOf(free)))
            }

            outline?.let { drawCircle(it.copy(alpha = it.alpha * opacity), line * 2.2f, centre) }
            drawCircle(Color(config.centreColour.argb).copy(alpha = opacity), line * 1.3f, centre)
        }

        // Esc never arrives as a key event, only through the screen's escape stack
        if (drag != null) EscapeCloses { finish(cancel = true) }
        if (readout.isNotEmpty()) Readout(readout, cursor, drag)
        if (!hidden) AxisLabels(geometry, modes, frameTime)
    }
}

@Composable
private fun Readout(lines: List<Pair<String, String>>, cursor: Offset, drag: GizmoDrag?) {
    val theme = PolyTheme.current
    val gap = with(LocalDensity.current) { 18.dp.roundToPx() }
    Layout({
        Column(
            Modifier.themedSurface(SurfaceKind.Popup).padding(horizontal = theme.spacing.m, vertical = theme.spacing.s),
            verticalArrangement = Arrangement.spacedBy(theme.spacing.xs),
        ) {
            for ((label, value) in lines) {
                Row(horizontalArrangement = Arrangement.spacedBy(theme.spacing.m)) {
                    Text(label, Modifier, theme.textColorSecondary, PolyTheme.typography.small)
                    Text(value, Modifier, theme.textColor, PolyTheme.typography.small)
                }
            }
            if (drag != null && (drag.fine || drag.snapped)) {
                val tags = listOfNotNull(
                    Platform.translate("gizmo.fine").takeIf { drag.fine },
                    Platform.translate("gizmo.snap").takeIf { drag.snapped },
                )
                Text(tags.joinToString(" · "), Modifier, PolyTheme.accent, PolyTheme.typography.small)
            }
        }
    }) { measurables, constraints ->
        val placeable = measurables.first().measure(constraints.copy(minWidth = 0, minHeight = 0))
        layout(constraints.maxWidth, constraints.maxHeight) {
            val x = if (cursor.x + gap + placeable.width > constraints.maxWidth) cursor.x.toInt() - gap - placeable.width else cursor.x.toInt() + gap
            val y = if (cursor.y + gap + placeable.height > constraints.maxHeight) cursor.y.toInt() - gap - placeable.height else cursor.y.toInt() + gap
            placeable.place(x.coerceAtLeast(0), y.coerceAtLeast(0))
        }
    }
}

@Composable
private fun AxisLabels(geometry: GizmoGeometry, modes: Set<GizmoMode>, frameTime: Long) {
    val theme = PolyTheme.current
    val gap = with(LocalDensity.current) { 10.dp.toPx() }
    Layout({
        for (name in AXIS_NAMES) Text(name, Modifier, theme.textColor, PolyTheme.typography.small)
    }) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
        layout(constraints.maxWidth, constraints.maxHeight) {
            // Reading this makes the letters move every frame
            val _ = frameTime
            if (!HeldItemTweaksConfig.axisLabels || !geometry.valid || GizmoMode.MOVE !in modes) return@layout
            for (axis in 0 until 3) {
                if (geometry.movePxPerUnit[axis] <= 0f) continue
                val tip = geometry.moveTip(axis)
                val x = tip.x + geometry.moveDirX[axis] * gap * 1.6f
                val y = tip.y + geometry.moveDirY[axis] * gap * 1.6f
                val placeable = placeables[axis]
                placeable.place((x - placeable.width / 2f).toInt(), (y - placeable.height / 2f).toInt())
            }
        }
    }
}

private val AXIS_NAMES = arrayOf("X", "Y", "Z")

private fun DrawScope.drawGuides(drag: GizmoDrag, geometry: GizmoGeometry, centre: Offset, colours: Array<Color>, highlight: Color, line: Float, opacity: Float) {
    val handle = drag.handle
    val reach = size.width + size.height
    when (handle.mode) {
        GizmoMode.MOVE -> {
            if (handle.axis < 3) {
                val direction = Offset(geometry.moveDirX[handle.axis], geometry.moveDirY[handle.axis])
                drawLine(colours[handle.axis].copy(alpha = 0.45f * opacity), centre - direction * reach, centre + direction * reach, line * 0.75f)
            }
            drawCircle(highlight.copy(alpha = 0.6f * opacity), geometry.centreRadius() * 0.6f, drag.startCentre, style = Stroke(line * 0.75f))
            drawLine(highlight.copy(alpha = 0.5f * opacity), drag.startCentre, centre, line * 0.75f)
        }

        GizmoMode.TURN -> {
            val radius = geometry.lengthPx * 0.45f
            val colour = colours[handle.axis]
            val start = (-drag.startAngle * 180f / PI).toFloat()
            val total = (-drag.turned * 180f / PI).toFloat()
            // An arc over 360 degrees overlaps itself and flickers
            val sweep = total % 360f
            if (abs(total) >= 360f) drawCircle(colour.copy(alpha = 0.22f * opacity), radius, centre)
            drawArc(colour.copy(alpha = 0.22f * opacity), start, sweep, true, centre - Offset(radius, radius), Size(radius * 2f, radius * 2f))
            drawArc(colour.copy(alpha = 0.8f * opacity), start, sweep, false, centre - Offset(radius, radius), Size(radius * 2f, radius * 2f), style = Stroke(line))
            val angle = drag.startAngle + drag.turned
            val end = centre + Offset(cos(angle), -sin(angle)) * geometry.ringRadius()
            drawLine(highlight.copy(alpha = 0.6f * opacity), centre, end, line * 0.75f, cap = StrokeCap.Round)
        }

        GizmoMode.SIZE -> drawLine(highlight.copy(alpha = 0.6f * opacity), centre, drag.pointer, line * 0.75f, cap = StrokeCap.Round)
    }
}

private fun ringPaths(geometry: GizmoGeometry, ring: Int, front: Path, back: Path) {
    val points = geometry.ringPoints[ring]
    val facing = geometry.ringFront[ring]
    front.reset()
    back.reset()
    val count = GizmoGeometry.RING_SEGMENTS
    for (i in 0 until count) {
        val j = (i + 1) % count
        val path = if (facing[i]) front else back
        val continues = facing[(i - 1 + count) % count] == facing[i] && i > 0
        if (!continues) path.moveTo(points[i * 2], points[i * 2 + 1])
        path.lineTo(points[j * 2], points[j * 2 + 1])
    }
}

private fun DrawScope.strokePath(path: Path, colour: Color, width: Float, outline: Color?) {
    if (outline != null) drawPath(path, outline, style = Stroke(width * 2.5f, cap = StrokeCap.Round))
    drawPath(path, colour, style = Stroke(width, cap = StrokeCap.Round))
}

private fun DrawScope.segment(from: Offset, to: Offset, colour: Color, width: Float, outline: Color?) {
    if (outline != null) drawLine(outline, from, to, width * 2.5f, cap = StrokeCap.Round)
    drawLine(colour, from, to, width, cap = StrokeCap.Round)
}

private fun DrawScope.arrowHead(path: Path, from: Offset, tip: Offset, colour: Color, size: Float, outline: Color?) {
    val dx = tip.x - from.x
    val dy = tip.y - from.y
    val length = hypot(dx, dy)
    if (length <= 0f) return
    val ux = dx / length
    val uy = dy / length
    path.reset()
    path.moveTo(tip.x + ux * size * 1.4f, tip.y + uy * size * 1.4f)
    path.lineTo(tip.x - uy * size * 0.6f, tip.y + ux * size * 0.6f)
    path.lineTo(tip.x + uy * size * 0.6f, tip.y - ux * size * 0.6f)
    path.close()
    if (outline != null) drawPath(path, outline, style = Stroke(size * 0.4f))
    drawPath(path, colour)
}

private fun pick(point: Offset, width: Float, height: Float, rule: Rule, canPick: (Boolean, Boolean) -> Boolean): Pair<Boolean, Boolean>? {
    if (width <= 0f || height <= 0f) return null
    var best: Pair<Boolean, Boolean>? = null
    var bestDistance = minOf(width, height) * 0.3f
    for (part in PARTS) {
        val (arm, offhand) = part
        if (!canPick(arm, offhand)) continue
        val slot = HandFrames.slot(arm, offhand)
        val frame = HandFrames.frame(slot) ?: continue
        val view = HandView(frame, HandFrames.projection(width / height), width, height)
        val centre = GizmoGeometry.centreOf(view, rule.transform(false, offhand, arm), Platform.armDirection(offhand), slot) ?: continue
        val distance = hypot(point.x - centre.x, point.y - centre.y)
        if (distance < bestDistance) {
            bestDistance = distance
            best = part
        }
    }
    return best
}
