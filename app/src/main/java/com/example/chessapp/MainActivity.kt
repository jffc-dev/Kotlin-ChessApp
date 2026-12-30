package com.example.chessapp

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import com.example.chessapp.data.SettingsRepository
import com.example.chessapp.ui.theme.ChessAppTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Que la pantalla no se apague durante la partida
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val settings = SettingsRepository(applicationContext)

        setContent {
            ChessAppTheme {
                // null mientras se lee el valor guardado (tarda solo unos milisegundos)
                val savedMinutes by settings.minutesPerPlayer.collectAsState(initial = null)
                val scope = rememberCoroutineScope()

                savedMinutes?.let { minutes ->
                    ChessClockScreen(
                        minutesPerPlayer = minutes,
                        onMinutesPerPlayerChange = { newMinutes ->
                            scope.launch { settings.setMinutesPerPlayer(newMinutes) }
                        }
                    )
                }
            }
        }
    }
}
