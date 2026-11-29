package com.staryo.campusmews.shell

import org.jetbrains.compose.resources.StringResource

internal const val DOWNLOAD_URL = "https://github.com/Staryo40/CampusMews/releases/latest"

// the web build updates by reloading; the apps open the download page
expect val updateLabel: StringResource

expect fun updateApp(openUri: (String) -> Unit)
