package com.staryo.campusmews.feature.map.ui.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.map_cluster
import campusmews.app.shared.generated.resources.map_pin_not_met
import coil3.compose.rememberAsyncImagePainter
import com.staryo.campusmews.common.ui.component.PlayerDot
import com.staryo.campusmews.common.ui.component.SidePanelWidth
import com.staryo.campusmews.common.ui.component.ZonesSheet
import com.staryo.campusmews.common.ui.isWide
import com.staryo.campusmews.common.ui.map.BaseMap
import com.staryo.campusmews.common.ui.map.MAX_DP_PER_METRE
import com.staryo.campusmews.common.ui.map.MapCamera
import com.staryo.campusmews.common.ui.map.MapLevels
import com.staryo.campusmews.common.ui.map.MapProjection
import com.staryo.campusmews.common.ui.map.MapView
import com.staryo.campusmews.common.ui.map.rememberMapCamera
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.common.ui.theme.catColorOf
import com.staryo.campusmews.feature.map.presentation.MapMode
import com.staryo.campusmews.feature.map.presentation.MapUiState
import com.staryo.campusmews.feature.map.presentation.MapViewModel
import com.staryo.campusmews.feature.map.presentation.layoutScaleOf
import com.staryo.campusmews.feature.map.presentation.pinMarksAt
import com.staryo.campusmews.feature.map.presentation.splitScaleOf
import com.staryo.campusmews.feature.map.presentation.stillPiledAtMaxZoom
import com.staryo.campusmews.feature.map.ui.component.CatPin
import com.staryo.campusmews.feature.map.ui.component.ClusterBadge
import com.staryo.campusmews.feature.map.ui.component.ClusterSheet
import com.staryo.campusmews.feature.map.ui.component.LeaderLines
import com.staryo.campusmews.feature.map.ui.component.LocateButton
import com.staryo.campusmews.feature.map.ui.component.MapControls
import com.staryo.campusmews.feature.map.ui.component.NoMatchCard
import com.staryo.campusmews.feature.map.ui.component.PinCard
import com.staryo.campusmews.feature.map.ui.component.PinDotFromTop
import com.staryo.campusmews.feature.map.ui.component.PinPanel
import com.staryo.campusmews.feature.map.ui.component.PinTapLift
import com.staryo.campusmews.feature.map.ui.component.ZoneCard
import com.staryo.campusmews.feature.map.ui.component.ZoneLayer
import com.staryo.campusmews.feature.map.ui.component.fit
import com.staryo.campusmews.feature.map.ui.component.placeAt
import com.staryo.campusmews.model.cat.CatSummary
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.CampusBoundary
import com.staryo.campusmews.model.map.Zone
import com.staryo.campusmews.rule.geo.captureZone
import com.staryo.campusmews.rule.geo.isPointInsidePolygon
import com.staryo.campusmews.rule.map.PinMark
import com.staryo.campusmews.rule.map.Spot
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.hypot
import kotlin.uuid.Uuid

// between Labtek V and Plaza Widya Nusantara
private val CampusMiddle = GeoLocation(-6.8904, 107.6100)
private const val START_SCALE = 1f

// a tap this close to a pin's sticker (or a cluster) opens it; marks are 48 dp apart, so the nearest one wins
private const val TAP_RADIUS_DP = 34f
private const val PIN_FADE_MILLIS = 400

// what the controls and the zone's card cover, kept clear when the map frames a zone
private const val FOCUS_TOP_DP = 140f
private const val FOCUS_BOTTOM_DP = 230f
private const val FADED_PIN = 0.35f

