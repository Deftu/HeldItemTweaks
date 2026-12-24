package dev.deftu.helditemtweaks.config

import dev.deftu.helditemtweaks.HeldItemTweaks
import dev.deftu.helditemtweaks.editor.RulesOverview
import dev.deftu.helditemtweaks.editor.gizmo.MoveAxes
import dev.deftu.helditemtweaks.editor.gizmo.RingBacks
import dev.deftu.helditemtweaks.rules.ActiveRules
import dev.deftu.helditemtweaks.rules.RuleCodec
import org.polyfrost.compose.render.PolyColor
import org.polyfrost.oneconfig.api.config.v1.KtConfig
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.config.v1.Visualizer
import org.polyfrost.oneconfig.api.platform.v1.DesktopHelper
import java.net.URI
import java.util.function.Predicate

object HeldItemTweaksConfig : KtConfig("helditemtweaks.json", HeldItemTweaks.NAME, Category.VISUALS, HeldItemTweaks.ICON) {
    private const val GENERAL = "helditemtweaks.config.category.general"
    private const val HANDLES = "helditemtweaks.config.category.handles"
    private const val LOOK = "helditemtweaks.config.handles.look"
    private const val COLOURS = "helditemtweaks.config.handles.colours"
    private const val DRAGGING = "helditemtweaks.config.handles.dragging"
    private const val SNAPPING = "helditemtweaks.config.handles.snapping"
    private const val SHORTCUTS = "helditemtweaks.config.handles.shortcuts"
    private const val SUPPORT = "helditemtweaks.config.category.support"

    var enabled by masterToggle(true)

    var rules by Provider(
        "", "helditemtweaks.config.rules.title", "helditemtweaks.config.rules.description", GENERAL, "helditemtweaks.config.rules.subcategory",
        String::class.java, Visualizer { prop -> RulesOverview(prop) },
    ) { addMetadata("searchTags", listOf("shield height", "hand position", "viewmodel", "view model")) }.fullWidth()

    var shieldHeightImported by Provider(
        false, null, null, null, null, Boolean::class.java, Visualizer.SwitchVisualizer(),
    ) { addMetadata("hidden", true) }

    var thirdPersonEveryone by switch(
        name = "helditemtweaks.config.other_players.title",
        def = false,
        description = "helditemtweaks.config.other_players.description",
        category = GENERAL,
        subcategory = "helditemtweaks.config.other_players.subcategory",
    )

    var handleSize by slider(
        name = "helditemtweaks.config.handle_size.title", def = 100f, description = "helditemtweaks.config.handle_size.description",
        category = HANDLES, subcategory = LOOK, unit = "%", min = 50f, max = 200f, step = 5f,
    )

    var lineWidth by slider(
        name = "helditemtweaks.config.line_width.title", def = 100f, description = "helditemtweaks.config.line_width.description",
        category = HANDLES, subcategory = LOOK, unit = "%", min = 50f, max = 300f, step = 10f,
    )

    var handleOpacity by slider(
        name = "helditemtweaks.config.handle_opacity.title", def = 100f, description = "helditemtweaks.config.handle_opacity.description",
        category = HANDLES, subcategory = LOOK, unit = "%", min = 20f, max = 100f, step = 5f,
    )

    var outline by switch(
        name = "helditemtweaks.config.outline.title", def = true, description = "helditemtweaks.config.outline.description",
        category = HANDLES, subcategory = LOOK,
    )

    // Enum dropdowns ignore values set from code, so store the index instead
    private var ringBacksIndex by dropdown(
        options = RingBacks.entries.map { it.labelKey }.toTypedArray(), def = RingBacks.DIMMED.ordinal,
        name = "helditemtweaks.config.ring_backs.title", description = "helditemtweaks.config.ring_backs.description", category = HANDLES, subcategory = LOOK,
    )

    var ringBacks: RingBacks
        get() = RingBacks.entries.getOrElse(ringBacksIndex) { RingBacks.DIMMED }
        set(value) {
            ringBacksIndex = value.ordinal
        }

