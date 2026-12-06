package com.staryo.campusmews.common.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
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

private class StackPhoto(
    val photo: DrawableResource,
    val x: Dp,
    val y: Dp,
    val tilt: Float,
    val frame: @Composable () -> Color,
)

// back left, back right, then Siti in front
private val photos =
    listOf(
        StackPhoto(Res.drawable.cover_a, 0.dp, 30.dp, -9f) { CampusTheme.colors.sageSticker },
        StackPhoto(Res.drawable.cover_b, 120.dp, 4.dp, 7f) { CampusTheme.colors.blueSticker },
        StackPhoto(Res.drawable.cover_c, 60.dp, 80.dp, -2f) { CampusTheme.colors.apricot },
    )

// the sign-in cover's three framed photos, bundled with the app; caption: the front cat's name on its frame
@Composable
fun CoverStack(
    modifier: Modifier = Modifier,
    scale: Float = 1f,
    caption: String? = null,
) {
    Box(modifier.size(260.dp * scale, 250.dp * scale)) {
        photos.forEachIndexed { index, photo -> StackFrame(photo, scale, caption.takeIf { index == photos.lastIndex }) }
    }
}

@Composable
private fun StackFrame(
    photo: StackPhoto,
    scale: Float,
    caption: String?,
) {
    Column(
        Modifier
            .offset(photo.x * scale, photo.y * scale)
            .width(140.dp * scale)
            .tilt(photo.tilt)
            .paperShadow(RectangleShape)
            .background(photo.frame())
            .padding(7.dp * scale)
            .padding(bottom = if (caption == null) 19.dp * scale else 0.dp),
    ) {
        Image(
            painterResource(photo.photo),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f),
        )
        caption?.let {
            Text(
                it,
                style = CampusTheme.type.hand,
                color = CampusTheme.colors.ink,
                maxLines = 1,
                modifier =
                    Modifier.padding(start = 4.dp).height(19.dp * scale),
            )
        }
    }
}

@Preview
@Composable
private fun CoverStackPreview() {
    CampusTheme {
        CoverStack(Modifier.padding(24.dp))
    }
}
