@file:OptIn(ExperimentalOneConfigUiApi::class, ExperimentalDesignUiApi::class)

package dev.deftu.helditemtweaks.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.deftu.helditemtweaks.platform.Platform
import dev.deftu.helditemtweaks.rules.ItemCategory
import dev.deftu.helditemtweaks.rules.Rule
import dev.deftu.helditemtweaks.rules.RuleCodec
import dev.deftu.helditemtweaks.rules.RuleSummary
import dev.deftu.helditemtweaks.rules.RuleTarget
import org.polyfrost.design.ui.ExperimentalDesignUiApi
import org.polyfrost.design.ui.components.ControlSize
import org.polyfrost.design.ui.components.ControlStyle
import org.polyfrost.design.ui.components.Divider
import org.polyfrost.design.ui.components.SurfaceKind
import org.polyfrost.design.ui.components.Text
import org.polyfrost.design.ui.components.TextButton
import org.polyfrost.design.ui.components.themedSurface
import org.polyfrost.design.ui.theme.PolyTheme
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.catalog.ItemIcon
import org.polyfrost.oneconfig.api.ui.v1.catalog.rememberItemCatalog

@Composable
fun RulesOverview(prop: Property<*>, modifier: Modifier = Modifier) {
    val theme = PolyTheme.current
    val spacing = theme.spacing
    val book = rememberStoredText(prop, RuleCodec::decode, RuleCodec::encode).value
    val catalog = rememberItemCatalog()
    val names = remember(catalog) { catalog.associate { it.id to it.displayName } }

    val rules = buildList<Pair<RuleTarget, Rule>> {
        if (book.default != Rule.DEFAULT) add(RuleTarget.Default to book.default)
        if (book.emptyHand != Rule.DEFAULT) add(RuleTarget.EmptyHand to book.emptyHand)
        ItemCategory.entries.forEach { category ->
            val rule = book.categories[category] ?: if (Platform.HAS_OFFHAND && category == ItemCategory.SHIELDS) Rule.DEFAULT else return@forEach
            add(RuleTarget.Category(category) to rule)
        }
        book.items.entries.sortedBy { names[it.key] ?: it.key }.forEach { add(RuleTarget.Item(it.key) to it.value) }
    }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.m)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.m)) {
            TextButton(Platform.translate("overview.open"), { EditorScreen.open() }, style = ControlStyle.Primary)
            Text(Platform.translate("overview.order"), Modifier, theme.textColorSecondary, PolyTheme.typography.small)
        }

        Column(Modifier.fillMaxWidth().themedSurface(SurfaceKind.Card).padding(vertical = spacing.xs)) {
            Text(Platform.translate("overview.changes"), Modifier.padding(horizontal = spacing.l, vertical = spacing.s), theme.textColor, PolyTheme.typography.heading)
            if (rules.isEmpty()) {
                Text(Platform.translate("overview.empty"), Modifier.padding(horizontal = spacing.l, vertical = spacing.s), theme.textColorSecondary, PolyTheme.typography.body)
            }
            rules.forEachIndexed { index, (target, rule) ->
                if (index > 0) Divider(Modifier.padding(horizontal = spacing.l))
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = spacing.l, vertical = spacing.s),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.m),
                ) {
                    ItemIcon(EditorScreen.iconOf(target), Modifier.size(20.dp), framed = false)
                    Text(EditorScreen.titleOf(target, names), Modifier.width(160.dp), theme.textColor, PolyTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(if (rule == Rule.DEFAULT) Platform.translate("sidebar.unchanged") else RuleSummary.describe(rule), Modifier.weight(1f), theme.textColorSecondary, PolyTheme.typography.body, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    TextButton(Platform.translate("overview.edit"), { EditorScreen.open(target) }, style = ControlStyle.Ghost, size = ControlSize.Compact)
                }
            }
        }
    }
}
