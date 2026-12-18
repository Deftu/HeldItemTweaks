@file:OptIn(ExperimentalOneConfigUiApi::class, ExperimentalDesignUiApi::class)

package dev.deftu.helditemtweaks.editor

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.deftu.helditemtweaks.HeldItemTweaks
import dev.deftu.helditemtweaks.config.HeldItemTweaksConfig
import dev.deftu.helditemtweaks.editor.gizmo.GizmoMode
import dev.deftu.helditemtweaks.editor.gizmo.GizmoOverlay
import dev.deftu.helditemtweaks.editor.gizmo.MoveAxes
import dev.deftu.helditemtweaks.platform.Platform
import dev.deftu.helditemtweaks.render.HandFrames
import dev.deftu.helditemtweaks.rules.ActiveRules
import dev.deftu.helditemtweaks.rules.ItemCategory
import dev.deftu.helditemtweaks.rules.Rule
import dev.deftu.helditemtweaks.rules.RuleBook
import dev.deftu.helditemtweaks.rules.RuleCodec
import dev.deftu.helditemtweaks.rules.RulePreview
import dev.deftu.helditemtweaks.rules.RuleTarget
import org.polyfrost.compose.host.controller.ControllerButton
import org.polyfrost.design.ui.ExperimentalDesignUiApi
import org.polyfrost.design.ui.a11y.Motion
import org.polyfrost.design.ui.components.ControlSize
import org.polyfrost.design.ui.components.ControlStyle
import org.polyfrost.design.ui.components.Divider
import org.polyfrost.design.ui.components.Icon
import org.polyfrost.design.ui.components.IconButton
import org.polyfrost.design.ui.components.ScrollContainer
import org.polyfrost.design.ui.components.SegmentedChips
import org.polyfrost.design.ui.components.SurfaceKind
import org.polyfrost.design.ui.components.Text
import org.polyfrost.design.ui.components.TextButton
import org.polyfrost.design.ui.components.controllerShortcut
import org.polyfrost.design.ui.components.themedSurface
import org.polyfrost.design.ui.internal.themes.Theme
import org.polyfrost.design.ui.theme.PolyTheme
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.OneConfigUI
import org.polyfrost.oneconfig.api.ui.v1.platform.OneConfigComposeScreen
import org.polyfrost.oneconfig.api.ui.v1.platform.OneConfigScreens
import org.polyfrost.oneconfig.internal.ThemeConfig
import org.polyfrost.oneconfig.internal.ui.components.item.rememberItemCatalog
import org.polyfrost.oneconfig.internal.ui.shell.ShellController
import org.polyfrost.oneconfig.utils.v1.ClipboardHelper
import kotlin.math.abs
import kotlinx.coroutines.flow.first

