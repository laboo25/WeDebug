package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val AppShapes =
  Shapes(
    extraSmall = RoundedCornerShape(8.dp), // code pill
    small = RoundedCornerShape(12.dp), // buttons, icon buttons, marks
    medium = RoundedCornerShape(16.dp), // address bar
    large = RoundedCornerShape(18.dp), // sandbox row
    extraLarge = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), // bottom sheet
  )
