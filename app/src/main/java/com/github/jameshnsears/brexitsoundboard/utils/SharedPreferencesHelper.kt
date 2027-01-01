package com.github.jameshnsears.brexitsoundboard.utils

import android.content.Context
import android.content.SharedPreferences

object SharedPreferencesHelper {
    private const val SHARED_PREFERENCES_NAME = "BrexitSoundboard"
    const val SELECTED_BUTTONID_BORIS = "currentBorisButtonId"
    const val SELECTED_BUTTONID_LIAM = "currentLiamButtonId"
    const val SELECTED_BUTTONID_DAVID = "currentDavidButtonId"
    const val SELECTED_BUTTONID_THERESA = "currentTheresaButtonId"
    const val SELECTED_BUTTONID_JACOB = "currentJacobButtonId"
    const val FAVOURITE_SOUND_IDS = "favouriteSoundIds"
    const val FAVOURITES_FILTER_BORIS = "favouritesFilterBoris"
    const val FAVOURITES_FILTER_LIAM = "favouritesFilterLiam"
    const val FAVOURITES_FILTER_DAVID = "favouritesFilterDavid"
    const val FAVOURITES_FILTER_THERESA = "favouritesFilterTheresa"
    const val FAVOURITES_FILTER_JACOB = "favouritesFilterJacob"

    fun getSharedPreferences(context: Context): SharedPreferences =
        context.getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE)
}
