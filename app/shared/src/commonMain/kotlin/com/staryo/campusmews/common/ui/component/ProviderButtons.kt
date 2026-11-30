package com.staryo.campusmews.common.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.continue_with_github
import campusmews.app.shared.generated.resources.continue_with_google
import campusmews.app.shared.generated.resources.ic_github
import campusmews.app.shared.generated.resources.ic_google
import com.staryo.campusmews.common.session.SignInProvider
import com.staryo.campusmews.common.ui.theme.CampusTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// the two sign-in providers, one button each
@Composable
fun ProviderButtons(
    onSignIn: (SignInProvider) -> Unit,
    modifier: Modifier = Modifier,
    // the one that was tapped
    busy: SignInProvider? = null,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        CampusButton(
            stringResource(Res.string.continue_with_google),
            { onSignIn(SignInProvider.Google) },
            Modifier.fillMaxWidth(),
            style = ButtonStyle.Apricot,
            icon = painterResource(Res.drawable.ic_google),
            busy = busy == SignInProvider.Google,
        )
        CampusButton(
            stringResource(Res.string.continue_with_github),
            { onSignIn(SignInProvider.GitHub) },
            Modifier.fillMaxWidth(),
            style = ButtonStyle.Secondary,
            icon = painterResource(Res.drawable.ic_github),
            busy = busy == SignInProvider.GitHub,
        )
    }
}

@Preview
@Composable
private fun ProviderButtonsPreview() {
    CampusTheme {
        ProviderButtons({}, Modifier.width(330.dp).padding(16.dp))
    }
}
