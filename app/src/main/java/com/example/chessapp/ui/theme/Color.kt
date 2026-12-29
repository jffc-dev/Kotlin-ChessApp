package com.example.chessapp.ui.theme

import androidx.compose.ui.graphics.Color

// Paleta inspirada en un tablero de ajedrez de madera
val Walnut = Color(0xFF2B1D14)        // fondo: madera oscura de nogal
val DarkSquare = Color(0xFFB58863)    // casilla oscura del tablero
val LightSquare = Color(0xFFF0D9B5)   // casilla clara del tablero
val Ivory = Color(0xFFF7EEDD)         // marfil, para textos sobre fondo oscuro
val MutedIvory = Color(0xFFA89580)    // marfil apagado, para el reloj en espera

// Colores de los relojes
val ClockActive = LightSquare         // reloj que está corriendo
val ClockInactive = Color(0xFF4A3528) // reloj en espera
val ClockFlagged = Color(0xFFA83A32)  // se acabó el tiempo
