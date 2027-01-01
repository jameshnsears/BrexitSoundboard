@file:Suppress("FunctionNaming")

package com.github.jameshnsears.brexitsoundboard.ui.person

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.jameshnsears.brexitsoundboard.ui.home.HomeCatalog
import na.brexitsoundboard.R

private val ScreenHorizontalMargin = 16.dp

// The old ScrollView (scrollbarStyle="insideInset") reserved 4dp on the end side for its
// scrollbar, so content was inset further on the right; mirror that asymmetry.
private val ScrollbarInset = 4.dp
private val ContentPadding = 5.dp
private val RowSpacing = 10.dp
private val RowBottomMargin = 12.dp
private val FilterTopMargin = 4.dp
private val FilterBottomMargin = 8.dp
private val FilterIconSize = 18.dp
private val AvatarSize = 36.dp
private val AvatarBorderWidth = 1.dp
private val EmptyStateVerticalPadding = 24.dp
private val EmptyStateHorizontalPadding = 16.dp
private val EmptyStateIconSize = 32.dp
private val EmptyStateTitleTopPadding = 12.dp
private val EmptyStateBodyTopPadding = 4.dp
private const val CHIP_STAR_SELECTED_SCALE = 1.08f
private const val DISABLED_ALPHA = 0.38f

const val PERSON_SCROLL_TEST_TAG = "person_scroll"
const val BACK_BUTTON_TEST_TAG = "back"
const val PERSON_NAME_TEST_TAG = "person_name"
const val FAVOURITES_FILTER_TEST_TAG = "favourites_filter"
const val SOUND_ACTION_RINGTONE_TEST_TAG = "sound_action_ringtone"
const val SOUND_ACTION_NOTIFICATION_TEST_TAG = "sound_action_notification"
const val SOUND_ACTION_ALARM_TEST_TAG = "sound_action_alarm"
const val SOUND_ACTION_SHARE_TEST_TAG = "sound_action_share"

internal val LocalPersonSnackbarHostState =
    staticCompositionLocalOf<SnackbarHostState?> { null }

enum class SoundAction {
    RINGTONE,
    NOTIFICATION,
    ALARM,
    SHARE,
}

@Immutable
data class PersonHeaderState(
    @param:StringRes val nameResId: Int,
    @param:DrawableRes val avatarResId: Int? = null,
)

@Immutable
data class FavouritesState(
    val soundIds: Set<String> = emptySet(),
    val filterSelected: Boolean = false,
)

@Immutable
data class SoundPlaybackUiState(
    val soundTag: String? = null,
    val playbackId: Long = 0L,
    val durationMillis: Long = 0L,
)

@Immutable
data class PersonActions(
    val onSoundClick: (SoundButtonUiState) -> Unit = {},
    val onFavouriteClick: (SoundButtonUiState) -> Unit = {},
    val onSoundAction: (SoundButtonUiState, SoundAction) -> Unit = { _, _ -> },
    val onFilterSelectedChange: (Boolean) -> Unit = {},
    val onBackClick: () -> Unit = {},
)

@Composable
fun PersonScreen(
    header: PersonHeaderState,
    sounds: List<SoundButtonUiState>,
    favourites: FavouritesState,
    actions: PersonActions,
    playback: SoundPlaybackUiState = SoundPlaybackUiState(),
) {
    val snackbarHostState =
        LocalPersonSnackbarHostState.current ?: remember { SnackbarHostState() }
    val favouriteCount =
        remember(sounds, favourites.soundIds) {
            sounds.count { it.testTag in favourites.soundIds }
        }
    val hasFavourites = favouriteCount > 0
    LaunchedEffect(hasFavourites, favourites.filterSelected) {
        if (!hasFavourites && favourites.filterSelected) {
            actions.onFilterSelectedChange(false)
        }
    }
    val filterActive = favourites.filterSelected && hasFavourites
    val visibleSounds =
        remember(sounds, favourites.soundIds, filterActive) {
            if (filterActive) {
                sounds.filter { it.testTag in favourites.soundIds }
            } else {
                sounds
            }
        }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PersonTopBar(
                header = header,
                onBackClick = actions.onBackClick,
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
    ) { contentPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(contentPadding)
                    .consumeWindowInsets(contentPadding),
        ) {
            FavouritesFilter(
                selected = filterActive,
                enabled = hasFavourites,
                favouriteCount = favouriteCount,
                onSelectedChange = actions.onFilterSelectedChange,
            )
            PersonSoundList(
                visibleSounds = visibleSounds,
                favouriteSoundIds = favourites.soundIds,
                playback = playback,
                actions = actions,
            )
        }
    }
}

