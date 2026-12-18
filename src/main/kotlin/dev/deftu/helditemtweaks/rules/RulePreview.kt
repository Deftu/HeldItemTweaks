package dev.deftu.helditemtweaks.rules

import dev.deftu.helditemtweaks.platform.Platform
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import java.util.IdentityHashMap

// The edited hand always shows the rule. The other hand only shows it if the rule covers its item.
class RulePreview(private val book: RuleBook, private val target: RuleTarget, rule: Rule, private val offhand: Boolean) {
    val resolved = ResolvedRule(target, rule)

    // Render thread only
    private val covered = IdentityHashMap<Item, Boolean>()

    fun appliesTo(stack: ItemStack?, offhand: Boolean): Boolean {
        if (offhand == this.offhand) return true
        val item = Platform.itemOf(stack) ?: return target == RuleTarget.EmptyHand
        return covered.getOrPut(item) { book.covers(target, item) }
    }
}
