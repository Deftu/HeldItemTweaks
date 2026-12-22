package dev.deftu.helditemtweaks.render

import dev.deftu.helditemtweaks.platform.Platform
import dev.deftu.helditemtweaks.rules.ActiveRules
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import kotlin.math.roundToInt
//? if >=1.9 {
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.world.entity.HumanoidArm
import org.joml.Vector3f
//?} else {
/*import com.mojang.blaze3d.platform.GlStateManager
*///?}
//? if >=1.21.11 {
import net.minecraft.client.renderer.SubmitNodeCollector
//?} else if >=1.9 {
/*import net.minecraft.client.renderer.MultiBufferSource
*///?}

object HeldItemHooks {
    //? if >=1.9 {
    // Middle of the fist, in pixels from the arm part's origin
    private const val PUNCHY_HAND_Y = 9f

    // Render thread only
    private val scratch = PoseStack()
    private val hand = Vector3f()
    private val drawn = arrayOfNulls<ItemStack>(2)
    private var drawingOffhand = false

    // The hand keeps drawing the old item until it's out of view
    @JvmStatic
    fun drawing(stack: ItemStack, offhand: Boolean, pose: PoseStack?) {
        drawn[if (offhand) 1 else 0] = stack
        drawingOffhand = offhand
        UsePose.begin(pose, ActiveRules.enabled && Platform.isUsing(offhand) && ActiveRules.forStack(stack, offhand).useAnimation != 1f)
    }

    // Item stacks can hold on to a world
    fun forgetDrawn() = drawn.fill(null)

    @JvmStatic
    fun drawnStack(arm: HumanoidArm): ItemStack? = drawn[if (Platform.isOffhand(arm)) 1 else 0] ?: Platform.stackInArm(arm)
    //?} else {
    /*@JvmStatic
    fun drawing(stack: ItemStack?) {
        UsePose.begin(ActiveRules.enabled && Platform.isUsing(false) && ActiveRules.forStack(stack, false).useAnimation != 1f)
    }
    *///?}

    @JvmStatic
    //? if >=1.9 {
    fun firstPerson(pose: PoseStack, stack: ItemStack?, offhand: Boolean) {
    //?} else {
    /*fun firstPerson(stack: ItemStack?) {
        val offhand = false
    *///?}
        if (!ActiveRules.enabled) return
        val rule = ActiveRules.forStack(stack, offhand)
        val direction = Platform.armDirection(offhand)
        //? if >=1.9 {
        UsePose.soften(pose, rule.useAnimation, direction)
        //?} else
        /*UsePose.soften(rule.useAnimation)*/
        val pivotX = direction * ItemPose.ITEM_PIVOT_X * ItemPose.PIXEL
        val pivotY = ItemPose.ITEM_PIVOT_Y * ItemPose.PIXEL
        val pivotZ = ItemPose.ITEM_PIVOT_Z * ItemPose.PIXEL
        //? if >=1.9 {
        if (HandFrames.active) HandFrames.capture(pose, HandFrames.slot(false, offhand), pivotX, pivotY, pivotZ)
        // Nothing can be drawn at this size, and the editor still gets its handles
        if (rule.opacityStep(offhand) == 0) return pose.scale(0f, 0f, 0f)
        ItemPose.apply(pose, (if (offhand) rule.firstPersonOff else rule.firstPersonMain) ?: return, direction, pivotX, pivotY, pivotZ)
        //?} else {
        /*val transform = rule.firstPersonMain
        if (transform == null && !HandFrames.active && rule.opacityStep(offhand) > 0) return
        ItemPose.enterFirstPerson()
        if (HandFrames.active) HandFrames.capture(HandFrames.slot(false, offhand), pivotX, pivotY, pivotZ)
        if (transform != null) ItemPose.apply(transform, direction, pivotX, pivotY, pivotZ)
        ItemPose.leaveFirstPerson()
        // Nothing can be drawn at this size, and the editor still gets its handles
        if (rule.opacityStep(offhand) == 0) GlStateManager.scalef(0f, 0f, 0f)
        *///?}
    }

    @JvmStatic
    //? if >=1.21.11 {
    fun beginFade(collector: SubmitNodeCollector, stack: ItemStack?, offhand: Boolean) {
        if (ActiveRules.enabled) FadedSubmits.begin(collector, ActiveRules.forStack(stack, offhand).opacityStep(offhand))
    }
    //?} else if >=1.9 {
    /*fun beginFade(buffers: MultiBufferSource, stack: ItemStack?, offhand: Boolean): MultiBufferSource =
        if (ActiveRules.enabled) FadedBuffers.begin(buffers, ActiveRules.forStack(stack, offhand).opacityStep(offhand)) else buffers
    *///?} else {
    /*fun beginFade(stack: ItemStack?) {
        if (ActiveRules.enabled) FadedQuads.begin(ActiveRules.forStack(stack, false).opacityStep(false))
    }
    *///?}

