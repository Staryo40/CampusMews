package com.staryo.campusmews.common.ui.gallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import com.staryo.campusmews.common.ui.component.Avatar
import com.staryo.campusmews.common.ui.component.ButtonStyle
import com.staryo.campusmews.common.ui.component.CampusButton
import com.staryo.campusmews.common.ui.component.CampusChip
import com.staryo.campusmews.common.ui.component.CampusSheet
import com.staryo.campusmews.common.ui.component.CampusToastHost
import com.staryo.campusmews.common.ui.component.CatSticker
import com.staryo.campusmews.common.ui.component.ChipStyle
import com.staryo.campusmews.common.ui.component.FieldNote
import com.staryo.campusmews.common.ui.component.FieldNoteRow
import com.staryo.campusmews.common.ui.component.GraphPaperZone
import com.staryo.campusmews.common.ui.component.InkControl
import com.staryo.campusmews.common.ui.component.InlineNote
import com.staryo.campusmews.common.ui.component.PaperBackground
import com.staryo.campusmews.common.ui.component.PawTrail
import com.staryo.campusmews.common.ui.component.Polaroid
import com.staryo.campusmews.common.ui.component.Postmark
import com.staryo.campusmews.common.ui.component.SegmentSwitch
import com.staryo.campusmews.common.ui.component.Skeleton
import com.staryo.campusmews.common.ui.component.StickerSize
import com.staryo.campusmews.common.ui.modifier.drawnUnderline
import com.staryo.campusmews.common.ui.theme.CampusTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.decodeToImageBitmap
import kotlin.uuid.Uuid

private val DemoPhotos = listOf("siti", "calico", "new-cat", "look-alike", "family")

// every design-system component in its states, on one scrolling page; desktop only, never shipped
@Composable
fun ComponentGallery(modifier: Modifier = Modifier) {
    var reducedMotion by remember { mutableStateOf(false) }

    CampusTheme(reducedMotion = reducedMotion) {
        val photos = rememberDemoPhotos()
        val toasts = remember { SnackbarHostState() }

        PaperBackground(modifier.fillMaxSize()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(28.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("CampusMews components", style = CampusTheme.type.title, color = CampusTheme.colors.ink)
                    InkControl(
                        onClick = { reducedMotion = !reducedMotion },
                        text = "Reduced motion",
                        active = reducedMotion,
                        activeTint = CampusTheme.colors.sageTint,
                    )
                }
                Surfaces()
                Buttons()
                Controls()
                Stickers(photos)
                Polaroids(photos)
                Notes()
                Loading()
                Overlays(toasts)
            }
            CampusToastHost(toasts, Modifier.align(Alignment.BottomCenter).padding(bottom = 32.dp))
        }
    }
}

@Composable
private fun rememberDemoPhotos(): Map<String, Painter> =
    produceState(emptyMap()) {
        value = DemoPhotos.associateWith { BitmapPainter(Res.readBytes("files/demo/$it.jpg").decodeToImageBitmap()) }
    }.value

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Section(
    title: String,
    content: @Composable FlowRowScope.() -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = CampusTheme.type.heading, color = CampusTheme.colors.ink)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            content = content,
        )
    }
}

@Composable
private fun Labelled(
    label: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = CampusTheme.type.caption, color = CampusTheme.colors.soft)
        content()
    }
}

@Composable
private fun Surfaces() {
    Section("Paper and zones") {
        Labelled("graph paper zone") {
            GraphPaperZone(Modifier.size(240.dp, 140.dp)) { Text("Zones", Modifier.padding(12.dp)) }
        }
        Labelled("with bottom edge") {
            GraphPaperZone(Modifier.size(240.dp, 140.dp), bottomEdge = true)
        }
        Labelled("drawn underline") {
            Text(
                "Your journal",
                style = CampusTheme.type.title,
                color = CampusTheme.colors.ink,
                modifier = Modifier.padding(bottom = 9.dp).drawnUnderline(CampusTheme.colors.terra),
            )
        }
    }
}

@Composable
private fun Buttons() {
    Section("Buttons") {
        ButtonStyle.entries.forEach { style ->
            Labelled(style.name) { CampusButton(style.name, {}, Modifier.width(180.dp), style = style) }
        }
        Labelled("disabled") { CampusButton("Disabled", {}, Modifier.width(180.dp), enabled = false) }
        Labelled("busy") { CampusButton("Saving", {}, Modifier.width(180.dp), busy = true) }
    }
}

