package com.github.jameshnsears.brexitsoundboard.ui.home

import android.app.Activity
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.github.jameshnsears.brexitsoundboard.person.ActivityBoris
import com.github.jameshnsears.brexitsoundboard.person.ActivityDavid
import com.github.jameshnsears.brexitsoundboard.person.ActivityJacob
import com.github.jameshnsears.brexitsoundboard.person.ActivityLiam
import com.github.jameshnsears.brexitsoundboard.person.ActivityTheresa
import com.github.jameshnsears.brexitsoundboard.utils.SharedPreferencesHelper
import na.brexitsoundboard.R

enum class PersonType {
    BORIS,
    LIAM,
    DAVID,
    JACOB,
    THERESA,
}

@Immutable
data class PersonDefinition(
    val type: PersonType,
    @param:StringRes val shortNameResId: Int,
    @param:StringRes val nameResId: Int,
    @param:StringRes val contentDescriptionResId: Int,
    val portraitResIds: List<Int>,
    val wikipediaUrl: String,
    val targetActivityClass: Class<out Activity>,
    val preferenceKey: String,
    val favouritesFilterPreferenceKey: String,
    val testTag: String,
)

@Immutable
data class PersonCardUiState(
    val type: PersonType,
    @param:StringRes val shortNameResId: Int,
    @param:StringRes val nameResId: Int,
    @param:StringRes val contentDescriptionResId: Int,
    @param:DrawableRes val portraitResId: Int,
    val portraitIndex: Int,
    val portraitCount: Int,
    val wikipediaUrl: String,
    val targetActivityClass: Class<out Activity>,
    val testTag: String,
)

@Immutable
data class HomeUiState(
    val people: List<PersonCardUiState>,
    val versionText: String,
)

object HomeCatalog {
    const val GITHUB_URL = "https://github.com/jameshnsears/brexitsoundboard"

    val people: List<PersonDefinition> =
        listOf(
            PersonDefinition(
                type = PersonType.BORIS,
                shortNameResId = R.string.speaker_boris_name,
                nameResId = R.string.button_boris,
                contentDescriptionResId = R.string.button_boris,
                portraitResIds =
                    listOf(
                        R.drawable.boris00,
                        R.drawable.boris01,
                        R.drawable.boris02,
                        R.drawable.boris03,
                        R.drawable.boris04,
                        R.drawable.boris05,
                        R.drawable.boris06,
                        R.drawable.boris07,
                        R.drawable.boris08,
                        R.drawable.boris09,
                        R.drawable.boris10,
                    ),
                wikipediaUrl = "https://en.wikipedia.org/wiki/Boris_Johnson",
                targetActivityClass = ActivityBoris::class.java,
                preferenceKey = SharedPreferencesHelper.SELECTED_BUTTONID_BORIS,
                favouritesFilterPreferenceKey = SharedPreferencesHelper.FAVOURITES_FILTER_BORIS,
                testTag = "portrait_boris",
            ),
            PersonDefinition(
                type = PersonType.LIAM,
                shortNameResId = R.string.speaker_liam_name,
                nameResId = R.string.button_liam,
                contentDescriptionResId = R.string.button_liam,
                portraitResIds =
                    listOf(
                        R.drawable.liam00,
                        R.drawable.liam01,
                        R.drawable.liam02,
                        R.drawable.liam03,
                        R.drawable.liam04,
                        R.drawable.liam05,
                    ),
                wikipediaUrl = "https://en.wikipedia.org/wiki/Liam_Fox",
                targetActivityClass = ActivityLiam::class.java,
                preferenceKey = SharedPreferencesHelper.SELECTED_BUTTONID_LIAM,
                favouritesFilterPreferenceKey = SharedPreferencesHelper.FAVOURITES_FILTER_LIAM,
                testTag = "portrait_liam",
            ),
            PersonDefinition(
                type = PersonType.DAVID,
                shortNameResId = R.string.speaker_david_name,
                nameResId = R.string.button_david,
                contentDescriptionResId = R.string.button_david,
                portraitResIds =
                    listOf(
                        R.drawable.david00,
                        R.drawable.david01,
                        R.drawable.david02,
                        R.drawable.david03,
                    ),
                wikipediaUrl = "https://en.wikipedia.org/wiki/David_Davis_(British_politician)",
                targetActivityClass = ActivityDavid::class.java,
                preferenceKey = SharedPreferencesHelper.SELECTED_BUTTONID_DAVID,
                favouritesFilterPreferenceKey = SharedPreferencesHelper.FAVOURITES_FILTER_DAVID,
                testTag = "portrait_david",
            ),
            PersonDefinition(
                type = PersonType.JACOB,
                shortNameResId = R.string.speaker_jacob_name,
                nameResId = R.string.button_jacob,
                contentDescriptionResId = R.string.button_jacob,
                portraitResIds =
                    listOf(
                        R.drawable.mogg00,
                        R.drawable.mogg01,
                        R.drawable.mogg02,
                    ),
                wikipediaUrl = "https://en.wikipedia.org/wiki/Jacob_Rees-Mogg",
                targetActivityClass = ActivityJacob::class.java,
                preferenceKey = SharedPreferencesHelper.SELECTED_BUTTONID_JACOB,
                favouritesFilterPreferenceKey = SharedPreferencesHelper.FAVOURITES_FILTER_JACOB,
                testTag = "portrait_jacob",
            ),
            PersonDefinition(
                type = PersonType.THERESA,
                shortNameResId = R.string.speaker_theresa_name,
                nameResId = R.string.button_theresa,
                contentDescriptionResId = R.string.button_theresa,
                portraitResIds =
                    listOf(
                        R.drawable.theresa00,
                        R.drawable.theresa01,
                        R.drawable.theresa02,
                        R.drawable.theresa03,
                        R.drawable.theresa04,
                    ),
                wikipediaUrl = "https://en.wikipedia.org/wiki/Theresa_May",
                targetActivityClass = ActivityTheresa::class.java,
                preferenceKey = SharedPreferencesHelper.SELECTED_BUTTONID_THERESA,
                favouritesFilterPreferenceKey = SharedPreferencesHelper.FAVOURITES_FILTER_THERESA,
                testTag = "portrait_theresa",
            ),
        )

