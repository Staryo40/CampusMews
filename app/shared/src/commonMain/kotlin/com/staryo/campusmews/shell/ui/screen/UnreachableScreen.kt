package com.staryo.campusmews.shell.ui.screen

import androidx.compose.runtime.Composable
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.draw_server
import campusmews.app.shared.generated.resources.offline_line
import campusmews.app.shared.generated.resources.offline_title
import campusmews.app.shared.generated.resources.try_again
import campusmews.app.shared.generated.resources.unreachable_line
import campusmews.app.shared.generated.resources.unreachable_title
import com.staryo.campusmews.common.ui.component.BlockedDrawing
import com.staryo.campusmews.common.ui.component.BlockedPage
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// at launch, when the session can't be checked: offline, or online with the server not answering
@Composable
fun UnreachableScreen(
    offline: Boolean,
    onRetry: () -> Unit,
) {
    BlockedPage(
        title = stringResource(if (offline) Res.string.offline_title else Res.string.unreachable_title),
        line = stringResource(if (offline) Res.string.offline_line else Res.string.unreachable_line),
        action = stringResource(Res.string.try_again),
        onAction = onRetry,
    ) {
        BlockedDrawing(painterResource(Res.drawable.draw_server))
    }
}
