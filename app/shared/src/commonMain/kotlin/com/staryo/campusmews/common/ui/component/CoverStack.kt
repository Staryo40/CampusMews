package com.staryo.campusmews.common.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.cover_a
import campusmews.app.shared.generated.resources.cover_b
import campusmews.app.shared.generated.resources.cover_c
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.theme.CampusTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

private class StackPhoto(val photo: DrawableResource, val x: Dp, val y: Dp, val tilt: Float, val frame: @Composable () -> Color)

// back left, back right, then Siti in front
private val photos = listOf(
    StackPhoto(Res.drawable.cover_a, 0.dp, 30.dp, -9f) { CampusTheme.colors.sageSticker },
    StackPhoto(Res.drawable.cover_b, 120.dp, 4.dp, 7f) { CampusTheme.colors.blueSticker },
    StackPhoto(Res.drawable.cover_c, 60.dp, 80.dp, -2f) { CampusTheme.colors.apricot },
)

// the sign-in cover's three framed photos, bundled with the app
@Composable
fun CoverStack(modifier: Modifier = Modifier) {
    Box(modifier.size(260.dp, 250.dp)) {
        photos.forEach { StackFrame(it) }
    }
}

@Composable
private fun StackFrame(photo: StackPhoto) {
    Box(
        Modifier
            .offset(photo.x, photo.y)
            .width(140.dp)
            .tilt(photo.tilt)
            .paperShadow(RectangleShape)
            .background(photo.frame())
            .padding(start = 7.dp, end = 7.dp, top = 7.dp, bottom = 26.dp),
    ) {
        Image(
            painterResource(photo.photo),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f),
        )
    }
}

@Preview
@Composable
private fun CoverStackPreview() {
    CampusTheme {
        CoverStack(Modifier.padding(24.dp))
    }
}
