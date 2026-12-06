package com.staryo.campusmews.feature.capture.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.cancel
import campusmews.app.shared.generated.resources.delete_photo
import campusmews.app.shared.generated.resources.delete_photo_failed
import campusmews.app.shared.generated.resources.delete_photo_for_good
import campusmews.app.shared.generated.resources.delete_photo_leaves
import campusmews.app.shared.generated.resources.delete_photo_leaves_many
import campusmews.app.shared.generated.resources.delete_photo_stays
import campusmews.app.shared.generated.resources.delete_photo_stays_many
import campusmews.app.shared.generated.resources.delete_photo_title
import campusmews.app.shared.generated.resources.delete_this_photo
import campusmews.app.shared.generated.resources.more
import campusmews.app.shared.generated.resources.names_and
import campusmews.app.shared.generated.resources.summary_caption
import campusmews.app.shared.generated.resources.try_again
import campusmews.app.shared.generated.resources.when_date
import coil3.compose.rememberAsyncImagePainter
import com.staryo.campusmews.common.ui.component.ButtonStyle
import com.staryo.campusmews.common.ui.component.CampusButton
import com.staryo.campusmews.common.ui.component.CampusSheet
import com.staryo.campusmews.common.ui.component.InkSurface
import com.staryo.campusmews.common.ui.component.Toast
import com.staryo.campusmews.common.ui.modifier.hardShadow
import com.staryo.campusmews.common.ui.modifier.inkOutline
import com.staryo.campusmews.common.ui.text.dayMonthOf
import com.staryo.campusmews.common.ui.text.hourMinuteOf
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.feature.capture.presentation.DeletePhotoUiState
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

private val ThumbShape = RoundedCornerShape(12.dp)

// below ⋯'s touch target
private val MenuDrop = 50.dp

// ⋯ and its one-item paper menu, for your own photos; dark on the full-size viewer
@Composable
fun PhotoMenu(
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    dark: Boolean = false,
) {
    val colors = CampusTheme.colors
    val shape = CampusTheme.shapes.control
    val more = stringResource(Res.string.more)
    val drop = with(LocalDensity.current) { MenuDrop.roundToPx() }
    var open by remember { mutableStateOf(false) }

    Box(modifier, contentAlignment = Alignment.TopEnd) {
        if (dark) {
            Box(
                Modifier
                    .minimumInteractiveComponentSize()
                    .clip(shape)
                    .background(colors.card.copy(alpha = 0.12f))
                    .border(CampusTheme.shapes.outline, colors.card, shape)
                    .clickable(role = Role.Button) { open = true }
                    .semantics { contentDescription = more },
            ) {
                Dots(light = true)
            }
        } else {
            InkSurface({ open = true }, shape, colors.card, Modifier.semantics { contentDescription = more }) { Dots(light = false) }
        }
        if (open) {
            Popup(
                Alignment.TopEnd,
                IntOffset(0, drop),
                onDismissRequest = { open = false },
                properties = PopupProperties(focusable = true),
            ) {
                Box(
                    Modifier
                        .padding(end = 4.dp, bottom = 4.dp)
                        .hardShadow(shape, colors.ink, 3.dp)
                        .background(colors.card, shape)
                        .inkOutline(shape, colors.ink, CampusTheme.shapes.outline)
                        .clip(shape)
                        .clickable(role = Role.Button) {
                            open = false
                            onDelete()
                        }.heightIn(min = 48.dp)
                        .widthIn(min = 190.dp)
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        stringResource(Res.string.delete_this_photo),
                        style = CampusTheme.type.bodyStrong.copy(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold),
                        color = colors.deleteRed,
                    )
                }
            }
        }
    }
}

@Composable
private fun Dots(light: Boolean) {
    val color = if (light) CampusTheme.colors.card else CampusTheme.colors.ink

    Row(
        Modifier.size(40.dp, 36.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(3) { Box(Modifier.size(4.dp).background(color, CircleShape)) }
    }
}

// what the photo takes with it, then it's gone for everyone
@Composable
fun DeletePhotoSheet(
    visible: Boolean,
    state: DeletePhotoUiState,
    imageUrl: String,
    placeName: String,
    takenAt: Instant,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val type = CampusTheme.type
    val dismiss = { if (!state.deleting) onDismiss() }

    CampusSheet(visible, dismiss, stringResource(Res.string.delete_photo_title), modifier = modifier) {
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            if (state.failed) {
                Toast(
                    stringResource(Res.string.delete_photo_failed),
                    stringResource(Res.string.try_again),
                    onDelete,
                    Modifier.padding(top = 8.dp),
                )
            }
            Row(
                Modifier.padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    rememberAsyncImagePainter(imageUrl),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(64.dp).clip(ThumbShape).background(colors.line),
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    val taken = stringResource(Res.string.when_date, dayMonthOf(takenAt), hourMinuteOf(takenAt))
                    Text(
                        stringResource(Res.string.summary_caption, placeName, taken),
                        style = type.bodySmall.copy(fontSize = 13.5.sp),
                        color = colors.soft,
                    )
                    Text(
                        stringResource(Res.string.delete_photo_for_good),
                        style = type.bodySmall.copy(fontSize = 13.5.sp),
                        color = colors.soft,
                    )
                }
            }
            if (state.leaving.isNotEmpty()) {
                Text(
                    consequenceOf(state),
                    style = type.bodySmall.copy(fontSize = 13.5.sp, lineHeight = 19.5.sp),
                    color = colors.ink,
                    modifier =
                        Modifier
                            .padding(top = 10.dp)
                            .fillMaxWidth()
                            .background(colors.sunNote, ThumbShape)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                )
            }
        }
        Row(Modifier.padding(top = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CampusButton(stringResource(Res.string.cancel), dismiss, Modifier.weight(1f), style = ButtonStyle.Secondary)
            CampusButton(
                stringResource(Res.string.delete_photo),
                onDelete,
                Modifier.weight(1f),
                style = ButtonStyle.Delete,
                enabled = !state.checking,
                busy = state.deleting,
            )
        }
    }
}

@Composable
private fun consequenceOf(state: DeletePhotoUiState): AnnotatedString {
    val leaving = namesOf(state.leaving)
    val line = stringResource(if (state.leaving.size == 1) Res.string.delete_photo_leaves else Res.string.delete_photo_leaves_many, leaving)
    val stays =
        when (state.staying.size) {
            0 -> null
            1 -> stringResource(Res.string.delete_photo_stays, state.staying.first())
            else -> stringResource(Res.string.delete_photo_stays_many, state.staying.joinToString(", "))
        }
    val at = line.indexOf(leaving)

    return buildAnnotatedString {
        if (at < 0) {
            append(line)
        } else {
            append(line.substring(0, at))
            withStyle(SpanStyle(fontWeight = FontWeight.Black)) { append(leaving) }
            append(line.substring(at + leaving.length))
        }
        stays?.let { append(" $it") }
    }
}

@Composable
private fun namesOf(names: List<String>): String =
    if (names.size == 1) names.first() else stringResource(Res.string.names_and, names.dropLast(1).joinToString(", "), names.last())
