package com.github.jameshnsears.brexitsoundboard.espresso

import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.github.jameshnsears.brexitsoundboard.ActivityBrexitSoundboard
import na.brexitsoundboard.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@LargeTest
@RunWith(AndroidJUnit4::class)
class TheresaTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ActivityBrexitSoundboard>()

    @Test
    fun theresaTest() {
        val theresaDescription =
            composeTestRule.activity.getString(R.string.button_theresa)

        composeTestRule
            .onNodeWithTag("portrait_theresa")
            .performScrollTo()
            .assertIsDisplayed()
            .assertContentDescriptionEquals(theresaDescription)
            .performClick()
    }
}
