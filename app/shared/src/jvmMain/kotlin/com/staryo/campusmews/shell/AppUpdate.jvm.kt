package com.staryo.campusmews.shell

import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.update
import org.jetbrains.compose.resources.StringResource

actual val updateLabel: StringResource = Res.string.update

actual fun updateApp(openUri: (String) -> Unit) {
    openUri(DOWNLOAD_URL)
}
