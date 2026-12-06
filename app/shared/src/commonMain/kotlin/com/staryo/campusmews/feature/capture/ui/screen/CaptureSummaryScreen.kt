package com.staryo.campusmews.feature.capture.ui.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.back_your_photos
import campusmews.app.shared.generated.resources.ic_back
import campusmews.app.shared.generated.resources.summary_error_line
import campusmews.app.shared.generated.resources.summary_error_title
import campusmews.app.shared.generated.resources.tab_camera
import campusmews.app.shared.generated.resources.try_again
import com.staryo.campusmews.common.ui.WindowLayout
import com.staryo.campusmews.common.ui.component.BlockedPage
import com.staryo.campusmews.common.ui.component.GraphPaperZone
import com.staryo.campusmews.common.ui.component.InkControl
import com.staryo.campusmews.common.ui.component.PaperBackground
import com.staryo.campusmews.common.ui.component.Polaroid
import com.staryo.campusmews.common.ui.component.Skeleton
import com.staryo.campusmews.common.ui.image.rememberPhoto
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.common.ui.windowLayout
import com.staryo.campusmews.feature.capture.SummaryFrom
import com.staryo.campusmews.feature.capture.presentation.CaptureSummaryUiState
import com.staryo.campusmews.feature.capture.presentation.CaptureSummaryViewModel
import com.staryo.campusmews.feature.capture.presentation.DeletePhotoViewModel
import com.staryo.campusmews.feature.capture.ui.component.DeletePhotoSheet
import com.staryo.campusmews.feature.capture.ui.component.HeroWidth
import com.staryo.campusmews.feature.capture.ui.component.PhotoMenu
import com.staryo.campusmews.feature.capture.ui.component.SummaryCatDetails
import com.staryo.campusmews.feature.capture.ui.component.SummaryDock
import com.staryo.campusmews.feature.capture.ui.component.SummaryHero
import com.staryo.campusmews.feature.capture.ui.component.SummaryMap
import com.staryo.campusmews.feature.capture.ui.component.SummaryWholePhotoLine
import com.staryo.campusmews.model.capture.CaptureSummary
import com.staryo.campusmews.model.capture.CatReveal
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.uuid.Uuid

// how far below its place the hero starts when it arrives from the reveal
private const val HERO_RISE_DP = 140f

@Composable
fun CaptureSummaryScreen(
    captureId: Uuid,
    from: SummaryFrom,
    onBack: () -> Unit,
    onBackToCamera: () -> Unit,
    onOpenCat: (Uuid) -> Unit,
    onOpenCollection: () -> Unit,
    onOpenMap: (Uuid) -> Unit,
    onDeleteFinish: () -> Unit,
    viewModel: CaptureSummaryViewModel = koinViewModel { parametersOf(captureId) },
    deletion: DeletePhotoViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val deleteState by deletion.state.collectAsStateWithLifecycle()
    var confirming by rememberSaveable { mutableStateOf(false) }

    CaptureSummaryContent(
        state = state,
        from = from,
        onSelectWhole = viewModel::selectWholePhoto,
        onSelectCat = { viewModel.selectMain(it.cat.id) },
        onRetry = viewModel::refresh,
        onBack = onBack,
        onBackToCamera = onBackToCamera,
        onOpenCat = onOpenCat,
        onOpenCollection = onOpenCollection,
        onOpenMap = onOpenMap,
        // a recap from your history is always your own photo
        onDelete =
            {
                deletion.ask(captureId)
                confirming = true
            }.takeIf { from == SummaryFrom.History },
    )
    state.summary?.let { summary ->
        DeletePhotoSheet(
            visible = confirming,
            state = deleteState,
            imageUrl = summary.imageUrl,
            placeName = summary.locationName,
            takenAt = summary.takenAt,
            onDelete = { deletion.delete(onDeleteFinish) },
            onDismiss = { confirming = false },
        )
    }
}

@Composable
fun CaptureSummaryContent(
    state: CaptureSummaryUiState,
    from: SummaryFrom,
    modifier: Modifier = Modifier,
    onSelectWhole: () -> Unit = {},
    onSelectCat: (CatReveal) -> Unit = {},
    onRetry: () -> Unit = {},
    onBack: () -> Unit = {},
    onBackToCamera: () -> Unit = {},
    onOpenCat: (Uuid) -> Unit = {},
    onOpenCollection: () -> Unit = {},
    onOpenMap: (Uuid) -> Unit = {},
    onDelete: (() -> Unit)? = null,
) {
    val fresh = from == SummaryFrom.Reveal

    // Back on a fresh summary is Spot another cat
    NavigationBackHandler(rememberNavigationEventState(NavigationEventInfo.None), isBackEnabled = fresh) { onBackToCamera() }
    val summary = state.summary
    when {
        summary != null -> {
            SummaryContent(
                summary = summary,
                main = state.main,
                wholePhoto = state.wholePhoto,
                from = from,
                onSelectWhole = onSelectWhole,
                onSelectCat = onSelectCat,
                onBack = onBack,
                onBackToCamera = onBackToCamera,
                onOpenCat = onOpenCat,
                onOpenCollection = onOpenCollection,
                onOpenMap = onOpenMap,
                onDelete = onDelete,
                modifier = modifier,
            )
        }

        state.failure != null -> {
            BlockedPage(
                modifier = modifier,
                title = stringResource(Res.string.summary_error_title),
                line = stringResource(Res.string.summary_error_line),
                action = stringResource(Res.string.try_again),
                onAction = onRetry,
            ) {
                Polaroid(null, Modifier.width(190.dp).tilt(-3f), caption = "…")
            }
        }

        else -> {
            SummaryLoading(modifier)
        }
    }
}

