package com.staryo.campusmews.feature.capture.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.cat_page
import campusmews.app.shared.generated.resources.ic_journal
import campusmews.app.shared.generated.resources.ic_paw
import campusmews.app.shared.generated.resources.spot_another_cat
import campusmews.app.shared.generated.resources.tab_collection
import com.staryo.campusmews.common.ui.component.ButtonStyle
import com.staryo.campusmews.common.ui.component.CampusButton
import com.staryo.campusmews.common.ui.modifier.openTopOutline
import com.staryo.campusmews.common.ui.theme.CampusTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val DockShape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)

// the summary's light dock: fresh from the reveal, Spot another cat and two links; as a recap, the cat's page and Collection
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SummaryDock(
    fresh: Boolean,
    onSpotAnother: () -> Unit,
    onOpenCat: () -> Unit,
    onOpenCollection: () -> Unit,
    modifier: Modifier = Modifier,
    // two-column pages: no card of its own, the links beside the button
    inline: Boolean = false,
) {
    val colors = CampusTheme.colors
    val catsPage = stringResource(Res.string.cat_page)
    val collection = stringResource(Res.string.tab_collection)

    if (inline && fresh) {
        // the links drop under the button when the half is too narrow for both
        FlowRow(
            modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            CampusButton(stringResource(Res.string.spot_another_cat), onSpotAnother, Modifier.widthIn(min = 220.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                DockLink(catsPage, onOpenCat)
                DockLink(collection, onOpenCollection)
            }
        }
        return
    }
    val frame =
        if (inline) {
            Modifier
        } else {
            Modifier
                .background(colors.card, DockShape)
                .openTopOutline(colors.ink, CampusTheme.shapes.outline, 22.dp)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = if (fresh) 8.dp else 20.dp)
        }

    Column(
        modifier
            .fillMaxWidth()
            .then(frame),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (fresh) {
            CampusButton(stringResource(Res.string.spot_another_cat), onSpotAnother, Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(30.dp)) {
                DockLink(catsPage, onOpenCat, Modifier.weight(1f, fill = false))
                DockLink(collection, onOpenCollection)
            }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CampusButton(catsPage, onOpenCat, Modifier.weight(1f), icon = painterResource(Res.drawable.ic_paw))
                CampusButton(
                    collection,
                    onOpenCollection,
                    Modifier.weight(1f),
                    style = ButtonStyle.Sage,
                    icon = painterResource(Res.drawable.ic_journal),
                )
            }
        }
    }
}

@Composable
private fun DockLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Text(
        text,
        style = CampusTheme.type.bodyStrong.copy(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold),
        color = CampusTheme.colors.ink,
        textDecoration = TextDecoration.Underline,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier =
            modifier
                .heightIn(min = 48.dp)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(vertical = 14.dp),
    )
}
