package com.staryo.campusmews.feature.cat.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.back_to_the_cats
import campusmews.app.shared.generated.resources.blank_gone
import campusmews.app.shared.generated.resources.cat_error_title
import campusmews.app.shared.generated.resources.cat_removed_line
import campusmews.app.shared.generated.resources.cat_removed_title
import campusmews.app.shared.generated.resources.ic_back
import campusmews.app.shared.generated.resources.summary_error_line
import campusmews.app.shared.generated.resources.summary_photo
import campusmews.app.shared.generated.resources.tab_collection
import campusmews.app.shared.generated.resources.tab_map
import campusmews.app.shared.generated.resources.try_again
import com.staryo.campusmews.common.network.Failure
import com.staryo.campusmews.common.ui.WideContentWidth
import com.staryo.campusmews.common.ui.component.BlockedPage
import com.staryo.campusmews.common.ui.component.GraphPaperZone
import com.staryo.campusmews.common.ui.component.InkControl
import com.staryo.campusmews.common.ui.component.PaperBackground
import com.staryo.campusmews.common.ui.component.Polaroid
import com.staryo.campusmews.common.ui.component.Skeleton
import com.staryo.campusmews.common.ui.isWide
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.feature.cat.CatFrom
import com.staryo.campusmews.feature.cat.presentation.CatUiState
import com.staryo.campusmews.feature.cat.presentation.CatViewModel
import com.staryo.campusmews.feature.cat.ui.component.CatHero
import com.staryo.campusmews.feature.cat.ui.component.CatMapCard
import com.staryo.campusmews.feature.cat.ui.component.CatNote
import com.staryo.campusmews.feature.cat.ui.component.GALLERY_ACROSS
import com.staryo.campusmews.feature.cat.ui.component.GALLERY_ACROSS_WIDE
import com.staryo.campusmews.feature.cat.ui.component.GALLERY_FIRST_ROWS
import com.staryo.campusmews.feature.cat.ui.component.GalleryHeading
import com.staryo.campusmews.feature.cat.ui.component.GalleryRow
import com.staryo.campusmews.feature.cat.ui.component.GalleryToggle
import com.staryo.campusmews.feature.cat.ui.component.PhotoViewer
import com.staryo.campusmews.model.cat.CatDetail
import com.staryo.campusmews.protocol.error.ErrorCode
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.uuid.Uuid

// the graph paper runs behind Back and the top of the hero
private val HeroZoneHeight = 300.dp

