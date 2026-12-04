package com.staryo.campusmews

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.staryo.campusmews.feature.account.data.ProviderRedirects
import org.koin.mp.KoinPlatform

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) deliver(intent)

        setContent {
            App()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        deliver(intent)
    }

    // a provider's answer, back from the browser
    private fun deliver(intent: Intent?) {
        intent?.data?.let { KoinPlatform.getKoin().get<ProviderRedirects>().deliver(it.toString()) }
    }
}