    @JvmStatic
    //? if >=1.9 {
    fun arm(pose: PoseStack, arm: HumanoidArm) {
        if (!ActiveRules.enabled) return
        val offhand = Platform.isOffhand(arm)
    //?} else {
    /*fun arm() {
        if (!ActiveRules.enabled) return
        val offhand = false
    *///?}
        val direction = Platform.armDirection(offhand)
        val pivotX = direction * ItemPose.ARM_PIVOT_X * ItemPose.PIXEL
        val pivotY = ItemPose.ARM_PIVOT_Y * ItemPose.PIXEL
        //? if >=1.9 {
        if (HandFrames.active) HandFrames.capture(pose, HandFrames.slot(true, offhand), pivotX, pivotY, 0f)
        ItemPose.apply(pose, transformFor(arm) ?: return, direction, pivotX, pivotY, 0f)
        //?} else {
        /*if (HandFrames.active) HandFrames.capture(HandFrames.slot(true, offhand), pivotX, pivotY, 0f)
        ItemPose.apply(ActiveRules.forStack(null, offhand).armMain ?: return, direction, pivotX, pivotY, 0f)
        *///?}
    }

    //? if >=1.9 {
    // Punchy! poses the arm itself, so get the pivot from where the hand ended up. Returning true means a pose was pushed.
    @JvmStatic
    fun punchyArm(pose: PoseStack, part: ModelPart, arm: HumanoidArm, capture: Boolean): Boolean {
        if (!ActiveRules.enabled) return false
        val direction = if (arm == HumanoidArm.RIGHT) 1f else -1f
        scratch.setIdentity()
        part.translateAndRotate(scratch)
        scratch.last().pose().transformPosition(-direction * ItemPose.PIXEL, PUNCHY_HAND_Y * ItemPose.PIXEL, 0f, hand)
        if (capture && HandFrames.active) HandFrames.capture(pose, HandFrames.slot(true, Platform.isOffhand(arm)), hand.x, hand.y, hand.z)
        val transform = transformFor(arm) ?: return false
        pose.pushPose()
        ItemPose.apply(pose, transform, direction, hand.x, hand.y, hand.z)
        return true
    }

    private fun transformFor(arm: HumanoidArm): FloatArray? {
        val rule = ActiveRules.forStack(drawnStack(arm), Platform.isOffhand(arm))
        return if (Platform.isOffhand(arm)) rule.armOff else rule.armMain
    }
    //?}

    @JvmStatic
    fun thirdPerson(stack: ItemStack?, offhand: Boolean, holder: Any): FloatArray? {
        if (!changesThirdPerson(holder)) return null
        val rule = ActiveRules.forStack(stack, offhand)
        return if (offhand) rule.thirdPersonOff else rule.thirdPersonMain
    }

    @JvmStatic
    //? if >=1.9 {
    fun idleSway(stack: ItemStack?, offhand: Boolean, holder: Any): Float =
        if (changesThirdPerson(holder)) ActiveRules.forStack(stack, offhand).idleSway else 1f
    //?} else {
    /*fun idleSway(holder: Any): Float =
        if (holder is LivingEntity && changesThirdPerson(holder)) ActiveRules.forStack(holder.displayItemInHand, false).idleSway else 1f
    *///?}

    private fun changesThirdPerson(holder: Any): Boolean =
        ActiveRules.enabled && (if (ActiveRules.thirdPersonEveryone) Platform.isPlayer(holder) else Platform.isOwnPlayer(holder))

    @JvmStatic
    //? if >=1.9 {
    fun equipHeight(inverseArmHeight: Float, arm: HumanoidArm): Float {
    //?} else {
    /*fun equipHeight(inverseArmHeight: Float, stack: ItemStack?): Float {
    *///?}
        if (!ActiveRules.enabled || inverseArmHeight == 0f) return inverseArmHeight
        //? if >=1.9 {
        val height = inverseArmHeight * ActiveRules.forStack(drawnStack(arm), Platform.isOffhand(arm)).equipDrop
        //?} else
        /*val height = inverseArmHeight * ActiveRules.forStack(stack, false).equipDrop*/
        UsePose.handDrop = height
        return height
    }

    //? if >=1.9 {
    @JvmStatic
    fun useDip(dipped: Float, height: Float, offhand: Boolean): Float {
        if (!ActiveRules.enabled || Platform.HAS_PUNCHY || !Platform.isUsing(offhand)) return dipped
        return height + (dipped - height) * ActiveRules.forStack(drawn[if (offhand) 1 else 0], offhand).useAnimation
    }
    //?}

    @JvmStatic
    //? if >=1.9 {
    fun swingSize(): Float =
        if (ActiveRules.enabled) ActiveRules.forStack(drawn[if (drawingOffhand) 1 else 0], drawingOffhand).swingSize else 1f
    //?} else {
    /*fun swingSize(stack: ItemStack?): Float =
        if (ActiveRules.enabled) ActiveRules.forStack(stack, false).swingSize else 1f
    *///?}

    @JvmStatic
    fun changesSwing(entity: Any): Boolean = ActiveRules.enabled && Platform.isOwnPlayer(entity)

    // Doesn't check enabled. Call changesSwing first.
    @JvmStatic
    fun swingDuration(ticks: Int, stack: ItemStack?, offhand: Boolean, entity: LivingEntity): Int {
        val rule = ActiveRules.forStack(stack, offhand)
        if (rule.swingSpeed == 1f && rule.hasteSwing == 1f) return ticks
        val duration = ticks + Platform.ticksSavedByHaste(entity) * (1f - rule.hasteSwing)
        return (duration / rule.swingSpeed).roundToInt().coerceAtLeast(1)
    }
}
