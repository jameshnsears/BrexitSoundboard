package com.github.jameshnsears.brexitsoundboard.audit

import android.app.Application
import android.os.Bundle
import androidx.annotation.VisibleForTesting
import com.google.firebase.analytics.FirebaseAnalytics
import timber.log.Timber
import java.util.concurrent.ConcurrentHashMap

class AuditEventHelper {
    enum class Event {
        PERSON,
        SOUND,
        MEDIA_LIBRARY,
    }

    companion object {
        private var auditEventHelperSingleton: AuditEventHelper? = null
        private var firebaseAnalytics: FirebaseAnalytics? = null

        @Synchronized
        fun createInstance(application: Application) {
            if (auditEventHelperSingleton == null) {
                auditEventHelperSingleton = AuditEventHelper()
                firebaseAnalytics = FirebaseAnalytics.getInstance(application.applicationContext)
            }
        }

        @VisibleForTesting
        internal fun resetForTesting() {
            auditEventHelperSingleton = null
            firebaseAnalytics = null
        }

        fun auditEvent(
            event: Event,
            value: String,
        ) {
            val keyName =
                when (event) {
                    Event.PERSON -> "PERSON"
                    Event.SOUND -> "SOUND"
                    Event.MEDIA_LIBRARY -> "MEDIA_LIBRARY"
                }
            val auditProperties = ConcurrentHashMap<String, String>()
            auditProperties[keyName] = value
            trackEvent(keyName, auditProperties)
        }

        fun trackEvent(
            keyName: String,
            auditProperties: ConcurrentHashMap<String, String>,
        ) {
            // adb uninstall na.brexitsoundboard

            // on
            // adb shell setprop debug.firebase.analytics.app na.brexitsoundboard

            // off
            // adb shell setprop debug.firebase.analytics.app .none.
            val bundle = Bundle()
            for (entry in auditProperties.entries) {
                // https://firebase.google.com/docs/reference/android/com/google/firebase/analytics/FirebaseAnalytics#logEvent(java.lang.String,%20android.os.Bundle)
                var key = entry.key
                if (key.length > 40) {
                    key = key.substring(0, 40)
                }
                var value = entry.value
                if (value.length > 100) {
                    value = value.substring(0, 100)
                }
                Timber.d("%s=%s", key, value)
                bundle.putString(key, value)
            }

            firebaseAnalytics?.logEvent(keyName, bundle)
        }
    }
}
