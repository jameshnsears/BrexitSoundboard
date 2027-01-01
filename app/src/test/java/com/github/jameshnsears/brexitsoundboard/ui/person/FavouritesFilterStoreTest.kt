package com.github.jameshnsears.brexitsoundboard.ui.person

import android.content.Context
import androidx.core.content.edit
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.jameshnsears.brexitsoundboard.utils.SharedPreferencesHelper
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FavouritesFilterStoreTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val preferences = SharedPreferencesHelper.getSharedPreferences(context)
    private val theresaKey = SharedPreferencesHelper.FAVOURITES_FILTER_THERESA
    private val borisKey = SharedPreferencesHelper.FAVOURITES_FILTER_BORIS

    @Before
    fun setUp() {
        preferences.edit(commit = true) { clear() }
    }

    @After
    fun tearDown() {
        preferences.edit(commit = true) { clear() }
    }

    @Test
    fun selectionPersistsOverDefault() {
        val store = FavouritesFilterStore(context, theresaKey, defaultSelected = true)
        assertTrue(store.selected.value)

        store.setSelected(false)
        assertFalse(store.selected.value)

        val reopened = FavouritesFilterStore(context, theresaKey, defaultSelected = true)
        assertFalse(reopened.selected.value)
    }

    @Test
    fun eachPersonHasIndependentSelection() {
        val theresaStore = FavouritesFilterStore(context, theresaKey, defaultSelected = false)
        val borisStore = FavouritesFilterStore(context, borisKey, defaultSelected = false)

        theresaStore.setSelected(true)

        assertTrue(theresaStore.selected.value)
        assertFalse(borisStore.selected.value)
        assertTrue(FavouritesFilterStore(context, theresaKey, false).selected.value)
        assertFalse(FavouritesFilterStore(context, borisKey, false).selected.value)
    }
}
