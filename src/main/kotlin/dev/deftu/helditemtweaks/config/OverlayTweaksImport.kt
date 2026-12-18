package dev.deftu.helditemtweaks.config

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import dev.deftu.helditemtweaks.platform.Platform
import dev.deftu.helditemtweaks.rules.RuleCodec
import net.fabricmc.loader.api.FabricLoader
import java.nio.file.Files

// Copies the shield height from OverlayTweaks once it no longer has the option itself
object OverlayTweaksImport {
    private const val MOD_ID = "overlaytweaks"
    private const val CONFIG_CLASS = "dev.microcontrollers.overlaytweaks.config.OverlayTweaksConfig"
    private const val SHIELD_HEIGHT = "customShieldHeight"

    fun run() {
        if (!Platform.HAS_OFFHAND || HeldItemTweaksConfig.shieldHeightImported) return
        if (!FabricLoader.getInstance().isModLoaded(MOD_ID) || stillLowersShields()) return
        val height = readShieldHeight()
        if (height != 0f) {
            RuleCodec.decode(HeldItemTweaksConfig.rules).withShieldHeight(height)?.let { HeldItemTweaksConfig.rules = RuleCodec.encode(it) }
        }
        HeldItemTweaksConfig.shieldHeightImported = true
        HeldItemTweaksConfig.save()
    }

    // Shields would be lowered twice if both mods did it
    private fun stillLowersShields(): Boolean = runCatching {
        Class.forName(CONFIG_CLASS, false, javaClass.classLoader).getField(SHIELD_HEIGHT)
    }.isSuccess

    private fun readShieldHeight(): Float = runCatching {
        val file = FabricLoader.getInstance().configDir.resolve("overlaytweaks.json")

        // 1.8.9 ships an old Gson without parseReader
        @Suppress("DEPRECATION")
        val json = Files.newBufferedReader(file).use { JsonParser().parse(it) } as JsonObject
        if (json.get("enabled")?.asBoolean == false) 0f else json.get(SHIELD_HEIGHT)?.asFloat?.takeIf { it.isFinite() } ?: 0f
    }.getOrDefault(0f)
}
