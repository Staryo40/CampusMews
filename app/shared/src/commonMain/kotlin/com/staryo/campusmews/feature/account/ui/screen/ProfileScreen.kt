package com.staryo.campusmews.feature.account.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.account
import campusmews.app.shared.generated.resources.history_cat
import campusmews.app.shared.generated.resources.history_empty_line
import campusmews.app.shared.generated.resources.history_empty_title
import campusmews.app.shared.generated.resources.history_end
import campusmews.app.shared.generated.resources.history_title
import campusmews.app.shared.generated.resources.history_title_of
import campusmews.app.shared.generated.resources.ic_person
import campusmews.app.shared.generated.resources.open_the_camera
import campusmews.app.shared.generated.resources.profile_error
import campusmews.app.shared.generated.resources.try_again
import coil3.compose.LocalPlatformContext
import com.staryo.campusmews.common.image.rememberPicturePicker
import com.staryo.campusmews.common.image.shrinkPicture
import com.staryo.campusmews.common.ui.WideContentWidth
import com.staryo.campusmews.common.ui.component.ButtonStyle
import com.staryo.campusmews.common.ui.component.CampusButton
import com.staryo.campusmews.common.ui.component.GraphPaperZone
import com.staryo.campusmews.common.ui.component.InkControl
import com.staryo.campusmews.common.ui.component.InlineNote
import com.staryo.campusmews.common.ui.component.PaperBackground
import com.staryo.campusmews.common.ui.component.Skeleton
import com.staryo.campusmews.common.ui.isWide
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.feature.account.presentation.HistoryHeader
import com.staryo.campusmews.feature.account.presentation.ProfileUiState
import com.staryo.campusmews.feature.account.presentation.ProfileViewModel
import com.staryo.campusmews.feature.account.presentation.historySectionsOf
import com.staryo.campusmews.feature.account.ui.component.AccountSheet
import com.staryo.campusmews.feature.account.ui.component.CatFilterChip
import com.staryo.campusmews.feature.account.ui.component.DeleteAccountSheet
import com.staryo.campusmews.feature.account.ui.component.EditSheet
import com.staryo.campusmews.feature.account.ui.component.HistoryHeading
import com.staryo.campusmews.feature.account.ui.component.HistoryRow
import com.staryo.campusmews.feature.account.ui.component.OwnerCard
import com.staryo.campusmews.feature.account.ui.component.PhotosOfSheet
import com.staryo.campusmews.feature.account.ui.component.StatsNote
import com.staryo.campusmews.feature.account.ui.component.WalkedLine
import com.staryo.campusmews.feature.account.ui.component.WalkedZonesSheet
import com.staryo.campusmews.feature.capture.canCapture
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.model.player.PlayerStats
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val NoteShape = RoundedCornerShape(16.dp)
private val RowPadding = Modifier.padding(horizontal = 20.dp)
private val WideTopHeight = 250.dp

