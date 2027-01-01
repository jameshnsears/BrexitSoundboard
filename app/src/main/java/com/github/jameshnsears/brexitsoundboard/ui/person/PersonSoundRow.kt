@file:Suppress("FunctionNaming")

package com.github.jameshnsears.brexitsoundboard.ui.person

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemElevation
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import na.brexitsoundboard.R

private val RowHorizontalPadding = 8.dp
private val RowVerticalPadding = 8.dp
private val RowPlayingElevation = 2.dp
private val RowIconSize = 24.dp
private val PlayingRowProgressHeight = 3.dp
private val PlayingRowProgressInset = 12.dp

private const val DEFAULT_PLAYBACK_DURATION_MILLIS = 4_000L
private const val MILLIS_PER_SECOND = 1_000L
private const val SECONDS_PER_MINUTE = 60L
private const val SUPPORTING_ALPHA = 0.78f
private const val STAR_SELECTED_SCALE = 1.15f
private const val PLAY_ICON_ACTIVE_SCALE = 1.12f

private data class SoundRowColors(
    val container: Color,
    val content: Color,
    val supporting: Color,
)

@Immutable
internal data class SoundRowPlayback(
    val isPlaying: Boolean = false,
    val playbackId: Long = 0L,
    val durationMillis: Long = 0L,
)

@Composable
internal fun SoundRow(
    sound: SoundButtonUiState,
    isFavourite: Boolean,
    playback: SoundRowPlayback,
    actions: PersonActions,
    modifier: Modifier = Modifier,
) {
    val durationMillis =
        playback.durationMillis
            .takeIf { playback.isPlaying && it > 0L }
            ?: sound.durationMillis
                ?.takeIf { it > 0L }
            ?: DEFAULT_PLAYBACK_DURATION_MILLIS
    val onPlayClick = { actions.onSoundClick(sound) }
    Box(modifier = modifier) {
        SoundRowSurface(
            sound = sound,
            isFavourite = isFavourite,
            isPlaying = playback.isPlaying,
            actions = actions,
            onPlayClick = onPlayClick,
        )
        if (playback.isPlaying) {
            // The elevated ListItem draws above siblings, so lift the progress overlay and clip
            // it to the card shape to keep its ends from showing past the rounded corners.
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .zIndex(1f)
                        .clip(MaterialTheme.shapes.largeIncreased),
            ) {
                PlaybackProgress(
                    durationMillis = durationMillis,
                    playbackId = playback.playbackId,
                    modifier =
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = PlayingRowProgressInset),
                )
            }
        }
    }
}

@Composable
private fun SoundRowSurface(
    sound: SoundButtonUiState,
    isFavourite: Boolean,
    isPlaying: Boolean,
    actions: PersonActions,
    onPlayClick: () -> Unit,
) {
    val label = stringResource(sound.labelResId)
    val colors = soundRowColors(isPlaying = isPlaying)
    ListItem(
        onClick = onPlayClick,
        modifier = Modifier.fillMaxWidth().testTag(sound.testTag),
        shapes = soundRowShapes(),
        colors =
            ListItemDefaults.colors(
                containerColor = colors.container,
                headlineColor = colors.content,
                leadingIconColor = colors.content,
                supportingColor = colors.supporting,
                trailingIconColor = colors.content,
            ),
        elevation = soundRowElevation(isPlaying = isPlaying),
        contentPadding = PaddingValues(horizontal = RowHorizontalPadding, vertical = RowVerticalPadding),
        leadingContent = {
            PlayStopButton(isPlaying = isPlaying, label = label, onClick = onPlayClick)
        },
        content = {
            Text(
                text = label,
                color = colors.content,
                style = MaterialTheme.typography.bodyLargeEmphasized,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent =
            sound.durationMillis
                ?.takeIf { it > 0L }
                ?.let { durationMillis ->
                    {
                        ClipDuration(
                            durationMillis = durationMillis,
                            color = colors.supporting,
                        )
                    }
                },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FavouriteButton(
                    soundTestTag = sound.testTag,
                    label = label,
                    isFavourite = isFavourite,
                    onToggle = { actions.onFavouriteClick(sound) },
                )
                SoundOptionsMenu(
                    soundTestTag = sound.testTag,
                    label = label,
                    onSoundAction = { action -> actions.onSoundAction(sound, action) },
                )
            }
        },
    )
}

@Composable
private fun soundRowShapes(): ListItemShapes =
    ListItemDefaults.shapes(
        shape = MaterialTheme.shapes.largeIncreased,
        pressedShape = MaterialTheme.shapes.large,
        focusedShape = MaterialTheme.shapes.largeIncreased,
        hoveredShape = MaterialTheme.shapes.largeIncreased,
        draggedShape = MaterialTheme.shapes.large,
    )

@Composable
private fun soundRowElevation(isPlaying: Boolean): ListItemElevation {
    val elevation = if (isPlaying) RowPlayingElevation else 0.dp
    return ListItemDefaults.elevation(
        elevation = elevation,
        draggedElevation = elevation,
    )
}

