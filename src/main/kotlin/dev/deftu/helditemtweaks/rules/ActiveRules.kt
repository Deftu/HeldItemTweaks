package dev.deftu.helditemtweaks.rules

import dev.deftu.helditemtweaks.platform.Platform
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import java.util.IdentityHashMap

object ActiveRules {
    @Volatile
    private var book: RuleBook = RuleBook.EMPTY

    @Volatile
    private var revision = 0

    @Volatile
    @JvmStatic
    var enabled: Boolean = true

    @Volatile
    @JvmStatic
    var thirdPersonEveryone: Boolean = false

    @Volatile
    private var preview: RulePreview? = null

    // Render thread only
    private val byItem = IdentityHashMap<Item, ResolvedRule>()
    private var emptyHand: ResolvedRule? = null
    private var cachedRevision = -1

    fun publish(next: RuleBook) {
        book = next
        revision++
    }

    fun invalidateCategories() {
        revision++
    }

    fun preview(next: RulePreview?) {
        preview = next
    }

    @JvmStatic
    fun forStack(stack: ItemStack?, offhand: Boolean): ResolvedRule {
        preview?.let { if (it.appliesTo(stack, offhand)) return it.resolved }
        if (cachedRevision != revision) {
            byItem.clear()
            emptyHand = null
            cachedRevision = revision
        }
        val item = Platform.itemOf(stack) ?: return emptyHand ?: ResolvedRule(RuleTarget.EmptyHand, book.emptyHand).also { emptyHand = it }
        return byItem.getOrPut(item) {
            val category = ItemCategory.of(item)
            val (target, rule) = book.resolve(Platform.itemId(item), category)
            ResolvedRule(target, book.withThirdPerson(target, rule, category))
        }
    }
}
