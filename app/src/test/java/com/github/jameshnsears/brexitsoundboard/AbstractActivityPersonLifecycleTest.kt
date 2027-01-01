package com.github.jameshnsears.brexitsoundboard

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.core.content.edit
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.jameshnsears.brexitsoundboard.person.AbstractActivityPerson
import com.github.jameshnsears.brexitsoundboard.person.ActivityBoris
import com.github.jameshnsears.brexitsoundboard.person.ActivityTheresa
import com.github.jameshnsears.brexitsoundboard.sound.SoundKind
import com.github.jameshnsears.brexitsoundboard.sound.SoundLibrary
import com.github.jameshnsears.brexitsoundboard.ui.home.PersonType
import com.github.jameshnsears.brexitsoundboard.ui.person.FAVOURITES_FILTER_TEST_TAG
import com.github.jameshnsears.brexitsoundboard.ui.person.PersonCatalog
import com.github.jameshnsears.brexitsoundboard.ui.person.SoundButtonUiState
import com.github.jameshnsears.brexitsoundboard.ui.person.favouriteButtonTestTag
import com.github.jameshnsears.brexitsoundboard.utils.SharedPreferencesHelper
import io.mockk.every
import io.mockk.mockk
import na.brexitsoundboard.R
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowMediaPlayer
import org.robolectric.shadows.ShadowToast
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-xxhdpi")
class AbstractActivityPersonLifecycleTest {
    @get:Rule
    val composeTestRule = createEmptyComposeRule()

    private val mediaPlayers = mutableListOf<ShadowMediaPlayer>()
    private val preferences =
        SharedPreferencesHelper.getSharedPreferences(
            ApplicationProvider.getApplicationContext<Context>(),
        )

    @Before
    fun setUp() {
        ShadowMediaPlayer.setCreateListener { _, shadow -> mediaPlayers.add(shadow) }
        ShadowMediaPlayer.setMediaInfoProvider { ShadowMediaPlayer.MediaInfo() }
        preferences.edit(commit = true) { clear() }
    }

    @After
    fun tearDown() {
        ShadowMediaPlayer.setCreateListener(null)
        preferences.edit(commit = true) { clear() }
    }

    @Test
    fun backNavigationStopsAndReleasesSound() {
        ActivityScenario.launch(ActivityTheresa::class.java).use { scenario ->
            val player = startSound()

            scenario.onActivity { activity ->
                activity.onBackPressedDispatcher.onBackPressed()
            }

            assertReleased(player)
        }
    }

    @Test
    fun tappingPlayingSoundStopsItAndNextTapStartsFromBeginning() {
        ActivityScenario.launch(ActivityTheresa::class.java).use {
            val firstPlayer = startSound()
            val sound = PersonCatalog.soundsFor(PersonType.THERESA).first()

            composeTestRule.onNodeWithTag(sound.testTag).performClick()
            composeTestRule.waitForIdle()
            assertReleased(firstPlayer)

            composeTestRule.onNodeWithTag(sound.testTag).performClick()
            composeTestRule.waitForIdle()

            val secondPlayer =
                mediaPlayers.getOrNull(1)
                    ?: throw AssertionError("Expected a new MediaPlayer after restarting the sound")
            assertEquals(ShadowMediaPlayer.State.STARTED, secondPlayer.state)
        }
    }

    @Test
    fun backgroundingStopsAndReleasesSound() {
        ActivityScenario.launch(ActivityTheresa::class.java).use { scenario ->
            val player = startSound()

            scenario.moveToState(Lifecycle.State.CREATED)

            assertReleased(player)
        }
    }

    @Test
    fun destroyingPersonActivityStopsAndReleasesSound() {
        val scenario = ActivityScenario.launch(ActivityTheresa::class.java)
        val player = startSound()

        scenario.close()

        assertReleased(player)
    }

