package com.staryo.campusmews.feature.account.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.be_new
import campusmews.app.shared.generated.resources.be_new_line
import campusmews.app.shared.generated.resources.be_sample
import campusmews.app.shared.generated.resources.be_sample_line
import campusmews.app.shared.generated.resources.be_tag
import campusmews.app.shared.generated.resources.be_title
import campusmews.app.shared.generated.resources.be_why
import campusmews.app.shared.generated.resources.ic_person
import campusmews.app.shared.generated.resources.sign_in_failed
import campusmews.app.shared.generated.resources.try_again
import coil3.compose.rememberAsyncImagePainter
import com.staryo.campusmews.common.ui.component.Avatar
import com.staryo.campusmews.common.ui.component.CampusSheet
import com.staryo.campusmews.common.ui.component.InkSurface
import com.staryo.campusmews.common.ui.component.LocalToasts
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.feature.account.data.rememberProviderLauncher
import com.staryo.campusmews.feature.account.presentation.SignInUiState
import com.staryo.campusmews.feature.account.presentation.SignInViewModel
import com.staryo.campusmews.model.player.Player
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val FaceSize = 38.dp

// what every screen with sign-in buttons needs beside them: local mode's choice, and the toast when it fails
@Composable
fun SignInSupport(viewModel: SignInViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toasts = LocalToasts.current
    val launcher = rememberProviderLauncher()

    DisposableEffect(viewModel, launcher) {
        viewModel.attach(launcher)
        onDispose { viewModel.detach(launcher) }
    }
    LaunchedEffect(viewModel) {
        viewModel.failed.collect { provider ->
            val result = toasts.showSnackbar(getString(Res.string.sign_in_failed, provider.name), getString(Res.string.try_again))
            if (result == SnackbarResult.ActionPerformed) viewModel.tryAgain()
        }
    }
    WhoToBeSheet(state, viewModel::beSamplePlayer, viewModel::beNewPlayer, viewModel::cancelChoice)
}

@Composable
fun WhoToBeSheet(
    state: SignInUiState,
    onSample: () -> Unit,
    onNew: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors

    CampusSheet(
        state.choosing,
        onDismiss,
        stringResource(Res.string.be_title),
        tag = stringResource(Res.string.be_tag),
        modifier = modifier,
    ) {
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                stringResource(Res.string.be_why),
                style = CampusTheme.type.bodySmall,
                color = colors.soft,
                modifier = Modifier.padding(top = 2.dp),
            )
            state.samplePlayer?.let { player ->
                Choice(
                    stringResource(Res.string.be_sample),
                    stringResource(Res.string.be_sample_line),
                    colors.sageSticker,
                    onSample,
                ) { SampleFace(player) }
            }
            Choice(stringResource(Res.string.be_new), stringResource(Res.string.be_new_line), colors.card, onNew) { NewFace() }
        }
    }
}

@Composable
private fun Choice(
    title: String,
    line: String,
    color: Color,
    onClick: () -> Unit,
    face: @Composable () -> Unit,
) {
    val colors = CampusTheme.colors

    // room for the hard shadow inside the scrolling column
    InkSurface(onClick, CampusTheme.shapes.control, color, Modifier.fillMaxWidth().padding(end = 3.dp, bottom = 3.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            face()
            Column(Modifier.weight(1f)) {
                Text(title, style = CampusTheme.type.bodyStrong, color = colors.ink)
                Text(line, style = CampusTheme.type.handSmall, color = colors.soft)
            }
        }
    }
}

@Composable
private fun SampleFace(player: Player) {
    Avatar(player.avatarUrl?.let { rememberAsyncImagePainter(it) }, player.id, size = FaceSize)
}

@Composable
private fun NewFace() {
    val colors = CampusTheme.colors

    Box(
        Modifier.size(FaceSize).background(colors.card, CircleShape).border(2.dp, colors.ink, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(Res.drawable.ic_person), contentDescription = null, tint = colors.ink, modifier = Modifier.size(18.dp))
    }
}
