@file:OptIn(ExperimentalDesignUiApi::class)

package dev.deftu.helditemtweaks.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.polyfrost.design.ui.ExperimentalDesignUiApi
import org.polyfrost.design.ui.internal.components.backdropBlur
import org.polyfrost.design.ui.internal.components.polyGlassSurface
import org.polyfrost.design.ui.internal.components.rightBorder
import org.polyfrost.design.ui.internal.components.splitFrostedGlass
import org.polyfrost.design.ui.internal.themes.DEFAULT_PAGE_OPACITY
import org.polyfrost.design.ui.internal.themes.DEFAULT_SIDEBAR_OPACITY
import org.polyfrost.design.ui.internal.themes.LocalTheme
import org.polyfrost.design.ui.internal.themes.glassOpacity
import org.polyfrost.design.ui.internal.themes.surfaceOpacity
import org.polyfrost.oneconfig.internal.ui.shell.ShellController

private val PanelElevation = 16.dp

@Composable
fun EditorPanel(
    sidebarWidth: Dp,
    sidebar: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    page: @Composable ColumnScope.() -> Unit,
) {
    val theme = LocalTheme.current
    val appearance = ShellController.shared.appearance
    val shape = theme.backgroundShape
    val sidebarColor = theme.surfaceOpacity(theme.sidebarBackground, appearance.sidebarOpacity, DEFAULT_SIDEBAR_OPACITY)
    val pageColor = theme.surfaceOpacity(theme.pageBackground, appearance.pageOpacity, DEFAULT_PAGE_OPACITY)
    val shadowed = if (theme.shadowEnabled) {
        modifier.shadow(PanelElevation, shape, clip = false, ambientColor = theme.shadowColor, spotColor = theme.shadowColor)
    } else {
        modifier
    }

    Row(
        shadowed.clip(shape)
            .then(if (!theme.isPolyGlass && pageColor.alpha < 1f) Modifier.backdropBlur(shape) else Modifier)
            .polyGlassSurface(shape)
            .splitFrostedGlass(
                shape,
                sidebarWidth,
                glassOpacity(appearance.sidebarOpacity, DEFAULT_SIDEBAR_OPACITY),
                glassOpacity(appearance.pageOpacity, DEFAULT_PAGE_OPACITY),
            )
            .border(1.dp, theme.borderColor, shape),
    ) {
        Column(Modifier.width(sidebarWidth).fillMaxHeight().background(sidebarColor).rightBorder(theme.borderColor, 1f), content = sidebar)
        Column(Modifier.weight(1f).fillMaxHeight().background(pageColor), content = page)
    }
}