@Composable
private fun soundRowColors(isPlaying: Boolean): SoundRowColors {
    val colorScheme = MaterialTheme.colorScheme
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val container by
        animateColorAsState(
            targetValue =
                if (isPlaying) {
                    colorScheme.primaryContainer
                } else {
                    colorScheme.surfaceContainerLow
                },
            animationSpec = effectsSpec,
            label = "soundRowContainer",
        )
    val content by
        animateColorAsState(
            targetValue =
                if (isPlaying) {
                    colorScheme.onPrimaryContainer
                } else {
                    colorScheme.onSurface
                },
            animationSpec = effectsSpec,
            label = "soundRowContent",
        )
    val supporting by
        animateColorAsState(
            targetValue =
                if (isPlaying) {
                    colorScheme.onPrimaryContainer.copy(alpha = SUPPORTING_ALPHA)
                } else {
                    colorScheme.onSurfaceVariant
                },
            animationSpec = effectsSpec,
            label = "soundRowSupporting",
        )
    return SoundRowColors(
        container = container,
        content = content,
        supporting = supporting,
    )
}

@Composable
private fun PlayStopButton(
    isPlaying: Boolean,
    label: String,
    onClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val containerColor by
        animateColorAsState(
            targetValue = if (isPlaying) colorScheme.primary else colorScheme.secondaryContainer,
            animationSpec = effectsSpec,
            label = "playStopContainer",
        )
    val contentColor by
        animateColorAsState(
            targetValue = if (isPlaying) colorScheme.onPrimary else colorScheme.primary,
            animationSpec = effectsSpec,
            label = "playStopContent",
        )
    val iconScale by
        animateFloatAsState(
            targetValue = if (isPlaying) PLAY_ICON_ACTIVE_SCALE else 1f,
            animationSpec =
                spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            label = "playStopIconScale",
        )
    FilledTonalIconButton(
        onClick = onClick,
        shapes =
            IconButtonDefaults.shapes(
                shape = CircleShape,
                pressedShape = MaterialTheme.shapes.medium,
            ),
        colors =
            IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = containerColor,
                contentColor = contentColor,
            ),
    ) {
        Icon(
            painter =
                painterResource(
                    id = if (isPlaying) R.drawable.ic_stop else R.drawable.ic_play_arrow,
                ),
            contentDescription =
                stringResource(
                    id = if (isPlaying) R.string.stop_sound else R.string.play_sound,
                    label,
                ),
            modifier =
                Modifier
                    .size(RowIconSize)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    },
        )
    }
}

@Composable
private fun favouriteTint(isFavourite: Boolean): Color {
    val colorScheme = MaterialTheme.colorScheme
    val tint by
        animateColorAsState(
            targetValue =
                if (isFavourite) {
                    colorScheme.primary
                } else {
                    colorScheme.onSurfaceVariant
                },
            animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
            label = "favouriteTint",
        )
    return tint
}

@Composable
private fun FavouriteButton(
    soundTestTag: String,
    label: String,
    isFavourite: Boolean,
    onToggle: () -> Unit,
) {
    val tint = favouriteTint(isFavourite = isFavourite)
    val scale by
        animateFloatAsState(
            targetValue = if (isFavourite) STAR_SELECTED_SCALE else 1f,
            animationSpec =
                spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            label = "favouriteScale",
        )
    IconToggleButton(
        checked = isFavourite,
        onCheckedChange = { onToggle() },
        shapes =
            IconButtonDefaults.toggleableShapes(
                shape = CircleShape,
                pressedShape = MaterialTheme.shapes.medium,
                checkedShape = CircleShape,
            ),
        colors =
            IconButtonDefaults.iconToggleButtonColors(
                contentColor = tint,
                checkedContentColor = tint,
            ),
        modifier = Modifier.testTag(favouriteButtonTestTag(soundTestTag)),
    ) {
        Icon(
            painter =
                painterResource(
                    id = if (isFavourite) R.drawable.ic_star else R.drawable.ic_star_outline,
                ),
            contentDescription =
                stringResource(
                    id =
                        if (isFavourite) {
                            R.string.favourite_remove
                        } else {
                            R.string.favourite_add
                        },
                    label,
                ),
            modifier =
                Modifier
                    .size(RowIconSize)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    },
        )
    }
}

@Composable
private fun ClipDuration(
    durationMillis: Long,
    color: Color,
) {
    val totalSeconds = durationMillis / MILLIS_PER_SECOND
    Text(
        text =
            stringResource(
                id = R.string.clip_duration,
                totalSeconds / SECONDS_PER_MINUTE,
                totalSeconds % SECONDS_PER_MINUTE,
            ),
        color = color,
        style = MaterialTheme.typography.labelMedium,
    )
}

@Composable
private fun PlaybackProgress(
    durationMillis: Long,
    playbackId: Long,
    modifier: Modifier = Modifier,
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(playbackId, durationMillis) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec =
                tween(
                    durationMillis = durationMillis.toInt(),
                    easing = LinearEasing,
                ),
        )
    }
    LinearProgressIndicator(
        progress = { progress.value },
        modifier =
            modifier
                .fillMaxWidth()
                .height(PlayingRowProgressHeight),
        color = MaterialTheme.colorScheme.primary,
        trackColor = Color.Transparent,
        strokeCap = StrokeCap.Round,
        gapSize = 0.dp,
        drawStopIndicator = {},
    )
}
