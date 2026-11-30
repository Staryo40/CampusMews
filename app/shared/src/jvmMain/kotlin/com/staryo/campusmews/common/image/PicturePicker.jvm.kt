package com.staryo.campusmews.common.image

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import java.awt.FileDialog
import java.awt.Frame

private val PictureEndings = listOf(".jpg", ".jpeg", ".png", ".webp")

@Composable
actual fun rememberPicturePicker(onPicked: (ByteArray) -> Unit): () -> Unit {
    val latest by rememberUpdatedState(onPicked)
    
    return {
        val dialog = FileDialog(null as Frame?, "", FileDialog.LOAD)
        dialog.setFilenameFilter { _, name -> PictureEndings.any { name.endsWith(it, ignoreCase = true) } }
        dialog.isVisible = true
        dialog.files.firstOrNull()?.let { file ->
            // unreadable counts as a picture that can't be uploaded
            latest(runCatching { file.readBytes() }.getOrDefault(ByteArray(0)))
        }
    }
}
