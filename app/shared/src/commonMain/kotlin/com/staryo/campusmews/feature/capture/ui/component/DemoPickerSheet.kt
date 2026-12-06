package com.staryo.campusmews.feature.capture.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.demo_photo_description
import campusmews.app.shared.generated.resources.demo_sheet_title
import com.staryo.campusmews.common.ui.component.CampusSheet
import com.staryo.campusmews.common.ui.component.Polaroid
import com.staryo.campusmews.feature.capture.data.DemoPhoto
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.compose.resources.stringResource

private val Tilts = listOf(-2f, 1.5f, -1f, 2f, -1.5f)

// until the real camera exists, the shutter offers the bundled photos; one tap sends it
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DemoPickerSheet(
    visible: Boolean,
    photos: List<DemoPhoto>,
    onPick: (DemoPhoto) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CampusSheet(visible, onDismiss, stringResource(Res.string.demo_sheet_title), modifier = modifier) {
        FlowRow(
            Modifier.fillMaxWidth().padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            photos.forEachIndexed { index, photo ->
                val painter = remember(photo) { BitmapPainter(photo.bytes.decodeToImageBitmap()) }
                val description = stringResource(Res.string.demo_photo_description, index + 1)
                
                Polaroid(
                    painter,
                    Modifier
                        .width(96.dp)
                        .clickable(role = Role.Button) { onPick(photo) }
                        .semantics { contentDescription = description },
                    tape = false,
                )
            }
        }
    }
}