@Composable
fun MapScreen(
    onOpenCat: (Uuid) -> Unit,
    onOpenCatMap: (Uuid) -> Unit,
    focusZone: String?,
    onZoneFocus: () -> Unit,
    viewModel: MapViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val zoneFocused by rememberUpdatedState(onZoneFocus)

    LaunchedEffect(viewModel) { viewModel.onShown() }
    LaunchedEffect(focusZone) {
        focusZone?.let {
            viewModel.focusOn(it)
            zoneFocused()
        }
    }

    MapContent(
        state = state,
        onSelectMode = viewModel::selectMode,
        onToggleNotMetOnly = viewModel::toggleOnlyNotMet,
        onApplyZones = viewModel::applyZones,
        onClearFilters = viewModel::clearFilters,
        onToggleBorders = viewModel::toggleBorders,
        onOpenCat = onOpenCat,
        onOpenCatMap = onOpenCatMap,
        onFocusShow = viewModel::onFocusShown,
    )
}

@Composable
fun MapContent(
    state: MapUiState,
    modifier: Modifier = Modifier,
    onSelectMode: (MapMode) -> Unit = {},
    onToggleNotMetOnly: () -> Unit = {},
    onApplyZones: (Set<String>) -> Unit = {},
    onClearFilters: () -> Unit = {},
    onToggleBorders: () -> Unit = {},
    onOpenCat: (Uuid) -> Unit = {},
    onOpenCatMap: (Uuid) -> Unit = {},
    onFocusShow: () -> Unit = {},
    camera: MapCamera = rememberMapCamera(CampusMiddle, START_SCALE),
) {
    val focusShown by rememberUpdatedState(onFocusShow)
    val scope = rememberCoroutineScope()
    val wide = isWide()
    var zonesOpen by remember { mutableStateOf(false) }
    var cluster by remember { mutableStateOf<List<CatSummary>?>(null) }
    var lastCluster by remember { mutableStateOf(emptyList<CatSummary>()) }
    var clusterPlace by remember { mutableStateOf<String?>(null) }
    var zoneCard by remember { mutableStateOf<Uuid?>(null) }
    var placed by rememberSaveable { mutableStateOf(false) }
    // the cat whose pin card is open, by id
    var picked by rememberSaveable { mutableStateOf<String?>(null) }
    val catsById = remember(state.cats) { state.cats.associateBy { it.id } }
    val pickedCat = picked?.let { id -> state.pins.firstOrNull { it.id.toString() == id } }
    val liftedZone = if (state.showBorders && pickedCat == null) state.zones.firstOrNull { it.id == zoneCard } else null
    val layoutScale by remember(camera) { derivedStateOf { layoutScaleOf(camera.scale) } }
    val atMaxZoom by remember(camera) { derivedStateOf { camera.atMaxZoom } }
    val showZoneNames by remember(camera) { derivedStateOf { MapLevels.forScale(camera.scale) != MapLevels.Far } }
    val marks = remember(state.pins, layoutScale, atMaxZoom) { pinMarksAt(state.pins, layoutScale, atMaxZoom) }
    val pinAlpha by animateFloatAsState(
        if (state.cats.isEmpty()) 0f else 1f,
        if (CampusTheme.reducedMotion) snap() else tween(PIN_FADE_MILLIS),
    )

    // the first time you're known to be on campus, the map opens on you
    LaunchedEffect(state.player) {
        val player = state.player ?: return@LaunchedEffect
        if (placed) return@LaunchedEffect
        placed = true
        if (isPointInsidePolygon(player, CampusBoundary.Default.shape)) camera.jumpTo(BaseMap.metresOf(player))
    }

    val openCluster: (PinMark.Cluster) -> Unit = { mark ->
        if (atMaxZoom || stillPiledAtMaxZoom(mark, state.pins)) {
            clusterPlace = captureZone(BaseMap.locationOf(mark.spot.toOffset()), state.zones)?.name
            cluster = mark.catIds.mapNotNull { catsById[it] }.also { lastCluster = it }
        } else {
            val target = splitScaleOf(mark, state.pins, camera.scale) ?: MAX_DP_PER_METRE
            scope.launch { camera.animateTo(mark.spot.toOffset(), target) }
        }
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        val width = maxWidth.value
        val height = maxHeight.value

        LaunchedEffect(state.focus, state.zones) {
            val zone = state.zones.firstOrNull { it.name == state.focus } ?: return@LaunchedEffect
            placed = true
            picked = null
            zoneCard = zone.id
            camera.fit(zone.shape, width, height, FOCUS_TOP_DP, FOCUS_BOTTOM_DP)
            focusShown()
        }
        MapView(
            camera,
            Modifier.fillMaxSize(),
            bare = state.showBorders,
            onTap = { screen, projection ->
                when (val mark = nearestMark(marks, screen, projection)) {
                    is PinMark.Single -> {
                        zoneCard = null
                        picked = mark.catId.toString()
                    }

                    is PinMark.Cluster -> {
                        openCluster(mark)
                    }

                    null -> {
                        if (pickedCat != null) {
                            picked = null
                        } else if (state.showBorders) {
                            // another zone moves the card there; the same one, or none, closes it
                            val tapped = captureZone(BaseMap.locationOf(projection.toMetres(screen)), state.zones)?.id
                            zoneCard = tapped.takeIf { it != zoneCard }
                        }
                    }
                }
            },
        ) { projection ->
            if (state.showBorders) {
                ZoneLayer(
                    state.zones,
                    state.zoneTints,
                    projection,
                    showNames = showZoneNames,
                    lifted = liftedZone?.id,
                )
            }
            state.player?.let { player -> PlayerDot(Modifier.placeAt({ projection.toScreen(player) })) }
            Box(Modifier.fillMaxSize().alpha(pinAlpha)) {
                PinLayer(
                    marks,
                    catsById,
                    state.signedIn,
                    pickedCat?.id,
                    liftedZone?.name,
                    projection,
                    { picked = it.toString() },
                    openCluster,
                )
            }
        }
        MapControls(
            state,
            zonesOpen,
            onSelectMode,
            onToggleNotMetOnly,
            onOpenZones = { zonesOpen = true },
            onClearFilters = onClearFilters,
            modifier = Modifier.align(Alignment.TopStart),
        )
        // an open zone card already says there are none
        if (state.noMatch && liftedZone == null) {
            NoMatchCard(
                state,
                onClearFilters,
                onShowAll = { onSelectMode(MapMode.All) },
                Modifier.align(Alignment.Center).padding(horizontal = 24.dp),
            )
        }
        val zoneCardOf: @Composable (Zone) -> Unit = { zone ->
            ZoneCard(
                zone.name,
                state.catsAround(zone.name),
                state.signedIn,
                onOpenCat = onOpenCatMap,
                onShowOnly =
                    {
                        onApplyZones(setOf(zone.name))
                        zoneCard = null
                    }.takeIf { state.ticked != setOf(zone.name) },
            )
        }
        val cardOpen = pickedCat != null || liftedZone != null
        // wide windows: the cards stand in a panel down the right edge, and the locate button moves clear of it
        val panelRoom = if (wide && cardOpen) SidePanelWidth + 16.dp else 0.dp

        Column(
            Modifier
                .align(
                    Alignment.BottomCenter,
                ).fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp + panelRoom, top = 12.dp, bottom = 12.dp),
        ) {
            LocateButton(
                enabled = state.player != null,
                onClick = { state.player?.let { scope.launch { camera.animateTo(it) } } },
                modifier = Modifier.align(Alignment.End).padding(end = 2.dp, bottom = if (!cardOpen || wide) 18.dp else 12.dp),
            )
            if (!wide) {
                liftedZone?.let { zoneCardOf(it) }
                pickedCat?.let { cat -> PinCard(cat, onShowSightings = { onOpenCatMap(cat.id) }, onOpenCat = { onOpenCat(cat.id) }) }
            }
        }
        if (wide && cardOpen) {
            Column(Modifier.align(Alignment.TopEnd).padding(16.dp).width(SidePanelWidth)) {
                liftedZone?.let { zoneCardOf(it) }
                pickedCat?.let { cat -> PinPanel(cat, onShowSightings = { onOpenCatMap(cat.id) }, onOpenCat = { onOpenCat(cat.id) }) }
            }
        }
    }
    ZonesSheet(
        visible = zonesOpen,
        zones = state.zones,
        cats = state.inMode,
        ticked = state.ticked,
        onApply = {
            onApplyZones(it)
            zonesOpen = false
        },
        onDismiss = { zonesOpen = false },
        yourZone = state.yourZone,
        showBorders = state.showBorders,
        onToggleBorders = onToggleBorders,
        sidePanel = true,
    )
    ClusterSheet(
        visible = cluster != null,
        place = clusterPlace,
        cats = cluster ?: lastCluster,
        signedIn = state.signedIn,
        onOpenCat = {
            cluster = null
            picked = it.toString()
        },
        onDismiss = { cluster = null },
    )
}

