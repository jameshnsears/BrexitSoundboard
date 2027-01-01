package com.github.jameshnsears.brexitsoundboard.ui.person

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.jameshnsears.brexitsoundboard.ui.home.HomeCatalog
import com.github.jameshnsears.brexitsoundboard.ui.home.PersonType
import com.github.jameshnsears.brexitsoundboard.ui.theme.BrexitSoundboardTheme
import na.brexitsoundboard.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-xxhdpi")
class PersonScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun theresaButtonsDisplayedInOrderAndClicksReportSound() {
        val sounds = PersonCatalog.soundsFor(PersonType.THERESA)
        val clicked = mutableListOf<SoundButtonUiState>()
        composeTestRule.setContent {
            BrexitSoundboardTheme {
                PersonScreen(
                    header = PersonHeaderState(HomeCatalog.definitionFor(PersonType.THERESA).nameResId),
                    sounds = sounds,
                    favourites = FavouritesState(),
                    actions = PersonActions(onSoundClick = { clicked.add(it) }),
                )
            }
        }

        composeTestRule.onNodeWithTag(sounds.first().testTag).assertIsDisplayed()
        composeTestRule.onNodeWithTag(sounds.first().testTag).performClick()
        assertEquals(listOf(sounds.first()), clicked)

        composeTestRule
            .onNodeWithTag(PERSON_SCROLL_TEST_TAG)
            .performScrollToNode(hasTestTag(sounds.last().testTag))
        composeTestRule.onNodeWithTag(sounds.last().testTag).assertIsDisplayed().performClick()
        assertEquals(listOf(sounds.first(), sounds.last()), clicked)
    }

    @Test
    fun activeSoundShowsStopControlAndClickReportsSound() {
        val sounds = PersonCatalog.soundsFor(PersonType.THERESA)
        val sound = sounds.first()
        val clicked = mutableListOf<SoundButtonUiState>()
        val playback =
            mutableStateOf(
                SoundPlaybackUiState(
                    soundTag = sound.testTag,
                    playbackId = 1L,
                    durationMillis = 2_000L,
                ),
            )
        composeTestRule.setContent {
            BrexitSoundboardTheme {
                PersonScreen(
                    header = PersonHeaderState(HomeCatalog.definitionFor(PersonType.THERESA).nameResId),
                    sounds = sounds,
                    favourites = FavouritesState(),
                    actions =
                        PersonActions(
                            onSoundClick = { clickedSound ->
                                clicked.add(clickedSound)
                                playback.value = SoundPlaybackUiState()
                            },
                        ),
                    playback = playback.value,
                )
            }
        }

        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val label = context.getString(sound.labelResId)
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.stop_sound, label), useUnmergedTree = true)
            .assertExists()

        composeTestRule.onNodeWithTag(sound.testTag).performClick()
        assertEquals(listOf(sound), clicked)
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.play_sound, label), useUnmergedTree = true)
            .assertExists()
    }

    @Test
    fun jacobButtonsAllPresent() {
        val sounds = PersonCatalog.soundsFor(PersonType.JACOB)
        composeTestRule.setContent {
            BrexitSoundboardTheme {
                PersonScreen(
                    header = PersonHeaderState(HomeCatalog.definitionFor(PersonType.JACOB).nameResId),
                    sounds = sounds,
                    favourites = FavouritesState(),
                    actions = PersonActions(),
                )
            }
        }

        composeTestRule
            .onNodeWithTag(FAVOURITES_FILTER_TEST_TAG)
            .assertIsNotSelected()
            .assertIsNotEnabled()
        composeTestRule.onNodeWithTag(sounds.first().testTag).assertIsDisplayed()
        sounds.forEach { sound ->
            composeTestRule
                .onNodeWithTag(PERSON_SCROLL_TEST_TAG)
                .performScrollToNode(hasTestTag(sound.testTag))
            composeTestRule.onNodeWithTag(sound.testTag).assertExists()
        }
    }

    @Test
    fun backButtonDisplaysAndClicksReportBack() {
        val sounds = PersonCatalog.soundsFor(PersonType.THERESA)
        var backClicks = 0
        composeTestRule.setContent {
            BrexitSoundboardTheme {
                PersonScreen(
                    header = PersonHeaderState(HomeCatalog.definitionFor(PersonType.THERESA).nameResId),
                    sounds = sounds,
                    favourites = FavouritesState(),
                    actions = PersonActions(onBackClick = { backClicks++ }),
                )
            }
        }

        composeTestRule.onNodeWithTag(BACK_BUTTON_TEST_TAG).assertIsDisplayed().performClick()
        assertEquals(1, backClicks)
    }

    @Test
    fun personNameIsDisplayed() {
        val sounds = PersonCatalog.soundsFor(PersonType.THERESA)
        composeTestRule.setContent {
            BrexitSoundboardTheme {
                PersonScreen(
                    header = PersonHeaderState(HomeCatalog.definitionFor(PersonType.THERESA).nameResId),
                    sounds = sounds,
                    favourites = FavouritesState(),
                    actions = PersonActions(),
                )
            }
        }

        val expectedName =
            ApplicationProvider
                .getApplicationContext<android.content.Context>()
                .getString(R.string.button_theresa)
        composeTestRule
            .onNodeWithTag(PERSON_NAME_TEST_TAG)
            .assertIsDisplayed()
            .assertTextEquals(expectedName)
    }

    @Test
    fun anotherPersonsFavouriteDoesNotEnableFilter() {
        val sounds = PersonCatalog.soundsFor(PersonType.THERESA)
        val otherPersonsSound = PersonCatalog.soundsFor(PersonType.BORIS).first()
        val filterSelected = mutableStateOf(true)
        composeTestRule.setContent {
            BrexitSoundboardTheme {
                PersonScreen(
                    header = PersonHeaderState(HomeCatalog.definitionFor(PersonType.THERESA).nameResId),
                    sounds = sounds,
                    favourites =
                        FavouritesState(
                            soundIds = setOf(otherPersonsSound.testTag),
                            filterSelected = filterSelected.value,
                        ),
                    actions =
                        PersonActions(
                            onFilterSelectedChange = { filterSelected.value = it },
                        ),
                )
            }
        }

        composeTestRule
            .onNodeWithTag(FAVOURITES_FILTER_TEST_TAG)
            .assertIsNotSelected()
            .assertIsNotEnabled()
        composeTestRule.onNodeWithTag(sounds.first().testTag).assertIsDisplayed()
        assertFalse(filterSelected.value)
    }

    @Test
    fun favouriteToggleDoesNotPlaySound() {
        val sounds = PersonCatalog.soundsFor(PersonType.THERESA)
        val sound = sounds.first()
        val favouriteSoundIds = mutableStateOf(emptySet<String>())
        val played = mutableListOf<SoundButtonUiState>()
        val toggled = mutableListOf<SoundButtonUiState>()
        composeTestRule.setContent {
            BrexitSoundboardTheme {
                PersonScreen(
                    header = PersonHeaderState(HomeCatalog.definitionFor(PersonType.THERESA).nameResId),
                    sounds = sounds,
                    favourites = FavouritesState(soundIds = favouriteSoundIds.value),
                    actions =
                        PersonActions(
                            onSoundClick = { played.add(it) },
                            onFavouriteClick = { toggledSound ->
                                toggled.add(toggledSound)
                                favouriteSoundIds.value =
                                    if (toggledSound.testTag in favouriteSoundIds.value) {
                                        favouriteSoundIds.value - toggledSound.testTag
                                    } else {
                                        favouriteSoundIds.value + toggledSound.testTag
                                    }
                            },
                        ),
                )
            }
        }

        val star = composeTestRule.onNodeWithTag(favouriteButtonTestTag(sound.testTag))
        star.assertIsOff().performClick()
        star.assertIsOn()
        assertEquals(listOf(sound), toggled)
        assertTrue(played.isEmpty())

        star.performClick()
        star.assertIsOff()
    }

    @Test
    fun soundOptionsMenuOffersShortActionsAndReportsSelection() {
        val sounds = PersonCatalog.soundsFor(PersonType.THERESA)
        val sound = sounds.first()
        val played = mutableListOf<SoundButtonUiState>()
        val actions = mutableListOf<Pair<SoundButtonUiState, SoundAction>>()
        composeTestRule.setContent {
            BrexitSoundboardTheme {
                PersonScreen(
                    header = PersonHeaderState(HomeCatalog.definitionFor(PersonType.THERESA).nameResId),
                    sounds = sounds,
                    favourites = FavouritesState(),
                    actions =
                        PersonActions(
                            onSoundClick = { played.add(it) },
                            onSoundAction = { selected, action ->
                                actions.add(selected to action)
                            },
                        ),
                )
            }
        }

        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val expectedActions = expectedSoundActionCases()

        expectedActions.forEach { (testTag, labelResId, action) ->
            composeTestRule
                .onNodeWithTag(soundOptionsButtonTestTag(sound.testTag))
                .assertIsDisplayed()
                .performClick()
            composeTestRule
                .onNodeWithTag(testTag)
                .assertIsDisplayed()
                .assertTextEquals(context.getString(labelResId))
                .performClick()
            assertEquals(sound to action, actions.last())
        }

        assertEquals(expectedActions.map { sound to it.third }, actions)
        assertTrue(played.isEmpty())
    }

    private fun expectedSoundActionCases(): List<Triple<String, Int, SoundAction>> =
        listOf(
            Triple(
                SOUND_ACTION_RINGTONE_TEST_TAG,
                R.string.sound_action_ringtone,
                SoundAction.RINGTONE,
            ),
            Triple(
                SOUND_ACTION_NOTIFICATION_TEST_TAG,
                R.string.sound_action_notification,
                SoundAction.NOTIFICATION,
            ),
            Triple(
                SOUND_ACTION_ALARM_TEST_TAG,
                R.string.sound_action_alarm,
                SoundAction.ALARM,
            ),
            Triple(
                SOUND_ACTION_SHARE_TEST_TAG,
                R.string.sound_action_share,
                SoundAction.SHARE,
            ),
        )

    @Test
    fun favouritesFilterStartsSelectedAndCanBeToggled() {
        val sounds = PersonCatalog.soundsFor(PersonType.THERESA)
        val favourite = sounds.first()
        val other = sounds[1]
        val favouriteSoundIds = mutableStateOf(setOf(favourite.testTag))
        val filterSelected = mutableStateOf(true)
        composeTestRule.setContent {
            BrexitSoundboardTheme {
                PersonScreen(
                    header = PersonHeaderState(HomeCatalog.definitionFor(PersonType.THERESA).nameResId),
                    sounds = sounds,
                    favourites =
                        FavouritesState(
                            soundIds = favouriteSoundIds.value,
                            filterSelected = filterSelected.value,
                        ),
                    actions =
                        PersonActions(
                            onFavouriteClick = { sound ->
                                favouriteSoundIds.value =
                                    if (sound.testTag in favouriteSoundIds.value) {
                                        favouriteSoundIds.value - sound.testTag
                                    } else {
                                        favouriteSoundIds.value + sound.testTag
                                    }
                            },
                            onFilterSelectedChange = { filterSelected.value = it },
                        ),
                )
            }
        }

        composeTestRule.onNodeWithTag(FAVOURITES_FILTER_TEST_TAG).assertIsSelected()
        composeTestRule.onNodeWithTag(favourite.testTag).assertIsDisplayed()
        composeTestRule.onNodeWithTag(other.testTag).assertDoesNotExist()

        composeTestRule.onNodeWithTag(FAVOURITES_FILTER_TEST_TAG).performClick()
        composeTestRule.onNodeWithTag(FAVOURITES_FILTER_TEST_TAG).assertIsNotSelected()
        composeTestRule.onNodeWithTag(favourite.testTag).assertExists()
        composeTestRule.onNodeWithTag(other.testTag).assertExists()

        composeTestRule.onNodeWithTag(FAVOURITES_FILTER_TEST_TAG).performClick()
        composeTestRule.onNodeWithTag(other.testTag).assertDoesNotExist()
        composeTestRule.onNodeWithTag(favouriteButtonTestTag(favourite.testTag)).performClick()
        composeTestRule
            .onNodeWithTag(FAVOURITES_FILTER_TEST_TAG)
            .assertIsNotSelected()
            .assertIsNotEnabled()
        composeTestRule.onNodeWithTag(favourite.testTag).assertExists()
        composeTestRule.onNodeWithTag(other.testTag).assertExists()
    }
}
