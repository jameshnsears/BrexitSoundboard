@file:Suppress("FunctionNaming")

package com.github.jameshnsears.brexitsoundboard.ui.person

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import na.brexitsoundboard.R

private val AnchorStartPadding = 4.dp
private val AnchorMenuGap = 8.dp
private val MenuBorderWidth = 1.dp

private data class SoundMenuAction(
    @param:StringRes val labelResId: Int,
    @param:DrawableRes val iconResId: Int,
    val testTag: String,
    val action: SoundAction,
)

private val SoundMenuActions =
    listOf(
        SoundMenuAction(
            labelResId = R.string.sound_action_ringtone,
            iconResId = R.drawable.ic_ringtone,
            testTag = SOUND_ACTION_RINGTONE_TEST_TAG,
            action = SoundAction.RINGTONE,
        ),
        SoundMenuAction(
            labelResId = R.string.sound_action_notification,
            iconResId = R.drawable.ic_notifications,
            testTag = SOUND_ACTION_NOTIFICATION_TEST_TAG,
            action = SoundAction.NOTIFICATION,
        ),
        SoundMenuAction(
            labelResId = R.string.sound_action_alarm,
            iconResId = R.drawable.ic_alarm,
            testTag = SOUND_ACTION_ALARM_TEST_TAG,
            action = SoundAction.ALARM,
        ),
        SoundMenuAction(
            labelResId = R.string.sound_action_share,
            iconResId = R.drawable.ic_share,
            testTag = SOUND_ACTION_SHARE_TEST_TAG,
            action = SoundAction.SHARE,
        ),
    )

@Composable
internal fun SoundOptionsMenu(
    soundTestTag: String,
    label: String,
    onSoundAction: (SoundAction) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = Modifier.padding(start = AnchorStartPadding)) {
        IconButton(
            onClick = { expanded = true },
            modifier = Modifier.testTag(soundOptionsButtonTestTag(soundTestTag)),
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_more_vert),
                contentDescription = stringResource(R.string.sound_options, label),
                tint = LocalContentColor.current,
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            offset = DpOffset(x = 0.dp, y = AnchorMenuGap),
            shape = MaterialTheme.shapes.largeIncreased,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = MenuDefaults.TonalElevation,
            shadowElevation = MenuDefaults.ShadowElevation,
            border = BorderStroke(MenuBorderWidth, MaterialTheme.colorScheme.outlineVariant),
        ) {
            SoundMenuActions.forEachIndexed { index, menuAction ->
                SoundActionMenuItem(
                    labelResId = menuAction.labelResId,
                    iconResId = menuAction.iconResId,
                    shape =
                        when (index) {
                            0 -> MenuDefaults.leadingItemShape
                            SoundMenuActions.lastIndex -> MenuDefaults.trailingItemShape
                            else -> MenuDefaults.middleItemShape
                        },
                    testTag = menuAction.testTag,
                    onClick = {
                        expanded = false
                        onSoundAction(menuAction.action)
                    },
                )
            }
        }
    }
}

@Composable
private fun SoundActionMenuItem(
    @StringRes labelResId: Int,
    @DrawableRes iconResId: Int,
    shape: Shape,
    testTag: String,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        onClick = onClick,
        text = { Text(text = stringResource(labelResId)) },
        shape = shape,
        leadingIcon = {
            Icon(
                painter = painterResource(id = iconResId),
                contentDescription = null,
                modifier = Modifier.size(MenuDefaults.LeadingIconSize),
            )
        },
        modifier = Modifier.testTag(testTag),
    )
}