// leader lines first, then clusters and pins; south pins drawn last so they sit in front, the picked one over all
@Composable
private fun PinLayer(
    marks: List<PinMark>,
    catsById: Map<Uuid, CatSummary>,
    signedIn: Boolean,
    picked: Uuid?,
    // a lifted zone: pins of cats not usually there fade
    onlyZone: String?,
    projection: MapProjection,
    onPick: (Uuid) -> Unit,
    onOpenCluster: (PinMark.Cluster) -> Unit,
) {
    val colors = CampusTheme.colors
    val moved = marks.filterIsInstance<PinMark.Single>().filter { it.spot != it.trueSpot }

    if (moved.isNotEmpty()) {
        LeaderLines({ moved.map { projection.toScreen(it.spot.toOffset()) to projection.toScreen(it.trueSpot.toOffset()) } })
    }
    marks.sortedWith(compareBy({ (it as? PinMark.Single)?.catId == picked && picked != null }, { it.spot.y })).forEach { mark ->
        val catIds = if (mark is PinMark.Cluster) mark.catIds else listOf((mark as PinMark.Single).catId)
        val faded = onlyZone != null && catIds.none { id -> catsById[id]?.zoneNames.orEmpty().contains(onlyZone) }
        val fade = Modifier.alpha(if (faded) FADED_PIN else 1f)
        when (mark) {
            is PinMark.Cluster -> {
                val label = pluralStringResource(Res.plurals.map_cluster, mark.catIds.size, mark.catIds.size)
                ClusterBadge(
                    mark.catIds.size,
                    Modifier
                        .placeAt({ projection.toScreen(mark.spot.toOffset()) - Offset(0f, PinTapLift.value) })
                        .then(fade)
                        .semantics {
                            contentDescription = label
                            onClick {
                                onOpenCluster(mark)
                                true
                            }
                        },
                )
            }

            is PinMark.Single -> {
                val cat = catsById[mark.catId] ?: return@forEach
                val met = !signedIn || cat.caughtByMe == true
                val label = if (met) cat.displayName else stringResource(Res.string.map_pin_not_met, cat.displayName)
                key(cat.id) {
                    CatPin(
                        cat.displayName,
                        rememberAsyncImagePainter(cat.coverThumbUrl ?: cat.coverUrl),
                        catColorOf(cat.id, colors.catTints),
                        met,
                        Modifier
                            .placeAt({ projection.toScreen(mark.spot.toOffset()) }, anchorY = PinDotFromTop)
                            .then(fade)
                            .semantics {
                                contentDescription = label
                                onClick {
                                    onPick(cat.id)
                                    true
                                }
                            },
                        picked = cat.id == picked,
                    )
                }
            }
        }
    }
}

// the mark whose sticker is nearest the tap, if the tap is on one
private fun nearestMark(
    marks: List<PinMark>,
    screen: Offset,
    projection: MapProjection,
): PinMark? =
    marks
        .map { mark -> mark to projection.toScreen(mark.spot.toOffset()).let { Offset(it.x, it.y - PinTapLift.value) } }
        .map { (mark, centre) -> mark to hypot(centre.x - screen.x, centre.y - screen.y) }
        .filter { it.second <= TAP_RADIUS_DP }
        .minByOrNull { it.second }
        ?.first

private fun Spot.toOffset(): Offset = Offset(x.toFloat(), y.toFloat())