@Composable
private fun Controls() {
    var segment by remember { mutableIntStateOf(0) }
    var zoneActive by remember { mutableStateOf(false) }

    Section("Controls") {
        Labelled("ink controls") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                InkControl({}, text = "Back")
                InkControl({ zoneActive = !zoneActive }, text = "Zones", active = zoneActive, activeTint = CampusTheme.colors.blueTint)
                InkControl({}, text = "Edit", enabled = false)
                InkControl({}, text = "Save", busy = true)
            }
        }
        Labelled("segment switch") {
            SegmentSwitch(listOf("Cats", "Photos"), segment, { segment = it }, CampusTheme.colors.sageTint, Modifier.width(260.dp))
        }
        Labelled("chips") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CampusChip("Labtek V", {})
                CampusChip("Siti", {}, style = ChipStyle.Summary)
            }
        }
    }
}

@Composable
private fun Stickers(photos: Map<String, Painter>) {
    val tints = CampusTheme.colors.catTints
    var active by remember { mutableIntStateOf(0) }

    Section("Cats and players") {
        Labelled("met") { CatSticker("Siti", photos["siti"], tints[0], Modifier.width(120.dp)) }
        Labelled("not met") { CatSticker("Calico", photos["calico"], tints[2], Modifier.width(120.dp), met = false) }
        Labelled("small, tap to switch") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("siti" to "Siti", "calico" to "Calico", "new-cat" to "Oyen").forEachIndexed { i, (key, name) ->
                    CatSticker(name, photos[key], tints[i], size = StickerSize.Small, active = i == active, onClick = { active = i })
                }
            }
        }
        Labelled("avatars") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Avatar(photos["look-alike"], Uuid.fromLongs(1L, 1L))
                repeat(3) { Avatar(null, Uuid.fromLongs(it.toLong(), it * 31L)) }
                Avatar(null, Uuid.fromLongs(9L, 9L), size = 36.dp)
            }
        }
    }
}

@Composable
private fun Polaroids(photos: Map<String, Painter>) {
    Section("Polaroids and postmarks") {
        Labelled("plain") { Polaroid(photos["siti"], Modifier.width(180.dp), caption = "Siti", captionEnd = "@aryo") }
        Labelled("wide") { Polaroid(photos["family"], Modifier.width(240.dp), caption = "Family", wide = true) }
        Labelled("milky") { Polaroid(photos["new-cat"], Modifier.width(180.dp), caption = "Who's this?", milky = true) }
        Labelled("developing") { Polaroid(photos["calico"], Modifier.width(180.dp), developing = true, tape = false) }
        Labelled("postmark") { Postmark("LABTEK V", "28 NOV", "2026") }
    }
}

@Composable
private fun Notes() {
    var asked by remember { mutableStateOf(false) }

    Section("Notes") {
        Labelled("field note") {
            FieldNote(
                listOf(
                    FieldNoteRow("first met", "20 Oct 2026"),
                    FieldNoteRow("seen at", "Labtek V"),
                    FieldNoteRow("zones", "3 zones", onClick = {}),
                ),
                Modifier.width(320.dp),
            )
        }
        Labelled("inline note") {
            InlineNote(
                buildAnnotatedString {
                    append("You've met ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Black)) { append("139") }
                    append(" cats so far")
                },
                Modifier.widthIn(max = 360.dp),
                action = if (asked) "Asked" else "Ask",
                onAction = { asked = !asked },
                actionActive = asked,
            )
        }
    }
}

@Composable
private fun Loading() {
    Section("Loading") {
        Labelled("paw trail") { PawTrail(Modifier.size(220.dp, 46.dp)) }
        Labelled("skeleton (blank for 1 s)") {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                repeat(3) { Skeleton(Modifier.size(90.dp)) }
            }
        }
    }
}

@Composable
private fun Overlays(toasts: SnackbarHostState) {
    val scope = rememberCoroutineScope()
    var sheet by remember { mutableStateOf(false) }

    Section("Overlays") {
        Labelled("sheet") { CampusButton("Open sheet", { sheet = true }, Modifier.width(180.dp), style = ButtonStyle.Secondary) }
        Labelled("toast") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CampusButton("Toast", {
                    scope.launch { toasts.showSnackbar("Saved to your journal") }
                }, Modifier.width(140.dp), style = ButtonStyle.Secondary)
                CampusButton("With action", {
                    scope.launch { toasts.showSnackbar("Photo deleted", "Undo") }
                }, Modifier.width(160.dp), style = ButtonStyle.Secondary)
            }
        }
    }

    CampusSheet(visible = sheet, onDismiss = { sheet = false }, title = "Account") {
        Text("Signed in as aryo", style = CampusTheme.type.bodySmall, color = CampusTheme.colors.soft)
        Box(Modifier.fillMaxWidth().padding(top = 16.dp)) {
            CampusButton("Close", { sheet = false }, Modifier.fillMaxWidth(), style = ButtonStyle.Secondary)
        }
    }
}
