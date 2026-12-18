package dev.deftu.helditemtweaks.platform

import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.Minecraft
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import org.polyfrost.oneconfig.api.platform.v1.Platform as OneConfigPlatform
//? if >=1.9 {
import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.CameraType
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.InteractionHand
import net.minecraft.world.effect.MobEffectUtil
import net.minecraft.world.entity.HumanoidArm
//?} else {
/*import net.minecraft.entity.living.effect.StatusEffect
import org.lwjgl.input.Keyboard
import org.lwjgl.input.Mouse
*///?}
//? if >=1.21.11 {
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.client.input.MouseButtonInfo
import net.minecraft.client.renderer.entity.state.AvatarRenderState
//?} else
/*import net.minecraft.world.entity.player.Player*/

object Platform {
    //? if >=1.9 {
    const val HAS_OFFHAND = true
    //?} else
    /*const val HAS_OFFHAND = false*/

    const val FIRST_PERSON = 0
    const val THIRD_PERSON = 1
    const val THIRD_PERSON_FRONT = 2
    private const val HOTBAR_SIZE = 9
    //? if <1.9
    /*private const val RIGHT_CLICK = 1*/

    private val minecraft: Minecraft
        get() = Minecraft.getInstance()

    fun translate(key: String, vararg args: Any?): String = OneConfigPlatform.i18n().translateString("helditemtweaks.$key", *args)

    fun inWorld(): Boolean = minecraft.player != null

    val HAS_PUNCHY: Boolean = FabricLoader.getInstance().isModLoaded("punchy")

    fun isOwnPlayer(subject: Any): Boolean {
        val player = minecraft.player ?: return false
        if (subject === player) return true
        //? if >=1.21.11 {
        return subject is AvatarRenderState && subject.id == player.id
        //?} else
        /*return false*/
    }

    fun isPlayer(subject: Any): Boolean {
        //? if >=1.21.11 {
        return subject is AvatarRenderState
        //?} else
        /*return subject is Player*/
    }

    fun isLeftHanded(): Boolean {
        //? if >=1.9 {
        return minecraft.options.mainHand().get() == HumanoidArm.LEFT
        //?} else
        /*return false*/
    }

    fun itemOf(stack: ItemStack?): Item? {
        //? if >=1.9 {
        return if (stack == null || stack.isEmpty) null else stack.item
        //?} else
        /*return stack?.item*/
    }

    fun itemId(item: Item): String? {
        //? if >=1.9 {
        return BuiltInRegistries.ITEM.getKey(item).toString()
        //?} else
        /*return Item.REGISTRY.getKey(item)?.toString()*/
    }

    // Slow, because it goes through the whole registry
    fun itemById(id: String): Item? {
        //? if >=1.9 {
        return BuiltInRegistries.ITEM.firstOrNull { BuiltInRegistries.ITEM.getKey(it).toString() == id }
        //?} else
        /*return Item.REGISTRY.firstOrNull { Item.REGISTRY.getKey(it)?.toString() == id }*/
    }

    fun cameraMode(): Int {
        //? if >=1.9 {
        return minecraft.options.cameraType.ordinal
        //?} else
        /*return minecraft.options.perspective*/
    }

    fun setCameraMode(mode: Int) {
        //? if >=1.9 {
        minecraft.options.cameraType = CameraType.entries[mode]
        //?} else
        /*minecraft.options.perspective = mode*/
    }

    @JvmStatic
    fun armDirection(offhand: Boolean): Float {
        //? if >=1.9 {
        val mainArm = minecraft.player?.mainArm ?: HumanoidArm.RIGHT
        val arm = if (offhand) mainArm.opposite else mainArm
        return if (arm == HumanoidArm.RIGHT) 1f else -1f
        //?} else
        /*return 1f*/
    }

    fun ticksSavedByHaste(entity: LivingEntity): Int {
        //? if >=1.9 {
        return if (MobEffectUtil.hasDigSpeed(entity)) 1 + MobEffectUtil.getDigSpeedAmplification(entity) else 0
        //?} else
        /*return entity.getEffectInstance(StatusEffect.HASTE)?.let { 1 + it.amplifier } ?: 0*/
    }