@Composable
fun ProfileScreen(
    onOpenCapture: (Uuid) -> Unit,
    onOpenCamera: () -> Unit,
    onOpenZone: (String) -> Unit,
    onLeft: (deleted: Boolean) -> Unit,
    viewModel: ProfileViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val scope = rememberCoroutineScope()
    val context = LocalPlatformContext.current
    var sheet by rememberSaveable { mutableStateOf<ProfileSheet?>(null) }
    val close = { sheet = null }
    val pickPicture = rememberPicturePicker { bytes -> scope.launch { viewModel.setAvatar(shrinkPicture(bytes, context)) } }
    val open = { next: ProfileSheet ->
        viewModel.clearNotices()
        sheet = next
    }

    LaunchedEffect(viewModel) { viewModel.onShown() }

    ProfileContent(
        state = state,
        onOpenCapture = onOpenCapture,
        onOpenCamera = onOpenCamera,
        onShowPhotosOf = viewModel::showPhotosOf,
        onOpenAccount = { open(ProfileSheet.Account) },
        onEdit = { open(ProfileSheet.Edit) },
        onOpenZones = {
            viewModel.loadZones()
            open(ProfileSheet.Zones)
        },
        onRetry = viewModel::refresh,
    )
    WalkedZonesSheet(
        visible = sheet == ProfileSheet.Zones,
        walked = state.stats?.zones.orEmpty(),
        zones = state.zones,
        onOpenZone = {
            close()
            onOpenZone(it)
        },
        onDismiss = close,
    )
    AccountSheet(
        visible = sheet == ProfileSheet.Account,
        state = state,
        onSignOut = { viewModel.signOut { onLeft(false) } },
        onDelete = { open(ProfileSheet.Delete) },
        onDismiss = close,
    )
    EditSheet(
        visible = sheet == ProfileSheet.Edit,
        state = state,
        onPickPicture = pickPicture,
        onUseGeneratedPicture = viewModel::clearAvatar,
        onNameChange = viewModel::clearNotices,
        onSave = { viewModel.rename(it, onSaved = close) },
        onDismissNotice = viewModel::clearNotices,
        onDismiss = close,
    )
    DeleteAccountSheet(
        visible = sheet == ProfileSheet.Delete,
        state = state,
        onDelete = { withPhotos -> viewModel.deleteAccount(withPhotos) { onLeft(true) } },
        onDismiss = close,
    )
}

private enum class ProfileSheet { Account, Edit, Delete, Zones }

@Composable
fun ProfileContent(
    state: ProfileUiState,
    modifier: Modifier = Modifier,
    now: Instant = Clock.System.now(),
    onOpenCapture: (Uuid) -> Unit = {},
    onOpenCamera: () -> Unit = {},
    onShowPhotosOf: (Uuid?) -> Unit = {},
    onOpenAccount: () -> Unit = {},
    onEdit: () -> Unit = {},
    onOpenZones: () -> Unit = {},
    onRetry: () -> Unit = {},
) {
    val player = state.player ?: return
    val stats = state.stats
    val history = state.history
    val sections = historySectionsOf(state.shown, now)
    var pickingCat by remember { mutableStateOf(false) }

    val historyItems: LazyListScope.() -> Unit = {
        when {
            history?.isEmpty() == true -> {
                item { EmptyNote(onOpenCamera, RowPadding.padding(top = 18.dp)) }
            }

            history == null || stats == null -> {
                item {
                    if (state.loadFailure !=
                        null
                    ) {
                        LoadFailed(onRetry, RowPadding.padding(top = 26.dp))
                    } else {
                        Loading(RowPadding.padding(top = 26.dp))
                    }
                }
            }

            else -> {
                item { HistoryTitle(state, { pickingCat = true }, { onShowPhotosOf(null) }, RowPadding.padding(top = 10.dp)) }
                sections.forEach { section ->
                    item { HistoryHeading(section.header, Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 4.dp)) }
                    itemsIndexed(section.entries, key = { _, entry -> entry.captureId.toString() }) { index, entry ->
                        HistoryRow(
                            entry,
                            today = section.header == HistoryHeader.Today,
                            first = index == 0,
                            last = index == section.entries.lastIndex,
                            onClick = { onOpenCapture(entry.captureId) },
                            modifier = RowPadding,
                        )
                    }
                }
                item {
                    Text(
                        stringResource(Res.string.history_end),
                        style = CampusTheme.type.hand,
                        color = CampusTheme.colors.soft,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
                    )
                }
            }
        }
        item { Spacer(Modifier.height(32.dp)) }
    }
    val statsBlock: @Composable () -> Unit = {
        if (!history.isNullOrEmpty() && stats != null) {
            Column(RowPadding) {
                StatsNote(stats, Modifier.padding(top = 2.dp))
                if (stats.zones.isNotEmpty()) WalkedLine(stats.zones.size, onOpenZones, Modifier.padding(start = 4.dp, top = 2.dp))
            }
        }
    }

    PaperBackground(modifier.fillMaxSize()) {
        if (isWide()) {
            // the card and stats stay put on the left; only the history scrolls
            GraphPaperZone(Modifier.fillMaxWidth().height(WideTopHeight), bottomEdge = true)
            AccountControl(onOpenAccount, Modifier.align(Alignment.TopEnd).padding(top = 16.dp, end = 24.dp))
            Row(
                Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = WideContentWidth)
                    .fillMaxSize()
                    .padding(top = 40.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Column(Modifier.weight(0.85f).verticalScroll(rememberScrollState())) {
                    OwnerCard(player, stats?.exploringSince, onEdit, RowPadding.padding(top = 10.dp, bottom = 26.dp))
                    statsBlock()
                }
                LazyColumn(Modifier.weight(1f).fillMaxHeight().padding(top = 56.dp), content = historyItems)
            }
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                item { Top(player, stats, onOpenAccount, onEdit) }
                item { statsBlock() }
                historyItems()
            }
        }
    }
    PhotosOfSheet(
        visible = pickingCat,
        cats = state.photoCats,
        onPick = {
            onShowPhotosOf(it)
            pickingCat = false
        },
        onDismiss = { pickingCat = false },
    )
}

