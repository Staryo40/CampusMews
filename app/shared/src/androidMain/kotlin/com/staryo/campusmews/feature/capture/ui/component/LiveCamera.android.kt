package com.staryo.campusmews.feature.capture.ui.component

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.net.Uri
import android.provider.Settings
import android.util.Log
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.staryo.campusmews.feature.capture.data.CatDetector
import com.staryo.campusmews.feature.capture.presentation.FlashMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors
import kotlin.coroutines.resume

// about 3 MP: plenty for the 640 px models, far under the server's 15 MB cap
private val PHOTO_SIZE = Size(2048, 1536)
private val FRAME_SIZE = Size(640, 480)
private const val JPEG_QUALITY = 88
private const val ASKED_KEY = "asked"
private val Looking = Executors.newSingleThreadExecutor()

@Composable
actual fun rememberLiveCamera(active: Boolean): LiveCamera? {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val camera = remember { AndroidLiveCamera(context) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { camera.recheck() }

    camera.ask = { launcher.launch(Manifest.permission.CAMERA) }
    LifecycleResumeEffect(camera) {
        camera.recheck()
        onPauseOrDispose {}
    }
    // the first time the camera would open, the system asks; after that only Let CampusMews use the camera does
    LaunchedEffect(camera, active) {
        if (active && camera.hasCamera && !camera.allowed && !camera.asked) camera.askAgain()
    }
    DisposableEffect(camera, active, camera.allowed, owner) {
        if (active && camera.allowed) camera.open(owner)
        onDispose { camera.close() }
    }

    return camera
}

private class AndroidLiveCamera(
    private val context: Context,
) : LiveCamera {
    private val prefs = context.getSharedPreferences("camera_permission", Context.MODE_PRIVATE)
    private val preview = Preview.Builder().build()
    private val capture =
        ImageCapture
            .Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .setResolutionSelector(
                ResolutionSelector
                    .Builder()
                    .setResolutionStrategy(ResolutionStrategy(PHOTO_SIZE, ResolutionStrategy.FALLBACK_RULE_CLOSEST_LOWER_THEN_HIGHER))
                    .build(),
            ).build()
    private val analysis =
        ImageAnalysis
            .Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
            .setResolutionSelector(
                ResolutionSelector
                    .Builder()
                    .setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
                    .setResolutionStrategy(ResolutionStrategy(FRAME_SIZE, ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER))
                    .build(),
            ).build()
    private val detector by lazy {
        runCatching { CatDetector.of(context) }.onFailure { Log.w("CatDetector", "couldn't load the detector", it) }.getOrNull()
    }
    private var provider: ProcessCameraProvider? = null
    private var streaming by mutableStateOf(false)
    var allowed by mutableStateOf(isAllowed())
        private set
    var asked by mutableStateOf(prefs.getBoolean(ASKED_KEY, false))
        private set
    var ask: () -> Unit = {}
    val hasCamera = context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    override var seen by mutableStateOf<SeenCats?>(null)
        private set

    init {
        analysis.setAnalyzer(Looking) { image -> image.use { seen = look(it) } }
    }

    override val access: CameraAccess
        get() =
            when {
                !hasCamera -> CameraAccess.NoCamera
                !allowed && asked -> CameraAccess.NotAllowed
                streaming -> CameraAccess.Ready
                else -> CameraAccess.Starting
            }

    fun recheck() {
        allowed = isAllowed()
    }

    override fun askAgain() {
        val activity = context.findActivity()
        val askable = !asked || activity?.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) == true

        if (askable) {
            asked = true
            prefs.edit().putBoolean(ASKED_KEY, true).apply()
            ask()
        } else {
            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)))
        }
    }

    fun open(owner: LifecycleOwner) {
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            val cameras = future.get().also { provider = it }
            val selector =
                if (cameras.hasCamera(
                        CameraSelector.DEFAULT_BACK_CAMERA,
                    )
                ) {
                    CameraSelector.DEFAULT_BACK_CAMERA
                } else {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                }
            cameras.unbindAll()
            cameras.bindToLifecycle(owner, selector, preview, capture, analysis)
        }, ContextCompat.getMainExecutor(context))
    }

    fun close() {
        provider?.unbindAll()
        streaming = false
        seen = null
    }

    override fun useFlash(mode: FlashMode) {
        capture.flashMode =
            when (mode) {
                FlashMode.Auto -> ImageCapture.FLASH_MODE_AUTO
                FlashMode.On -> ImageCapture.FLASH_MODE_ON
                FlashMode.Off -> ImageCapture.FLASH_MODE_OFF
            }
    }

    private fun look(image: ImageProxy): SeenCats? {
        val found = detector ?: return null
        val frame = upright(image)
        val cats =
            runCatching { found.detect(frame) }.onFailure { Log.w("CatDetector", "couldn't look at a frame", it) }.getOrNull()
                ?: return null

        return SeenCats(cats, frame.width, frame.height)
    }

    override suspend fun takePhoto(): ByteArray? {
        val image =
            suspendCancellableCoroutine<ImageProxy?> { done ->
                capture.takePicture(
                    ContextCompat.getMainExecutor(context),
                    object : ImageCapture.OnImageCapturedCallback() {
                        override fun onCaptureSuccess(image: ImageProxy) {
                            done.resume(image)
                        }

                        override fun onError(exception: ImageCaptureException) {
                            done.resume(null)
                        }
                    },
                )
            } ?: return null

        return withContext(Dispatchers.Default) { image.use { uprightJpeg(it) } }
    }

    @Composable
    override fun Preview(modifier: Modifier) {
        AndroidView(
            factory = { viewContext ->
                PreviewView(viewContext).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                    preview.setSurfaceProvider(surfaceProvider)
                    previewStreamState.observeForever { streaming = it == PreviewView.StreamState.STREAMING }
                }
            },
            modifier = modifier,
        )
    }

    private fun isAllowed() = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
}

// the waiting and reveal pages draw the bytes as they are, so the photo is turned upright here instead of by EXIF
private fun uprightJpeg(image: ImageProxy): ByteArray =
    ByteArrayOutputStream().use {
        upright(image).compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it)
        it.toByteArray()
    }

private fun upright(image: ImageProxy): Bitmap {
    val bitmap = image.toBitmap()
    val turn = image.imageInfo.rotationDegrees
    if (turn == 0) return bitmap

    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, Matrix().apply { postRotate(turn.toFloat()) }, true)
}

private fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