class EditorScreen private constructor(
    private val startTarget: RuleTarget,
    private val fromSettings: Boolean,
) : OneConfigComposeScreen(
    previous = if (Platform.inWorld()) null else OneConfigScreens.current(),
    renderMode = RenderMode.Continuous,
) {
    private val startCamera = Platform.cameraMode()
    private val inWorld = Platform.inWorld()
    private var draggingHandle by mutableStateOf(false)

    override val blurBackground: Boolean get() = false
    override val panoramaBackground: Boolean get() = !inWorld
    override val dimBackground: Boolean get() = false
    override val pausesGame: Boolean get() = false

    // The game behind the panel is only captured for blur if a screen asks for it
    override fun wantsBackdrop(): Boolean = ThemeConfig.enableBackgroundBlur && !ThemeConfig.reduceTransparency

    @Composable
    override fun Content() {
        Theme(pixelGrid = true) { Editor() }
    }

    @Composable
    private fun Editor() {
        val theme = PolyTheme.current
        val spacing = theme.spacing
        val book = rememberStoredText(HeldItemTweaksConfig.rulesProperty(), RuleCodec::decode, RuleCodec::encode)
        val catalog = rememberItemCatalog()
        val names = remember(catalog) { catalog.associate { it.id to it.displayName } }
        var target by remember { mutableStateOf(startTarget) }
        var onHeldItem by remember { mutableStateOf(true) }
        var third by remember { mutableStateOf(startCamera != Platform.FIRST_PERSON) }
        var settingsOpen by remember { mutableStateOf(false) }
        fun setView(next: Boolean) {
            third = next
            if (next) settingsOpen = false
            Platform.setCameraMode(if (next) Platform.THIRD_PERSON_FRONT else Platform.FIRST_PERSON)
        }
        LaunchedEffect(Unit) { setView(third) }
        var offhand by remember(target) { mutableStateOf(onlyInOffhand(book.value, target)) }
        var armPart by remember(target) { mutableStateOf(false) }
        var modes by remember { mutableStateOf(lastModes) }
        var partVisible by remember { mutableStateOf(true) }
        var hidden by remember { mutableStateOf(false) }
        var itemAxes by remember { mutableStateOf(HeldItemTweaksConfig.moveAxes == MoveAxes.ITEM) }
        var settingsResets by remember { mutableIntStateOf(0) }
        val history = remember { EditHistory<RuleBook>() }
        fun toggle(mode: GizmoMode) {
            modes = if (mode in modes) modes - mode else modes + mode
            lastModes = modes
        }
        fun setItemAxes(on: Boolean) {
            itemAxes = on
            HeldItemTweaksConfig.moveAxes = if (on) MoveAxes.ITEM else MoveAxes.HAND
        }
        fun commit(next: RuleBook, group: Any? = null, windowMillis: Long = Long.MAX_VALUE) {
            if (next == book.value) return
            history.record(book.value, group, windowMillis)
            book.commit(next)
        }
        fun remove(removed: RuleTarget) {
            commit(book.value.without(removed))
            if (target == removed) target = RuleTarget.Default
        }
        fun undo() {
            history.undo(book.value)?.let(book::commit)
        }
        fun redo() {
            history.redo(book.value)?.let(book::commit)
        }

        if (target is RuleTarget.Item && book.value[target] == null) target = RuleTarget.Default
        val stored = book.value[target]
        val rule = stored ?: book.value.default.copy(thirdPersonEnabled = false)
        val category = remember(target) { (target as? RuleTarget.Item)?.let { Platform.itemById(it.id) }?.let(ItemCategory::of) }
        val shownRule = book.value.withThirdPerson(target, rule, category)
        val thirdPersonFrom = book.value.with(target, rule.copy(thirdPersonEnabled = false)).thirdPersonOwner(target, category)
            .takeIf { it != target && book.value[it]?.let { source -> source.enabled && source.changesThirdPerson } == true }
        val builtIn = target == RuleTarget.Default || target == RuleTarget.EmptyHand
        val removable = target is RuleTarget.Item
        fun change(next: Rule, group: Any? = PANEL_GROUP, windowMillis: Long = PANEL_WINDOW_MILLIS) = commit(book.value.with(target, next), group, windowMillis)
        val emptyHand = target == RuleTarget.EmptyHand
        val canPickPart = Platform.HAS_PUNCHY && !emptyHand
        val editingArm = emptyHand || (canPickPart && armPart)
        val handles = inWorld && !third && onHeldItem
        fun canPick(arm: Boolean, otherHand: Boolean): Boolean =
            (!otherHand || Platform.HAS_OFFHAND) && if (arm) emptyHand || canPickPart else !emptyHand

        SideEffect {
            ActiveRules.preview(if (onHeldItem) RulePreview(book.value, target, shownRule, Platform.HAS_OFFHAND && offhand) else null)
            HandFrames.active = handles
        }

        val order = ruleOrder(book.value, names)
        fun step(by: Int) {
            val index = order.indexOf(target).coerceAtLeast(0)
            target = order[(index + by).mod(order.size)]
            settingsOpen = false
        }
        val overlayFocus = remember { FocusRequester() }
        var pointerDown by remember { mutableStateOf(false) }
        var hasFocus by remember { mutableStateOf(false) }
        // Focus is briefly lost when it moves between controls, so check it's really gone before taking it
        LaunchedEffect(handles, hasFocus) {
            if (!handles || hasFocus) return@LaunchedEffect
            withFrameNanos { }
            val _ = runCatching { overlayFocus.requestFocus() }
        }
        var swapSide by remember { mutableIntStateOf(0) }
        BoxWithConstraints(
            Modifier.fillMaxSize()
                .onKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                    if (ActionKey.isPressed(event)) {
                        when {
                            event.key == Key.Z && !event.isShiftPressed -> undo()
                            event.key == Key.Y || event.key == Key.Z -> redo()
                            else -> return@onKeyEvent false
                        }
                        return@onKeyEvent true
                    }
                    val mode = GizmoMode.entries.firstOrNull { it.key == event.key && !Platform.isHotbarKey(it.keyLabel) }
                    when {
                        handles && event.key == Key.H -> hidden = !hidden
                        handles && event.key == Key.L -> setItemAxes(!itemAxes)
                        handles && mode != null -> toggle(mode)
                        draggingHandle || !inWorld -> return@onKeyEvent false
                        else -> Platform.selectSlot(Platform.hotbarSlot(event.utf16CodePoint) ?: return@onKeyEvent false)
                    }
                    true
                }
                .onFocusChanged { hasFocus = it.hasFocus }
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            pointerDown = event.changes.any { it.pressed }
                        }
                    }
                }
                .controllerShortcut(ControllerButton.LEFT_BUMPER, "helditemtweaks.controller.previous", Platform.translate("controller.previous"), requireFocus = false) { step(-1) }
                .controllerShortcut(ControllerButton.RIGHT_BUMPER, "helditemtweaks.controller.next", Platform.translate("controller.next"), requireFocus = false) { step(1) }
                .controllerShortcut(
                    ControllerButton.Y,
                    if (third) "helditemtweaks.controller.first_person" else "helditemtweaks.controller.third_person",
                    Platform.translate(if (third) "controller.first_person" else "controller.third_person"),
                    requireFocus = false,
                ) { setView(!third) }
                .controllerShortcut(
                    ControllerButton.X,
                    if (offhand) "helditemtweaks.controller.main_hand" else "helditemtweaks.controller.offhand",
                    Platform.translate(if (offhand) "controller.main_hand" else "controller.offhand"),
                    enabled = Platform.HAS_OFFHAND,
                    requireFocus = false,
                ) { offhand = !offhand }
                .controllerShortcut(ControllerButton.BACK, "helditemtweaks.controller.move", Platform.translate("controller.move"), requireFocus = false) { swapSide++ },
        ) {
            val margin = spacing.l
            val panelWidth by Motion.animateDpAsState(maxWidth * if (third) THIRD_PERSON_PANEL_WIDTH_FRACTION else PANEL_WIDTH_FRACTION, label = "EditorPanelWidth")
            val rightX = maxWidth - panelWidth - margin
            val density = LocalDensity.current
            val editingOffhand = Platform.HAS_OFFHAND && offhand
            val wantedRight = panelOnRight(third, editingOffhand, rule.transform(false, editingOffhand, false).positionX)
            var autoRight by remember { mutableStateOf(wantedRight) }
            // Moving the panel during a slider drag would change the value, so wait for the mouse to be released
            LaunchedEffect(wantedRight) {
                snapshotFlow { pointerDown }.first { !it }
                autoRight = wantedRight
            }
            var movedRight by remember(autoRight) { mutableStateOf<Boolean?>(null) }
            val onRight = movedRight ?: autoRight
            LaunchedEffect(swapSide) {
                if (swapSide > 0) movedRight = !onRight
            }
            var drag by remember { mutableStateOf(0.dp) }
            val settled by Motion.animateDpAsState(if (onRight) rightX else margin, label = "EditorPanel")
            val panelX = (settled + drag).coerceIn(margin, rightX)

            Box(Modifier.fillMaxSize().hotbarScroll { inWorld && !draggingHandle }) {
                if (handles) {
                    GizmoOverlay(
                        modifier = Modifier.fillMaxSize(),
                        rule = rule,
                        arm = editingArm,
                        offhand = editingOffhand,
                        modes = modes,
                        hidden = hidden,
                        itemAxes = itemAxes,
                        canPick = ::canPick,
                        onPick = { arm, otherHand ->
                            offhand = otherHand
                            armPart = arm
                        },
                        focus = overlayFocus,
                        onVisibleChange = { partVisible = it },
                        onDraggingChange = { draggingHandle = it },
                        onChange = { next, group, window -> change(rule.withTransform(false, editingOffhand, editingArm, next), group, window) },
                    )
                }
            }

            var held by remember { mutableStateOf(Platform.heldItem(editingOffhand)) }
            LaunchedEffect(editingOffhand) {
                while (true) withFrameNanos { held = Platform.heldItem(editingOffhand) }
            }
            val usedRule = book.value.otherRuleFor(held, target)
            val sharedThird = third && usedRule != null && book.value.sharesThirdPerson(target, usedRule, held?.let(ItemCategory::of))
            val hint = when {
                !inWorld -> "gizmo.no_world"
                sharedThird && onHeldItem -> "gizmo.shared_rule"
                usedRule != null && onHeldItem && (third || (!hidden && partVisible)) -> "gizmo.other_rule"
                third -> "gizmo.third_person"
                !onHeldItem -> "gizmo.preview_off"
                hidden -> "gizmo.hidden"
                !partVisible && editingArm -> "gizmo.hidden.arm"
                !partVisible -> "gizmo.hidden.item"
                else -> "gizmo.hint"
            }
            HandleToolbar(
                modifier = Modifier.align(if (onRight) Alignment.TopStart else Alignment.TopEnd).padding(spacing.l)
                    .widthIn(max = maxWidth - panelWidth - margin * 3)
                    .themedSurface(SurfaceKind.Popup).padding(horizontal = spacing.m, vertical = spacing.s),
                handles = inWorld && !third,
                canPreview = inWorld,
                modes = modes,
                onToggle = ::toggle,
                itemAxes = itemAxes,
                onItemAxesChange = ::setItemAxes,
                hidden = hidden,
                onHiddenChange = { hidden = it },
                canUndo = history.canUndo,
                canRedo = history.canRedo,
                onUndo = ::undo,
                onRedo = ::redo,
                settingsOpen = settingsOpen,
                onSettingsChange = { settingsOpen = it },
                preview = onHeldItem,
                onPreviewChange = { onHeldItem = it },
                dragging = draggingHandle,
                hint = if (usedRule != null && (hint == "gizmo.other_rule" || hint == "gizmo.shared_rule")) Platform.translate(hint, titleOf(usedRule, names)) else Platform.translate(hint),
            )

            val dragHandle = Modifier.pointerInput(onRight) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (abs(drag.value) > panelWidth.value / 4) movedRight = drag > 0.dp
                        drag = 0.dp
                    },
                    onDragCancel = { drag = 0.dp },
                ) { change, amount ->
                    change.consume()
                    drag += with(density) { amount.toDp() }
                }
            }

            EditorPanel(if (third) THIRD_PERSON_SIDEBAR_WIDTH else SIDEBAR_WIDTH, modifier = Modifier.offset(x = panelX).padding(vertical = margin).width(panelWidth).fillMaxHeight(), sidebar = {
                Row(
                    dragHandle.fillMaxWidth().padding(horizontal = spacing.l, vertical = spacing.l),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.s),
                ) {
                    IconButton("move", Platform.translate("editor.move"), { movedRight = !onRight }, size = ControlSize.Compact)
                    Text(Platform.translate("editor.title"), Modifier.weight(1f), theme.textColor, PolyTheme.typography.title, maxLines = 1)
                }
                RuleSidebar(
                    book = book.value,
                    selected = target,
                    names = names,
                    catalog = catalog,
                    onSelect = {
                        target = it
                        settingsOpen = false
                    },
                    onRemove = ::remove,
                    onAdd = { id ->
                        val category = Platform.itemById(id)?.let(ItemCategory::of)
                        val start = if (category != null) book.value.resolve(id, category).second else book.value.default
                        val added = RuleTarget.Item(id)
                        commit(book.value.with(added, start.copy(enabled = true, thirdPersonEnabled = false)))
                        target = added
                        settingsOpen = false
                    },
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(start = spacing.m, end = spacing.m, bottom = spacing.m),
                )
            }) {
                Row(
                    dragHandle.fillMaxWidth().padding(spacing.l),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.m),
                ) {
                    SegmentedChips(listOf(false, true), third, ::setView, label = { Platform.translate(if (it) "editor.third_person" else "editor.first_person") })
                    Spacer(Modifier.weight(1f))
                    TextButton(Platform.translate("editor.done"), ::finish, style = ControlStyle.Primary)
                }
                Divider()
                ScrollContainer(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(spacing.l)) {
                        if (settingsOpen) {
                            key(settingsResets) { HandleSettingsPane(itemAxes, ::setItemAxes, onBack = { settingsOpen = false }) }
                            return@Column
                        }
                        RuleEditorPane(
                            target = target,
                            title = titleOf(target, names),
                            icon = iconOf(target),
                            subtitle = subtitleOf(target, stored != null),
                            rule = rule,
                            shownRule = shownRule,
                            thirdPersonFrom = thirdPersonFrom?.let { titleOf(it, names) },
                            canTurnOff = builtIn || stored != null,
                            third = third,
                            offhand = offhand,
                            onOffhandChange = { offhand = it },
                            arm = editingArm,
                            canPickPart = canPickPart,
                            onArmChange = { armPart = it },
                            onChange = { change(it) },
                            startExact = !inWorld,
                        )
                    }
                }
                Divider()
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = spacing.l, vertical = spacing.m),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.s),
                ) {
                    if (settingsOpen) {
                        ResultButton("settings.reset", "refresh", {
                            HeldItemTweaksConfig.resetHandles()
                            itemAxes = HeldItemTweaksConfig.moveAxes == MoveAxes.ITEM
                            settingsResets++
                            ButtonResult("editor.reset_done", true)
                        })
                        return@Row
                    }
                    key(target) {
                        ResultButton("editor.copy", "copy", {
                            ClipboardHelper.setString(RuleCodec.encode(rule).toString())
                            ButtonResult("editor.copied", true)
                        })
                        ResultButton("editor.paste", "clipboard", {
                            val pasted = ClipboardHelper.getString()?.let(RuleCodec::parseRule)
                            if (pasted != null) change(pasted, null)
                            if (pasted != null) ButtonResult("editor.pasted", true) else ButtonResult("editor.paste_empty", false)
                        })
                        ResultButton("editor.reset", "refresh", {
                            val next = if (removable) book.value.with(target, Rule.DEFAULT) else book.value.without(target)
                            val changed = next != book.value
                            commit(next)
                            if (changed) ButtonResult("editor.reset_done", true) else ButtonResult("editor.reset_empty", false)
                        })
                    }
                    Spacer(Modifier.weight(1f))
                    if (removable) {
                        TextButton(Platform.translate("editor.remove"), {
                            remove(target)
                        }, style = ControlStyle.Danger, size = ControlSize.Compact, leading = { Icon("trash", null, Modifier.size(14.dp)) })
                    }
                }
            }
        }
    }

    override fun handleMouseClicked(button: Int): Boolean {
        if (super.handleMouseClicked(button)) return true
        if (draggingHandle || !inWorld) return false
        Platform.selectSlot(Platform.hotbarSlotOfMouse(button) ?: return false)
        return true
    }

    private fun finish() {
        if (fromSettings) HeldItemTweaks.openConfig() else dismiss()
    }

    override fun onClosed() {
        // OneConfig's keybind only reopens this page if its "Remember last page" timer has started
        if (fromSettings) ShellController.shared.session.markClosed(System.currentTimeMillis())
        ActiveRules.preview(null)
        HandFrames.active = false
        Platform.setCameraMode(cameraAfterClosing())
        HeldItemTweaksConfig.save()
    }

    private fun cameraAfterClosing(): Int = when {
        !inWorld -> startCamera
        Platform.cameraMode() == Platform.FIRST_PERSON -> Platform.FIRST_PERSON
        startCamera == Platform.FIRST_PERSON -> Platform.THIRD_PERSON
        else -> startCamera
    }

    companion object {
        private val SIDEBAR_WIDTH = 240.dp
        private const val PANEL_WIDTH_FRACTION = 0.58f
        private const val THIRD_PERSON_PANEL_WIDTH_FRACTION = 0.43f
        private val THIRD_PERSON_SIDEBAR_WIDTH = 200.dp
        private val PANEL_GROUP = Any()
        private const val PANEL_WINDOW_MILLIS = 700L

        private var lastModes = setOf(GizmoMode.MOVE)

        // Blocks from the middle of the screen to the held item
        private const val HAND_OFFSET = 0.56f

        fun open(target: RuleTarget = RuleTarget.Default) {
            OneConfigScreens.display(EditorScreen(target, OneConfigUI.isOneConfigScreen(OneConfigScreens.current())))
        }

        private fun onlyInOffhand(book: RuleBook, target: RuleTarget): Boolean {
            if (!Platform.HAS_OFFHAND || (target !is RuleTarget.Category && target !is RuleTarget.Item)) return false
            fun covers(offhand: Boolean) = Platform.heldItem(offhand)?.let { book.covers(target, it) } ?: false
            return covers(true) && !covers(false)
        }

        private fun ruleOrder(book: RuleBook, names: Map<String, String>): List<RuleTarget> = buildList {
            add(RuleTarget.Default)
            add(RuleTarget.EmptyHand)
            ItemCategory.entries.filter { Platform.HAS_OFFHAND || it != ItemCategory.SHIELDS }.forEach { add(RuleTarget.Category(it)) }
            book.items.keys.sortedBy { names[it] ?: it }.forEach { add(RuleTarget.Item(it)) }
        }

        internal fun titleOf(target: RuleTarget, names: Map<String, String>): String = when (target) {
            RuleTarget.Default -> Platform.translate("rule.default")
            RuleTarget.EmptyHand -> Platform.translate("rule.empty_hand")
            is RuleTarget.Category -> target.category.label()
            is RuleTarget.Item -> names[target.id] ?: target.id
        }

        internal fun iconOf(target: RuleTarget): String = when (target) {
            RuleTarget.Default -> DEFAULT_ICON
            RuleTarget.EmptyHand -> EMPTY_HAND_ICON
            is RuleTarget.Category -> target.category.icon
            is RuleTarget.Item -> target.id
        }

        private fun subtitleOf(target: RuleTarget, stored: Boolean): String = when (target) {
            RuleTarget.Default -> Platform.translate("rule.default.subtitle")

            RuleTarget.EmptyHand -> Platform.translate(if (Platform.HAS_PUNCHY) "rule.empty_hand.subtitle.punchy" else "rule.empty_hand.subtitle")

            is RuleTarget.Category -> Platform.translate(if (stored) "rule.category.subtitle" else "rule.category.unset")

            is RuleTarget.Item -> {
                val category = Platform.itemById(target.id)?.let(ItemCategory::of)
                if (category != null) Platform.translate("rule.item.subtitle", category.label()) else Platform.translate("rule.item.subtitle.unknown")
            }
        }

        private fun panelOnRight(third: Boolean, offhand: Boolean, positionX: Float): Boolean {
            val handOnRight = offhand == Platform.isLeftHanded()
            // The camera faces the player here, so their right hand is on the left
            if (third) return handOnRight
            val side = if (handOnRight) 1f else -1f
            return side * (HAND_OFFSET + positionX / 16f) < 0f
        }
    }
}
