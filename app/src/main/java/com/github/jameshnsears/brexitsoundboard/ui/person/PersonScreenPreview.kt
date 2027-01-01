@file:Suppress("FunctionNaming")

package com.github.jameshnsears.brexitsoundboard.ui.person

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.github.jameshnsears.brexitsoundboard.ui.home.HomeCatalog
import com.github.jameshnsears.brexitsoundboard.ui.home.PersonType
import com.github.jameshnsears.brexitsoundboard.ui.theme.BrexitSoundboardTheme

@Suppress("UnusedPrivateMember")
@Preview(showBackground = true, name = "Boris")
@Composable
private fun PersonScreenBorisPreview() {
    PersonScreenPreviewContent(PersonType.BORIS)
}

@Suppress("UnusedPrivateMember")
@Preview(showBackground = true, name = "Liam")
@Composable
private fun PersonScreenLiamPreview() {
    PersonScreenPreviewContent(PersonType.LIAM)
}

@Suppress("UnusedPrivateMember")
@Preview(showBackground = true, name = "David")
@Composable
private fun PersonScreenDavidPreview() {
    PersonScreenPreviewContent(PersonType.DAVID)
}

@Suppress("UnusedPrivateMember")
@Preview(showBackground = true, name = "Jacob")
@Composable
private fun PersonScreenJacobPreview() {
    PersonScreenPreviewContent(PersonType.JACOB)
}

@Suppress("UnusedPrivateMember")
@Preview(showBackground = true, name = "Theresa")
@Composable
private fun PersonScreenTheresaPreview() {
    PersonScreenPreviewContent(PersonType.THERESA)
}

@Suppress("UnusedPrivateMember")
@Preview(
    showBackground = true,
    name = "Theresa (Dark)",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun PersonScreenTheresaDarkPreview() {
    PersonScreenPreviewContent(PersonType.THERESA, darkTheme = true)
}

@Composable
private fun PersonScreenPreviewContent(
    personType: PersonType,
    darkTheme: Boolean = false,
) {
    BrexitSoundboardTheme(darkTheme = darkTheme) {
        PersonScreen(
            header = PersonHeaderState(HomeCatalog.definitionFor(personType).nameResId),
            sounds = PersonCatalog.soundsFor(personType),
            favourites = FavouritesState(),
            actions = PersonActions(),
        )
    }
}
