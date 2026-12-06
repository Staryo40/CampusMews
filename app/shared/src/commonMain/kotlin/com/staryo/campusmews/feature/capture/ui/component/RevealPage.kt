package com.staryo.campusmews.feature.capture.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.reveal_caption_guess
import campusmews.app.shared.generated.resources.reveal_caption_new
import campusmews.app.shared.generated.resources.reveal_cover_note
import campusmews.app.shared.generated.resources.reveal_several
import campusmews.app.shared.generated.resources.reveal_several_aside
import campusmews.app.shared.generated.resources.reveal_tap
import coil3.compose.AsyncImage
import com.staryo.campusmews.common.image.centreCropOf
import com.staryo.campusmews.common.image.paddedCropOf
import com.staryo.campusmews.common.ui.WindowLayout
import com.staryo.campusmews.common.ui.component.GraphPaperZone
import com.staryo.campusmews.common.ui.component.Polaroid
import com.staryo.campusmews.common.ui.component.Postmark
import com.staryo.campusmews.common.ui.modifier.drawnUnderline
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.text.dayMonthOf
import com.staryo.campusmews.common.ui.text.hourMinuteOf
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.common.ui.windowLayout
import com.staryo.campusmews.feature.capture.presentation.revealPillOf
import com.staryo.campusmews.model.capture.CaptureSummary
import com.staryo.campusmews.model.capture.CatReveal
import com.staryo.campusmews.model.capture.RevealTier
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.compose.resources.stringResource

private val PolaroidWidth = 272.dp
private const val INTRO_MILLIS = 1800L
private const val ZOOM_MILLIS = 900
private const val STAMP_MILLIS = 260

// the result: the photo zooms into the main cat, the postmark stamps, the name and pill; tap anywhere to go on
@Composable
fun RevealPage(
    summary: CaptureSummary,
    photo: ByteArray,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val image = remember(photo) { photo.decodeToImageBitmap() }
    var intro by remember(summary) { mutableStateOf(summary.others.isNotEmpty()) }

    LaunchedEffect(intro) {
        if (intro) {
            delay(INTRO_MILLIS)
            intro = false
        }
    }
    GraphPaperZone(
        modifier
            .fillMaxSize()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                if (intro) intro = false else onContinue()
            },
    ) {
        val sideways = windowLayout() == WindowLayout.Landscape

        if (intro) SeveralIntro(summary, image, sideways) else MainReveal(summary, image, sideways)
        // sideways, the hint sits under the words instead
        if (!sideways || intro) TapHint(Modifier.align(Alignment.BottomCenter).padding(bottom = if (sideways) 16.dp else 40.dp))
    }
}

@Composable
private fun MainReveal(
    summary: CaptureSummary,
    image: ImageBitmap,
    sideways: Boolean,
) {
    val colors = CampusTheme.colors
    val reveal = summary.main
    val size = IntSize(image.width, image.height)
    val reduced = CampusTheme.reducedMotion
    val zoom = remember { Animatable(if (reduced) 1f else 0f) }
    val stamp = remember { Animatable(if (reduced) 1f else 0f) }
    val words = remember { Animatable(if (reduced) 1f else 0f) }
    val date = dayMonthOf(summary.takenAt)

    LaunchedEffect(Unit) {
        zoom.animateTo(1f, tween(ZOOM_MILLIS, easing = FastOutSlowInEasing))
        launch { words.animateTo(1f, tween(400)) }
        stamp.animateTo(1f, tween(STAMP_MILLIS, easing = FastOutSlowInEasing))
    }
    // sideways the polaroid shrinks to fit the short screen
    val width = if (sideways) 210.dp else PolaroidWidth
    val picture: @Composable () -> Unit = {
        Box {
            Polaroid(
                ZoomPainter(image, centreCropOf(size), paddedCropOf(reveal.box, size), zoom.value),
                Modifier.width(width).tilt(-2.5f),
                caption = captionOf(reveal, date),
            )
            Postmark(
                top = summary.locationName.uppercase(),
                line1 = date.uppercase(),
                line2 = hourMinuteOf(summary.takenAt),
                modifier =
                    Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 20.dp, y = (-18).dp)
                        .graphicsLayer {
                            val grow = 1.4f - 0.4f * stamp.value
                            scaleX = grow
                            scaleY = grow
                            rotationZ = -12f
                            alpha = 0.92f * stamp.value
                        },
            )
            Sparkles(Modifier.size(width))
        }
    }
    val text: @Composable () -> Unit = {
        Column(Modifier.alpha(words.value), horizontalAlignment = if (sideways) Alignment.Start else Alignment.CenterHorizontally) {
            Text(
                revealTitleOf(reveal.tier, reveal.cat.displayName),
                style = CampusTheme.type.display.copy(fontSize = 40.sp),
                color = colors.ink,
                textAlign = if (sideways) TextAlign.Start else TextAlign.Center,
                modifier = Modifier.padding(top = if (sideways) 0.dp else 28.dp).drawnUnderline(colors.ink),
            )
            if (reveal.tier == RevealTier.SUSPECTED) CoverNote(reveal)
            RevealPillTag(revealPillOf(reveal), Modifier.padding(top = 20.dp), large = true)
            if (sideways) TapHint(Modifier.padding(top = 36.dp))
        }
    }

    if (sideways) {
        Row(Modifier.fillMaxSize().padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { picture() }
            Box(Modifier.weight(1f)) { text() }
        }
    } else {
        Column(
            Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp, bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            picture()
            text()
        }
    }
}

