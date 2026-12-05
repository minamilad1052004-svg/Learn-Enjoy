package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.GameAudioManager
import com.example.data.DataStoreProgressRepository
import com.example.ui.ShapeAdventureApp
import com.example.ui.theme.ShapeAdventureTheme
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = DataStoreProgressRepository(applicationContext)
        val audioManager = GameAudioManager(applicationContext)

        setContent {
            ShapeAdventureTheme {
                val gameViewModel: GameViewModel = viewModel(
                    factory = GameViewModel.Factory(
                        repository = repository,
                        audio = audioManager,
                    )
                )
                ShapeAdventureApp(viewModel = gameViewModel)
            }
        }
    }
}
