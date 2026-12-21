package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val AppShapes =
  Shapes(
    extraSmall = RoundedCornerShape(10.dp), // storage inputs, segmented inner button
    small = RoundedCornerShape(13.dp), // icon tiles, toolbar buttons
    medium = RoundedCornerShape(22.dp), // address bar, session rows
    large = RoundedCornerShape(22.dp), // sandbox card, floating panel
    extraLarge = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp), // split panel & sheets
  )
