package com.staryo.campusmews.shell.ui.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.ic_camera
import campusmews.app.shared.generated.resources.ic_journal
import campusmews.app.shared.generated.resources.ic_map
import campusmews.app.shared.generated.resources.ic_person
import campusmews.app.shared.generated.resources.tab_camera
import campusmews.app.shared.generated.resources.tab_collection
import campusmews.app.shared.generated.resources.tab_map
import campusmews.app.shared.generated.resources.tab_phone_only
import campusmews.app.shared.generated.resources.tab_profile
import com.staryo.campusmews.common.ui.modifier.inkOutline
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.theme.CampusColors
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.shell.Tab
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val LIFT_MILLIS = 180
private const val OFF_ALPHA = 0.45f

private class TabLook(
    val icon: DrawableResource,
    val label: StringResource,
    val tilt: Float,
)

// each tab keeps its own tilt, so the active one always leans the same way
private val Tab.look: TabLook
    get() =
        when (this) {
            Tab.Collection -> TabLook(Res.drawable.ic_journal, Res.string.tab_collection, -4f)
            Tab.Camera -> TabLook(Res.drawable.ic_camera, Res.string.tab_camera, 3f)
            Tab.Map -> TabLook(Res.drawable.ic_map, Res.string.tab_map, -2.5f)
            Tab.Profile -> TabLook(Res.drawable.ic_person, Res.string.tab_profile, 4.5f)
        }

private fun Tab.tint(colors: CampusColors): Color =
    when (this) {
        Tab.Collection -> colors.sageSticker
        Tab.Camera -> colors.apricot
        Tab.Map -> colors.blueSticker
        Tab.Profile -> colors.sunSticker
    }

// labelled = false: the thin landscape rail, icon only
// active, or hovered on desktop: ink outline, the tab's tilt and a hard shadow; off: faded with "phone only", still tappable
@Composable
fun StickerTab(
    tab: Tab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    off: Boolean = false,
    labelled: Boolean = true,
) {
    val colors = CampusTheme.colors
    val shapes = CampusTheme.shapes
    val look = tab.look
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val lifted = !off && (selected || hovered)
    val lift by animateFloatAsState(
        targetValue = if (lifted) 1f else 0f,
        animationSpec = if (CampusTheme.reducedMotion) snap() else tween(LIFT_MILLIS, easing = FastOutSlowInEasing),
    )
    val ink = if (lifted) colors.ink else colors.soft

    Column(
        modifier
            .width(if (labelled) 78.dp else 56.dp)
            .then(if (off) Modifier.alpha(OFF_ALPHA) else Modifier)
            .hoverable(interaction)
            .selectable(selected, interaction, indication = null, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            Modifier
                .size(46.dp, 36.dp)
                .tilt(look.tilt * lift)
                .dropShadow(
                    shapes.control,
                    Shadow(radius = 0.dp, color = colors.ink.copy(alpha = lift), offset = DpOffset(shapes.hardShadow, shapes.hardShadow)),
                ).background(tab.tint(colors), shapes.control)
                .inkOutline(shapes.control, colors.ink.copy(alpha = lift), shapes.outline),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(look.icon),
                contentDescription = if (labelled) null else stringResource(look.label),
                tint = colors.ink,
                modifier = Modifier.size(22.dp),
            )
        }
        if (!labelled) return@Column
        Text(
            stringResource(look.label),
            style = CampusTheme.type.tab.copy(fontWeight = if (selected) FontWeight.Black else FontWeight.Bold),
            color = ink,
        )
        if (off) {
            Text(stringResource(Res.string.tab_phone_only), style = CampusTheme.type.handSmall, color = colors.ink)
        }
    }
}

@Preview
@Composable
private fun StickerTabPreview() {
    CampusTheme {
        Row {
            StickerTab(Tab.Collection, selected = true, onClick = {})
            StickerTab(Tab.Camera, selected = false, onClick = {}, off = true)
            StickerTab(Tab.Map, selected = false, onClick = {})
            StickerTab(Tab.Profile, selected = false, onClick = {})
        }
    }
}