    var axisLabels by switch(
        name = "helditemtweaks.config.axis_labels.title", def = false, description = "helditemtweaks.config.axis_labels.description",
        category = HANDLES, subcategory = LOOK,
    )

    var readout by switch(
        name = "helditemtweaks.config.readout.title", def = true, description = "helditemtweaks.config.readout.description",
        category = HANDLES, subcategory = LOOK,
    )

    var guides by switch(
        name = "helditemtweaks.config.guides.title", def = true, description = "helditemtweaks.config.guides.description",
        category = HANDLES, subcategory = LOOK,
    )

    var fadeOthers by switch(
        name = "helditemtweaks.config.fade_others.title", def = true, description = "helditemtweaks.config.fade_others.description",
        category = HANDLES, subcategory = LOOK,
    )

    var xColour by color(
        name = "helditemtweaks.config.x_colour.title", def = PolyColor(0xFFE5484D.toInt()), description = "helditemtweaks.config.x_colour.description",
        category = HANDLES, subcategory = COLOURS,
    )

    var yColour by color(
        name = "helditemtweaks.config.y_colour.title", def = PolyColor(0xFF6CC24A.toInt()), description = "helditemtweaks.config.y_colour.description",
        category = HANDLES, subcategory = COLOURS,
    )

    var zColour by color(
        name = "helditemtweaks.config.z_colour.title", def = PolyColor(0xFF4C8DF6.toInt()), description = "helditemtweaks.config.z_colour.description",
        category = HANDLES, subcategory = COLOURS,
    )

    var highlightColour by color(
        name = "helditemtweaks.config.highlight_colour.title", def = PolyColor(0xFFFFD84D.toInt()), description = "helditemtweaks.config.highlight_colour.description",
        category = HANDLES, subcategory = COLOURS,
    )

    var centreColour by color(
        name = "helditemtweaks.config.centre_colour.title", def = PolyColor(0xFFFFFFFF.toInt()), description = "helditemtweaks.config.centre_colour.description",
        category = HANDLES, subcategory = COLOURS,
    )

    var outlineColour by color(
        name = "helditemtweaks.config.outline_colour.title", def = PolyColor(0x80000000.toInt()), description = "helditemtweaks.config.outline_colour.description",
        category = HANDLES, subcategory = COLOURS,
    )

    var dragSpeed by slider(
        name = "helditemtweaks.config.drag_speed.title", def = 100f, description = "helditemtweaks.config.drag_speed.description",
        category = HANDLES, subcategory = DRAGGING, unit = "%", min = 25f, max = 300f, step = 5f,
    )

    var fineSpeed by slider(
        name = "helditemtweaks.config.fine_speed.title", def = 20f, description = "helditemtweaks.config.fine_speed.description",
        category = HANDLES, subcategory = DRAGGING, unit = "%", min = 5f, max = 75f, step = 5f,
    )

    private var moveAxesIndex by dropdown(
        options = MoveAxes.entries.map { it.labelKey }.toTypedArray(), def = MoveAxes.HAND.ordinal,
        name = "helditemtweaks.config.move_axes.title", description = "helditemtweaks.config.move_axes.description", category = HANDLES, subcategory = DRAGGING,
    )

    var moveAxes: MoveAxes
        get() = MoveAxes.entries.getOrElse(moveAxesIndex) { MoveAxes.HAND }
        set(value) {
            moveAxesIndex = value.ordinal
        }

    var alwaysSnap by switch(
        name = "helditemtweaks.config.always_snap.title", def = false, description = "helditemtweaks.config.always_snap.description",
        category = HANDLES, subcategory = SNAPPING,
    )

    var moveSnap by slider(
        name = "helditemtweaks.config.move_snap.title", def = 1f, description = "helditemtweaks.config.move_snap.description",
        category = HANDLES, subcategory = SNAPPING, min = 0.25f, max = 4f, step = 0.25f,
    )

    var turnSnap by slider(
        name = "helditemtweaks.config.turn_snap.title", def = 15f, description = "helditemtweaks.config.turn_snap.description",
        category = HANDLES, subcategory = SNAPPING, unit = "°", min = 1f, max = 90f, step = 1f,
    )

