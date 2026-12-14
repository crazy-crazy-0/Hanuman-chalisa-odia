package com.hanumanchalisa.odia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hanumanchalisa.odia.data.ChalisaPlayer
import com.hanumanchalisa.odia.ui.AppRoot
import com.hanumanchalisa.odia.ui.ChalisaViewModel
import com.hanumanchalisa.odia.ui.theme.HanumanChalisaTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as OdiaChalisaApp
        val viewModelFactory = ChalisaViewModel.factory(
            repository = app.chalisaRepository,
            prefs = app.chalisaPrefs,
            playerFactory = { audio ->
                ChalisaPlayer(context = applicationContext, audio = audio)
            },
        )

        setContent {
            HanumanChalisaTheme {
                val viewModel: ChalisaViewModel = viewModel(factory = viewModelFactory)
                AppRoot(viewModel)
            }
        }
    }
}
