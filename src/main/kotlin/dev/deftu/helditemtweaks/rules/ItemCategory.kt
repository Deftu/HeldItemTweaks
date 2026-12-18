package dev.deftu.helditemtweaks.rules

import dev.deftu.helditemtweaks.platform.Platform
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.BowItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.PotionItem
//? if >=1.9 {
import net.minecraft.world.item.ItemStack
import net.minecraft.core.component.DataComponents
import net.minecraft.tags.ItemTags
import net.minecraft.world.item.ArrowItem
import net.minecraft.world.item.CrossbowItem
import net.minecraft.world.item.EnderEyeItem
import net.minecraft.world.item.EnderpearlItem
import net.minecraft.world.item.FishingRodItem
import net.minecraft.world.item.FlintAndSteelItem
import net.minecraft.world.item.ProjectileItem
import net.minecraft.world.item.ShearsItem
import net.minecraft.world.item.ShieldItem
import net.minecraft.world.item.ThrowablePotionItem
//?} else {
/*import net.minecraft.item.AxeItem
import net.minecraft.item.EggItem
import net.minecraft.item.EnderEyeItem
import net.minecraft.item.EnderPearlItem
import net.minecraft.item.ExperienceBottleItem
import net.minecraft.item.FireChargeItem
import net.minecraft.item.FishingRodItem
import net.minecraft.item.FlintAndSteelItem
import net.minecraft.item.FoodItem
import net.minecraft.item.HoeItem
import net.minecraft.world.item.Items
import net.minecraft.item.PickaxeItem
import net.minecraft.item.ShearsItem
import net.minecraft.item.ShovelItem
import net.minecraft.item.SnowballItem
import net.minecraft.item.SwordItem
*///?}

// An item gets the first category it fits, so the order matters
enum class ItemCategory(val key: String, val icon: String) {
    SWORDS("swords", "minecraft:iron_sword"),
    AXES("axes", "minecraft:iron_axe"),
    TOOLS("tools", "minecraft:iron_pickaxe"),
    BOWS("bows", "minecraft:bow"),
    SHIELDS("shields", "minecraft:shield"),
    POTIONS("potions", "minecraft:potion"),
    PROJECTILES("projectiles", "minecraft:arrow"),
    FOOD("food", "minecraft:apple"),
    BLOCKS("blocks", "minecraft:stone"),
    OTHER("other", "minecraft:paper");

    fun label(): String = Platform.translate("category.$key")

    companion object {
        fun byKey(key: String): ItemCategory? = entries.firstOrNull { it.key == key }

        fun of(item: Item): ItemCategory {
            //? if >=1.9 {
            // Tags only load when you join a world, so cache this per world
            val stack = ItemStack(item)
            val sword = stack.`is`(ItemTags.SWORDS)
            val axe = stack.`is`(ItemTags.AXES)
            val digger = stack.`is`(ItemTags.PICKAXES) || stack.`is`(ItemTags.SHOVELS) || stack.`is`(ItemTags.HOES)
            val crossbow = item is CrossbowItem
            val shield = item is ShieldItem
            val thrownPotion = item is ThrowablePotionItem
            val thrown = item is ProjectileItem || item is ArrowItem || item is EnderpearlItem
            val food = stack.has(DataComponents.FOOD)
            //?} else {
            /*val sword = item is SwordItem
            val axe = item is AxeItem
            val digger = item is PickaxeItem || item is ShovelItem || item is HoeItem
            val crossbow = false
            val shield = false
            val thrownPotion = false
            val thrown = item is SnowballItem || item is EggItem || item is EnderPearlItem || item is ExperienceBottleItem ||
                item is FireChargeItem || item === Items.ARROW
            val food = item is FoodItem
            *///?}
            return when {
                sword -> SWORDS
                axe -> AXES
                digger || item is ShearsItem || item is FishingRodItem || item is FlintAndSteelItem -> TOOLS
                item is BowItem || crossbow -> BOWS
                shield -> SHIELDS
                item is PotionItem || thrownPotion -> POTIONS
                thrown || item is EnderEyeItem -> PROJECTILES
                food -> FOOD
                item is BlockItem -> BLOCKS
                else -> OTHER
            }
        }
    }
}
