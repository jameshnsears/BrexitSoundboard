@file:Suppress("MagicNumber")

package com.github.jameshnsears.brexitsoundboard.ui.theme

import androidx.compose.ui.graphics.Color

// Brand colours.
val BrexitRed = Color(0xFFCF142B)
val BrexitBlue = Color(0xFF00247D)
val BrexitWhite = Color(0xFFFFFFFF)

// Light scheme accents and neutrals.
val OnPrimary = Color(0xFFFFFFFF)
val PrimaryContainer = Color(0xFFFFDADB)
val OnPrimaryContainer = Color(0xFF3F0008)
val OnSecondary = Color(0xFFFFFFFF)

// Lightened from #E1E2E1 so BrexitRed labelLarge text on SoundButton reaches WCAG AA (>= 4.5:1).
val SecondaryContainer = Color(0xFFF2F2F2)
val OnSecondaryContainer = Color(0xFF1C1B1F)

val OnBackground = Color(0xFF1C1B1F)
val OnSurface = Color(0xFF1C1B1F)
val SurfaceVariant = Color(0xFFE4E4E4)
val OnSurfaceVariant = Color(0xFF44474E)
val Outline = Color(0xFF74777F)
val OutlineVariant = Color(0xFFC4C6CF)

// Neutral greys for the expressive surface-container tonal steps, replacing the
// Material 3 baseline (purple-tinted) defaults so surfaces match the brand greys.
val SurfaceContainerLow = Color(0xFFF7F7F7)
val SurfaceContainer = Color(0xFFF0F0F0)
val SurfaceContainerHigh = Color(0xFFE4E4E4)
val SurfaceContainerHighest = Color(0xFFDBDBDB)

// Dark theme: lightened brand accents for contrast on near-black surfaces.
val DarkPrimary = Color(0xFFFF8A94)
val DarkOnPrimary = Color(0xFF5F0A14)
val DarkPrimaryContainer = Color(0xFF8C1424)
val DarkOnPrimaryContainer = Color(0xFFFFDADB)
val DarkSecondary = Color(0xFFAAC7FF)
val DarkOnSecondary = Color(0xFF002F65)
val DarkSecondaryContainer = Color(0xFF263548)
val DarkOnSecondaryContainer = Color(0xFFD9E2F2)

val DarkBackground = Color(0xFF121417)
val DarkOnBackground = Color(0xFFE6E8EB)
val DarkSurface = Color(0xFF121417)
val DarkOnSurface = Color(0xFFE6E8EB)
val DarkSurfaceVariant = Color(0xFF3F464E)
val DarkOnSurfaceVariant = Color(0xFFC4C8CE)
val DarkOutline = Color(0xFF8E929A)
val DarkOutlineVariant = Color(0xFF444A52)

val DarkSurfaceContainerLowest = Color(0xFF0D0F12)
val DarkSurfaceContainerLow = Color(0xFF1A1D21)
val DarkSurfaceContainer = Color(0xFF1E2226)
val DarkSurfaceContainerHigh = Color(0xFF272B30)
val DarkSurfaceContainerHighest = Color(0xFF32373D)