@Composable
private fun SummaryContent(
    summary: CaptureSummary,
    main: CatReveal?,
    wholePhoto: Boolean,
    from: SummaryFrom,
    onSelectWhole: () -> Unit,
    onSelectCat: (CatReveal) -> Unit,
    onBack: () -> Unit,
    onBackToCamera: () -> Unit,
    onOpenCat: (Uuid) -> Unit,
    onOpenCollection: () -> Unit,
    onOpenMap: (Uuid) -> Unit,
    onDelete: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val photo = rememberPhoto(summary.imageUrl)
    val selected = if (wholePhoto) null else main
    val dockCat = main ?: summary.main
    val layout = windowLayout()
    val rising = from == SummaryFrom.Reveal && !CampusTheme.reducedMotion
    val slides = rising && layout == WindowLayout.Phone
    val lift = remember { Animatable(if (slides) HERO_RISE_DP else 0f) }
    val rest = remember { Animatable(if (rising) 0f else 1f) }

    LaunchedEffect(Unit) {
        if (slides) lift.animateTo(0f, tween(520, easing = FastOutSlowInEasing))
        rest.animateTo(1f, tween(300))
    }
    val hero: @Composable (Boolean) -> Unit = { paper ->
        SummaryHero(
            summary,
            photo,
            selected,
            onSelectWhole,
            onSelectCat,
            heroLift = lift.value.dp,
            topInset = if (from == SummaryFrom.Reveal) 0.dp else 44.dp,
            modifier = Modifier.statusBarsPadding().alpha(if (rising && !slides) rest.value else 1f),
            paper = paper,
            // a phone on its side has room for a smaller polaroid only
            width = if (layout == WindowLayout.Landscape) 150.dp else HeroWidth,
        )
    }
    val details: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier.alpha(rest.value)) {
            if (selected == null) {
                SummaryWholePhotoLine(1 + summary.others.size)
            } else {
                SummaryCatDetails(summary, selected, onOpenMap = { onOpenMap(selected.cat.id) })
                if (layout ==
                    WindowLayout.Wide
                ) {
                    SummaryMap(summary, selected, { onOpenMap(selected.cat.id) }, Modifier.padding(top = 26.dp))
                }
            }
        }
    }
    val dock: @Composable (Modifier, Boolean) -> Unit = { modifier, inline ->
        SummaryDock(
            fresh = from == SummaryFrom.Reveal,
            onSpotAnother = onBackToCamera,
            onOpenCat = { onOpenCat(dockCat.cat.id) },
            onOpenCollection = onOpenCollection,
            modifier = modifier.alpha(rest.value),
            inline = inline,
        )
    }

    PaperBackground(modifier.fillMaxSize()) {
        if (layout == WindowLayout.Phone) {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f)) {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        hero(true)
                        details(Modifier.padding(top = 18.dp, bottom = 24.dp))
                    }
                    SummaryTopControls(from, onBack, onDelete)
                }
                dock(Modifier, false)
            }
        } else {
            // two halves: the hero and switcher on graph paper, then the words, map and buttons, each scrolling on its own
            Row(Modifier.fillMaxSize()) {
                GraphPaperZone(Modifier.weight(1f).fillMaxHeight()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Box(Modifier.verticalScroll(rememberScrollState())) { hero(false) }
                    }
                }
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.CenterStart) {
                    Column(Modifier.widthIn(max = 560.dp).verticalScroll(rememberScrollState()).padding(vertical = 24.dp)) {
                        details(Modifier)
                        dock(Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp), true)
                    }
                }
            }
            SummaryTopControls(from, onBack, onDelete)
        }
    }
}

// Back (unless it's fresh from the reveal) and the photo's menu, over the top corners
@Composable
private fun BoxScope.SummaryTopControls(
    from: SummaryFrom,
    onBack: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    if (from != SummaryFrom.Reveal) {
        InkControl(
            onClick = onBack,
            text = stringResource(if (from == SummaryFrom.Camera) Res.string.tab_camera else Res.string.back_your_photos),
            icon = painterResource(Res.drawable.ic_back),
            modifier = Modifier.statusBarsPadding().padding(start = 14.dp, top = 10.dp),
        )
    }
    onDelete?.let { PhotoMenu(it, Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(end = 14.dp, top = 10.dp)) }
}

// the page's shapes while the capture loads; nothing shows for the first second
@Composable
private fun SummaryLoading(modifier: Modifier = Modifier) {
    val layout = windowLayout()

    PaperBackground(modifier.fillMaxSize()) {
        if (layout == WindowLayout.Phone) {
            Column(Modifier.fillMaxWidth().statusBarsPadding().padding(top = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Skeleton(Modifier.size(300.dp, 390.dp))
                Spacer(Modifier.height(24.dp))
                Skeleton(Modifier.padding(horizontal = 20.dp).fillMaxWidth().height(140.dp))
            }
        } else {
            val heroWidth = if (layout == WindowLayout.Landscape) 150.dp else HeroWidth
            Row(Modifier.fillMaxSize()) {
                GraphPaperZone(Modifier.weight(1f).fillMaxHeight()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Skeleton(Modifier.size(heroWidth, heroWidth * 1.3f))
                    }
                }
                Box(Modifier.weight(1f).fillMaxHeight().padding(horizontal = 20.dp), contentAlignment = Alignment.CenterStart) {
                    Column(Modifier.widthIn(max = 560.dp)) {
                        Skeleton(Modifier.size(220.dp, 40.dp), shape = CampusTheme.shapes.control)
                        Spacer(Modifier.height(16.dp))
                        Skeleton(Modifier.fillMaxWidth().height(140.dp))
                    }
                }
            }
        }
    }
}
