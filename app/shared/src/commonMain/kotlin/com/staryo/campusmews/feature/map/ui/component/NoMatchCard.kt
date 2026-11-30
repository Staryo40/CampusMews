package com.staryo.campusmews.feature.map.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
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
import com.staryo.campusmews.common.ui.component.ButtonStyle
import com.staryo.campusmews.common.ui.component.CampusButton
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.feature.map.presentation.MapMode
import com.staryo.campusmews.feature.map.presentation.MapUiState
import org.jetbrains.compose.resources.stringResource

private val CardShape = RoundedCornerShape(22.dp)

// the filters leave no pin: say why, and offer the way back
@Composable
fun NoMatchCard(state: MapUiState, onClearFilters: () -> Unit, onShowAll: () -> Unit, modifier: Modifier = Modifier) {
    val colors = CampusTheme.colors
    val place = when (state.ticked.size) {
        0 -> null
        1 -> state.ticked.first()
        else -> stringResource(Res.string.map_ticked_zones)
    }
    val mine = state.signedIn && state.mode == MapMode.Mine
    val line = when {
        place == null && mine -> stringResource(Res.string.map_none_met)
        place == null -> stringResource(Res.string.map_all_met)
        mine -> stringResource(Res.string.map_no_match_mine, place)
        state.notMetOnly -> stringResource(Res.string.map_no_match_not_met, place)
        else -> stringResource(Res.string.map_no_match_all, place)
    }

    Column(
        modifier
            .fillMaxWidth()
            .paperShadow(CardShape)
            .background(colors.card, CardShape)
            .border(1.6.dp, colors.line, CardShape)
            .padding(horizontal = 20.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(Res.string.map_no_match_title), style = CampusTheme.type.subheading, color = colors.ink)
        Text(line, style = CampusTheme.type.bodySmall, color = colors.soft, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
        if (state.filtered) {
            CampusButton(stringResource(Res.string.map_clear_filters), onClearFilters, Modifier.padding(top = 16.dp), style = ButtonStyle.Secondary)
        } else {
            CampusButton(stringResource(Res.string.map_show_all), onShowAll, Modifier.padding(top = 16.dp), style = ButtonStyle.Secondary)
        }
    }
}
