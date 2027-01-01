@file:Suppress("MagicNumber")

package com.github.jameshnsears.brexitsoundboard.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Expanded Material 3 Expressive shape scale.
 *
 * Large rounded tokens ([extraLarge], [Shapes.extraLargeIncreased], [extraExtraLarge]) are for
 * cards and portrait surfaces. Smaller, tighter tokens ([extraSmall], [small], [medium],
 * [largeIncreased]) are for interactive controls such as chips and buttons, creating a clear
 * visual contrast between containers and the controls inside them.
 */
val AppShapes =
    Shapes(
        extraSmall = RoundedCornerShape(4.dp),
        small = RoundedCornerShape(8.dp),
        medium = RoundedCornerShape(12.dp),
        large = RoundedCornerShape(16.dp),
        largeIncreased = RoundedCornerShape(20.dp),
        extraLarge = RoundedCornerShape(28.dp),
        extraLargeIncreased = RoundedCornerShape(32.dp),
        extraExtraLarge = RoundedCornerShape(48.dp),
    )
