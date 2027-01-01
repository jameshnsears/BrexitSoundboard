@file:Suppress("FunctionNaming")

package com.github.jameshnsears.brexitsoundboard.ui.home

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.github.jameshnsears.brexitsoundboard.ui.theme.BrexitSoundboardTheme
import na.brexitsoundboard.BuildConfig
import na.brexitsoundboard.R

@Suppress("UnusedPrivateMember")
@Preview(showBackground = true, name = "Light")
@Composable
private fun HomeScreenPreview() {
    HomeScreenPreviewContent(darkTheme = false)
}

@Suppress("UnusedPrivateMember")
@Preview(
    showBackground = true,
    name = "Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun HomeScreenDarkPreview() {
    HomeScreenPreviewContent(darkTheme = true)
}

@Composable
private fun HomeScreenPreviewContent(darkTheme: Boolean) {
    BrexitSoundboardTheme(darkTheme = darkTheme) {
        HomeScreen(
            uiState =
                HomeCatalog.buildUiState(
                    portraitIndices = HomeCatalog.defaultIndices(),
                    versionText =
                        stringResource(
                            R.string.footer_version,
                            BuildConfig.VERSION_NAME,
                            BuildConfig.GIT_HASH,
                        ),
                ),
            onPersonClick = {},
            onNameClick = {},
            onFooterLinkClick = {},
        )
    }
}