@Composable
private fun ColumnScope.PersonSoundList(
    visibleSounds: List<SoundButtonUiState>,
    favouriteSoundIds: Set<String>,
    playback: SoundPlaybackUiState,
    actions: PersonActions,
) {
    LazyColumn(
        modifier =
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(
                    start = ScreenHorizontalMargin,
                    end = ScreenHorizontalMargin + ScrollbarInset,
                ).testTag(PERSON_SCROLL_TEST_TAG),
        contentPadding = PaddingValues(ContentPadding),
    ) {
        if (visibleSounds.isEmpty()) {
            item(key = "empty") {
                EmptyPersonState(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(top = EmptyStateVerticalPadding),
                )
            }
        } else {
            itemsIndexed(
                items = visibleSounds,
                key = { _, sound -> sound.testTag },
            ) { index, sound ->
                val isLast = index == visibleSounds.lastIndex
                val isPlaying = playback.soundTag == sound.testTag
                SoundRow(
                    sound = sound,
                    isFavourite = sound.testTag in favouriteSoundIds,
                    playback =
                        SoundRowPlayback(
                            isPlaying = isPlaying,
                            playbackId = if (isPlaying) playback.playbackId else 0L,
                            durationMillis = if (isPlaying) playback.durationMillis else 0L,
                        ),
                    actions = actions,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(top = RowSpacing)
                            .then(
                                if (isLast) {
                                    Modifier.padding(bottom = RowBottomMargin)
                                } else {
                                    Modifier
                                },
                            ),
                )
            }
        }
    }
}

@Composable
private fun FavouritesFilter(
    selected: Boolean,
    enabled: Boolean,
    favouriteCount: Int,
    onSelectedChange: (Boolean) -> Unit,
) {
    val starScale by
        animateFloatAsState(
            targetValue = if (selected) CHIP_STAR_SELECTED_SCALE else 1f,
            animationSpec =
                spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            label = "favouritesChipStarScale",
        )
    Row(
        horizontalArrangement = Arrangement.Start,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    start = ScreenHorizontalMargin,
                    end = ScreenHorizontalMargin + ScrollbarInset,
                    top = FilterTopMargin,
                    bottom = FilterBottomMargin,
                ),
    ) {
        FavouritesChip(
            selected = selected,
            enabled = enabled,
            favouriteCount = favouriteCount,
            starScale = starScale,
            onSelectedChange = onSelectedChange,
        )
    }
}

@Composable
private fun FavouritesChip(
    selected: Boolean,
    enabled: Boolean,
    favouriteCount: Int,
    starScale: Float,
    onSelectedChange: (Boolean) -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = { onSelectedChange(!selected) },
        shapes =
            FilterChipDefaults.shapes(
                shape = MaterialTheme.shapes.medium,
                selectedShape = MaterialTheme.shapes.largeIncreased,
                pressedShape = MaterialTheme.shapes.large,
            ),
        enabled = enabled,
        label = {
            Text(
                text =
                    if (favouriteCount > 0) {
                        stringResource(R.string.favourites_filter_count, favouriteCount)
                    } else {
                        stringResource(R.string.favourites_filter)
                    },
                style = MaterialTheme.typography.labelLargeEmphasized,
            )
        },
        leadingIcon = {
            Icon(
                painter = painterResource(id = R.drawable.ic_star),
                contentDescription = null,
                modifier =
                    Modifier
                        .size(FilterIconSize)
                        .graphicsLayer {
                            scaleX = starScale
                            scaleY = starScale
                        },
            )
        },
        colors = favouritesChipColors(selected = selected, enabled = enabled),
        border =
            FilterChipDefaults.filterChipBorder(
                enabled = enabled,
                selected = selected,
                borderColor = MaterialTheme.colorScheme.outlineVariant,
                selectedBorderColor = Color.Transparent,
                disabledBorderColor =
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = DISABLED_ALPHA),
            ),
        modifier = Modifier.testTag(FAVOURITES_FILTER_TEST_TAG),
    )
}

