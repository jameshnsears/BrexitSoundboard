@file:Suppress("FunctionNaming")

package com.github.jameshnsears.brexitsoundboard.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import na.brexitsoundboard.R

private val ScreenHorizontalMargin = 16.dp
private val ContentPadding = 5.dp
private val ScrollbarInset = 4.dp
private val SectionTopMargin = 16.dp

// Fixed height for every portrait card, whatever the portrait's aspect ratio:
// cycling portraits never changes the layout height, and each image crops from
// the top centre so faces and heads stay in frame.
private val PortraitHeight = 240.dp
private val SpeakerLabelTopPadding = 8.dp
private const val PORTRAIT_PRESSED_SCALE = 0.96f
private val FooterItemPadding = 5.dp
private val GithubLogoSize = 36.dp

const val HOME_SCROLL_TEST_TAG = "home_scroll"
const val HOME_TITLE_TEST_TAG = "home_title"
const val FOOTER_VERSION_TEST_TAG = "footer_version"
const val FOOTER_GITHUB_TEST_TAG = "footer_github"

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onPersonClick: (PersonCardUiState) -> Unit,
    onNameClick: (String) -> Unit,
    onFooterLinkClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    Scaffold(
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
                HomeFooter(
                    versionText = uiState.versionText,
                    onFooterLinkClick = onFooterLinkClick,
                    modifier = Modifier.navigationBarsPadding(),
                )
            }
        },
        modifier = modifier,
    ) { contentPadding ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(contentPadding),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(
                            start = ScreenHorizontalMargin,
                            end = ScreenHorizontalMargin + ScrollbarInset,
                        ).testTag(HOME_SCROLL_TEST_TAG)
                        .verticalScroll(scrollState)
                        .padding(ContentPadding),
            ) {
                Text(
                    text = stringResource(R.string.home_title),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    style =
                        MaterialTheme.typography.headlineMediumEmphasized.copy(
                            platformStyle = PlatformTextStyle(includeFontPadding = true),
                        ),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(top = SectionTopMargin)
                            .testTag(HOME_TITLE_TEST_TAG),
                )
                uiState.people.forEach { person ->
                    PersonSection(
                        person = person,
                        onPortraitClick = { onPersonClick(person) },
                        onNameClick = { onNameClick(person.wikipediaUrl) },
                        modifier = Modifier.padding(top = SectionTopMargin),
                    )
                }
            }
        }
    }
}

@Composable
fun PersonSection(
    person: PersonCardUiState,
    onPortraitClick: () -> Unit,
    onNameClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        PortraitButton(
            portraitResId = person.portraitResId,
            contentDescription = stringResource(person.contentDescriptionResId),
            onClick = onPortraitClick,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .testTag(person.testTag),
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable(role = Role.Button, onClick = onNameClick)
                    .padding(top = SpeakerLabelTopPadding),
        ) {
            Text(
                text = stringResource(person.nameResId),
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center,
                style =
                    MaterialTheme.typography.titleMedium.copy(
                        platformStyle = PlatformTextStyle(includeFontPadding = true),
                    ),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun PortraitButton(
    portraitResId: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by
        animateFloatAsState(
            targetValue = if (pressed) PORTRAIT_PRESSED_SCALE else 1f,
            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
            label = "portraitPressScale",
        )
    Card(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = MaterialTheme.shapes.extraExtraLarge,
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        modifier =
            modifier
                .height(PortraitHeight)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                },
    ) {
        Image(
            painter = painterResource(id = portraitResId),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
fun HomeFooter(
    versionText: String,
    onFooterLinkClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = FooterItemPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = versionText,
            color = MaterialTheme.colorScheme.secondary,
            style =
                MaterialTheme.typography.labelLargeEmphasized.copy(
                    platformStyle = PlatformTextStyle(includeFontPadding = true),
                ),
            modifier =
                Modifier
                    .minimumInteractiveComponentSize()
                    .padding(FooterItemPadding)
                    .testTag(FOOTER_VERSION_TEST_TAG),
        )
        Box(
            contentAlignment = Alignment.CenterEnd,
            modifier =
                Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(role = Role.Button, onClick = onFooterLinkClick)
                    .testTag(FOOTER_GITHUB_TEST_TAG),
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_github_logo),
                contentDescription = stringResource(R.string.footer_github),
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
                modifier =
                    Modifier
                        .size(GithubLogoSize)
                        .padding(FooterItemPadding),
            )
        }
    }
}
