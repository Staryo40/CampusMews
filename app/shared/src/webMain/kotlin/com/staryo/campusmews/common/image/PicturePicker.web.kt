package com.staryo.campusmews.common.image

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import kotlin.io.encoding.Base64

@Composable
actual fun rememberPicturePicker(onPick: (ByteArray) -> Unit): () -> Unit {
    val latest by rememberUpdatedState(onPick)

    return { pickPicture { dataUrl -> latest(Base64.decode(dataUrl.substringAfter(',', ""))) } }
}

// the file comes back as a data URL; an unreadable one as an empty string
private fun pickPicture(onPicked: (String) -> Unit): Unit =
    js(
        "(function() { var input = document.createElement('input'); input.type = 'file'; input.accept = 'image/*'; input.onchange = function() { var file = input.files[0]; if (!file) return; var reader = new FileReader(); reader.onload = function() { onPicked(reader.result); }; reader.onerror = function() { onPicked(''); }; reader.readAsDataURL(file); }; input.click(); })()",
    )
