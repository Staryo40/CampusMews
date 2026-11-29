package com.staryo.campusmews.feature.account.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.staryo.campusmews.feature.account.presentation.ProfileViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProfileScreen(viewModel: ProfileViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Column {
        Text("Profile")
        state.player?.let { Text(it.username) }
        state.stats?.let { Text("Cats met: ${it.catsMet}, photos this week: ${it.photosThisWeek}") }
        Button(onClick = viewModel::signOut) {
            Text("Sign out")
        }
        state.failure?.let { Text(it.toString()) }
    }
}
