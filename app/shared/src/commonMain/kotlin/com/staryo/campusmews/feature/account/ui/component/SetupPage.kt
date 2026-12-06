package com.staryo.campusmews.feature.account.ui.component

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.staryo.campusmews.common.ui.component.CampusToastHost
import com.staryo.campusmews.common.ui.component.GraphPaperZone
import com.staryo.campusmews.common.ui.component.LocalToasts
import com.staryo.campusmews.common.ui.component.PaperBackground
import com.staryo.campusmews.common.ui.modifier.drawnUnderline
import com.staryo.campusmews.common.ui.theme.CampusTheme

// a page of the sign-up, over the app: a heading, its content, the actions at the foot with toasts just above them
@Composable
fun SetupPage(
    title: String,
    line: String,
    actions: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    // "1 of 2"; null when it's the only page
    step: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CampusTheme.colors

    // taps stay on this page
    PaperBackground(modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { } }) {
        GraphPaperZone(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .align(
                        Alignment.TopCenter,
                    ).widthIn(max = 480.dp)
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding(),
            ) {
                Box(Modifier.weight(1f)) {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)) {
                        Text(
                            step.orEmpty(),
                            style = CampusTheme.type.hand,
                            color = colors.soft,
                            modifier = Modifier.align(Alignment.End).padding(top = 14.dp),
                        )
                        Text(
                            title,
                            style = CampusTheme.type.title,
                            color = colors.ink,
                            modifier = Modifier.padding(start = 4.dp, top = 10.dp).drawnUnderline(colors.ink),
                        )
                        Text(
                            line,
                            style = CampusTheme.type.bodySmall,
                            color = colors.soft,
                            modifier = Modifier.padding(start = 4.dp, top = 18.dp),
                        )
                        content()
                    }
                    CampusToastHost(LocalToasts.current, Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp))
                }
                Column(
                    Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    content = actions,
                )
            }
        }
    }
}
