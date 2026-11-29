package com.staryo.campusmews.shell.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.draw_phone
import campusmews.app.shared.generated.resources.too_old_line
import campusmews.app.shared.generated.resources.too_old_title
import com.staryo.campusmews.common.ui.component.BlockedDrawing
import com.staryo.campusmews.common.ui.component.BlockedPage
import com.staryo.campusmews.shell.updateApp
import com.staryo.campusmews.shell.updateLabel
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// at launch, when the server no longer accepts this version
@Composable
fun TooOldScreen() {
    val uriHandler = LocalUriHandler.current
    
    BlockedPage(
        title = stringResource(Res.string.too_old_title),
        line = stringResource(Res.string.too_old_line),
        action = stringResource(updateLabel),
        onAction = { updateApp(uriHandler::openUri) },
    ) {
        BlockedDrawing(painterResource(Res.drawable.draw_phone))
    }
}
