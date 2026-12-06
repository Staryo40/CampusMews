package com.staryo.campusmews.feature.capture.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.back_to_the_camera
import campusmews.app.shared.generated.resources.try_again
import campusmews.app.shared.generated.resources.waiting_developing
import campusmews.app.shared.generated.resources.waiting_not_sent
import campusmews.app.shared.generated.resources.waiting_offline_line
import campusmews.app.shared.generated.resources.waiting_rejected_line
import campusmews.app.shared.generated.resources.waiting_signed_out
import campusmews.app.shared.generated.resources.waiting_signed_out_line
import campusmews.app.shared.generated.resources.waiting_slow
import campusmews.app.shared.generated.resources.waiting_slow_line
import com.staryo.campusmews.common.session.SignInProvider
import com.staryo.campusmews.common.ui.component.ButtonStyle
import com.staryo.campusmews.common.ui.component.CampusButton
import com.staryo.campusmews.common.ui.component.PawTrail
import com.staryo.campusmews.common.ui.component.ProviderButtons
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.feature.capture.presentation.SendFailure
import org.jetbrains.compose.resources.stringResource

private val ActionsWidth = 270.dp

// after the shot: the photo develops while the server looks for cats; if it can't be sent, the fix
@Composable
fun WaitingPage(
    photo: ByteArray,
    placeName: String,
    slow: Boolean,
    failure: SendFailure?,
    onTryAgain: () -> Unit,
    onBackToCamera: () -> Unit,
    onSignIn: (SignInProvider) -> Unit,
    modifier: Modifier = Modifier,
    signingIn: SignInProvider? = null,
) {
    PolaroidPage(photo, placeName, tilt = -2.5f, modifier) {
        when (failure) {
            null -> {
                Message(stringResource(if (slow) Res.string.waiting_slow else Res.string.waiting_developing))
                PawTrail(Modifier.padding(top = 16.dp).size(220.dp, 46.dp))
                if (slow) Line(stringResource(Res.string.waiting_slow_line))
            }

            SendFailure.SignedOut -> {
                Message(stringResource(Res.string.waiting_signed_out))
                Line(stringResource(Res.string.waiting_signed_out_line))
                ProviderButtons(onSignIn, Modifier.padding(top = 18.dp).width(ActionsWidth), busy = signingIn)
            }

            SendFailure.Offline, SendFailure.Rejected -> {
                Message(stringResource(Res.string.waiting_not_sent))
                Line(
                    stringResource(
                        if (failure ==
                            SendFailure.Offline
                        ) {
                            Res.string.waiting_offline_line
                        } else {
                            Res.string.waiting_rejected_line
                        },
                    ),
                )
                Column(Modifier.padding(top = 18.dp).width(ActionsWidth), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CampusButton(stringResource(Res.string.try_again), onTryAgain, Modifier.fillMaxWidth())
                    CampusButton(
                        stringResource(Res.string.back_to_the_camera),
                        onBackToCamera,
                        Modifier.fillMaxWidth(),
                        style = ButtonStyle.Secondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun Message(text: String) {
    Text(
        text,
        style = CampusTheme.type.hand.copy(fontSize = 23.sp),
        color = CampusTheme.colors.soft,
        modifier = Modifier.padding(top = 24.dp),
    )
}

@Composable
private fun Line(text: String) {
    Text(
        text,
        style = CampusTheme.type.bodySmall.copy(fontSize = 13.5.sp),
        color = CampusTheme.colors.soft,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = 6.dp, start = 24.dp, end = 24.dp),
    )
}