    fun definitionFor(type: PersonType): PersonDefinition = people.first { it.type == type }

    fun portraitResIdFor(
        type: PersonType,
        storedIndex: Int,
    ): Int {
        val definition = definitionFor(type)
        val safeIndex =
            normalizePortraitIndex(
                storedValue = storedIndex,
                portraitCount = definition.portraitResIds.size,
            )
        return definition.portraitResIds[safeIndex]
    }

    fun defaultIndices(): Map<PersonType, Int> = people.associate { it.type to 0 }

    fun buildUiState(
        portraitIndices: Map<PersonType, Int>,
        versionText: String,
    ): HomeUiState =
        HomeUiState(
            people =
                people.map { person ->
                    val safeIndex =
                        normalizePortraitIndex(
                            storedValue = portraitIndices[person.type] ?: 0,
                            portraitCount = person.portraitResIds.size,
                        )
                    PersonCardUiState(
                        type = person.type,
                        shortNameResId = person.shortNameResId,
                        nameResId = person.nameResId,
                        contentDescriptionResId = person.contentDescriptionResId,
                        portraitResId = person.portraitResIds[safeIndex],
                        portraitIndex = safeIndex,
                        portraitCount = person.portraitResIds.size,
                        wikipediaUrl = person.wikipediaUrl,
                        targetActivityClass = person.targetActivityClass,
                        testTag = person.testTag,
                    )
                },
            versionText = versionText,
        )
}

fun nextPortraitIndex(
    currentIndex: Int,
    portraitCount: Int,
): Int {
    if (portraitCount <= 0) {
        return 0
    }
    val normalized = normalizePortraitIndex(currentIndex, portraitCount)
    return if (normalized < portraitCount - 1) normalized + 1 else 0
}

fun normalizePortraitIndex(
    storedValue: Int,
    portraitCount: Int,
): Int = if (storedValue in 0 until portraitCount) storedValue else 0
