package com.github.jameshnsears.brexitsoundboard

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.jameshnsears.brexitsoundboard.ui.home.HomeCatalog
import com.github.jameshnsears.brexitsoundboard.ui.home.PersonType
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ActivityBrexitSoundboardTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ActivityBrexitSoundboard>()

    @Before
    @After
    fun sharedPreferencesEmpty() {
        composeTestRule.activityRule.scenario.onActivity { it.sharedPreferencesEmpty() }
    }

    @Test
    fun checkOrderOfButtonImages() {
        composeTestRule.activityRule.scenario.onActivity { activity ->
            assertEquals(0, activity.currentPortraitIndex(PersonType.BORIS))
            var activeIndex = activity.advancePortrait(PersonType.BORIS)
            assertEquals(1, activeIndex)

            val borisCount = HomeCatalog.definitionFor(PersonType.BORIS).portraitResIds.size
            repeat(borisCount - 1) {
                activeIndex = activity.advancePortrait(PersonType.BORIS)
            }
            // wrapped back to first, from last
            assertEquals(0, activeIndex)

            assertEquals(0, activity.currentPortraitIndex(PersonType.THERESA))
            activeIndex = activity.advancePortrait(PersonType.THERESA)
            assertEquals(1, activeIndex)
        }
    }

    @Test
    fun portraitAdvancesOnceAfterPersonVisitAndActivityRecreation() {
        var initialIndex = 0
        composeTestRule.activityRule.scenario.onActivity { activity ->
            initialIndex = activity.currentPortraitIndex(PersonType.BORIS)
        }

        composeTestRule
            .onNodeWithTag(HomeCatalog.definitionFor(PersonType.BORIS).testTag)
            .performClick()

        composeTestRule.activityRule.scenario.recreate()
        Espresso.pressBack()

        val expectedIndex =
            (initialIndex + 1) % HomeCatalog.definitionFor(PersonType.BORIS).portraitResIds.size
        composeTestRule.activityRule.scenario.onActivity { activity ->
            assertEquals(expectedIndex, activity.currentPortraitIndex(PersonType.BORIS))
        }

        composeTestRule.activityRule.scenario.recreate()
        composeTestRule.activityRule.scenario.onActivity { activity ->
            assertEquals(expectedIndex, activity.currentPortraitIndex(PersonType.BORIS))
        }
    }
}
