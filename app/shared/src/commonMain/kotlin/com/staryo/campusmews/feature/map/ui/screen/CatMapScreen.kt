package com.staryo.campusmews.feature.map.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.cat_error_title
import campusmews.app.shared.generated.resources.ic_filter
import campusmews.app.shared.generated.resources.map_sighting
import campusmews.app.shared.generated.resources.summary_error_line
import campusmews.app.shared.generated.resources.try_again
import campusmews.app.shared.generated.resources.when_date
import campusmews.app.shared.generated.resources.zones_title
import com.staryo.campusmews.common.ui.component.ButtonStyle
import com.staryo.campusmews.common.ui.component.CampusButton
import com.staryo.campusmews.common.ui.component.InkControl
import com.staryo.campusmews.common.ui.component.ZoneBordersSheet
import com.staryo.campusmews.common.ui.map.BaseMap
import com.staryo.campusmews.common.ui.map.MAX_DP_PER_METRE
import com.staryo.campusmews.common.ui.map.MapCamera
import com.staryo.campusmews.common.ui.map.MapLevels
import com.staryo.campusmews.common.ui.map.MapView
import com.staryo.campusmews.common.ui.map.rememberMapCamera
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.text.dayMonthOf
import com.staryo.campusmews.common.ui.text.hourMinuteOf
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.feature.cat.ui.component.PhotoViewer
import com.staryo.campusmews.feature.map.presentation.CatMapUiState
import com.staryo.campusmews.feature.map.presentation.CatMapViewModel
import com.staryo.campusmews.feature.map.ui.component.CatHeaderChip
import com.staryo.campusmews.feature.map.ui.component.PlayerDot
import com.staryo.campusmews.feature.map.ui.component.SightingCard
import com.staryo.campusmews.feature.map.ui.component.SightingDot
import com.staryo.campusmews.feature.map.ui.component.ZoneLayer
import com.staryo.campusmews.feature.map.ui.component.placeAt
import com.staryo.campusmews.model.cat.CatPhoto
import com.staryo.campusmews.model.common.GeoLocation
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.math.hypot
import kotlin.uuid.Uuid

private val CampusMiddle = GeoLocation(-6.8904, 107.6100)
// a tap this close to a sighting dot picks it; the nearest one wins
private const val DotTapRadiusDp = 24f
// room the header and the card take, kept clear when the map fits the sightings
private const val FitTopDp = 140f
private const val FitBottomDp = 130f
private const val FitSideDp = 32f
private const val SingleSightingScale = 1.5f
private val CardShape = RoundedCornerShape(22.dp)

