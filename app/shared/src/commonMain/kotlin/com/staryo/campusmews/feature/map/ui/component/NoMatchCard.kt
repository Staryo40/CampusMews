package com.staryo.campusmews.feature.map.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.map_all_met
import campusmews.app.shared.generated.resources.map_clear_filters
import campusmews.app.shared.generated.resources.map_no_match_all
import campusmews.app.shared.generated.resources.map_no_match_mine
import campusmews.app.shared.generated.resources.map_no_match_not_met
import campusmews.app.shared.generated.resources.map_no_match_title
import campusmews.app.shared.generated.resources.map_none_met
import campusmews.app.shared.generated.resources.map_show_all
import campusmews.app.shared.generated.resources.map_ticked_zones
import com.staryo.campusmews.feature.map.presentation.MapMode
import com.staryo.campusmews.feature.map.presentation.MapUiState
import org.jetbrains.compose.resources.stringResource

// the filters leave no pin: say why, and offer the way back
@Composable
fun NoMatchCard(
    state: MapUiState,
    onClearFilters: () -> Unit,
    onShowAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val place =
        when (state.ticked.size) {
            0 -> null
            1 -> state.ticked.first()
            else -> stringResource(Res.string.map_ticked_zones)
        }
    val mine = state.signedIn && state.mode == MapMode.Mine
    val line =
        when {
            place == null && mine -> stringResource(Res.string.map_none_met)
            place == null -> stringResource(Res.string.map_all_met)
            mine -> stringResource(Res.string.map_no_match_mine, place)
            state.notMetOnly -> stringResource(Res.string.map_no_match_not_met, place)
            else -> stringResource(Res.string.map_no_match_all, place)
        }

    MapNote(
        title = stringResource(Res.string.map_no_match_title),
        line = line,
        action = stringResource(if (state.filtered) Res.string.map_clear_filters else Res.string.map_show_all),
        onAction = if (state.filtered) onClearFilters else onShowAll,
        modifier = modifier,
    )
}
