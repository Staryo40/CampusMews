package com.staryo.campusmews.shell

import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.reload
import org.jetbrains.compose.resources.StringResource

actual val updateLabel: StringResource = Res.string.reload

actual fun updateApp(openUri: (String) -> Unit) {
    reloadPage()
}

private fun reloadPage(): Unit = js("window.location.reload()")
