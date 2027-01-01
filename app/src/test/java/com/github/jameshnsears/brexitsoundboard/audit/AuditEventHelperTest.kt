package com.github.jameshnsears.brexitsoundboard.audit

import android.content.Context
import android.os.Bundle
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.analytics.FirebaseAnalytics
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkStatic
import io.mockk.verify
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.ConcurrentHashMap

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AuditEventHelperTest {
    private lateinit var analytics: FirebaseAnalytics

    @Before
    fun setUp() {
        AuditEventHelper.resetForTesting()
        analytics = mockk(relaxed = true)
        mockkStatic(FirebaseAnalytics::class)
        every { FirebaseAnalytics.getInstance(any<Context>()) } returns analytics
        AuditEventHelper.createInstance(ApplicationProvider.getApplicationContext())
    }

    @After
    fun tearDown() {
        unmockkStatic(FirebaseAnalytics::class)
        AuditEventHelper.resetForTesting()
    }

    @Test
    fun auditEventMapsPersonEventNameAndValue() {
        val bundle = captureLoggedBundle("PERSON", "person")

        assertEquals("person", bundle.getString("PERSON"))
    }

    @Test
    fun auditEventMapsSoundEventNameAndValue() {
        val bundle = captureLoggedBundle("SOUND", "sound")

        assertEquals("sound", bundle.getString("SOUND"))
    }

    @Test
    fun auditEventMapsMediaLibraryEventNameAndValue() {
        val bundle = captureLoggedBundle("MEDIA_LIBRARY", "media library")

        assertEquals("media library", bundle.getString("MEDIA_LIBRARY"))
    }

    @Test
    fun trackEventTruncatesKeyToFortyCharactersAndValueToHundredCharacters() {
        val longKey = "k".repeat(41)
        val longValue = "v".repeat(101)
        val bundleSlot = slot<Bundle>()
        every { analytics.logEvent(any(), capture(bundleSlot)) } just Runs

        AuditEventHelper.trackEvent(
            "test_event",
            ConcurrentHashMap(mapOf(longKey to longValue)),
        )

        verify(exactly = 1) { analytics.logEvent("test_event", any()) }
        val bundle = bundleSlot.captured
        val truncatedKey = "k".repeat(40)
        val truncatedValue = "v".repeat(100)
        assertEquals(truncatedValue, bundle.getString(truncatedKey))
        assertFalse(bundle.containsKey(longKey))
        assertEquals(40, truncatedKey.length)
        assertEquals(100, truncatedValue.length)
    }

    private fun captureLoggedBundle(
        eventName: String,
        value: String,
    ): Bundle {
        val event = AuditEventHelper.Event.entries.first { it.name == eventName }
        val bundleSlot = slot<Bundle>()
        every { analytics.logEvent(any(), capture(bundleSlot)) } just Runs

        AuditEventHelper.auditEvent(event, value)

        verify(exactly = 1) { analytics.logEvent(eventName, any()) }
        return bundleSlot.captured
    }
}
