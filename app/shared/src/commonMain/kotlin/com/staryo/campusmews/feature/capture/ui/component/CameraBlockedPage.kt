package com.staryo.campusmews.feature.capture.ui.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.blocked_away_line
import campusmews.app.shared.generated.resources.blocked_away_title
import campusmews.app.shared.generated.resources.blocked_far_line
import campusmews.app.shared.generated.resources.blocked_far_title
import campusmews.app.shared.generated.resources.blocked_near_line
import campusmews.app.shared.generated.resources.blocked_near_title
import campusmews.app.shared.generated.resources.browse_the_cats
import campusmews.app.shared.generated.resources.camera_opens_by_itself
import campusmews.app.shared.generated.resources.camera_permission_line
import campusmews.app.shared.generated.resources.camera_permission_title
import campusmews.app.shared.generated.resources.draw_camera_off
import campusmews.app.shared.generated.resources.finding_location_line
import campusmews.app.shared.generated.resources.finding_location_title
import campusmews.app.shared.generated.resources.ic_journal
import campusmews.app.shared.generated.resources.ic_locate
import campusmews.app.shared.generated.resources.ic_map
import campusmews.app.shared.generated.resources.no_camera_line
import campusmews.app.shared.generated.resources.no_camera_title
import campusmews.app.shared.generated.resources.no_location_line
import campusmews.app.shared.generated.resources.no_location_title
import campusmews.app.shared.generated.resources.open_settings
import campusmews.app.shared.generated.resources.open_the_map
import campusmews.app.shared.generated.resources.turn_on_location
import com.staryo.campusmews.common.ui.component.BlockedDrawing
import com.staryo.campusmews.common.ui.component.BlockedPage
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.feature.capture.presentation.ShutterBlock
import com.staryo.campusmews.rule.geo.OutsideTier
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// the camera can't open yet: no location, still finding it, or outside the campus; it switches to the camera by itself when that clears
@Composable
fun CameraBlockedPage(
    block: ShutterBlock,
    onOpenMap: () -> Unit,
    onBrowseCats: () -> Unit,
    onTurnOnLocation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (block) {
        ShutterBlock.NoLocation -> {
            BlockedPage(
                title = stringResource(Res.string.no_location_title),
                line = stringResource(Res.string.no_location_line),
                modifier = modifier,
                action = stringResource(Res.string.turn_on_location),
                onAction = onTurnOnLocation,
                actionIcon = painterResource(Res.drawable.ic_locate),
            ) {
                InsideSlice(finding = false)
            }
        }

        ShutterBlock.FindingLocation -> {
            BlockedPage(
                title = stringResource(Res.string.finding_location_title),
                line = stringResource(Res.string.finding_location_line),
                modifier = modifier,
                extra = {
                    Text(
                        stringResource(Res.string.camera_opens_by_itself),
                        style = CampusTheme.type.hand,
                        color = CampusTheme.colors.soft,
                        modifier = Modifier.padding(top = 14.dp),
                    )
                },
            ) {
                InsideSlice(finding = true)
            }
        }

        is ShutterBlock.OutsideCampus -> {
            OutsidePage(block, onOpenMap, onBrowseCats, modifier)
        }

        // shown on the camera itself
        ShutterBlock.FuzzyLocation -> {
            Unit
        }
    }
}

@Composable
private fun OutsidePage(
    block: ShutterBlock.OutsideCampus,
    onOpenMap: () -> Unit,
    onBrowseCats: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (val tier = block.tier) {
        is OutsideTier.Near -> {
            BlockedPage(
                title = AnnotatedString(stringResource(Res.string.blocked_near_title, roundedMetres(tier.distanceM))),
                line = withBold(stringResource(Res.string.blocked_near_line, tier.entrance.name), tier.entrance.name),
                modifier = modifier,
                action = stringResource(Res.string.open_the_map),
                onAction = onOpenMap,
                actionIcon = painterResource(Res.drawable.ic_map),
            ) {
                NearSlice(block.you, tier.entrance, tier.distanceM)
            }
        }

        is OutsideTier.Far -> {
            BlockedPage(
                title = stringResource(Res.string.blocked_far_title),
                line = stringResource(Res.string.blocked_far_line),
                modifier = modifier,
                action = stringResource(Res.string.open_the_map),
                onAction = onOpenMap,
                actionIcon = painterResource(Res.drawable.ic_map),
            ) {
                TownSlice(tier.bearingDegrees)
            }
        }

        OutsideTier.Away -> {
            BlockedPage(
                title = stringResource(Res.string.blocked_away_title),
                line = stringResource(Res.string.blocked_away_line),
                modifier = modifier,
                action = stringResource(Res.string.browse_the_cats),
                onAction = onBrowseCats,
                actionIcon = painterResource(Res.drawable.ic_journal),
            ) {
                TownSlice(bearingDegrees = null)
            }
        }
    }
}

// the entrance's name stands out in ink
@Composable
private fun withBold(
    line: String,
    part: String,
): AnnotatedString {
    val ink = CampusTheme.colors.ink
    val start = line.indexOf(part)

    return buildAnnotatedString {
        if (start < 0) {
            append(line)
        } else {
            append(line.substring(0, start))
            withStyle(SpanStyle(color = ink, fontWeight = FontWeight.Bold)) { append(part) }
            append(line.substring(start + part.length))
        }
    }
}

// Android refused the camera: the fix is in the phone's settings
@Composable
fun CameraPermissionPage(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BlockedPage(
        title = stringResource(Res.string.camera_permission_title),
        line = stringResource(Res.string.camera_permission_line),
        modifier = modifier,
        action = stringResource(Res.string.open_settings),
        onAction = onOpenSettings,
    ) {
        BlockedDrawing(painterResource(Res.drawable.draw_camera_off))
    }
}

@Composable
fun NoCameraPage(modifier: Modifier = Modifier) {
    BlockedPage(
        title = stringResource(Res.string.no_camera_title),
        line = stringResource(Res.string.no_camera_line),
        modifier = modifier,
    ) {
        BlockedDrawing(painterResource(Res.drawable.draw_camera_off))
    }
}
