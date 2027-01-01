package com.github.jameshnsears.brexitsoundboard.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-xxhdpi")
class BrexitSoundboardThemeTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun lightThemeUsesLightScheme() {
        assertEquals(BrexitWhite, captureBackground(darkTheme = false))
    }

    @Test
    fun darkThemeUsesDarkScheme() {
        assertEquals(DarkBackground, captureBackground(darkTheme = true))
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-night-xxhdpi")
    fun systemNightModeSelectsDarkScheme() {
        assertEquals(DarkBackground, captureBackground(darkTheme = null))
    }

    @Test
    fun lightTextColoursMeetContrastOnWhite() {
        assertMinimumContrast(BrexitRed, BrexitWhite)
        assertMinimumContrast(BrexitBlue, BrexitWhite)
    }

    @Test
    fun darkTextColoursMeetContrastOnTheirSurfaces() {
        assertMinimumContrast(DarkPrimary, DarkBackground)
        assertMinimumContrast(DarkPrimary, DarkSecondaryContainer)
        assertMinimumContrast(DarkSecondary, DarkBackground)
        assertMinimumContrast(DarkSecondary, DarkSurfaceContainer)
        assertMinimumContrast(DarkOnBackground, DarkBackground)
        assertMinimumContrast(DarkOnSurface, DarkSurfaceContainerHigh)
    }

    @Test
    fun lightSoundButtonTextMeetsContrast() {
        val (foreground, background) = captureSoundButtonColours(darkTheme = false)
        assertEquals(BrexitRed, foreground)
        assertEquals(SecondaryContainer, background)
        assertMinimumContrast(foreground, background)
    }

    @Test
    fun darkSoundButtonTextMeetsContrast() {
        val (foreground, background) = captureSoundButtonColours(darkTheme = true)
        assertEquals(DarkPrimary, foreground)
        assertEquals(DarkSecondaryContainer, background)
        assertMinimumContrast(foreground, background)
    }

    private fun captureSoundButtonColours(darkTheme: Boolean): Pair<Color, Color> {
        var foreground: Color? = null
        var background: Color? = null
        composeTestRule.setContent {
            BrexitSoundboardTheme(darkTheme = darkTheme) {
                // Use the same pair that SoundButton applies to its Button colours.
                foreground = MaterialTheme.colorScheme.soundButtonContentColor
                background = MaterialTheme.colorScheme.soundButtonContainerColor
            }
        }
        composeTestRule.waitForIdle()
        return requireNotNull(foreground) to requireNotNull(background)
    }

    private fun captureBackground(darkTheme: Boolean?): Color? {
        var background: Color? = null
        composeTestRule.setContent {
            if (darkTheme == null) {
                BrexitSoundboardTheme {
                    background = MaterialTheme.colorScheme.background
                }
            } else {
                BrexitSoundboardTheme(darkTheme = darkTheme) {
                    background = MaterialTheme.colorScheme.background
                }
            }
        }
        composeTestRule.waitForIdle()
        return background
    }

    private fun assertMinimumContrast(
        foreground: Color,
        background: Color,
    ) {
        assertTrue(
            "Contrast ratio $foreground on $background is below 4.5",
            contrastRatio(foreground, background) >= MINIMUM_TEXT_CONTRAST,
        )
    }

    private fun contrastRatio(
        foreground: Color,
        background: Color,
    ): Float {
        val lighter = maxOf(foreground.luminance(), background.luminance())
        val darker = minOf(foreground.luminance(), background.luminance())
        return (lighter + CONTRAST_OFFSET) / (darker + CONTRAST_OFFSET)
    }

    private companion object {
        const val MINIMUM_TEXT_CONTRAST = 4.5f
        const val CONTRAST_OFFSET = 0.05f
    }
}
