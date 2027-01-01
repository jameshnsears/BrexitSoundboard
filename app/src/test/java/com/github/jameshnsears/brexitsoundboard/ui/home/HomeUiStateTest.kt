package com.github.jameshnsears.brexitsoundboard.ui.home

import na.brexitsoundboard.R
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeUiStateTest {
    @Test
    fun nextPortraitIndexAdvancesAndWraps() {
        assertEquals(1, nextPortraitIndex(currentIndex = 0, portraitCount = 11))
        assertEquals(10, nextPortraitIndex(currentIndex = 9, portraitCount = 11))
        assertEquals(0, nextPortraitIndex(currentIndex = 10, portraitCount = 11))
        assertEquals(0, nextPortraitIndex(currentIndex = 0, portraitCount = 0))
    }

    @Test
    fun normalizePortraitIndexHandlesLegacyResourceIds() {
        assertEquals(0, normalizePortraitIndex(storedValue = 2131230900, portraitCount = 11))
        assertEquals(0, normalizePortraitIndex(storedValue = -1, portraitCount = 5))
        assertEquals(0, normalizePortraitIndex(storedValue = 5, portraitCount = 5))
        assertEquals(3, normalizePortraitIndex(storedValue = 3, portraitCount = 5))
    }

    @Test
    fun homeCatalogMatchesAllPortraitsAndJacobContentDescription() {
        assertEquals(5, HomeCatalog.people.size)
        assertEquals(11, HomeCatalog.definitionFor(PersonType.BORIS).portraitResIds.size)
        assertEquals(6, HomeCatalog.definitionFor(PersonType.LIAM).portraitResIds.size)
        assertEquals(4, HomeCatalog.definitionFor(PersonType.DAVID).portraitResIds.size)
        assertEquals(3, HomeCatalog.definitionFor(PersonType.JACOB).portraitResIds.size)
        assertEquals(5, HomeCatalog.definitionFor(PersonType.THERESA).portraitResIds.size)
        assertEquals(
            R.string.button_jacob,
            HomeCatalog.definitionFor(PersonType.JACOB).contentDescriptionResId,
        )
    }

    @Test
    fun portraitResIdForUsesStoredIndexAndNormalizesOutOfRangeValues() {
        assertEquals(R.drawable.theresa03, HomeCatalog.portraitResIdFor(PersonType.THERESA, 3))
        assertEquals(R.drawable.theresa00, HomeCatalog.portraitResIdFor(PersonType.THERESA, 5))
        assertEquals(R.drawable.boris00, HomeCatalog.portraitResIdFor(PersonType.BORIS, 2131230900))
        assertEquals(R.drawable.boris00, HomeCatalog.portraitResIdFor(PersonType.BORIS, -1))
    }

    @Test
    fun buildUiStateNormalizesOutOfRangeIndices() {
        val state =
            HomeCatalog.buildUiState(
                portraitIndices =
                    mapOf(
                        PersonType.BORIS to 2131230999,
                        PersonType.THERESA to 2,
                    ),
                versionText = "1.13.0/abc123",
            )
        val boris = state.people.first { it.type == PersonType.BORIS }
        val theresa = state.people.first { it.type == PersonType.THERESA }

        assertEquals(0, boris.portraitIndex)
        assertEquals(R.drawable.boris00, boris.portraitResId)
        assertEquals(2, theresa.portraitIndex)
        assertEquals(R.drawable.theresa02, theresa.portraitResId)
        assertEquals("1.13.0/abc123", state.versionText)
    }
}