// a photo with several cats gets a first beat: the cats fanned out, then the one in front
@Composable
private fun SeveralIntro(
    summary: CaptureSummary,
    image: ImageBitmap,
    sideways: Boolean,
) {
    val colors = CampusTheme.colors
    val size = IntSize(image.width, image.height)
    val fanned = (summary.others.take(2) + summary.main)
    val spots = listOf(Triple(0.dp, 30.dp, -7f), Triple(150.dp, 0.dp, 6f), Triple(75.dp, 60.dp, -1.5f))
    val fan: @Composable () -> Unit = {
        Box(Modifier.size(300.dp, 290.dp)) {
            fanned.zip(spots.takeLast(fanned.size)).forEach { (reveal, spot) ->
                Polaroid(
                    ZoomPainter(image, paddedCropOf(reveal.box, size), paddedCropOf(reveal.box, size), 1f),
                    Modifier.offset(spot.first, spot.second).width(150.dp).tilt(spot.third),
                )
            }
        }
    }
    val text: @Composable () -> Unit = {
        Column(horizontalAlignment = if (sideways) Alignment.Start else Alignment.CenterHorizontally) {
            Text(
                stringResource(Res.string.reveal_several, 1 + summary.others.size),
                style = CampusTheme.type.display.copy(fontSize = 40.sp),
                color = colors.ink,
                textAlign = if (sideways) TextAlign.Start else TextAlign.Center,
                modifier = Modifier.padding(top = if (sideways) 0.dp else 20.dp).drawnUnderline(colors.ink),
            )
            Text(
                stringResource(Res.string.reveal_several_aside),
                style = CampusTheme.type.handLarge,
                color = colors.soft,
                modifier = Modifier.padding(top = 14.dp).tilt(-1.5f),
            )
        }
    }

    if (sideways) {
        Row(Modifier.fillMaxSize().padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { fan() }
            Box(Modifier.weight(1f)) { text() }
        }
    } else {
        Column(
            Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp, bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            fan()
            text()
        }
    }
}

// the guessed cat's own cover beside the doubt, to compare
@Composable
private fun CoverNote(reveal: CatReveal) {
    val shape = RoundedCornerShape(10.dp)

    Row(
        Modifier.padding(top = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            reveal.cat.coverUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier =
                Modifier
                    .size(40.dp)
                    .paperShadow(shape)
                    .clip(shape)
                    .background(CampusTheme.colors.line),
        )
        Text(
            stringResource(Res.string.reveal_cover_note, reveal.cat.displayName),
            style = CampusTheme.type.hand,
            color = CampusTheme.colors.soft,
        )
    }
}

@Composable
private fun TapHint(modifier: Modifier = Modifier) {
    val breathe =
        if (CampusTheme.reducedMotion) {
            1f
        } else {
            val value by rememberInfiniteTransition().animateFloat(0.35f, 1f, infiniteRepeatable(tween(1300), RepeatMode.Reverse))
            value
        }

    Text(
        stringResource(Res.string.reveal_tap),
        style = CampusTheme.type.label.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
        color = CampusTheme.colors.soft,
        modifier = modifier.alpha(breathe),
    )
}

@Composable
private fun captionOf(
    reveal: CatReveal,
    date: String,
): String =
    when (reveal.tier) {
        RevealTier.MATCHED -> reveal.cat.displayName
        RevealTier.SUSPECTED -> stringResource(Res.string.reveal_caption_guess, reveal.cat.displayName)
        RevealTier.NEW -> stringResource(Res.string.reveal_caption_new, reveal.cat.displayName, date)
    }
