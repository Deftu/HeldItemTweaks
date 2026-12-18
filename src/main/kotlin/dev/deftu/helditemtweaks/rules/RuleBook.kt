package dev.deftu.helditemtweaks.rules

import dev.deftu.helditemtweaks.platform.Platform
import net.minecraft.world.item.Item

data class RuleBook(
    val default: Rule = Rule.DEFAULT,
    val emptyHand: Rule = Rule.DEFAULT,
    val categories: Map<ItemCategory, Rule> = emptyMap(),
    val items: Map<String, Rule> = emptyMap(),
) {
    operator fun get(target: RuleTarget): Rule? = when (target) {
        RuleTarget.Default -> default
        RuleTarget.EmptyHand -> emptyHand
        is RuleTarget.Category -> categories[target.category]
        is RuleTarget.Item -> items[target.id]
    }

    fun with(target: RuleTarget, rule: Rule): RuleBook = when (target) {
        RuleTarget.Default -> copy(default = rule)
        RuleTarget.EmptyHand -> copy(emptyHand = rule)
        is RuleTarget.Category -> copy(categories = categories + (target.category to rule))
        is RuleTarget.Item -> copy(items = items + (target.id to rule))
    }

    fun without(target: RuleTarget): RuleBook = when (target) {
        RuleTarget.Default -> copy(default = Rule.DEFAULT)
        RuleTarget.EmptyHand -> copy(emptyHand = Rule.DEFAULT)
        is RuleTarget.Category -> copy(categories = categories - target.category)
        is RuleTarget.Item -> copy(items = items - target.id)
    }

    fun resolve(itemId: String?, category: ItemCategory): Pair<RuleTarget, Rule> {
        if (itemId != null) {
            val item = items[itemId]
            if (item != null && item.enabled) return RuleTarget.Item(itemId) to item
        }
        val byCategory = categories[category]
        if (byCategory != null && byCategory.enabled) return RuleTarget.Category(category) to byCategory
        return RuleTarget.Default to default
    }

    fun thirdPersonOwner(target: RuleTarget, category: ItemCategory?): RuleTarget {
        if (target == RuleTarget.EmptyHand || this[target]?.thirdPersonEnabled == true) return target
        val type = category?.takeIf { target is RuleTarget.Item }?.let { RuleTarget.Category(it) } ?: return RuleTarget.Default
        val rule = this[type] ?: return RuleTarget.Default
        return if (rule.enabled && rule.thirdPersonEnabled) type else RuleTarget.Default
    }

    fun withThirdPerson(target: RuleTarget, rule: Rule, category: ItemCategory?): Rule {
        if (rule.thirdPersonEnabled) return rule
        val owner = thirdPersonOwner(target, category)
        val source = this[owner]
        return if (owner == target || source == null || !source.enabled || !source.thirdPersonEnabled) rule else rule.withThirdPersonOf(source)
    }

    // True if items using the other rule would show this rule's third person look
    fun sharesThirdPerson(target: RuleTarget, used: RuleTarget, category: ItemCategory?): Boolean {
        val rule = (this[target] ?: default).copy(enabled = true, thirdPersonEnabled = true)
        return with(target, rule).thirdPersonOwner(used, category) == target
    }

    // Treats the rule as on, even if it's off or doesn't exist yet
    fun covers(target: RuleTarget, item: Item): Boolean {
        val book = with(target, (this[target] ?: default).copy(enabled = true))
        return book.resolve(Platform.itemId(item), ItemCategory.of(item)).first == target
    }

    fun otherRuleFor(item: Item?, target: RuleTarget): RuleTarget? = when {
        item == null -> RuleTarget.EmptyHand.takeIf { target != it }
        covers(target, item) -> null
        else -> resolve(Platform.itemId(item), ItemCategory.of(item)).first
    }

    // Height is in blocks. Returns null if shields already have a rule.
    fun withShieldHeight(height: Float): RuleBook? {
        if (ItemCategory.SHIELDS in categories) return null
        val base = if (default.enabled) default else Rule.DEFAULT
        fun Transform.raised() = copy(positionY = (positionY + height * 16f).coerceIn(-Transform.MAX_OFFSET, Transform.MAX_OFFSET))
        return with(RuleTarget.Category(ItemCategory.SHIELDS), base.copy(thirdPersonEnabled = false, firstPerson = base.firstPerson.raised(), firstPersonOffhand = base.firstPersonOffhand.raised()))
    }

    companion object {
        @JvmField
        val EMPTY = RuleBook()
    }
}
