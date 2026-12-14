package com.yazilim.grindly.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object GrindlyShapes {
    val Card = RoundedCornerShape(16.dp)
    val Control = RoundedCornerShape(12.dp)
    val Badge = RoundedCornerShape(8.dp)
    val Modal = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    val Pill = RoundedCornerShape(50)
}

val MaterialGrindlyShapes = Shapes(
    extraSmall = GrindlyShapes.Badge,
    small = GrindlyShapes.Control,
    medium = GrindlyShapes.Card,
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)