@Composable
fun CatScreen(
    id: Uuid,
    from: CatFrom,
    onBack: () -> Unit,
    onOpenMap: (photoId: Uuid?) -> Unit,
    onPhotoDeleteFinish: () -> Unit,
    viewModel: CatViewModel = koinViewModel { parametersOf(id) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    CatContent(state, from, onBack = onBack, onOpenMap = onOpenMap, onRetry = viewModel::refresh, onPhotoDeleteFinish = onPhotoDeleteFinish)
}

@Composable
fun CatContent(
    state: CatUiState,
    from: CatFrom,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onOpenMap: (photoId: Uuid?) -> Unit = {},
    onRetry: () -> Unit = {},
    onPhotoDeleteFinish: () -> Unit = {},
) {
    val detail = state.detail
    val failure = state.failure

    Box(modifier.fillMaxSize()) {
        when {
            detail != null -> {
                CatPage(detail, onOpenMap, onPhotoDeleteFinish)
            }

            failure is Failure.Rejected && failure.code == ErrorCode.NOT_FOUND -> {
                BlockedPage(
                    title = stringResource(Res.string.cat_removed_title),
                    line = stringResource(Res.string.cat_removed_line),
                    action = stringResource(Res.string.back_to_the_cats),
                    onAction = onBack,
                ) {
                    Polaroid(null, Modifier.width(190.dp).tilt(-3f), caption = stringResource(Res.string.blank_gone))
                }
            }

            failure != null -> {
                BlockedPage(
                    title = stringResource(Res.string.cat_error_title),
                    line = stringResource(Res.string.summary_error_line),
                    action = stringResource(Res.string.try_again),
                    onAction = onRetry,
                ) {
                    Polaroid(null, Modifier.width(190.dp).tilt(-3f), caption = "…")
                }
            }

            else -> {
                CatLoading()
            }
        }
        InkControl(
            onBack,
            Modifier.statusBarsPadding().padding(start = 14.dp, top = 10.dp),
            text =
                stringResource(
                    when (from) {
                        CatFrom.Collection -> Res.string.tab_collection
                        CatFrom.Photo -> Res.string.summary_photo
                        CatFrom.Map -> Res.string.tab_map
                    },
                ),
            icon = painterResource(Res.drawable.ic_back),
        )
    }
}

@Composable
private fun CatPage(
    detail: CatDetail,
    onOpenMap: (photoId: Uuid?) -> Unit,
    onPhotoDeleteFinish: () -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var viewing by rememberSaveable { mutableStateOf<Int?>(null) }
    val onOpenPhoto = { index: Int -> viewing = index }
    val photos = detail.photos.withIndex().toList()
    val wide = isWide()
    val across = if (wide) GALLERY_ACROSS_WIDE else GALLERY_ACROSS
    val first = across * GALLERY_FIRST_ROWS
    val shown = if (expanded) photos else photos.take(first)

    val gallery: LazyListScope.() -> Unit = {
        items(shown.chunked(across)) { row -> GalleryRow(row, onOpenPhoto, Modifier.padding(bottom = 12.dp), across) }
        if (photos.size > first) {
            item { GalleryToggle(expanded, photos.size, { expanded = !expanded }, Modifier.padding(top = 4.dp)) }
        }
        item { Spacer(Modifier.height(32.dp)) }
    }
    val note: @Composable () -> Unit = {
        CatNote(detail, Modifier.padding(start = 20.dp, end = 20.dp, top = if (detail.cat.confirmed) 0.dp else 18.dp))
    }

    PaperBackground(Modifier.fillMaxSize()) {
        if (wide) {
            // hero, label and note on the left; the map and the gallery scroll on the right
            GraphPaperZone(Modifier.fillMaxWidth().height(HeroZoneHeight + 60.dp), bottomEdge = true)
            Row(
                Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = WideContentWidth)
                    .fillMaxSize()
                    .padding(top = 62.dp),
            ) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    CatHero(detail.cat)
                    note()
                }
                LazyColumn(Modifier.weight(1f).fillMaxHeight()) {
                    item {
                        CatMapCard(detail, { onOpenMap(null) }, mapHeight = 220.dp)
                        GalleryHeading(detail.cat.displayName, detail.photos.size, Modifier.padding(top = 26.dp, bottom = 12.dp))
                    }
                    gallery()
                }
            }
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                item {
                    Box {
                        GraphPaperZone(Modifier.fillMaxWidth().statusBarsPadding().height(HeroZoneHeight), bottomEdge = true)
                        Column(Modifier.statusBarsPadding().padding(top = 62.dp)) {
                            CatHero(detail.cat)
                        }
                    }
                    note()
                    CatMapCard(detail, { onOpenMap(null) }, Modifier.padding(top = 26.dp))
                    GalleryHeading(detail.cat.displayName, detail.photos.size, Modifier.padding(top = 26.dp, bottom = 12.dp))
                }
                gallery()
            }
        }
    }
    viewing?.let { index ->
        PhotoViewer(detail.photos, index, onClose = {
            viewing = null
        }, onOpenZone = { onOpenMap(it.captureId) }, onDeleteFinish = onPhotoDeleteFinish)
    }
}

// the page's shapes while the cat loads
@Composable
private fun CatLoading() {
    PaperBackground(Modifier.fillMaxSize()) {
        Column(Modifier.statusBarsPadding().padding(start = 20.dp, end = 20.dp, top = 62.dp)) {
            Skeleton(Modifier.fillMaxWidth().aspectRatio(4f / 3f))
            Skeleton(Modifier.padding(top = 24.dp).fillMaxWidth().height(130.dp))
        }
    }
}
