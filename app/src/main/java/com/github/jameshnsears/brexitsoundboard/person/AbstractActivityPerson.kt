package com.github.jameshnsears.brexitsoundboard.person

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.annotation.StringRes
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import com.github.jameshnsears.brexitsoundboard.audit.AuditEventHelper
import com.github.jameshnsears.brexitsoundboard.audit.AuditEventHelper.Companion.auditEvent
import com.github.jameshnsears.brexitsoundboard.sound.SoundKind
import com.github.jameshnsears.brexitsoundboard.sound.SoundLibrary
import com.github.jameshnsears.brexitsoundboard.ui.home.HomeCatalog
import com.github.jameshnsears.brexitsoundboard.ui.home.PersonType
import com.github.jameshnsears.brexitsoundboard.ui.person.FavouritesFilterStore
import com.github.jameshnsears.brexitsoundboard.ui.person.FavouritesState
import com.github.jameshnsears.brexitsoundboard.ui.person.FavouritesStore
import com.github.jameshnsears.brexitsoundboard.ui.person.LocalPersonSnackbarHostState
import com.github.jameshnsears.brexitsoundboard.ui.person.PersonActions
import com.github.jameshnsears.brexitsoundboard.ui.person.PersonCatalog
import com.github.jameshnsears.brexitsoundboard.ui.person.PersonHeaderState
import com.github.jameshnsears.brexitsoundboard.ui.person.PersonScreen
import com.github.jameshnsears.brexitsoundboard.ui.person.SoundAction
import com.github.jameshnsears.brexitsoundboard.ui.person.SoundButtonUiState
import com.github.jameshnsears.brexitsoundboard.ui.theme.BrexitSoundboardTheme
import com.github.jameshnsears.brexitsoundboard.utils.SharedPreferencesHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import na.brexitsoundboard.R
import timber.log.Timber

private data class PendingSoundSave(
    val sound: SoundButtonUiState,
    val kind: SoundKind,
    @param:StringRes val successMessageResId: Int,
)

abstract class AbstractActivityPerson : ComponentActivity() {
    protected abstract val personType: PersonType

    private val playbackController by lazy { SoundPlaybackController(this) }
    private val soundActionMutex = Mutex()
    private val soundLibrary by lazy { SoundLibrary(this) }
    private val favouritesStore by lazy { FavouritesStore(this) }
    private val snackbarHostState = SnackbarHostState()
    private var pendingSoundSave: PendingSoundSave? = null
    private val favouritesFilterStore by lazy {
        val favouriteSoundIds = favouritesStore.favouriteSoundIds.value
        FavouritesFilterStore(
            context = this,
            preferenceKey = HomeCatalog.definitionFor(personType).favouritesFilterPreferenceKey,
            defaultSelected =
                PersonCatalog
                    .soundsFor(personType)
                    .any { it.testTag in favouriteSoundIds },
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    playbackController.stop()
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            },
        )

        val definition = HomeCatalog.definitionFor(personType)
        val storedPortraitIndex =
            SharedPreferencesHelper
                .getSharedPreferences(this)
                .getInt(definition.preferenceKey, 0)
        val headerState =
            PersonHeaderState(
                nameResId = definition.nameResId,
                avatarResId = HomeCatalog.portraitResIdFor(personType, storedPortraitIndex),
            )
        val personActions =
            PersonActions(
                onSoundClick = ::onSoundClick,
                onFavouriteClick = { sound ->
                    favouritesStore.toggle(sound.testTag)
                },
                onSoundAction = ::onSoundAction,
                onFilterSelectedChange = favouritesFilterStore::setSelected,
                onBackClick = { onBackPressedDispatcher.onBackPressed() },
            )

