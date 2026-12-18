package dev.deftu.helditemtweaks.rules

sealed interface RuleTarget {
    object Default : RuleTarget

    object EmptyHand : RuleTarget

    data class Category(val category: ItemCategory) : RuleTarget

    data class Item(val id: String) : RuleTarget
}
