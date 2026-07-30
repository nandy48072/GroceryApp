package com.sbstechnologies.groceryapp.user.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

val secondaryGreen=Color(0xFF24922E)
    //Color(0xFF2E7D32)
val primaryGreen = Color(0xFF2E7D32)

val mildGreen = Color(0xFFE8F5E9)
val categoryThemeColors = mapOf(
    1 to Color(0xFFa0db8e),
    2 to Color(0xFFC8E6C9),
    3 to Color(0xFFFAEBD7),
    4 to Color(0xFFE0F7FA),
    5 to Color(0xFFFFCC80),
    6 to Color(0xFFFAEBD7)
)
val myGradient = Brush.verticalGradient(
    colors = listOf(primaryGreen, mildGreen)
)