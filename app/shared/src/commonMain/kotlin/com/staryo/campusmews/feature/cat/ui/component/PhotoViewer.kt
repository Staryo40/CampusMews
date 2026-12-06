package com.staryo.campusmews.feature.cat.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.close
import campusmews.app.shared.generated.resources.ic_back
import campusmews.app.shared.generated.resources.ic_close
import campusmews.app.shared.generated.resources.ic_forward
import campusmews.app.shared.generated.resources.ic_pin
import campusmews.app.shared.generated.resources.photo_by
import campusmews.app.shared.generated.resources.photo_by_you
import campusmews.app.shared.generated.resources.photo_next
import campusmews.app.shared.generated.resources.photo_position
import campusmews.app.shared.generated.resources.photo_previous
import campusmews.app.shared.generated.resources.when_date
import campusmews.app.shared.generated.resources.zone_link
import coil3.compose.AsyncImage
import coil3.compose.rememberAsyncImagePainter
import com.staryo.campusmews.common.ui.component.Avatar
import com.staryo.campusmews.common.ui.component.InkControl
import com.staryo.campusmews.common.ui.isWide
import com.staryo.campusmews.common.ui.text.dayMonthOf
import com.staryo.campusmews.common.ui.text.hourMinuteOf
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.feature.capture.presentation.DeletePhotoViewModel
import com.staryo.campusmews.feature.capture.ui.component.DeletePhotoSheet
import com.staryo.campusmews.feature.capture.ui.component.PhotoMenu
import com.staryo.campusmews.model.cat.CatPhoto
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

// the page dots show at most this many, centred on the photo you're on
private const val DOTS = 7

// a cat's photos full size, dark, over its page: swipe between them; ✕ or Back returns to the page where you were
@Composable
fun PhotoViewer(
    photos: List<CatPhoto>,
    startIndex: Int,
    onClose: () -> Unit,
    onOpenZone: (CatPhoto) -> Unit,
    onDeleteFinish: () -> Unit,
    deletion: DeletePhotoViewModel = koinViewModel(),
) {
    val colors = CampusTheme.colors
    val pager = rememberPagerState(startIndex) { photos.size }
    val photo = photos[pager.currentPage]
    val deleteState by deletion.state.collectAsStateWithLifecycle()
    val own = deleteState.me != null && photo.takenBy?.id == deleteState.me
    var confirming by rememberSaveable { mutableStateOf(false) }
    val wide = isWide()
    val scope = rememberCoroutineScope()
    val goTo = { page: Int ->
        scope.launch { pager.animateScrollToPage(page) }
        Unit
    }

    NavigationBackHandler(rememberNavigationEventState(NavigationEventInfo.None)) { onClose() }
    Popup(onDismissRequest = onClose, properties = PopupProperties(focusable = true)) {
        // the photo keeps its own band between the top row and the bottom row, so nothing floats over it
        Column(Modifier.fillMaxSize().background(colors.cameraDark)) {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(start = 16.dp, end = 18.dp, top = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                InkControl(onClose, icon = painterResource(Res.drawable.ic_close), contentDescription = stringResource(Res.string.close))
                Text(
                    stringResource(Res.string.photo_position, pager.currentPage + 1, photos.size),
                    style = CampusTheme.type.label.copy(fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold),
                    color = colors.line,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f),
                )
                if (own) {
                    PhotoMenu(
                        onDelete = {
                            deletion.ask(photo.captureId)
                            confirming = true
                        },
                        modifier = Modifier.padding(start = 10.dp),
                        dark = true,
                    )
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth().padding(vertical = 16.dp)) {
                HorizontalPager(pager, Modifier.fillMaxSize()) { page ->
                    AsyncImage(
                        photos[page].imageUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                if (wide && pager.currentPage > 0) {
                    InkControl(
                        { goTo(pager.currentPage - 1) },
                        Modifier.align(Alignment.CenterStart).padding(start = 16.dp),
                        icon = painterResource(Res.drawable.ic_back),
                        contentDescription = stringResource(Res.string.photo_previous),
                    )
                }
                if (wide && pager.currentPage < photos.lastIndex) {
                    InkControl(
                        { goTo(pager.currentPage + 1) },
                        Modifier.align(Alignment.CenterEnd).padding(end = 16.dp),
                        icon = painterResource(Res.drawable.ic_forward),
                        contentDescription = stringResource(Res.string.photo_next),
                    )
                }
            }
            Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 32.dp)) {
                PhotoFacts(photo, own, onOpenZone)
                PageDots(photos.size, pager.currentPage, Modifier.align(Alignment.CenterHorizontally).padding(top = 22.dp))
            }
        }
    }
    // over the viewer, so it comes after it
    DeletePhotoSheet(
        visible = confirming,
        state = deleteState,
        imageUrl = photo.imageUrl,
        placeName = photo.locationName,
        takenAt = photo.takenAt,
        onDelete = { deletion.delete(onDeleteFinish) },
        onDismiss = { confirming = false },
    )
}

// one row: the zone as an ink control (→ the map) on the left; when and who on the right
@Composable
private fun PhotoFacts(
    photo: CatPhoto,
    own: Boolean,
    onOpenZone: (CatPhoto) -> Unit,
) {
    val colors = CampusTheme.colors
    val taker = photo.takenBy

    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        InkControl(
            { onOpenZone(photo) },
            text = stringResource(Res.string.zone_link, photo.locationName),
            icon = painterResource(Res.drawable.ic_pin),
            iconTint = colors.blue,
        )
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
            Text(
                stringResource(Res.string.when_date, dayMonthOf(photo.takenAt), hourMinuteOf(photo.takenAt)),
                style = CampusTheme.type.bodyStrong.copy(fontSize = 13.5.sp),
                color = colors.card,
            )
            taker?.let {
                Text(
                    if (own) stringResource(Res.string.photo_by_you) else stringResource(Res.string.photo_by, it.username),
                    style = CampusTheme.type.bodySmall.copy(fontSize = 12.5.sp),
                    color = colors.line,
                )
            }
        }
        taker?.let { Avatar(it.avatarUrl?.let { url -> rememberAsyncImagePainter(url) }, it.id, size = 30.dp) }
    }
}

@Composable
private fun PageDots(
    count: Int,
    current: Int,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val first = (current - DOTS / 2).coerceIn(0, (count - DOTS).coerceAtLeast(0))

    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        (first until minOf(count, first + DOTS)).forEach { index ->
            val on = index == current
            Box(
                Modifier
                    .size(if (on) 16.dp else 6.dp, 6.dp)
                    .background(if (on) colors.card else colors.faint, if (on) RoundedCornerShape(3.dp) else CircleShape),
            )
        }
    }
}
