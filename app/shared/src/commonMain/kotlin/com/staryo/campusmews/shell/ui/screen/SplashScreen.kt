package com.staryo.campusmews.shell.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.logo
import campusmews.app.shared.generated.resources.logo_description
import campusmews.app.shared.generated.resources.splash_subtitle
import com.staryo.campusmews.common.ui.component.GraphPaperZone
import com.staryo.campusmews.common.ui.theme.CampusTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// nothing moves; it stays until the start screen is ready. The logo is a picture so it shows before the fonts arrive
@Composable
fun SplashScreen(
    modifier: Modifier = Modifier,
    fontsReady: Boolean = true,
) {
    GraphPaperZone(modifier.fillMaxSize()) {
        Image(
            painterResource(Res.drawable.logo),
            contentDescription = stringResource(Res.string.logo_description),
            modifier = Modifier.align(Alignment.Center).padding(bottom = 60.dp).size(330.dp, 198.dp),
        )
        if (fontsReady) {
            Text(
                stringResource(Res.string.splash_subtitle),
                style = CampusTheme.type.handLarge,
                color = CampusTheme.colors.soft,
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(bottom = 56.dp),
            )
        }
    }
}

@Preview
@Composable
private fun SplashScreenPreview() {
    CampusTheme {
        Box(Modifier.size(390.dp, 844.dp)) { SplashScreen() }
    }
}
