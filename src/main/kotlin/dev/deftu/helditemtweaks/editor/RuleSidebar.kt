@file:OptIn(ExperimentalOneConfigUiApi::class, ExperimentalDesignUiApi::class)

package dev.deftu.helditemtweaks.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.deftu.helditemtweaks.platform.Platform
import dev.deftu.helditemtweaks.rules.ItemCategory
import dev.deftu.helditemtweaks.rules.Rule
import dev.deftu.helditemtweaks.rules.RuleBook
import dev.deftu.helditemtweaks.rules.RuleTarget
import org.polyfrost.design.ui.ExperimentalDesignUiApi
import org.polyfrost.design.ui.components.Badge
import org.polyfrost.design.ui.components.BadgeTone
import org.polyfrost.design.ui.components.ControlSize
import org.polyfrost.design.ui.components.Icon
import org.polyfrost.design.ui.components.IconButton
import org.polyfrost.design.ui.components.ScrollContainer
import org.polyfrost.design.ui.components.SearchField
import org.polyfrost.design.ui.components.Text
import org.polyfrost.design.ui.components.TextButton
import org.polyfrost.design.ui.components.selectableRow
import org.polyfrost.design.ui.theme.PolyTheme
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.catalog.ItemDescriptor
import org.polyfrost.oneconfig.api.ui.v1.catalog.ItemIcon

private const val MAX_ADD_RESULTS = 8
internal const val DEFAULT_ICON = "minecraft:stick"

//? if >=1.9 {
internal const val EMPTY_HAND_ICON = "minecraft:player_head"
//?} else
/*internal const val EMPTY_HAND_ICON = "minecraft:skull"*/

@Composable
fun RuleSidebar(
    book: RuleBook,
    selected: RuleTarget,
    names: Map<String, String>,
    catalog: List<ItemDescriptor>,
    onSelect: (RuleTarget) -> Unit,
    onRemove: (RuleTarget) -> Unit,
    onAdd: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = PolyTheme.current
    val spacing = theme.spacing
    var query by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    val needle = query.trim().lowercase()
    fun matches(label: String) = needle.isEmpty() || label.lowercase().contains(needle)

    val categories = ItemCategory.entries.filter { (Platform.HAS_OFFHAND || it != ItemCategory.SHIELDS) && matches(it.label()) }
    val items = book.items.keys.map { it to (names[it] ?: it) }.filter { matches(it.second) }.sortedBy { it.second }
    val additions = remember(needle, catalog, book.items.keys) {
        if (needle.isEmpty()) emptyList()
        else catalog.asSequence()
            .filter { it.id !in book.items && (it.displayName.lowercase().contains(needle) || it.id.contains(needle)) }
            .sortedBy { if (it.displayName.lowercase().startsWith(needle)) 0 else 1 }
            .take(MAX_ADD_RESULTS)
            .toList()
    }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(spacing.s)) {
        SearchField(query, { query = it }, Modifier.fillMaxWidth(), placeholder = Platform.translate("sidebar.search"), size = ControlSize.Regular, focusRequester = focus)
        ScrollContainer(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                val builtIn = listOf(
                    Triple(RuleTarget.Default, Platform.translate("rule.default"), DEFAULT_ICON),
                    Triple(RuleTarget.EmptyHand, Platform.translate("rule.empty_hand"), EMPTY_HAND_ICON),
                ).filter { matches(it.second) }
                if (builtIn.isNotEmpty()) GroupLabel(Platform.translate("sidebar.everything"))
                for ((target, label, icon) in builtIn) {
                    SidebarRow(label, icon, selected == target, badgeFor(book[target] ?: Rule.DEFAULT)) { onSelect(target) }
                }
                if (categories.isNotEmpty()) GroupLabel(Platform.translate("sidebar.types"))
                for (category in categories) {
                    val target = RuleTarget.Category(category)
                    SidebarRow(category.label(), category.icon, selected == target, book.categories[category]?.let(::badgeFor)) { onSelect(target) }
                }
                if (items.isNotEmpty()) GroupLabel(Platform.translate("sidebar.items"))
                for ((id, name) in items) {
                    val target = RuleTarget.Item(id)
                    SidebarRow(name, id, selected == target, book.items[id]?.takeIf { !it.enabled }?.let(::badgeFor), onRemove = { onRemove(target) }) { onSelect(target) }
                }
                if (needle.isNotEmpty()) {
                    GroupLabel(Platform.translate("sidebar.add"))
                    if (additions.isEmpty()) {
                        Text(Platform.translate("sidebar.no_match", query), Modifier.padding(horizontal = spacing.s), theme.textColorSecondary, PolyTheme.typography.small)
                    }
                    for (item in additions) {
                        SidebarRow(item.displayName, item.id, false, null, trailingIcon = "plus") {
                            query = ""
                            onAdd(item.id)
                        }
                    }
                }
            }
        }
        if (needle.isEmpty()) {
            TextButton(Platform.translate("sidebar.add"), { val _ = runCatching { focus.requestFocus() } }, fillWidth = true, leading = { Icon("plus", null, Modifier.size(14.dp)) })
        }
    }
}

private fun badgeFor(rule: Rule): Pair<String, BadgeTone>? = when {
    rule == Rule.DEFAULT -> null
    rule.enabled -> Platform.translate("sidebar.custom") to BadgeTone.Accent
    else -> Platform.translate("sidebar.off") to BadgeTone.Danger
}

@Composable
private fun GroupLabel(text: String) {
    val theme = PolyTheme.current
    Text(text.uppercase(), Modifier.padding(start = theme.spacing.s, top = theme.spacing.m, bottom = theme.spacing.xs), theme.textColorSecondary, PolyTheme.typography.eyebrow)
}

@Composable
private fun SidebarRow(
    label: String,
    icon: String,
    selected: Boolean,
    badge: Pair<String, BadgeTone>?,
    trailingIcon: String? = null,
    onRemove: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    val theme = PolyTheme.current
    val spacing = theme.spacing
    Row(
        Modifier.fillMaxWidth().selectableRow(selected, onClick, label).padding(horizontal = spacing.s, vertical = spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.s),
    ) {
        ItemIcon(icon, Modifier.size(18.dp), framed = false)
        Text(label, Modifier.weight(1f), theme.textColor, PolyTheme.typography.body, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (badge != null) Badge(badge.first, tone = badge.second)
        if (onRemove != null) IconButton("trash", Platform.translate("editor.remove"), onRemove, size = ControlSize.Compact)
        if (trailingIcon != null) Icon(trailingIcon, null, Modifier.size(14.dp), tint = theme.textColorSecondary)
    }
}
