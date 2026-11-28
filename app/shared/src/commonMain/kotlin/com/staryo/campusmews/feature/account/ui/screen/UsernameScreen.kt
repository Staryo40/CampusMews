package com.staryo.campusmews.feature.account.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.staryo.campusmews.feature.account.presentation.UsernameViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun UsernameScreen(viewModel: UsernameViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    
    Column {
        Text("Choose a username")
        TextField(value = state.username, onValueChange = viewModel::change)
        Button(onClick = viewModel::submit, enabled = !state.busy) {
            Text("Submit")
        }
        state.problem?.let { Text(it.name) }
        state.failure?.let { Text(it.toString()) }
    }
}
