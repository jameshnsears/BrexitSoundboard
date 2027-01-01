package com.github.jameshnsears.brexitsoundboard

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.View
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.jameshnsears.brexitsoundboard.ui.home.FOOTER_GITHUB_TEST_TAG
import com.github.jameshnsears.brexitsoundboard.ui.home.HOME_SCROLL_TEST_TAG
import com.github.jameshnsears.brexitsoundboard.ui.home.HOME_TITLE_TEST_TAG
import com.github.jameshnsears.brexitsoundboard.ui.home.PersonType
import na.brexitsoundboard.BuildConfig
import na.brexitsoundboard.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLog
import org.robolectric.shadows.ShadowLooper
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-xxhdpi")
class VisualBaselineTest {
    @get:Rule
    val composeTestRule = createEmptyComposeRule()

    @Before
    fun setUp() {
        ShadowLog.stream = System.out
    }

    @Test
    fun captureHomeScreen() {
        captureHomeFlow("captureHomeScreen")
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-night-xxhdpi")
    fun captureHomeScreenDark() {
        captureHomeFlow("captureHomeScreenDark")
    }

    private fun captureHomeFlow(filePrefix: String) {
        ActivityScenario.launch(ActivityBrexitSoundboard::class.java).use { scenario ->
            val (borisText, versionText) = captureInitialState(scenario, filePrefix)
            composeTestRule.onNodeWithTag(HOME_TITLE_TEST_TAG).assertIsDisplayed()
            composeTestRule.onNodeWithTag("portrait_boris").assertIsDisplayed()
            composeTestRule.onNodeWithText(borisText).assertIsDisplayed()
            capturePressedState(scenario, filePrefix)
            captureAfterPortraitCycle(scenario, filePrefix)
            captureScrolledToBottom(scenario, versionText, filePrefix)
        }
    }

    private fun captureInitialState(
        scenario: ActivityScenario<ActivityBrexitSoundboard>,
        filePrefix: String,
    ): Pair<String, String> {
        composeTestRule.waitForIdle()
        ShadowLooper.idleMainLooper()
        var borisText = ""
        var versionText = ""
        scenario.onActivity { activity ->
            borisText = activity.getString(R.string.button_boris)
            versionText =
                activity.getString(
                    R.string.footer_version,
                    BuildConfig.VERSION_NAME,
                    BuildConfig.GIT_HASH,
                )
            assertEquals(0, activity.currentPortraitIndex(PersonType.BORIS))
            captureRootView(activity.window.decorView.rootView, "${filePrefix}_01_initial")
        }
        // Footer lives in the pinned navigation bar, so it is displayed without scrolling.
        composeTestRule.onNodeWithText(versionText).assertIsDisplayed()
        val githubFooterNode = composeTestRule.onNodeWithTag(FOOTER_GITHUB_TEST_TAG)
        githubFooterNode.assertIsDisplayed()
        githubFooterNode.assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.Role,
                Role.Button,
            ),
        )
        githubFooterNode.assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.ContentDescription,
                listOf("GitHub"),
            ),
        )
        return borisText to versionText
    }

    private fun capturePressedState(
        scenario: ActivityScenario<ActivityBrexitSoundboard>,
        filePrefix: String,
    ) {
        composeTestRule.onNodeWithTag("portrait_boris").performTouchInput { down(center) }
        composeTestRule.mainClock.advanceTimeBy(200L)
        composeTestRule.waitForIdle()
        ShadowLooper.idleMainLooper()
        scenario.onActivity { activity ->
            captureRootView(activity.window.decorView.rootView, "${filePrefix}_02_borisPressed")
        }
        composeTestRule.onNodeWithTag("portrait_boris").performTouchInput { cancel() }
        composeTestRule.waitForIdle()
    }

    private fun captureAfterPortraitCycle(
        scenario: ActivityScenario<ActivityBrexitSoundboard>,
        filePrefix: String,
    ) {
        scenario.onActivity { activity ->
            assertEquals(1, activity.advancePortrait(PersonType.BORIS))
        }
        composeTestRule.waitForIdle()
        ShadowLooper.idleMainLooper()
        scenario.onActivity { activity ->
            assertEquals(1, activity.currentPortraitIndex(PersonType.BORIS))
            captureRootView(
                activity.window.decorView.rootView,
                "${filePrefix}_03_afterPortraitCycle",
            )
        }
    }

    private fun captureScrolledToBottom(
        scenario: ActivityScenario<ActivityBrexitSoundboard>,
        versionText: String,
        filePrefix: String,
    ) {
        repeat(5) {
            composeTestRule.onNodeWithTag(HOME_SCROLL_TEST_TAG).performTouchInput {
                swipeUp(startY = bottom * 0.9f, endY = top)
            }
            composeTestRule.waitForIdle()
        }
        ShadowLooper.idleMainLooper()
        composeTestRule.onNodeWithText(versionText).assertIsDisplayed()
        composeTestRule.onNodeWithTag(FOOTER_GITHUB_TEST_TAG).assertIsDisplayed()
        scenario.onActivity { activity ->
            captureRootView(
                activity.window.decorView.rootView,
                "${filePrefix}_04_scrolledToBottom",
            )
        }
    }

    private fun captureRootView(
        root: View,
        fileName: String,
    ) {
        assertTrue("Expected root width > 0", root.width > 0)
        assertTrue("Expected root height > 0", root.height > 0)
        val bitmap = Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)
        root.draw(canvas)
        saveScreenshot(bitmap, fileName)
    }

    private fun saveScreenshot(
        bitmap: Bitmap,
        fileName: String,
    ) {
        val localDir = File("build/outputs/screenshots/${this::class.java.simpleName}")
        if (!localDir.exists()) {
            localDir.mkdirs()
        }
        val file = File(localDir, "$fileName.png")
        try {
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            println("SCREENSHOT_DIR: ${localDir.absolutePath}")
        } catch (e: IOException) {
            throw AssertionError("Failed to save screenshot $fileName", e)
        }
    }
}