        setContent {
            val favouriteSoundIds by favouritesStore.favouriteSoundIds.collectAsState()
            val favouritesFilterSelected by favouritesFilterStore.selected.collectAsState()
            val playback by playbackController.playbackState.collectAsState()
            val favourites =
                remember(favouriteSoundIds, favouritesFilterSelected) {
                    FavouritesState(
                        soundIds = favouriteSoundIds,
                        filterSelected = favouritesFilterSelected,
                    )
                }
            BrexitSoundboardTheme {
                CompositionLocalProvider(LocalPersonSnackbarHostState provides snackbarHostState) {
                    PersonScreen(
                        header = headerState,
                        sounds = PersonCatalog.soundsFor(personType),
                        favourites = favourites,
                        playback = playback,
                        actions = personActions,
                    )
                }
            }
        }
    }

    private fun onSoundClick(sound: SoundButtonUiState) {
        if (playbackController.isPlaying(sound)) {
            playbackController.stop()
        } else {
            soundPlay(sound)
        }
    }

    private fun onSoundAction(
        sound: SoundButtonUiState,
        action: SoundAction,
    ) {
        val kind: SoundKind
        val successMessageResId: Int
        when (action) {
            SoundAction.RINGTONE -> {
                kind = SoundKind.RINGTONE
                successMessageResId = R.string.sound_saved_ringtone
            }

            SoundAction.NOTIFICATION -> {
                kind = SoundKind.NOTIFICATION
                successMessageResId = R.string.sound_saved_notification
            }

            SoundAction.ALARM -> {
                kind = SoundKind.ALARM
                successMessageResId = R.string.sound_saved_alarm
            }

            SoundAction.SHARE -> {
                shareSound(sound)
                return
            }
        }
        if (Settings.System.canWrite(this)) {
            saveSound(sound, kind, successMessageResId)
            return
        }
        pendingSoundSave =
            PendingSoundSave(
                sound = sound,
                kind = kind,
                successMessageResId = successMessageResId,
            )
        val settingsIntent =
            Intent(
                Settings.ACTION_MANAGE_WRITE_SETTINGS,
                "package:$packageName".toUri(),
            )
        try {
            startActivity(settingsIntent)
        } catch (expected: ActivityNotFoundException) {
            pendingSoundSave = null
            Timber.w(expected, "Unable to open write settings screen")
            showSnackbar(getString(R.string.sound_write_settings_required))
        }
    }

    private fun saveSound(
        sound: SoundButtonUiState,
        kind: SoundKind,
        @StringRes successMessageResId: Int,
    ) {
        val label = getString(sound.labelResId)
        lifecycleScope.launch {
            val savedUri =
                soundActionMutex.withLock {
                    withContext(Dispatchers.IO) {
                        soundLibrary.saveToSystem(sound.soundResId, label, kind)
                    }
                }
            if (!canDeliverUi) {
                return@launch
            }
            val messageResId =
                if (savedUri != null) successMessageResId else R.string.sound_save_failed
            showSnackbar(getString(messageResId))
        }
    }

    private fun shareSound(sound: SoundButtonUiState) {
        val label = getString(sound.labelResId)
        lifecycleScope.launch {
            val sendIntent =
                soundActionMutex.withLock {
                    withContext(Dispatchers.IO) {
                        soundLibrary.shareIntent(sound.soundResId, label)
                    }
                }
            if (!canDeliverUi) {
                return@launch
            }
            if (sendIntent == null) {
                showSnackbar(getString(R.string.sound_share_failed))
            } else {
                startActivity(
                    Intent.createChooser(sendIntent, getString(R.string.sound_share_chooser)),
                )
                showSnackbar(getString(R.string.sound_shared, label))
            }
        }
    }

    private fun showSnackbar(
        message: String,
        duration: SnackbarDuration = SnackbarDuration.Short,
    ) {
        if (!canDeliverUi) {
            return
        }
        lifecycleScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = duration,
                withDismissAction = true,
            )
        }
    }

    private val canDeliverUi: Boolean
        get() =
            !isFinishing &&
                !isDestroyed &&
                lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)

    override fun onResume() {
        super.onResume()
        val pending = pendingSoundSave ?: return
        pendingSoundSave = null
        if (Settings.System.canWrite(this)) {
            saveSound(pending.sound, pending.kind, pending.successMessageResId)
        } else {
            showSnackbar(getString(R.string.sound_write_settings_required))
        }
    }

    override fun onStop() {
        super.onStop()
        playbackController.stop()
    }

    override fun onDestroy() {
        playbackController.stop()
        super.onDestroy()
    }

    private fun soundPlay(sound: SoundButtonUiState) {
        val nameOfSound = getString(sound.labelResId)
        Timber.d(nameOfSound)

        auditEvent(AuditEventHelper.Event.SOUND, nameOfSound)

        playbackController.play(sound)
    }
}