    fun isUsing(offhand: Boolean): Boolean {
        val player = minecraft.player ?: return false
        //? if >=1.9 {
        return player.isUsingItem && player.useItemRemainingTicks > 0 && (player.usedItemHand == InteractionHand.OFF_HAND) == offhand
        //?} else
        /*return player.itemUseTimer > 0*/
    }

    fun heldItem(offhand: Boolean): Item? {
        val player = minecraft.player ?: return null
        //? if >=1.9 {
        return itemOf(player.getItemInHand(if (offhand) InteractionHand.OFF_HAND else InteractionHand.MAIN_HAND))
        //?} else
        /*return itemOf(player.displayItemInHand)*/
    }

    fun hotbarSlot(keyCode: Int): Int? {
        //? if >=1.9 {
        val slots = minecraft.options.keyHotbarSlots
        //?} else
        /*val slots = minecraft.options.hotbarKeyBindings*/
        //? if >=26.4 {
        /*val event = KeyEvent(keyCode, 0, 0, false)
        return slots.indexOfFirst { it.matches(event) }.takeIf { it >= 0 }
        *///?} else if >=1.21.11 {
        val event = KeyEvent(keyCode, 0, 0)
        return slots.indexOfFirst { it.matches(event) }.takeIf { it >= 0 }
        //?} else if >=1.9 {
        /*return slots.indexOfFirst { it.matches(keyCode, 0) }.takeIf { it >= 0 }
        *///?} else
        /*return slots.indexOfFirst { it.keyCode != 0 && it.keyCode == Keyboard.getEventKey() }.takeIf { it >= 0 }*/
    }

    // The editor needs left and right click, even if they're bound to a slot
    fun hotbarSlotOfMouse(button: Int): Int? {
        //? if >=1.9
        if (button == InputConstants.MOUSE_BUTTON_LEFT || button == InputConstants.MOUSE_BUTTON_RIGHT) return null
        //? if >=1.21.11 {
        val event = MouseButtonEvent(0.0, 0.0, MouseButtonInfo(button, 0))
        return minecraft.options.keyHotbarSlots.indexOfFirst { it.matchesMouse(event) }.takeIf { it >= 0 }
        //?} else if >=1.9 {
        /*return minecraft.options.keyHotbarSlots.indexOfFirst { it.matchesMouse(button) }.takeIf { it >= 0 }
        *///?} else {
        /*val legacyButton = Mouse.getEventButton()
        if (legacyButton <= RIGHT_CLICK) return null
        // Mouse buttons are negative key codes here, starting at -100
        return minecraft.options.hotbarKeyBindings.indexOfFirst { it.keyCode == legacyButton - 100 }.takeIf { it >= 0 }
        *///?}
    }

    fun isHotbarKey(letter: String): Boolean {
        //? if >=1.9 {
        return hotbarSlot(InputConstants.getKey("key.keyboard.${letter.lowercase()}").value) != null
        //?} else
        /*return Keyboard.getKeyIndex(letter).let { code -> minecraft.options.hotbarKeyBindings.any { it.keyCode == code } }*/
    }

    fun selectSlot(slot: Int) {
        val inventory = minecraft.player?.inventory ?: return
        //? if >=1.21.11 {
        inventory.selectedSlot = slot
        //?} else if >=1.9 {
        /*inventory.selected = slot
        *///?} else
        /*inventory.selectedSlot = slot*/
    }

    fun stepSlot(by: Int) {
        val inventory = minecraft.player?.inventory ?: return
        //? if >=1.21.11 {
        val current = inventory.selectedSlot
        //?} else if >=1.9 {
        /*val current = inventory.selected
        *///?} else
        /*val current = inventory.selectedSlot*/
        selectSlot((current + by).mod(HOTBAR_SIZE))
    }

    //? if >=1.9 {
    @JvmStatic
    fun isOffhand(arm: HumanoidArm): Boolean = arm != (minecraft.player?.mainArm ?: HumanoidArm.RIGHT)

    @JvmStatic
    fun stackInArm(arm: HumanoidArm): ItemStack? {
        val player = minecraft.player ?: return null
        return player.getItemInHand(if (arm == player.mainArm) InteractionHand.MAIN_HAND else InteractionHand.OFF_HAND)
    }
    //?}
}
