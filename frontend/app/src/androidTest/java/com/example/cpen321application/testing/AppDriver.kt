package com.example.cpen321application.testing

import android.os.ParcelFileDescriptor
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.example.cpen321application.MainActivity
import com.example.cpen321application.data.DataStoreSessionStore
import com.example.cpen321application.data.LOCATION_PERMISSIONS
import com.example.cpen321application.ui.planning.ROUTE_SERVICE_DOWN
import kotlinx.coroutines.runBlocking

/** How long to wait for signing in from the saved session, a Places search, or a save to the backend. */
const val LOAD_TIMEOUT_MS = 15_000L

/** How long to wait for a plan, since the Planner calls Google Routes several times. */
const val PLAN_TIMEOUT_MS = 30_000L

val MAP_TAB = hasText("Map") and hasClickAction()
val HISTORY_TAB = hasText("History") and hasClickAction()
val PROFILE_TAB = hasText("Profile") and hasClickAction()
val ROUTE_ROW = hasClickAction() and (hasText("Cheapest") or hasText("Fastest") or hasText("Balanced"))
val LOADING = hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)

/**
 * Drives the real app for the end-to-end tests in `e2e/`: launches it signed in, searches, opens Planning and waits
 * for plans, and turns the device's location or network on and off.
 *
 * It lives outside `e2e/` because `scripts/run-frontend-e2e-tests` runs every class in that folder as a test.
 */
class AppDriver(private val rule: ComposeTestRule) {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private var scenario: ActivityScenario<MainActivity>? = null

    /** The session token of the account signed in on the emulator. */
    val token: String by lazy {
        runBlocking { DataStoreSessionStore(context).token() }
            ?: error("Sign in inside the app on the emulator before running the e2e tests")
    }

    /** Allows location up front, since the system prompt is outside the app and Compose can't tap it. */
    fun grantLocation() {
        LOCATION_PERMISSIONS.forEach { instrumentation.uiAutomation.grantRuntimePermission(context.packageName, it) }
    }

    /** Launches the app, closing it first if it's open, and waits for [screen] (the Map tab unless a trip is active). */
    fun launchApp(screen: SemanticsMatcher = MAP_TAB) {
        close()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitFor(screen)
    }

    /** Closes the app if it's open. */
    fun close() {
        scenario?.close()
        scenario = null
    }

    /** Whether any node on screen matches [matcher]. */
    fun exists(matcher: SemanticsMatcher): Boolean = rule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()

    /** Waits until a node matching [matcher] is on screen. */
    fun waitFor(matcher: SemanticsMatcher, timeoutMs: Long = LOAD_TIMEOUT_MS) {
        rule.waitUntil(timeoutMs) { exists(matcher) }
    }

    /** Types [name] into the search box on screen and taps the first suggestion that contains it. */
    fun pickPlace(name: String) {
        rule.onNode(hasSetTextAction()).performTextReplacement(name)
        val suggestion = hasText(name, substring = true) and hasClickAction() and !hasSetTextAction()
        waitFor(suggestion)
        rule.onAllNodes(suggestion).onFirst().performClick()
    }

    /** Searches the Map tab for [place] and taps Directions on its sheet. */
    fun openPlanningTo(place: String) {
        pickPlace(place)
        waitFor(hasText("Directions"))
        rule.onNodeWithText("Directions").performClick()
    }

    /** Taps the trip's start (the user's location, or "Choose start point" without one) and searches for [place]. */
    fun chooseStart(place: String) {
        rule.onNode((hasText("Your location") or hasText("Choose start point")) and hasClickAction()).performClick()
        pickPlace(place)
    }

    /** Waits for the latest plan to finish, and fails if the route service couldn't be reached. */
    fun waitForPlan() {
        rule.waitUntil(PLAN_TIMEOUT_MS) {
            !exists(LOADING) && (exists(ROUTE_ROW) || exists(hasText(ROUTE_SERVICE_DOWN)))
        }
        rule.onNodeWithText(ROUTE_SERVICE_DOWN).assertDoesNotExist()
    }

    /** Turns the device's location on or off, without touching the app's permission. */
    fun setLocationEnabled(enabled: Boolean) = shell("cmd location set-location-enabled $enabled")

    /** Turns the emulator's Wi-Fi and mobile data on or off, so the app has no connection. */
    fun setNetworkEnabled(enabled: Boolean) {
        val state = if (enabled) "enable" else "disable"
        shell("svc wifi $state")
        shell("svc data $state")
    }

    // runs [command] as the shell user and waits for it to finish
    private fun shell(command: String) {
        val output = instrumentation.uiAutomation.executeShellCommand(command)
        ParcelFileDescriptor.AutoCloseInputStream(output).use { it.readBytes() }
    }
}
