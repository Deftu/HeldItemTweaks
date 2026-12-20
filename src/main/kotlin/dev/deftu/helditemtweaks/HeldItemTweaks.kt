package dev.deftu.helditemtweaks

import dev.deftu.helditemtweaks.config.HeldItemTweaksConfig
import dev.deftu.helditemtweaks.config.OverlayTweaksImport
import dev.deftu.helditemtweaks.editor.EditorScreen
//? if >=1.9
import dev.deftu.helditemtweaks.render.HeldItemHooks
import dev.deftu.helditemtweaks.rules.ActiveRules
import net.fabricmc.api.ClientModInitializer
import org.polyfrost.oneconfig.api.commands.v1.CommandManager
import org.polyfrost.oneconfig.api.event.v1.EventDelay
import org.polyfrost.oneconfig.api.event.v1.EventManager
import org.polyfrost.oneconfig.api.event.v1.events.WorldEvent
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.OneConfigUI
import org.polyfrost.oneconfig.api.ui.v1.page.OneConfigDestination
import org.polyfrost.oneconfig.api.ui.v1.page.OneConfigPages

object HeldItemTweaks : ClientModInitializer {
    const val NAME = "Held Item Tweaks"
    const val ID = "helditemtweaks"
    const val ICON = "/assets/helditemtweaks/helditemtweaks.svg"

    override fun onInitializeClient() {
        HeldItemTweaksConfig.preload()
        OverlayTweaksImport.run()
        HeldItemTweaksConfig.publishAll()
        EventManager.register(WorldEvent.Load::class.java) { _: WorldEvent.Load -> ActiveRules.invalidateCategories() }
        //? if >=1.9
        EventManager.register(WorldEvent.Unload::class.java) { _: WorldEvent.Unload -> HeldItemHooks.forgetDrawn() }
        registerCommands()
    }

    fun openConfig() {
        @OptIn(ExperimentalOneConfigUiApi::class)
        OneConfigUI.open(OneConfigDestination.ModConfig(OneConfigPages.modConfig(HeldItemTweaksConfig.id)))
    }

    private fun registerCommands() {
        CommandManager.register(
            CommandManager.literal(ID)
                // The chat screen is still open here. Without the wait, closing the editor would go back to chat.
                .executes { EventDelay.tick(1) { EditorScreen.open() }; 1 }
                .then(CommandManager.literal("config").executes { EventDelay.tick(1) { openConfig() }; 1 }),
        )
    }
}
