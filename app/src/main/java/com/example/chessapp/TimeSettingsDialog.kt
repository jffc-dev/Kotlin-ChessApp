package com.example.chessapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chessapp.ui.theme.ClockInactive
import com.example.chessapp.ui.theme.Ivory
import com.example.chessapp.ui.theme.LightSquare
import com.example.chessapp.ui.theme.MutedIvory
import com.example.chessapp.ui.theme.Walnut

private const val MIN_MINUTES = 1
private const val MAX_MINUTES = 60

/** Common time controls: bullet, blitz and rapid. */
private val PRESETS = listOf(10, 15, 30)

/**
 * Dialog to choose how many minutes each player gets.
 * [onConfirm] receives the selected minutes.
 */
@Composable
fun TimeSettingsDialog(
    currentMinutes: Int,
    gameInProgress: Boolean,
    onConfirm: (minutes: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var minutes by rememberSaveable { mutableStateOf(currentMinutes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ClockInactive,
        titleContentColor = Ivory,
        textContentColor = Ivory,
        title = { Text("Time per player") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$minutes min",
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = LightSquare
                )
                Spacer(Modifier.height(12.dp))

                // The "line" used to pick the time: 1 to 60 minutes, in 1-minute steps
                Slider(
                    value = minutes.toFloat(),
                    onValueChange = { minutes = it.toInt() },
                    valueRange = MIN_MINUTES.toFloat()..MAX_MINUTES.toFloat(),
                    steps = MAX_MINUTES - MIN_MINUTES - 1,
                    colors = SliderDefaults.colors(
                        thumbColor = LightSquare,
                        activeTrackColor = LightSquare,
                        inactiveTrackColor = MutedIvory.copy(alpha = 0.35f),
                        activeTickColor = Color.Transparent,
                        inactiveTickColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("$MIN_MINUTES min", color = MutedIvory, fontSize = 12.sp)
                    Text("$MAX_MINUTES min", color = MutedIvory, fontSize = 12.sp)
                }

                Spacer(Modifier.height(16.dp))

                // Quick presets
                PRESETS.chunked(3).forEach { row ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { preset ->
                            PresetButton(
                                minutes = preset,
                                selected = preset == minutes,
                                onClick = { minutes = preset },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }

                if (gameInProgress) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Saving will restart the current game.",
                        color = MutedIvory,
                        fontSize = 13.sp
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(minutes) }) {
                Text("Save", color = LightSquare, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MutedIvory)
            }
        }
    )
}

@Composable
private fun PresetButton(
    minutes: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    if (selected) {
        Button(
            onClick = onClick,
            shape = shape,
            colors = ButtonDefaults.buttonColors(containerColor = LightSquare, contentColor = Walnut),
            modifier = modifier
        ) { Text("$minutes") }
    } else {
        OutlinedButton(
            onClick = onClick,
            shape = shape,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Ivory),
            modifier = modifier
        ) { Text("$minutes") }
    }
}
