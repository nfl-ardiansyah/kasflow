package com.nopalarip.kasflow.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object FinanceShapes {
    val sm = RoundedCornerShape(8.dp)
    val md = RoundedCornerShape(12.dp)
    val lg = RoundedCornerShape(16.dp)
    val xl = RoundedCornerShape(20.dp)
    val sheetTop = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    val pill = CircleShape
}

val FinanceMaterialShapes = Shapes(
    extraSmall = FinanceShapes.sm,
    small = FinanceShapes.md,
    medium = FinanceShapes.lg,
    large = FinanceShapes.xl,
    extraLarge = FinanceShapes.xl,
)
