package dev.deftu.helditemtweaks.config

import dev.deftu.helditemtweaks.HeldItemTweaks
import net.fabricmc.loader.api.FabricLoader
import net.fabricmc.loader.api.ModContainer
import org.polyfrost.oneconfig.api.notifications.v1.Notifications
import org.polyfrost.oneconfig.api.platform.v1.Platform
import org.polyfrost.oneconfig.utils.v1.ClipboardHelper

object DebugInfo {
    private val VERSIONS = listOf(HeldItemTweaks.ID, "minecraft", "fabricloader", "oneconfig", "java")

    fun copy() {
        if (ClipboardHelper.setString(build())) {
            Notifications.success(translate("helditemtweaks.config.debug_info.copied"), translate("helditemtweaks.config.debug_info.copied.description"))
        } else {
            Notifications.error(translate("helditemtweaks.config.debug_info.failed"), translate("helditemtweaks.config.debug_info.failed.description"))
        }
    }

    private fun build(): String {
        val loader = FabricLoader.getInstance()
        val versions = VERSIONS.mapNotNull { loader.getModContainer(it).orElse(null) }
            .map { "${it.metadata.name} ${it.version}" }
        val mods = loader.allMods
            .filter { it.metadata.id !in VERSIONS && !it.containingMod.isPresent }
            .map { "${it.metadata.id} ${it.version}" }
            .sorted()
        return (versions + "" + "Mods (${mods.size}):" + mods).joinToString("\n")
    }

    private val ModContainer.version: String
        get() = metadata.version.friendlyString

    private fun translate(key: String): String = Platform.i18n().translateString(key)
}
