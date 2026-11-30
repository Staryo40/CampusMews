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
import campusmews.app.shared.generated.resources.date_day_month
import campusmews.app.shared.generated.resources.months_short
import campusmews.app.shared.generated.resources.pill_first_meeting
import campusmews.app.shared.generated.resources.pill_met_again_today
import campusmews.app.shared.generated.resources.pill_met_before
import campusmews.app.shared.generated.resources.pill_new_cat
import campusmews.app.shared.generated.resources.reveal_caption_guess
import campusmews.app.shared.generated.resources.reveal_caption_new
import campusmews.app.shared.generated.resources.reveal_cover_note
import campusmews.app.shared.generated.resources.reveal_its
import campusmews.app.shared.generated.resources.reveal_looks_like
import campusmews.app.shared.generated.resources.reveal_new
import campusmews.app.shared.generated.resources.reveal_several
import campusmews.app.shared.generated.resources.reveal_several_aside
import campusmews.app.shared.generated.resources.reveal_tap
import campusmews.app.shared.generated.resources.time_hour_minute
import coil3.compose.AsyncImage
import com.staryo.campusmews.common.time.campusDateTimeOf
import com.staryo.campusmews.common.ui.component.GraphPaperZone
import com.staryo.campusmews.common.ui.component.Polaroid
import com.staryo.campusmews.common.ui.component.Postmark
import com.staryo.campusmews.common.ui.modifier.drawnUnderline
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.feature.capture.presentation.RevealPill
import com.staryo.campusmews.feature.capture.presentation.centreCropOf
import com.staryo.campusmews.feature.capture.presentation.ordinalOf
import com.staryo.campusmews.feature.capture.presentation.paddedCropOf
import com.staryo.campusmews.feature.capture.presentation.revealPillOf
import com.staryo.campusmews.model.capture.CaptureSummary
import com.staryo.campusmews.model.capture.CatReveal
import com.staryo.campusmews.model.capture.RevealTier
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

private val PolaroidWidth = 272.dp
private const val IntroMillis = 1800L
private const val ZoomMillis = 900
private const val StampMillis = 260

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
            delay(IntroMillis)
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
        if (intro) SeveralIntro(summary, image) else MainReveal(summary, image)
        TapHint(Modifier.align(Alignment.BottomCenter).padding(bottom = 40.dp))
    }
}

@Composable
private fun MainReveal(summary: CaptureSummary, image: ImageBitmap) {
    val colors = CampusTheme.colors
    val reveal = summary.main
    val size = IntSize(image.width, image.height)
    val reduced = CampusTheme.reducedMotion
    val zoom = remember { Animatable(if (reduced) 1f else 0f) }
    val stamp = remember { Animatable(if (reduced) 1f else 0f) }
    val words = remember { Animatable(if (reduced) 1f else 0f) }
    val dateTime = campusDateTimeOf(summary.takenAt)
    val month = stringArrayResource(Res.array.months_short).getOrElse(dateTime.month - 1) { "" }
    
    LaunchedEffect(Unit) {
        zoom.animateTo(1f, tween(ZoomMillis, easing = FastOutSlowInEasing))
        launch { words.animateTo(1f, tween(400)) }
        stamp.animateTo(1f, tween(StampMillis, easing = FastOutSlowInEasing))
    }
    Column(
        Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp, bottom = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box {
            Polaroid(
                ZoomPainter(image, centreCropOf(size), paddedCropOf(reveal.box, size), zoom.value),
                Modifier.width(PolaroidWidth).tilt(-2.5f),
                caption = captionOf(reveal, stringResource(Res.string.date_day_month, dateTime.day, month)),
            )
            Postmark(
                top = summary.locationName.uppercase(),
                line1 = stringResource(Res.string.date_day_month, dateTime.day, month).uppercase(),
                line2 = stringResource(Res.string.time_hour_minute, dateTime.hour.toString().padStart(2, '0'), dateTime.minute.toString().padStart(2, '0')),
                modifier = Modifier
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
            Sparkles(Modifier.size(PolaroidWidth))
        }
        Column(Modifier.alpha(words.value), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                titleOf(reveal),
                style = CampusTheme.type.display.copy(fontSize = 40.sp),
                color = colors.ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 28.dp).drawnUnderline(colors.ink),
            )
            if (reveal.tier == RevealTier.SUSPECTED) CoverNote(reveal)
            Pill(revealPillOf(reveal), Modifier.padding(top = 20.dp))
        }
    }
}