    @Test
    fun backgroundingSuppressesShareChooserAfterIoCompletes() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val shareDir = File(context.cacheDir, "share")
        shareDir.deleteRecursively()
        val sound = PersonCatalog.soundsFor(PersonType.THERESA).first()
        val shareSound =
            AbstractActivityPerson::class.java
                .getDeclaredMethod("shareSound", SoundButtonUiState::class.java)
                .apply { isAccessible = true }

        ActivityScenario.launch(ActivityTheresa::class.java).use { scenario ->
            scenario.moveToState(Lifecycle.State.CREATED)
            scenario.onActivity { activity ->
                shareSound.invoke(activity, sound)
            }

            waitUntil { shareDir.listFiles()?.isNotEmpty() == true }
            // Let the IO continuation post and run on the paused main looper.
            Thread.sleep(200)
            Shadows.shadowOf(Looper.getMainLooper()).idle()

            assertNull(
                Shadows
                    .shadowOf(RuntimeEnvironment.getApplication())
                    .getNextStartedActivity(),
            )
            assertNull(ShadowToast.getTextOfLatestToast())
        }
        shareDir.deleteRecursively()
    }

    @Test
    fun concurrentSoundActionsAreSerialized() {
        val probe = SaveConcurrencyProbe()
        val sound = PersonCatalog.soundsFor(PersonType.THERESA).first()
        val saveSound =
            AbstractActivityPerson::class.java
                .getDeclaredMethod(
                    "saveSound",
                    SoundButtonUiState::class.java,
                    SoundKind::class.java,
                    Int::class.javaPrimitiveType,
                ).apply { isAccessible = true }
        val delegate =
            AbstractActivityPerson::class.java
                .getDeclaredField("soundLibrary\$delegate")
                .apply { isAccessible = true }
        ActivityScenario.launch(ActivityTheresa::class.java).use { scenario ->
            scenario.onActivity { activity ->
                delegate.set(activity, lazyOf(SoundLibrary(activity, probe.resolver)))
                repeat(2) {
                    saveSound.invoke(
                        activity,
                        sound,
                        SoundKind.RINGTONE,
                        R.string.sound_saved_ringtone,
                    )
                }
            }

            assertTrue(probe.firstStarted.await(5, TimeUnit.SECONDS))
            Thread.sleep(100)
            assertEquals(1, probe.increments.get())
            assertEquals(1, probe.maxActiveWrites.get())
            assertNull(ShadowToast.getTextOfLatestToast())

            probe.releaseFirst.countDown()
            waitUntil {
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                probe.updates.get() == 4 && probe.activeWrites.get() == 0
            }
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            composeTestRule.waitForIdle()

            assertEquals(2, probe.increments.get())
            assertEquals(1, probe.maxActiveWrites.get())
            val savedMessage =
                ApplicationProvider
                    .getApplicationContext<Context>()
                    .getString(R.string.sound_saved_ringtone)
            composeTestRule.onNodeWithText(savedMessage).assertIsDisplayed()
        }
    }

    @Test
    fun favouritePersistsAfterReopeningPersonScreen() {
        val sounds = PersonCatalog.soundsFor(PersonType.THERESA)
        val sound = sounds.first()
        val otherSound = sounds[1]
        val starTestTag = favouriteButtonTestTag(sound.testTag)

        ActivityScenario.launch(ActivityTheresa::class.java).use {
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag(starTestTag).performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag(starTestTag).assertIsOn()
        }

        ActivityScenario.launch(ActivityTheresa::class.java).use {
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag(starTestTag).assertIsOn()
            composeTestRule.onNodeWithTag(FAVOURITES_FILTER_TEST_TAG).assertIsSelected()
            composeTestRule.onNodeWithTag(otherSound.testTag).assertDoesNotExist()
        }
    }

    @Test
    fun filterSelectionPersistsAfterReopeningPersonScreen() {
        val sounds = PersonCatalog.soundsFor(PersonType.THERESA)
        val sound = sounds.first()
        val otherSound = sounds[1]
        val starTestTag = favouriteButtonTestTag(sound.testTag)

        ActivityScenario.launch(ActivityTheresa::class.java).use {
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag(starTestTag).performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag(FAVOURITES_FILTER_TEST_TAG).performClick()
            composeTestRule.onNodeWithTag(FAVOURITES_FILTER_TEST_TAG).assertIsSelected()
            composeTestRule.onNodeWithTag(FAVOURITES_FILTER_TEST_TAG).performClick()
            composeTestRule.onNodeWithTag(FAVOURITES_FILTER_TEST_TAG).assertIsNotSelected()
            composeTestRule.waitForIdle()
        }

        ActivityScenario.launch(ActivityTheresa::class.java).use {
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag(starTestTag).assertIsOn()
            composeTestRule.onNodeWithTag(FAVOURITES_FILTER_TEST_TAG).assertIsNotSelected()
            composeTestRule.onNodeWithTag(otherSound.testTag).assertExists()
        }
    }

    @Test
    fun filterIsDisabledForPersonWithNoFavouritesWhenAnotherPersonHasOne() {
        val theresaSound = PersonCatalog.soundsFor(PersonType.THERESA).first()
        preferences.edit(commit = true) {
            putStringSet(
                SharedPreferencesHelper.FAVOURITE_SOUND_IDS,
                setOf(theresaSound.testTag),
            )
        }

        ActivityScenario.launch(ActivityBoris::class.java).use {
            composeTestRule.waitForIdle()
            composeTestRule
                .onNodeWithTag(FAVOURITES_FILTER_TEST_TAG)
                .assertIsNotSelected()
                .assertIsNotEnabled()
            composeTestRule
                .onNodeWithTag(PersonCatalog.soundsFor(PersonType.BORIS).first().testTag)
                .assertIsDisplayed()
        }
    }

    private fun startSound(): ShadowMediaPlayer {
        composeTestRule.waitForIdle()
        val sound = PersonCatalog.soundsFor(PersonType.THERESA).first()
        composeTestRule.onNodeWithTag(sound.testTag).performClick()
        composeTestRule.waitForIdle()

        val player =
            mediaPlayers.lastOrNull()
                ?: throw AssertionError("Expected the sound button to create a MediaPlayer")
        return player.also {
            assertEquals(ShadowMediaPlayer.State.STARTED, it.state)
        }
    }

    private fun assertReleased(player: ShadowMediaPlayer) {
        assertEquals(ShadowMediaPlayer.State.END, player.state)
    }

    private fun waitUntil(condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + 5_000
        while (!condition()) {
            if (System.currentTimeMillis() > deadline) {
                throw AssertionError("Timed out waiting for condition")
            }
            Thread.sleep(10)
        }
    }
}

private class SaveConcurrencyProbe {
    val firstStarted = CountDownLatch(1)
    val releaseFirst = CountDownLatch(1)
    val activeWrites = AtomicInteger(0)
    val maxActiveWrites = AtomicInteger(0)
    val increments = AtomicInteger(0)
    val updates = AtomicInteger(0)
    val resolver = mockk<ContentResolver>(relaxed = true)

    init {
        every {
            resolver.query(any(), any(), any(), any(), any())
        } returns null
        every { resolver.insert(any(), any()) } answers {
            Uri.parse(
                "content://media/external/audio/media/${increments.incrementAndGet()}",
            )
        }
        every { resolver.openOutputStream(any()) } answers {
            val active = activeWrites.incrementAndGet()
            maxActiveWrites.updateAndGet { maxOf(it, active) }
            try {
                if (increments.get() == 1) {
                    firstStarted.countDown()
                    releaseFirst.await(5, TimeUnit.SECONDS)
                }
                ByteArrayOutputStream()
            } finally {
                activeWrites.decrementAndGet()
            }
        }
        every { resolver.update(any(), any(), null, null) } answers {
            updates.incrementAndGet()
            1
        }
    }
}
