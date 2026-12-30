package com.example.chessapp

import android.os.SystemClock
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chessapp.ui.theme.ChessAppTheme
import com.example.chessapp.ui.theme.ClockActive
import com.example.chessapp.ui.theme.ClockFlagged
import com.example.chessapp.ui.theme.ClockInactive
import com.example.chessapp.ui.theme.Ivory
import com.example.chessapp.ui.theme.MutedIvory
import com.example.chessapp.ui.theme.Walnut
import kotlinx.coroutines.delay

private fun minutesToMs(minutes: Int) = minutes * 60 * 1000L

enum class Player { WHITE, BLACK }

private fun Player.opponent() = if (this == Player.WHITE) Player.BLACK else Player.WHITE

/**
 * Pantalla principal: dos relojes enfrentados.
 * El de arriba (negras) está girado 180° para el jugador que se sienta enfrente.
 */
@Composable
fun ChessClockScreen(
    minutesPerPlayer: Int,                       // valor guardado en DataStore
    onMinutesPerPlayerChange: (Int) -> Unit      // se llama al guardar en ajustes
) {
    var whiteTimeMs by rememberSaveable { mutableStateOf(minutesToMs(minutesPerPlayer)) }
    var blackTimeMs by rememberSaveable { mutableStateOf(minutesToMs(minutesPerPlayer)) }
    // null = la partida todavía no ha empezado
    var activePlayer by rememberSaveable { mutableStateOf<Player?>(null) }
    var isPaused by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }

    val isGameOver = whiteTimeMs == 0L || blackTimeMs == 0L

    // Descuenta tiempo al jugador activo. Se reinicia cada vez que cambian estas claves.
    LaunchedEffect(activePlayer, isPaused, isGameOver) {
        if (activePlayer == null || isPaused || isGameOver) return@LaunchedEffect
        var last = SystemClock.elapsedRealtime()
        while (true) {
            delay(50)
            val now = SystemClock.elapsedRealtime()
            val elapsed = now - last
            last = now
            when (activePlayer) {
                Player.WHITE -> whiteTimeMs = (whiteTimeMs - elapsed).coerceAtLeast(0L)
                Player.BLACK -> blackTimeMs = (blackTimeMs - elapsed).coerceAtLeast(0L)
                null -> Unit
            }
        }
    }

    // Al tocar tu reloj, se activa el del rival. Antes de empezar no hace nada.
    fun onClockTap(player: Player) {
        if (isGameOver || isPaused) return
        if (activePlayer == player) {
            activePlayer = player.opponent()
        }
    }

    // Botón central: inicia la partida (siempre empiezan las blancas) o pausa/reanuda.
    fun onPlayPause() {
        if (activePlayer == null) {
            activePlayer = Player.WHITE
        } else {
            isPaused = !isPaused
        }
    }

    fun reset(minutes: Int = minutesPerPlayer) {
        whiteTimeMs = minutesToMs(minutes)
        blackTimeMs = minutesToMs(minutes)
        activePlayer = null
        isPaused = false
    }

    // Abrir ajustes pausa la partida si estaba corriendo
    fun openSettings() {
        if (activePlayer != null && !isGameOver) isPaused = true
        showSettings = true
    }

    if (showSettings) {
        TimeSettingsDialog(
            currentMinutes = minutesPerPlayer,
            gameInProgress = activePlayer != null,
            onConfirm = { minutes ->
                onMinutesPerPlayerChange(minutes) // lo guarda en el teléfono
                reset(minutes) // aplica el nuevo tiempo a ambos jugadores
                showSettings = false
            },
            onDismiss = { showSettings = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Walnut)
    ) {
        ClockPanel(
            label = "♚  Negras",
            timeMs = blackTimeMs,
            isActive = activePlayer == Player.BLACK && !isPaused,
            onClick = { onClockTap(Player.BLACK) },
            modifier = Modifier
                .weight(1f)
                .rotate(180f)
        )

        ControlBar(
            canPlayPause = !isGameOver,
            // Antes de empezar o en pausa se muestra ▶; con el reloj corriendo, ⏸
            showPlay = activePlayer == null || isPaused,
            onPlayPause = ::onPlayPause,
            onSettings = ::openSettings,
            onReset = { reset() }
        )

        ClockPanel(
            label = "♔  Blancas",
            timeMs = whiteTimeMs,
            isActive = activePlayer == Player.WHITE && !isPaused,
            onClick = { onClockTap(Player.WHITE) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ClockPanel(
    label: String,
    timeMs: Long,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isFlagged = timeMs == 0L

    val background by animateColorAsState(
        when {
            isFlagged -> ClockFlagged
            isActive -> ClockActive
            else -> ClockInactive
        }
    )
    val textColor = when {
        isFlagged -> Ivory
        isActive -> Walnut
        else -> MutedIvory
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(12.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = label, color = textColor, fontSize = 22.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))
            Text(
                text = formatTime(timeMs),
                color = textColor,
                fontSize = 80.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            if (isFlagged) {
                Text(text = "Sin tiempo", color = textColor, fontSize = 20.sp)
            }
        }
    }
}

@Composable
private fun ControlBar(
    canPlayPause: Boolean,
    showPlay: Boolean,
    onPlayPause: () -> Unit,
    onSettings: () -> Unit,
    onReset: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPlayPause, enabled = canPlayPause) {
            val tint = if (canPlayPause) Ivory else MutedIvory.copy(alpha = 0.4f)
            if (showPlay) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "Iniciar / Reanudar", tint = tint)
            } else {
                PauseIcon(tint)
            }
        }
        Spacer(Modifier.width(32.dp))
        IconButton(onClick = onSettings) {
            Icon(Icons.Filled.Settings, contentDescription = "Ajustes", tint = Ivory)
        }
        Spacer(Modifier.width(32.dp))
        IconButton(onClick = onReset) {
            Icon(Icons.Filled.Refresh, contentDescription = "Reiniciar", tint = Ivory)
        }
    }
}

/** Icono de pausa dibujado a mano (no viene incluido en los iconos básicos). */
@Composable
private fun PauseIcon(tint: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        repeat(2) {
            Box(
                Modifier
                    .size(width = 5.dp, height = 18.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(tint)
            )
        }
    }
}

/** 10:00, 09:59 … y por debajo de 20 s muestra décimas: 00:19.9 */
private fun formatTime(ms: Long): String {
    if (ms < 20_000L) {
        val tenths = ms / 100
        return "00:%02d.%d".format(tenths / 10, tenths % 10)
    }
    val totalSeconds = (ms + 999) / 1000 // redondeo hacia arriba: arranca mostrando 10:00
    return "%02d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}

@Preview(showBackground = true, heightDp = 720)
@Composable
fun ChessClockScreenPreview() {
    ChessAppTheme {
        ChessClockScreen(minutesPerPlayer = 10, onMinutesPerPlayerChange = {})
    }
}
