package com.github.jameshnsears.brexitsoundboard.ui.person

import android.content.Context
import androidx.core.content.edit
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.jameshnsears.brexitsoundboard.ui.home.PersonType
import com.github.jameshnsears.brexitsoundboard.utils.SharedPreferencesHelper
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FavouritesStoreTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val preferences = SharedPreferencesHelper.getSharedPreferences(context)
    private val soundId = PersonCatalog.soundsFor(PersonType.THERESA).first().testTag

    @Before
    fun setUp() {
        preferences.edit(commit = true) { clear() }
    }

    @After
    fun tearDown() {
        preferences.edit(commit = true) { clear() }
    }

    @Test
    fun favouritePersistsAcrossStoreInstances() {
        val firstStore = FavouritesStore(context)
        assertTrue(firstStore.favouriteSoundIds.value.isEmpty())

        firstStore.toggle(soundId)
        assertEquals(setOf(soundId), firstStore.favouriteSoundIds.value)

        val reopenedStore = FavouritesStore(context)
        assertEquals(setOf(soundId), reopenedStore.favouriteSoundIds.value)

        reopenedStore.toggle(soundId)
        val reopenedAfterRemoval = FavouritesStore(context)
        assertTrue(reopenedAfterRemoval.favouriteSoundIds.value.isEmpty())
    }

    @Test
    fun unknownStoredAndToggledIdsAreIgnored() {
        preferences.edit(commit = true) {
            putStringSet(
                SharedPreferencesHelper.FAVOURITE_SOUND_IDS,
                setOf(soundId, "removed_sound"),
            )
        }
        val store = FavouritesStore(context)

        assertEquals(setOf(soundId), store.favouriteSoundIds.value)

        store.toggle("removed_sound")
        assertEquals(setOf(soundId), store.favouriteSoundIds.value)
        assertEquals(setOf(soundId), FavouritesStore(context).favouriteSoundIds.value)
    }

    @Test
    fun togglingFavouritePreservesOtherPreferences() {
        preferences.edit(commit = true) {
            putInt(SharedPreferencesHelper.SELECTED_BUTTONID_THERESA, 2)
        }
        val store = FavouritesStore(context)

        store.toggle(soundId)

        assertEquals(
            2,
            preferences.getInt(SharedPreferencesHelper.SELECTED_BUTTONID_THERESA, 0),
        )
    }
}