// the graph paper behind Account and the owner card
@Composable
private fun Top(
    player: Player,
    stats: PlayerStats?,
    onOpenAccount: () -> Unit,
    onEdit: () -> Unit,
) {
    Box(Modifier.fillMaxWidth()) {
        GraphPaperZone(Modifier.matchParentSize(), bottomEdge = true)
        Column(Modifier.fillMaxWidth().statusBarsPadding()) {
            AccountControl(onOpenAccount, Modifier.align(Alignment.End).padding(top = 6.dp, end = 16.dp))
            OwnerCard(player, stats?.exploringSince, onEdit, RowPadding.padding(top = 10.dp, bottom = 26.dp))
        }
    }
}

@Composable
private fun AccountControl(
    onOpenAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    InkControl(onOpenAccount, modifier, text = stringResource(Res.string.account), icon = painterResource(Res.drawable.ic_person))
}

@Composable
private fun HistoryTitle(
    state: ProfileUiState,
    onPickCat: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cat = state.filterCat

    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            if (cat == null) stringResource(Res.string.history_title) else stringResource(Res.string.history_title_of, cat.displayName),
            style = CampusTheme.type.subheading,
            color = CampusTheme.colors.ink,
            modifier = Modifier.weight(1f),
        )
        when {
            cat != null -> CatFilterChip(cat, onClear)
            state.photoCats.isNotEmpty() -> InkControl(onPickCat, text = stringResource(Res.string.history_cat))
        }
    }
}

@Composable
private fun EmptyNote(
    onOpenCamera: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors

    Column(
        modifier.fillMaxWidth().background(colors.sunNote.copy(alpha = 0.7f), NoteShape).padding(horizontal = 16.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(Res.string.history_empty_title),
            style = CampusTheme.type.heading.copy(fontSize = 20.sp),
            color = colors.ink,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(Res.string.history_empty_line),
            style = CampusTheme.type.bodySmall,
            color = colors.soft,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp),
        )
        if (canCapture) {
            CampusButton(
                stringResource(Res.string.open_the_camera),
                onOpenCamera,
                Modifier.padding(top = 14.dp),
                style = ButtonStyle.Apricot,
            )
        }
    }
}

@Composable
private fun Loading(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Skeleton(Modifier.fillMaxWidth().height(200.dp), shape = CampusTheme.shapes.control)
        Skeleton(Modifier.fillMaxWidth().height(66.dp), shape = CampusTheme.shapes.control)
        Skeleton(Modifier.fillMaxWidth().height(66.dp), shape = CampusTheme.shapes.control)
    }
}

@Composable
private fun LoadFailed(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    InlineNote(
        AnnotatedString(stringResource(Res.string.profile_error)),
        modifier.fillMaxWidth(),
        action = stringResource(Res.string.try_again),
        onAction = onRetry,
    )
}
