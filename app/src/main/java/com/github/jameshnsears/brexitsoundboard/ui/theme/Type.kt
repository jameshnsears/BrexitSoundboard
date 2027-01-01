package com.github.jameshnsears.brexitsoundboard.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight

private val DefaultTypography = Typography()

/**
 * Material 3 Expressive typography for the app.
 *
 * - [displaySmallEmphasized]: app title.
 * - [headlineMediumEmphasized]: era header ("2016-2022").
 * - [titleMediumEmphasized]: speaker names, with a strong bold weight.
 * - [bodyLargeEmphasized]: sound clip titles.
 *
 * The matching baseline slots are also populated with the emphasized styles so Material
 * components that read e.g. `headlineMedium` directly still pick up the expressive treatment.
 */
val Typography =
    Typography(
        displaySmall = DefaultTypography.displaySmallEmphasized,
        displaySmallEmphasized = DefaultTypography.displaySmallEmphasized,
        headlineMedium = DefaultTypography.headlineMediumEmphasized,
        headlineMediumEmphasized = DefaultTypography.headlineMediumEmphasized,
        titleMedium =
            DefaultTypography.titleMediumEmphasized.copy(
                fontWeight = FontWeight.Bold,
            ),
        titleMediumEmphasized =
            DefaultTypography.titleMediumEmphasized.copy(
                fontWeight = FontWeight.Bold,
            ),
        bodyLarge = DefaultTypography.bodyLargeEmphasized,
        bodyLargeEmphasized = DefaultTypography.bodyLargeEmphasized,
        labelLarge = DefaultTypography.labelLargeEmphasized,
        labelLargeEmphasized = DefaultTypography.labelLargeEmphasized,
    )
