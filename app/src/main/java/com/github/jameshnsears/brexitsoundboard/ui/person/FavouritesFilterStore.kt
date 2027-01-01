package com.github.jameshnsears.brexitsoundboard.ui.person

import android.content.Context
import androidx.core.content.edit
import com.github.jameshnsears.brexitsoundboard.utils.SharedPreferencesHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FavouritesFilterStore(
    context: Context,
    private val preferenceKey: String,
    defaultSelected: Boolean,
) {
    private val sharedPreferences =
        SharedPreferencesHelper.getSharedPreferences(context.applicationContext)
    private val _selected =
        MutableStateFlow(
            if (sharedPreferences.contains(preferenceKey)) {
                sharedPreferences.getBoolean(preferenceKey, false)
            } else {
                defaultSelected
            },
        )
    val selected: StateFlow<Boolean> = _selected.asStateFlow()

    fun setSelected(selected: Boolean) {
        if (_selected.value == selected) return

        _selected.value = selected
        sharedPreferences.edit {
            putBoolean(preferenceKey, selected)
        }
    }
}
