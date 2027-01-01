package com.github.jameshnsears.brexitsoundboard

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.edit
import androidx.core.net.toUri
import com.github.jameshnsears.brexitsoundboard.audit.AuditEventHelper
import com.github.jameshnsears.brexitsoundboard.audit.AuditEventHelper.Companion.auditEvent
import com.github.jameshnsears.brexitsoundboard.audit.AuditEventHelper.Companion.createInstance
import com.github.jameshnsears.brexitsoundboard.ui.home.HomeCatalog
import com.github.jameshnsears.brexitsoundboard.ui.home.HomeScreen
import com.github.jameshnsears.brexitsoundboard.ui.home.PersonCardUiState
import com.github.jameshnsears.brexitsoundboard.ui.home.PersonType
import com.github.jameshnsears.brexitsoundboard.ui.home.nextPortraitIndex
import com.github.jameshnsears.brexitsoundboard.ui.home.normalizePortraitIndex
import com.github.jameshnsears.brexitsoundboard.ui.theme.BrexitSoundboardTheme
import com.github.jameshnsears.brexitsoundboard.utils.SharedPreferencesHelper.getSharedPreferences
import com.github.jameshnsears.brexitsoundboard.utils.TimberDebugTree
import kotlinx.coroutines.flow.MutableStateFlow
import na.brexitsoundboard.BuildConfig
import na.brexitsoundboard.R
import timber.log.Timber
import java.util.Locale

class ActivityBrexitSoundboard : ComponentActivity() {
    private companion object {
        const val LAST_CLICKED_PERSON_TYPE_KEY = "last_clicked_person_type"
    }

    private val portraitIndicesFlow = MutableStateFlow(HomeCatalog.defaultIndices())
    private var lastClickedPersonType: PersonType? = null

    fun sharedPreferencesEmpty() {
        getSharedPreferences(this).edit { clear() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lastClickedPersonType =
            savedInstanceState
                ?.getString(LAST_CLICKED_PERSON_TYPE_KEY)
                ?.let { typeName -> PersonType.values().firstOrNull { it.name == typeName } }

        if (BuildConfig.DEBUG) {
            Timber.plant(TimberDebugTree())
        }

        createInstance(application)
        sharedPreferencesRestore()

        val versionText =
            resources.getString(
                R.string.footer_version,
                BuildConfig.VERSION_NAME,
                BuildConfig.GIT_HASH,
            )

        setContent {
            val portraitIndices by portraitIndicesFlow.collectAsState()
            BrexitSoundboardTheme {
                HomeScreen(
                    uiState =
                        HomeCatalog.buildUiState(
                            portraitIndices = portraitIndices,
                            versionText = versionText,
                        ),
                    onPersonClick = ::onPersonClick,
                    onNameClick = ::openUrl,
                    onFooterLinkClick = { openUrl(HomeCatalog.GITHUB_URL) },
                )
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(LAST_CLICKED_PERSON_TYPE_KEY, lastClickedPersonType?.name)
        super.onSaveInstanceState(outState)
    }

    // entered from Activity[Person]
    override fun onResume() {
        super.onResume()

        lastClickedPersonType?.let { personType ->
            advancePortrait(personType)
            lastClickedPersonType = null
            sharedPreferencesSave()
        }
    }

    fun currentPortraitIndex(personType: PersonType): Int = portraitIndicesFlow.value[personType] ?: 0

    fun advancePortrait(personType: PersonType): Int {
        val definition = HomeCatalog.definitionFor(personType)
        val current = currentPortraitIndex(personType)
        val next = nextPortraitIndex(current, definition.portraitResIds.size)
        portraitIndicesFlow.value =
            portraitIndicesFlow.value.toMutableMap().apply {
                put(personType, next)
            }
        Timber.d(String.format(Locale.UK, "%s=%d", personType.name, next))
        return next
    }

    private fun onPersonClick(person: PersonCardUiState) {
        lastClickedPersonType = person.type
        startActivity(Intent(this, person.targetActivityClass))
        auditEvent(AuditEventHelper.Event.PERSON, getString(person.contentDescriptionResId))
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        } catch (exception: ActivityNotFoundException) {
            Timber.w(exception, "Unable to open URL: %s", url)
            Toast.makeText(this, R.string.open_url_failed, Toast.LENGTH_SHORT).show()
        }
    }

    private fun sharedPreferencesSave() {
        val indices = portraitIndicesFlow.value
        getSharedPreferences(this).edit {
            HomeCatalog.people.forEach { person ->
                val index = indices[person.type] ?: 0
                putInt(person.preferenceKey, index)
                Timber.d(String.format(Locale.UK, "%s=%d", person.preferenceKey, index))
            }
        }
    }

    private fun sharedPreferencesRestore() {
        val sharedPreferences = getSharedPreferences(this)
        portraitIndicesFlow.value =
            HomeCatalog.people.associate { person ->
                val stored = sharedPreferences.getInt(person.preferenceKey, 0)
                person.type to normalizePortraitIndex(stored, person.portraitResIds.size)
            }
    }
}
