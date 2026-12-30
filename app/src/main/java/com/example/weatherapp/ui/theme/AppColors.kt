package com.example.weatherapp.ui.theme

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val AppBackground = Color(0xFF3F6FB5)
val CardBackground = Color(0xFFEDE8D0)
val SelectedBorder = Color(0xFFFFC93C)
val OnCard = Color(0xFF1C1B1F)

@Composable
fun appCardColors() = CardDefaults.cardColors(
    containerColor = CardBackground,
    contentColor = OnCard
)

@Composable
fun appButtonColors() = ButtonDefaults.buttonColors(
    containerColor = CardBackground,
    contentColor = OnCard
)