@Composable
fun CatMapScreen(
    catId: Uuid,
    photoId: Uuid?,
    onBack: () -> Unit,
    onOpenCat: (Uuid) -> Unit,
    viewModel: CatMapViewModel = koinViewModel { parametersOf(catId, photoId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    CatMapContent(
        state = state,
        onBack = onBack,
        onOpenCat = { onOpenCat(catId) },
        onSelectPhoto = viewModel::selectPhoto,
        onToggleBorders = viewModel::toggleBorders,
        onRetry = viewModel::refresh,
    )
}

@Composable
fun CatMapContent(
    state: CatMapUiState,
    onBack: () -> Unit = {},
    onOpenCat: () -> Unit = {},
    onSelectPhoto: (Uuid?) -> Unit = {},
    onToggleBorders: () -> Unit = {},
    onRetry: () -> Unit = {},
    camera: MapCamera = rememberMapCamera(CampusMiddle, 1f),
) {
    val scope = rememberCoroutineScope()
    var zonesOpen by remember { mutableStateOf(false) }
    var viewing by rememberSaveable { mutableStateOf<Int?>(null) }
    var fitted by rememberSaveable { mutableStateOf(false) }
    val detail = state.detail
    val sightings = state.sightings

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val width = maxWidth.value
        val height = maxHeight.value

        // once loaded, the map frames every sighting between the header and the card
        LaunchedEffect(sightings) {
            if (fitted || sightings.isEmpty()) return@LaunchedEffect
            fitted = true
            fit(camera, sightings, width, height)
        }
        MapView(
            camera,
            Modifier.fillMaxSize(),
            bare = state.showBorders,
            onTap = { screen, projection ->
                val nearest = sightings
                    .map { it to projection.toScreen(it.location) }
                    .map { (photo, at) -> photo to hypot(at.x - screen.x, at.y - screen.y) }
                    .filter { it.second <= DotTapRadiusDp }
                    .minByOrNull { it.second }
                onSelectPhoto(nearest?.first?.captureId)
            },
        ) { projection ->
            if (state.showBorders) {
                ZoneLayer(state.map?.zones.orEmpty(), state.zoneTints, projection, showNames = MapLevels.forScale(camera.scale) != MapLevels.Far)
            }
            state.player?.let { player -> PlayerDot(Modifier.placeAt({ projection.toScreen(player) })) }
            sightings.sortedBy { it.captureId == state.selectedPhoto }.forEach { photo ->
                val label = stringResource(Res.string.map_sighting, photo.locationName, stringResource(Res.string.when_date, dayMonthOf(photo.takenAt), hourMinuteOf(photo.takenAt)))
                key(photo.captureId) {
                    SightingDot(
                        picked = photo.captureId == state.selectedPhoto,
                        modifier = Modifier
                            .placeAt({ projection.toScreen(photo.location) })
                            .semantics {
                                contentDescription = label
                                onClick { onSelectPhoto(photo.captureId); true }
                            },
                    )
                }
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
            detail?.let { CatHeaderChip(it.cat, sightings.size, onOpenCat, onBack) }
            InkControl(
                { zonesOpen = true },
                Modifier.align(Alignment.End).padding(top = 6.dp),
                text = stringResource(Res.string.zones_title),
                icon = painterResource(Res.drawable.ic_filter),
                active = zonesOpen || state.showBorders,
                activeTint = CampusTheme.colors.blueTint,
            )
        }
        if (detail == null && state.failure != null) {
            LoadFailedCard(onRetry, Modifier.align(Alignment.Center).padding(horizontal = 36.dp))
        }
        state.selected?.let { photo ->
            SightingCard(
                photo,
                onOpenPhoto = { viewing = sightings.indexOf(photo) },
                modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 12.dp, vertical = 12.dp),
            )
        }
    }
    ZoneBordersSheet(zonesOpen, state.showBorders, onToggleBorders, onDismiss = { zonesOpen = false })
    viewing?.takeIf { it in sightings.indices }?.let { index ->
        PhotoViewer(
            sightings,
            index,
            onClose = { viewing = null },
            // already on this cat's map: close the photo and pick its sighting
            onOpenZone = { photo ->
                viewing = null
                onSelectPhoto(photo.captureId)
                scope.launch { camera.animateTo(photo.location) }
            },
        )
    }
}

private fun fit(camera: MapCamera, sightings: List<CatPhoto>, width: Float, height: Float) {
    val points = sightings.map { BaseMap.metresOf(it.location) }
    val left = points.minOf { it.x }
    val right = points.maxOf { it.x }
    val top = points.minOf { it.y }
    val bottom = points.maxOf { it.y }
    val spanX = right - left
    val spanY = bottom - top
    val scale = if (spanX < 1f && spanY < 1f) {
        SingleSightingScale
    } else {
        minOf((width - 2 * FitSideDp) / spanX.coerceAtLeast(1f), (height - FitTopDp - FitBottomDp) / spanY.coerceAtLeast(1f)).coerceAtMost(MAX_DP_PER_METRE)
    }
    // shift so the sightings sit centred in the room between header and card
    val middle = Offset((left + right) / 2, (top + bottom) / 2 - (FitTopDp - FitBottomDp) / 2 / scale)
    camera.jumpTo(middle, scale)
}

@Composable
private fun LoadFailedCard(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val colors = CampusTheme.colors

    Column(
        modifier
            .fillMaxWidth()
            .paperShadow(CardShape)
            .background(colors.card, CardShape)
            .border(1.6.dp, colors.line, CardShape)
            .padding(horizontal = 20.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(Res.string.cat_error_title), style = CampusTheme.type.subheading, color = colors.ink)
        Text(stringResource(Res.string.summary_error_line), style = CampusTheme.type.bodySmall, color = colors.soft, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
        CampusButton(stringResource(Res.string.try_again), onRetry, Modifier.padding(top = 16.dp), style = ButtonStyle.Secondary)
    }
}