    var sizeSnap by slider(
        name = "helditemtweaks.config.size_snap.title", def = 10f, description = "helditemtweaks.config.size_snap.description",
        category = HANDLES, subcategory = SNAPPING, unit = "%", min = 1f, max = 50f, step = 1f,
    )

    var doubleClickReset by switch(
        name = "helditemtweaks.config.double_click_reset.title", def = true, description = "helditemtweaks.config.double_click_reset.description",
        category = HANDLES, subcategory = SHORTCUTS,
    )

    var scrollNudge by switch(
        name = "helditemtweaks.config.scroll_nudge.title", def = true, description = "helditemtweaks.config.scroll_nudge.description",
        category = HANDLES, subcategory = SHORTCUTS,
    )

    val openDiscord by button(
        name = "helditemtweaks.config.discord.title",
        text = "helditemtweaks.config.discord.button",
        description = "helditemtweaks.config.discord.description",
        category = SUPPORT,
        subcategory = SUPPORT,
    ) { DesktopHelper.browse(URI("https://discord.gg/ubpYRpUknB")) }

    val reportBug by button(
        name = "helditemtweaks.config.issues.title",
        text = "helditemtweaks.config.issues.button",
        description = "helditemtweaks.config.issues.description",
        category = SUPPORT,
        subcategory = SUPPORT,
    ) { DesktopHelper.browse(URI("https://github.com/Deftu/HeldItemTweaks/issues")) }

    val copyDebugInfo by button(
        name = "helditemtweaks.config.debug_info.title",
        text = "helditemtweaks.config.debug_info.button",
        description = "helditemtweaks.config.debug_info.description",
        category = SUPPORT,
        subcategory = SUPPORT,
    ) { DebugInfo.copy() }

    val openKofi by button(
        name = "helditemtweaks.config.kofi.title",
        text = "helditemtweaks.config.kofi.button",
        description = "helditemtweaks.config.kofi.description",
        category = SUPPORT,
        subcategory = SUPPORT,
    ) { DesktopHelper.browse(URI("https://go.deftu.dev/kofi")) }

    val moreMods by button(
        name = "helditemtweaks.config.more_mods.title",
        text = "helditemtweaks.config.more_mods.button",
        description = "helditemtweaks.config.more_mods.description",
        category = SUPPORT,
        subcategory = SUPPORT,
    ) { DesktopHelper.browse(URI("https://go.deftu.dev/modrinth")) }

    init {
        // KtConfig.addCallback passes the old value, so listen on the property itself
        ::enabled.property.addCallback(Predicate { ActiveRules.enabled = it ?: true; false })
        ::thirdPersonEveryone.property.addCallback(Predicate { ActiveRules.thirdPersonEveryone = it ?: false; false })
        ::rules.property.addCallback(Predicate { ActiveRules.publish(RuleCodec.decode(it ?: "")); false })
    }

    // Skips the colours, because the editor doesn't show them
    fun resetHandles() {
        reset(::handleSize.property)
        reset(::lineWidth.property)
        reset(::handleOpacity.property)
        reset(::outline.property)
        reset(::ringBacksIndex.property)
        reset(::axisLabels.property)
        reset(::readout.property)
        reset(::guides.property)
        reset(::fadeOthers.property)
        reset(::dragSpeed.property)
        reset(::fineSpeed.property)
        reset(::moveAxesIndex.property)
        reset(::alwaysSnap.property)
        reset(::moveSnap.property)
        reset(::turnSnap.property)
        reset(::sizeSnap.property)
        reset(::doubleClickReset.property)
        reset(::scrollNudge.property)
    }

    private fun <T> reset(property: Property<T>) {
        property.getMetadata<T>("default")?.let { property.set(it) }
    }

    fun rulesProperty(): Property<*> = ::rules.property

    fun publishAll() {
        ActiveRules.enabled = enabled
        ActiveRules.thirdPersonEveryone = thirdPersonEveryone
        ActiveRules.publish(RuleCodec.decode(rules))
    }
}
