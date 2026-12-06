package com.staryo.campusmews.feature.account.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.edit_picture
import campusmews.app.shared.generated.resources.ic_camera
import campusmews.app.shared.generated.resources.name_count
import campusmews.app.shared.generated.resources.name_invalid
import campusmews.app.shared.generated.resources.name_taken
import campusmews.app.shared.generated.resources.name_too_short
import campusmews.app.shared.generated.resources.setup_continue
import campusmews.app.shared.generated.resources.setup_line
import campusmews.app.shared.generated.resources.setup_made_for_you
import campusmews.app.shared.generated.resources.setup_name
import campusmews.app.shared.generated.resources.setup_name_rule
import campusmews.app.shared.generated.resources.setup_not_saved
import campusmews.app.shared.generated.resources.setup_picture_failed
import campusmews.app.shared.generated.resources.setup_step
import campusmews.app.shared.generated.resources.setup_title
import coil3.compose.LocalPlatformContext
import com.staryo.campusmews.common.image.rememberPicturePicker
import com.staryo.campusmews.common.image.shrinkPicture
import com.staryo.campusmews.common.location.rememberTurnOnLocation
import com.staryo.campusmews.common.ui.component.Avatar
import com.staryo.campusmews.common.ui.component.CampusButton
import com.staryo.campusmews.common.ui.component.InkControl
import com.staryo.campusmews.common.ui.component.InkTextField
import com.staryo.campusmews.common.ui.component.LocalToasts
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.feature.account.presentation.SetupNotice
import com.staryo.campusmews.feature.account.presentation.SetupUiState
import com.staryo.campusmews.feature.account.presentation.SetupViewModel
import com.staryo.campusmews.feature.account.ui.component.JournalCard
import com.staryo.campusmews.feature.account.ui.component.SetupPage
import com.staryo.campusmews.feature.capture.canCapture
import com.staryo.campusmews.rule.username.USERNAME_MAX_LENGTH
import com.staryo.campusmews.rule.username.UsernameFormatProblem
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock
import kotlin.time.Instant

// a new player's pages, drawn over the app so what's behind it stays alive; nothing when nobody is signing up
@Composable
fun SetupScreen(viewModel: SetupViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val askingLocation by viewModel.askingLocation.collectAsStateWithLifecycle()
    val toasts = LocalToasts.current
    val scope = rememberCoroutineScope()
    val context = LocalPlatformContext.current
    val pickPicture = rememberPicturePicker { bytes -> scope.launch { viewModel.setPicture(shrinkPicture(bytes, context)) } }
    val turnOnLocation = rememberTurnOnLocation()

    // the picture is sent after the page has gone, so its toast can show on the next one
    LaunchedEffect(viewModel) {
        viewModel.notices.collect {
            val text = if (it == SetupNotice.PictureNotKept) Res.string.setup_picture_failed else Res.string.setup_not_saved
            toasts.showSnackbar(getString(text))
        }
    }
    when {
        state.playerId != null -> {
            NavigationBackHandler(rememberNavigationEventState(NavigationEventInfo.None)) { viewModel.cancel() }
            SetupContent(state, onPickPicture = pickPicture, onNameChange = viewModel::change, onContinue = viewModel::submit)
        }

        askingLocation -> {
            NavigationBackHandler(rememberNavigationEventState(NavigationEventInfo.None)) { viewModel.leaveLocation() }
            LocationAskContent(
                onTurnOn = {
                    turnOnLocation()
                    viewModel.leaveLocation()
                },
                onNotNow = viewModel::leaveLocation,
            )
        }
    }
}

@Composable
fun SetupContent(
    state: SetupUiState,
    modifier: Modifier = Modifier,
    today: Instant = Clock.System.now(),
    onPickPicture: () -> Unit = {},
    onNameChange: (String) -> Unit = {},
    onContinue: () -> Unit = {},
) {
    SetupPage(
        modifier = modifier,
        title = stringResource(Res.string.setup_title),
        line = stringResource(Res.string.setup_line),
        step = if (canCapture) stringResource(Res.string.setup_step, 1) else null,
        actions = {
            CampusButton(
                stringResource(Res.string.setup_continue),
                onContinue,
                Modifier.fillMaxWidth(),
                enabled = state.canContinue,
            )
        },
    ) {
        JournalCard(
            today,
            { Modifier.align(Alignment.TopEnd).offset(8.dp, (-28).dp).tilt(12f) },
            Modifier.padding(top = 46.dp, bottom = 24.dp),
        ) {
            Column {
                PictureRow(state, onPickPicture)
                NameField(state, onNameChange)
            }
        }
    }
}

@Composable
private fun PictureRow(
    state: SetupUiState,
    onPickPicture: () -> Unit,
) {
    val playerId = state.playerId ?: return
    val picture = remember(state.picture) { state.picture?.let { BitmapPainter(it.decodeToImageBitmap()) } }

    Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Avatar(picture, playerId)
        Column {
            InkControl(onPickPicture, text = stringResource(Res.string.edit_picture), icon = painterResource(Res.drawable.ic_camera))
            Text(stringResource(Res.string.setup_made_for_you), style = CampusTheme.type.handSmall, color = CampusTheme.colors.soft)
        }
    }
}

@Composable
private fun ColumnScope.NameField(
    state: SetupUiState,
    onChange: (String) -> Unit,
) {
    val colors = CampusTheme.colors
    val error =
        when {
            state.nameTaken != null -> stringResource(Res.string.name_taken, state.nameTaken)
            state.problem == UsernameFormatProblem.TOO_SHORT -> stringResource(Res.string.name_too_short)
            state.problem != null -> stringResource(Res.string.name_invalid)
            else -> null
        }

    Text(
        stringResource(Res.string.setup_name),
        style = CampusTheme.type.hand,
        color = colors.soft,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
    )
    InkTextField(
        state.username,
        onChange,
        placeholder = stringResource(Res.string.setup_name),
        trailing = stringResource(Res.string.name_count, state.username.length, USERNAME_MAX_LENGTH),
        wrong = error != null,
        enabled = !state.checking,
        busy = state.checking,
    )
    error?.let {
        Text(
            it,
            style = CampusTheme.type.bodyStrong.copy(fontSize = 12.5.sp),
            color = colors.terraDeep,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
    Text(
        stringResource(Res.string.setup_name_rule),
        style = CampusTheme.type.bodySmall.copy(fontSize = 12.5.sp),
        color = colors.soft,
        modifier = Modifier.padding(top = 6.dp),
    )
}
