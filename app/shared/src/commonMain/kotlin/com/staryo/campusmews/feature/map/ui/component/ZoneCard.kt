package com.staryo.campusmews.feature.map.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.map_zone_cats
import campusmews.app.shared.generated.resources.map_zone_met
import campusmews.app.shared.generated.resources.map_zone_no_cats
import campusmews.app.shared.generated.resources.map_zone_show_only
import campusmews.app.shared.generated.resources.map_zone_to_meet
import com.staryo.campusmews.common.ui.component.CampusButton
import com.staryo.campusmews.common.ui.modifier.drawnUnderline
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.model.cat.CatSummary
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.uuid.Uuid

private val CardShape = RoundedCornerShape(18.dp)

// a tapped zone (borders on): how many cats are usually there, met first, and a way to show only them
@Composable
fun ZoneCard(
    zone: String,
    cats: List<CatSummary>,
    signedIn: Boolean,
    onOpenCat: (Uuid) -> Unit,
    // null when the map already shows only this zone
    onShowOnly: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val metFirst =
        cats.sortedWith(
            compareByDescending<CatSummary> { !signedIn || it.caughtByMe == true }.thenBy { it.displayName.lowercase() },
        )

    Column(
        modifier
            .fillMaxWidth()
            .keepTaps()
            .paperShadow(CardShape)
            .background(colors.card, CardShape)
            .padding(12.dp),
    ) {
        Text(
            zone,
            style = CampusTheme.type.heading.copy(fontSize = 24.sp),
            color = colors.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.drawnUnderline(colors.ink),
        )
        CountLine(cats, signedIn, Modifier.padding(top = 8.dp))
        if (cats.isEmpty()) return@Column
        // 40 dp stickers in 48 dp targets
        Row(Modifier.padding(top = 6.dp).horizontalScroll(rememberScrollState())) {
            metFirst.forEach { cat ->
                Box(
                    Modifier
                        .size(48.dp)
                        .clickable(role = Role.Button) { onOpenCat(cat.id) }
                        .semantics { contentDescription = cat.displayName },
                    contentAlignment = Alignment.CenterStart,
                ) {
                    CatThumb(cat, met = !signedIn || cat.caughtByMe == true, modifier = Modifier.size(40.dp))
                }
            }
        }
        onShowOnly?.let {
            CampusButton(
                stringResource(Res.string.map_zone_show_only, zone),
                it,
                Modifier.fillMaxWidth().padding(top = 8.dp),
            )
        }
    }
}

// "2 cats usually here · 1 met, 1 to meet"; guests have no met state
@Composable
private fun CountLine(
    cats: List<CatSummary>,
    signedIn: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val strong = CampusTheme.type.bodyStrong
    val met = cats.count { it.caughtByMe == true }
    val here =
        if (cats.isEmpty()) {
            stringResource(
                Res.string.map_zone_no_cats,
            )
        } else {
            pluralStringResource(Res.plurals.map_zone_cats, cats.size, cats.size)
        }
    val metText = stringResource(Res.string.map_zone_met, met)
    val toMeet = stringResource(Res.string.map_zone_to_meet, cats.size - met)

    Text(
        buildAnnotatedString {
            append(here)
            if (signedIn && cats.isNotEmpty()) {
                append(" · ")
                withStyle(SpanStyle(fontFamily = strong.fontFamily, fontWeight = strong.fontWeight, fontSize = 13.sp, color = colors.ink)) {
                    append(metText)
                }
                append(", $toMeet")
            }
        },
        style = CampusTheme.type.handSmall,
        color = colors.soft,
        modifier = modifier,
    )
}
