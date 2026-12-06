package com.staryo.campusmews.feature.capture.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.camera_web_hint
import coil3.PlatformContext
import coil3.compose.LocalPlatformContext
import com.staryo.campusmews.common.image.PHOTO_MAX_SIDE
import com.staryo.campusmews.common.image.shrinkPicture
import com.staryo.campusmews.common.ui.theme.CampusTheme
import kotlinx.coroutines.suspendCancellableCoroutine
import org.jetbrains.compose.resources.stringResource
import kotlin.coroutines.resume
import kotlin.io.encoding.Base64

// phone browsers hand the shutter to the camera app; desktop browsers keep the demo photos
@Composable
actual fun rememberLiveCamera(active: Boolean): LiveCamera? {
    val context = LocalPlatformContext.current

    return remember(context) { if (hasTouchScreen()) BrowserCamera(context) else null }
}

private class BrowserCamera(
    private val context: PlatformContext,
) : LiveCamera {
    override val access: CameraAccess = CameraAccess.Ready

    override fun askAgain() = Unit

    override suspend fun takePhoto(): ByteArray? {
        val dataUrl = suspendCancellableCoroutine { done -> openCamera { if (done.isActive) done.resume(it) } }
        val photo = dataUrl.substringAfter(',', "").takeIf { it.isNotEmpty() }?.let { Base64.decode(it) } ?: return null

        // the camera app's full-size photo, turned upright; one we can't read goes as it is and the server decides
        return shrinkPicture(photo, context, PHOTO_MAX_SIDE) ?: photo
    }

    @Composable
    override fun Preview(modifier: Modifier) {
        Box(modifier, contentAlignment = Alignment.Center) {
            Text(
                stringResource(Res.string.camera_web_hint),
                style = CampusTheme.type.hand,
                color = CampusTheme.colors.paper,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp),
            )
        }
    }
}

private fun hasTouchScreen(): Boolean = js("window.matchMedia('(pointer: coarse)').matches")

// answers once with a data URL, or '' when backed out; not every browser fires cancel, so focus coming back without a file counts too
private fun openCamera(onResult: (String) -> Unit): Unit =
    js(
        """(function() {
        var settled = false, picked = false;
        function finish(value) { if (settled) return; settled = true; onResult(value); }
        var input = document.createElement('input');
        input.type = 'file';
        input.accept = 'image/*';
        input.setAttribute('capture', 'environment');
        input.onchange = function() {
            picked = true;
            var file = input.files && input.files[0];
            if (!file) { finish(''); return; }
            var reader = new FileReader();
            reader.onload = function() { finish(reader.result); };
            reader.onerror = function() { finish(''); };
            reader.readAsDataURL(file);
        };
        input.addEventListener('cancel', function() { finish(''); });
        function onFocus() {
            window.removeEventListener('focus', onFocus);
            setTimeout(function() { if (!picked) finish(''); }, 1500);
        }
        window.addEventListener('focus', onFocus);
        input.click();
    })()""",
    )