@Composable
private fun favouritesChipColors(
    selected: Boolean,
    enabled: Boolean,
): SelectableChipColors {
    val colorScheme = MaterialTheme.colorScheme
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val containerColor by
        animateColorAsState(
            targetValue =
                when {
                    !enabled -> colorScheme.surfaceContainer
                    selected -> colorScheme.primary
                    else -> colorScheme.surfaceContainerHigh
                },
            animationSpec = effectsSpec,
            label = "favouritesChipContainer",
        )
    val contentColor by
        animateColorAsState(
            targetValue =
                when {
                    !enabled -> colorScheme.onSurface.copy(alpha = DISABLED_ALPHA)
                    selected -> colorScheme.onPrimary
                    else -> colorScheme.onSurfaceVariant
                },
            animationSpec = effectsSpec,
            label = "favouritesChipContent",
        )
    return FilterChipDefaults.filterChipColors(
        containerColor = containerColor,
        labelColor = contentColor,
        iconColor = contentColor,
        disabledContainerColor = containerColor,
        disabledLabelColor = contentColor,
        disabledLeadingIconColor = contentColor,
        disabledTrailingIconColor = contentColor,
        selectedContainerColor = containerColor,
        disabledSelectedContainerColor = containerColor,
        selectedLabelColor = contentColor,
        selectedLeadingIconColor = contentColor,
        selectedTrailingIconColor = contentColor,
    )
}

@Composable
private fun PersonTopBar(
    header: PersonHeaderState,
    onBackClick: () -> Unit,
) {
    val avatarResId = header.avatarResId ?: resolvePersonAvatarResId(header.nameResId)
    TopAppBar(
        title = {
            Text(
                text = stringResource(header.nameResId),
                color = MaterialTheme.colorScheme.secondary,
                style =
                    MaterialTheme.typography.titleMediumEmphasized.copy(
                        platformStyle = PlatformTextStyle(includeFontPadding = true),
                    ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag(PERSON_NAME_TEST_TAG),
            )
        },
        navigationIcon = {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.testTag(BACK_BUTTON_TEST_TAG),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        },
        actions = {
            if (avatarResId != null) {
                PersonAvatar(
                    avatarResId = avatarResId,
                    modifier = Modifier.padding(end = ScreenHorizontalMargin),
                )
            }
        },
        colors =
            TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
                scrolledContainerColor = MaterialTheme.colorScheme.background,
                navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                titleContentColor = MaterialTheme.colorScheme.secondary,
                actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                subtitleContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
    )
}

@Composable
private fun PersonAvatar(
    @DrawableRes avatarResId: Int,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(id = avatarResId),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier =
            modifier
                .size(AvatarSize)
                .clip(CircleShape)
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = CircleShape,
                ).border(
                    width = AvatarBorderWidth,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = CircleShape,
                ),
    )
}

private fun resolvePersonAvatarResId(
    @StringRes personNameResId: Int,
): Int? =
    HomeCatalog.people
        .firstOrNull { it.nameResId == personNameResId }
        ?.portraitResIds
        ?.firstOrNull()

@Composable
private fun EmptyPersonState(modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
            modifier
                .fillMaxWidth()
                .padding(
                    horizontal = EmptyStateHorizontalPadding,
                    vertical = EmptyStateVerticalPadding,
                ),
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_star_outline),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(EmptyStateIconSize),
        )
        Text(
            text = stringResource(R.string.no_clips_title),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = EmptyStateTitleTopPadding),
        )
        Text(
            text = stringResource(R.string.no_clips_body),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = EmptyStateBodyTopPadding),
        )
    }
}
