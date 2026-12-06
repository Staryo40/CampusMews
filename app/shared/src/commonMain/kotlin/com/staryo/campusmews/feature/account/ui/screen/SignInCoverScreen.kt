package com.staryo.campusmews.feature.account.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.cover_front_cat
import campusmews.app.shared.generated.resources.cover_line
import campusmews.app.shared.generated.resources.cover_line_mark
import campusmews.app.shared.generated.resources.cover_meet_cat
import campusmews.app.shared.generated.resources.cover_name
import campusmews.app.shared.generated.resources.cover_not_now
import campusmews.app.shared.generated.resources.cover_stamp_bottom
import campusmews.app.shared.generated.resources.cover_stamp_since
import campusmews.app.shared.generated.resources.cover_stamp_top
import campusmews.app.shared.generated.resources.cover_subtitle
import campusmews.app.shared.generated.resources.cover_tag
import campusmews.app.shared.generated.resources.ic_camera
import campusmews.app.shared.generated.resources.ic_journal
import campusmews.app.shared.generated.resources.ic_map
import campusmews.app.shared.generated.resources.ic_person
import com.staryo.campusmews.common.session.SignInProvider
import com.staryo.campusmews.common.ui.component.CampusToastHost
import com.staryo.campusmews.common.ui.component.CoverStack
import com.staryo.campusmews.common.ui.component.GraphPaperZone
import com.staryo.campusmews.common.ui.component.LocalToasts
import com.staryo.campusmews.common.ui.component.PaperBackground
import com.staryo.campusmews.common.ui.component.Postmark
import com.staryo.campusmews.common.ui.component.ProviderButtons
import com.staryo.campusmews.common.ui.modifier.inkOutline
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.feature.account.presentation.SignInViewModel
import com.staryo.campusmews.feature.account.ui.component.SignInSupport
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

// the sign-in cover, drawn over the app; fromCamera: it interrupted the camera, so a note says why
@Composable
fun SignInCoverScreen(
    fromCamera: Boolean,
    onClose: () -> Unit,
    viewModel: SignInViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    SignInSupport()
    NavigationBackHandler(rememberNavigationEventState(NavigationEventInfo.None)) { onClose() }
    SignInCoverContent(fromCamera, busy = state.busy, onSignIn = viewModel::signIn, onNotNow = onClose)
}

@Composable
fun SignInCoverContent(
    fromCamera: Boolean,
    modifier: Modifier = Modifier,
    busy: SignInProvider? = null,
    onSignIn: (SignInProvider) -> Unit = {},
    onNotNow: () -> Unit = {},
) {
    val colors = CampusTheme.colors

    // taps stay on this page
    PaperBackground(modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { } }) {
        GraphPaperZone(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = 480.dp)
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
            ) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
                    if (fromCamera) CameraNote()
                    NameCard(Modifier.padding(top = if (fromCamera) 14.dp else 60.dp))
                    Stack(Modifier.align(Alignment.CenterHorizontally).padding(top = 14.dp))
                    Text(
                        coverLine(),
                        style = CampusTheme.type.body,
                        color = colors.ink,
                        modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 20.dp),
                    )
                    ProviderButtons(onSignIn, Modifier.padding(top = 22.dp), busy = busy)
                    Text(
                        stringResource(Res.string.cover_not_now),
                        style = CampusTheme.type.bodyStrong.copy(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold),
                        color = colors.ink,
                        textDecoration = TextDecoration.Underline,
                        modifier =
                            Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(top = 8.dp, bottom = 24.dp)
                                .heightIn(min = 48.dp)
                                .clickable(role = Role.Button, onClick = onNotNow)
                                .padding(vertical = 14.dp),
                    )
                }
                CampusToastHost(LocalToasts.current, Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp))
            }
        }
    }
}

@Composable
private fun CameraNote() {
    val colors = CampusTheme.colors

    Row(
        Modifier
            .padding(
                top = 10.dp,
            ).fillMaxWidth()
            .background(colors.sunNote, CampusTheme.shapes.control)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(Res.drawable.ic_camera), contentDescription = null, tint = colors.ink, modifier = Modifier.size(16.dp))
        Text(
            stringResource(Res.string.cover_meet_cat),
            style = CampusTheme.type.hand.copy(fontWeight = FontWeight.Bold),
            color = colors.ink,
        )
    }
}

@Composable
private fun NameCard(modifier: Modifier = Modifier) {
    val colors = CampusTheme.colors
    val shape = CampusTheme.shapes.control

    Column(
        modifier
            .padding(horizontal = 8.dp)
            .fillMaxWidth()
            .tilt(-0.8f)
            .background(colors.sunNote, shape)
            .inkOutline(shape, colors.ink, 1.5.dp)
            .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        Text(
            stringResource(Res.string.cover_tag),
            style = CampusTheme.type.hand.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
            color = colors.soft,
        )
        Text(stringResource(Res.string.cover_name), style = CampusTheme.type.display, color = colors.ink, maxLines = 1)
        Text(stringResource(Res.string.cover_subtitle), style = CampusTheme.type.bodySmall, color = colors.ink)
    }
}

// the photos with a tab sticker on each corner and the campus stamp
@Composable
private fun Stack(modifier: Modifier = Modifier) {
    val colors = CampusTheme.colors

    Box(modifier) {
        CoverStack(Modifier.padding(top = 8.dp), scale = 1.25f, caption = stringResource(Res.string.cover_front_cat))
        Sticker(Res.drawable.ic_person, colors.sunSticker, Modifier.offset((-6).dp, 0.dp).tilt(-6f))
        Sticker(Res.drawable.ic_map, colors.blueSticker, Modifier.offset(232.dp, 92.dp).tilt(5f))
        Sticker(Res.drawable.ic_camera, colors.apricot, Modifier.offset(272.dp, 140.dp).tilt(-4f))
        Sticker(Res.drawable.ic_journal, colors.sageSticker, Modifier.offset(16.dp, 285.dp).tilt(4f))
        Postmark(
            stringResource(Res.string.cover_stamp_top),
            stringResource(Res.string.cover_name),
            stringResource(Res.string.cover_stamp_since),
            Modifier.offset(262.dp, 196.dp).tilt(14f),
            bottom = stringResource(Res.string.cover_stamp_bottom),
            size = 84.dp,
            middleScale = 0.75f,
        )
    }
}

@Composable
private fun Sticker(
    icon: DrawableResource,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Box(modifier.size(40.dp).background(tint, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
        Icon(painterResource(icon), contentDescription = null, tint = CampusTheme.colors.ink, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun coverLine() =
    buildAnnotatedString {
        val mark = stringResource(Res.string.cover_line_mark)
        val parts = stringResource(Res.string.cover_line, "\u0000").split("\u0000")
        val colors = CampusTheme.colors

        if (parts.size < 2) {
            append(parts.first())
            return@buildAnnotatedString
        }
        val (before, after) = parts
        append(before)
        withStyle(SpanStyle(background = colors.sageTint, fontWeight = FontWeight.Bold)) { append(" $mark ") }
        append(after)
    }
