package com.github.jameshnsears.brexitsoundboard

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.View
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.jameshnsears.brexitsoundboard.person.ActivityJacob
import com.github.jameshnsears.brexitsoundboard.person.ActivityTheresa
import na.brexitsoundboard.R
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
class PersonVisualBaselineTest {
    @get:Rule
    val composeTestRule = createEmptyComposeRule()

    @Before
    fun setUp() {
        ShadowLog.stream = System.out
    }

    @Test
    fun captureJacobScreen() {
        captureJacobFlow("captureJacobScreen")
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-night-xxhdpi")
    fun captureJacobScreenDark() {
        captureJacobFlow("captureJacobScreenDark")
    }

    private fun captureJacobFlow(filePrefix: String) {
        ActivityScenario.launch(ActivityJacob::class.java).use { scenario ->
            composeTestRule.waitForIdle()
            ShadowLooper.idleMainLooper()
            var firstLabel = ""
            scenario.onActivity { activity ->
                firstLabel = activity.getString(R.string.button_jacob_brexit_cheap_food)
                captureRootView(activity.window.decorView.rootView, "${filePrefix}_01_initial")
            }
            composeTestRule.onNodeWithText(firstLabel).assertIsDisplayed()
            composeTestRule
                .onNodeWithTag("mogg_sound_cheaper_food")
                .performTouchInput { down(center) }
            composeTestRule.mainClock.advanceTimeBy(200L)
            composeTestRule.waitForIdle()
            ShadowLooper.idleMainLooper()
            scenario.onActivity { activity ->
                captureRootView(activity.window.decorView.rootView, "${filePrefix}_02_pressed")
            }
            composeTestRule.onNodeWithTag("mogg_sound_cheaper_food").performTouchInput { cancel() }
            composeTestRule.waitForIdle()
        }
    }

    @Test
    fun captureTheresaScreen() {
        captureTheresaFlow("captureTheresaScreen")
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-night-xxhdpi")
    fun captureTheresaScreenDark() {
        captureTheresaFlow("captureTheresaScreenDark")
    }

    private fun captureTheresaFlow(filePrefix: String) {
        ActivityScenario.launch(ActivityTheresa::class.java).use { scenario ->
            composeTestRule.waitForIdle()
            ShadowLooper.idleMainLooper()
            scenario.onActivity { activity ->
                captureRootView(
                    activity.window.decorView.rootView,
                    "${filePrefix}_01_initial",
                )
            }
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