// a photo with several cats gets a first beat: the cats fanned out, then the one in front
@Composable
private fun SeveralIntro(summary: CaptureSummary, image: ImageBitmap) {
    val colors = CampusTheme.colors
    val size = IntSize(image.width, image.height)
    val fanned = (summary.others.take(2) + summary.main)
    val spots = listOf(Triple(0.dp, 30.dp, -7f), Triple(150.dp, 0.dp, 6f), Triple(75.dp, 60.dp, -1.5f))
    
    Column(
        Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp, bottom = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.size(300.dp, 290.dp)) {
            fanned.zip(spots.takeLast(fanned.size)).forEach { (reveal, spot) ->
                Polaroid(
                    ZoomPainter(image, paddedCropOf(reveal.box, size), paddedCropOf(reveal.box, size), 1f),
                    Modifier.offset(spot.first, spot.second).width(150.dp).tilt(spot.third),
                )
            }
        }
        Text(
            stringResource(Res.string.reveal_several, 1 + summary.others.size),
            style = CampusTheme.type.display.copy(fontSize = 40.sp),
            color = colors.ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 20.dp).drawnUnderline(colors.ink),
        )
        Text(
            stringResource(Res.string.reveal_several_aside),
            style = CampusTheme.type.handLarge,
            color = colors.soft,
            modifier = Modifier.padding(top = 14.dp).tilt(-1.5f),
        )
    }
}

// the guessed cat's own cover beside the doubt, to compare
@Composable
private fun CoverNote(reveal: CatReveal) {
    val shape = RoundedCornerShape(10.dp)
    
    Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        AsyncImage(
            reveal.cat.coverUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(40.dp).paperShadow(shape).clip(shape).background(CampusTheme.colors.line),
        )
        Text(stringResource(Res.string.reveal_cover_note, reveal.cat.displayName), style = CampusTheme.type.hand, color = CampusTheme.colors.soft)
    }
}

@Composable
private fun Pill(pill: RevealPill, modifier: Modifier = Modifier) {
    val colors = CampusTheme.colors
    val text = when (pill) {
        is RevealPill.NewCat -> stringResource(Res.string.pill_new_cat, pill.name)
        RevealPill.FirstMeeting -> stringResource(Res.string.pill_first_meeting)
        RevealPill.MetAgainToday -> stringResource(Res.string.pill_met_again_today)
        is RevealPill.MetBefore -> stringResource(Res.string.pill_met_before, ordinalOf(pill.days))
    }
    
    Text(
        text,
        style = CampusTheme.type.bodyStrong.copy(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold),
        color = colors.ink,
        textAlign = TextAlign.Center,
        modifier = modifier
            .background(if (pill.isNew) colors.sunNote else colors.sageTint, RoundedCornerShape(99.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp),
    )
}

@Composable
private fun TapHint(modifier: Modifier = Modifier) {
    val breathe = if (CampusTheme.reducedMotion) {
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
private fun titleOf(reveal: CatReveal): String = when (reveal.tier) {
    RevealTier.MATCHED -> stringResource(Res.string.reveal_its, reveal.cat.displayName)
    RevealTier.SUSPECTED -> stringResource(Res.string.reveal_looks_like, reveal.cat.displayName)
    RevealTier.NEW -> stringResource(Res.string.reveal_new)
}

@Composable
private fun captionOf(reveal: CatReveal, date: String): String = when (reveal.tier) {
    RevealTier.MATCHED -> reveal.cat.displayName
    RevealTier.SUSPECTED -> stringResource(Res.string.reveal_caption_guess, reveal.cat.displayName)
    RevealTier.NEW -> stringResource(Res.string.reveal_caption_new, reveal.cat.displayName, date)
}
