package com.staryo.campusmews.gallery

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.staryo.campusmews.common.ui.gallery.ComponentGallery

fun main() =
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "CampusMews components",
            state = rememberWindowState(width = 1100.dp, height = 900.dp),
        ) {
            ComponentGallery()
        }
    }
