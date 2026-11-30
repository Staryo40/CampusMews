package com.staryo.campusmews.feature.collection.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.clear_zones
import campusmews.app.shared.generated.resources.collection_error
import campusmews.app.shared.generated.resources.empty_note_caption
import campusmews.app.shared.generated.resources.empty_note_line
import campusmews.app.shared.generated.resources.empty_note_line_desktop
import campusmews.app.shared.generated.resources.empty_note_title
import campusmews.app.shared.generated.resources.guest_note_caption
import campusmews.app.shared.generated.resources.guest_note_line
import campusmews.app.shared.generated.resources.guest_note_title
import campusmews.app.shared.generated.resources.no_match_title
import campusmews.app.shared.generated.resources.open_the_camera
import campusmews.app.shared.generated.resources.try_again
import com.staryo.campusmews.common.session.SignInProvider
import com.staryo.campusmews.common.ui.component.ButtonStyle
import com.staryo.campusmews.common.ui.component.CampusButton
import com.staryo.campusmews.common.ui.component.InlineNote
import com.staryo.campusmews.common.ui.component.Polaroid
import com.staryo.campusmews.common.ui.component.ProviderButtons
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.theme.CampusTheme
import org.jetbrains.compose.resources.stringResource

private val NoteShape = RoundedCornerShape(18.dp)

// Mine for a guest: what CampusMews is, a blank polaroid and both sign-in buttons
@Composable
fun GuestNote(onSignIn: (SignInProvider) -> Unit, modifier: Modifier = Modifier, busy: SignInProvider? = null) {
    BigNote(
        caption = stringResource(Res.string.guest_note_caption),
        title = stringResource(Res.string.guest_note_title),
        line = stringResource(Res.string.guest_note_line),
        modifier = modifier,
    ) {
        ProviderButtons(onSignIn, Modifier.padding(top = 16.dp), busy = busy)
    }
}

// Mine with nothing met yet: the camera is the way out; on desktop, the phone is
@Composable
fun EmptyMineNote(canCapture: Boolean, onOpenCamera: () -> Unit, modifier: Modifier = Modifier) {
    BigNote(
        caption = stringResource(Res.string.empty_note_caption),
        title = stringResource(Res.string.empty_note_title),
        line = stringResource(if (canCapture) Res.string.empty_note_line else Res.string.empty_note_line_desktop),
        modifier = modifier,
    ) {
        if (canCapture) {
            CampusButton(stringResource(Res.string.open_the_camera), onOpenCamera, Modifier.fillMaxWidth().padding(top = 16.dp), style = ButtonStyle.Apricot)
        }
    }
}

@Composable
fun NoMatchNote(onClear: () -> Unit, modifier: Modifier = Modifier) {
    InlineNote(
        AnnotatedString(stringResource(Res.string.no_match_title)),
        modifier.fillMaxWidth().padding(horizontal = 20.dp),
        action = stringResource(Res.string.clear_zones),
        onAction = onClear,
    )
}

// TODO: no mock covers a failed load of the cats; a plain note with Try again until there is one
@Composable
fun LoadFailedNote(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    InlineNote(
        AnnotatedString(stringResource(Res.string.collection_error)),
        modifier.fillMaxWidth().padding(horizontal = 20.dp),
        action = stringResource(Res.string.try_again),
        onAction = onRetry,
    )
}

@Composable
private fun BigNote(caption: String, title: String, line: String, modifier: Modifier, content: @Composable () -> Unit) {
    val colors = CampusTheme.colors
    
    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .background(colors.sunNote.copy(alpha = 0.7f), NoteShape)
            .padding(horizontal = 16.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Polaroid(StripesPainter(colors.line, colors.paperShade), Modifier.width(126.dp).tilt(-4f), caption = caption, tape = false)
        Text(title, style = CampusTheme.type.heading, color = colors.ink, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 18.dp))
        Text(line, style = CampusTheme.type.bodySmall, color = colors.soft, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp))
        content()
    }
}

// the blank polaroid's empty photo: soft diagonal stripes
private class StripesPainter(private val stripe: Color, private val ground: Color) : Painter() {
    override val intrinsicSize: Size = Size.Unspecified

    override fun DrawScope.onDraw() {
        drawRect(ground)
        val step = 9.dp.toPx()
        clipRect {
            var x = -size.height
            while (x < size.width) {
                drawLine(stripe, Offset(x, size.height), Offset(x + size.height, 0f), 3.dp.toPx())
                x += step
            }
        }
    }
}
