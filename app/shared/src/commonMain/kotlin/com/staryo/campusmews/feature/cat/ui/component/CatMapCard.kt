package com.staryo.campusmews.feature.cat.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.cat_where_been
import campusmews.app.shared.generated.resources.show_sightings
import com.staryo.campusmews.common.ui.component.AreaMap
import com.staryo.campusmews.common.ui.component.CampusButton
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.model.cat.CatDetail
import org.jetbrains.compose.resources.stringResource

// where the cat's been: a paper map with a dot per photo; the map or Show sightings opens the one-cat map
@Composable
fun CatMapCard(
    detail: CatDetail,
    onOpenMap: () -> Unit,
    modifier: Modifier = Modifier,
    mapHeight: Dp = 170.dp,
) {
    val shape = CampusTheme.shapes.card

    Column(modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        Text(
            stringResource(Res.string.cat_where_been, detail.cat.displayName),
            style = CampusTheme.type.subheading,
            color = CampusTheme.colors.ink,
        )
        Box(
            Modifier
                .padding(top = 12.dp)
                .fillMaxWidth()
                .height(mapHeight)
                .paperShadow(shape)
                .clip(shape)
                .clickable(role = Role.Button, onClick = onOpenMap),
        ) {
            AreaMap(detail.photos.map { it.location }.distinct(), Modifier.fillMaxSize())
            CampusButton(stringResource(Res.string.show_sightings), onOpenMap, Modifier.align(Alignment.BottomEnd).padding(10.dp))
        }
    }
}
