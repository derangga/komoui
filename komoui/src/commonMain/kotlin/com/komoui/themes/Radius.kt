package com.komoui.themes

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max

interface KomoRadius {
    val radius: Dp
    val sm: Dp
    val md: Dp
    val lg: Dp
    val xl: Dp
    val xxl: Dp
    val xl3: Dp
    val full: Dp
}

/**
 * Builds every corner size from one [base] value, for `KomoTheme(komoRadius = komoRadius(12.dp))`.
 * `lg` and `radius` are the base itself, the smaller sizes step down from it (never below 0.dp),
 * the larger ones step up, and `full` stays a pill. Calls with the same base are equal.
 */
fun komoRadius(base: Dp): KomoRadius = BaseRadius(base)

// data class: an equal value does not invalidate the static theme local on recomposition.
private data class BaseRadius(override val radius: Dp) : KomoRadius {
    override val sm: Dp = max(0.dp, radius - 4.dp)
    override val md: Dp = max(0.dp, radius - 2.dp)
    override val lg: Dp = max(0.dp, radius)
    override val xl: Dp = max(0.dp, radius + 4.dp)
    override val xxl: Dp = max(0.dp, radius + 8.dp)
    override val xl3: Dp = max(0.dp, radius + 12.dp)
    override val full: Dp = 999.dp
}

object Radius : KomoRadius by komoRadius(8.dp)
