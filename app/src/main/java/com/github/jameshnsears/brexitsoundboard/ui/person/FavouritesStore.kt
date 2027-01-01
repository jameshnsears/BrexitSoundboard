package com.github.jameshnsears.brexitsoundboard.ui.person

import android.content.Context
import androidx.core.content.edit
import com.github.jameshnsears.brexitsoundboard.utils.SharedPreferencesHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FavouritesStore(
    context: Context,
    private val knownSoundIds: Set<String> = PersonCatalog.allSoundIds,
) {
    private val sharedPreferences =
        SharedPreferencesHelper.getSharedPreferences(context.applicationContext)
    private val _favouriteSoundIds = MutableStateFlow(readFavouriteSoundIds())
    val favouriteSoundIds: StateFlow<Set<String>> = _favouriteSoundIds.asStateFlow()

    fun toggle(soundId: String) {
        if (soundId !in knownSoundIds) return

        val updated = _favouriteSoundIds.value.toMutableSet()
        if (!updated.add(soundId)) {
            updated.remove(soundId)
        }
        val updatedSet = updated.toSet()
        _favouriteSoundIds.value = updatedSet
        sharedPreferences.edit {
            putStringSet(SharedPreferencesHelper.FAVOURITE_SOUND_IDS, updatedSet)
        }
    }

    private fun readFavouriteSoundIds(): Set<String> =
        sharedPreferences
            .getStringSet(SharedPreferencesHelper.FAVOURITE_SOUND_IDS, emptySet())
            .orEmpty()
            .filterTo(mutableSetOf()) { it in knownSoundIds }
}
