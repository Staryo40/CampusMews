package com.staryo.campusmews.feature.account.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.staryo.campusmews.feature.account.presentation.SignInViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SignInPrompt(viewModel: SignInViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    
    Column {
        Text("Sign in")
        Button(onClick = viewModel::signIn, enabled = !state.busy) {
            Text("Mock sign-in")
        }
        state.failure?.let { Text(it.toString()) }
    }
}
