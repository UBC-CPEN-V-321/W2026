package com.example.cpen321application.e2e

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cpen321application.data.TripStatus
import com.example.cpen321application.testing.AppDriver
import com.example.cpen321application.testing.HISTORY_TAB
import com.example.cpen321application.testing.TestTrips
import com.example.cpen321application.ui.main.TRIP_HISTORY_FAILED
import java.time.Duration
import java.time.Instant
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val OLD_TRIP_DAYS = 40L // older than the longest period but "All time", so it never shows by default
private const val DEFAULT_PERIOD_DAYS = 14L
private const val NO_COMPLETED_TRIPS = "No completed trips in this period."
private const val TOTALS = "Totals from "

/**
 * End-to-end tests for the View trip history use case (Use Case 5), against the real backend.
 *
 * Before running, sign in inside the app on the emulator (`scripts/run-frontend-e2e-tests` waits for this). The tests
 * don't assume any history: they save their own trips through the backend first, named "Trailmix e2e …". Planned
 * trips are deleted afterwards; the completed one can't be, so it's dated 40 days back, where it only shows under
 * "All time". The scenarios that need an empty history are checked only when the account has one.
 */
@RunWith(AndroidJUnit4::class)
class TripHistoryTest {
    @get:Rule
    val rule = createEmptyComposeRule()

    private val app = AppDriver(rule)
    private val trips by lazy { TestTrips(app.token) }

    @Before
    fun setUp() {
        trips.deletePlanned() // left behind by a run that stopped early
        app.launchApp()
    }

    @After
    fun tearDown() {
        app.setNetworkEnabled(true) // in case loadingFailureOffersRetry stopped early
        app.close()
        trips.deletePlanned()
    }

    /**
     * View trip history, success: the History tab lists the period's trips with totals of the completed ones;
     * changing the date range and sort updates both; and tapping a trip opens it read-only with Plan again.
     */
    @Test
    fun listsTripsWithTotalsAndOpensOneInPreview() {
        val planned = trips.planned("history planned")
        val completed = trips.completedLongAgo("history completed", OLD_TRIP_DAYS)
        openHistory()

        // the last 14 days: the planned trip, but not the 40-day-old completed one
        app.waitFor(row(planned.origin.label))
        rule.onNode(row(completed.origin.label)).assertDoesNotExist()

        // All time and Lowest cost: the completed trip and the totals of completed trips
        chooseOption("Last 14 days · Newest", "All time")
        chooseOption("All time · Newest", "Lowest cost")
        rule.onNodeWithText("All time · Lowest cost").assertIsDisplayed()
        rule.onNode(hasText(TOTALS, substring = true)).assertIsDisplayed()
        scrollTo(row(completed.origin.label))

        rule.onNode(row(completed.origin.label)).performClick()
        app.waitFor(hasText("Plan again"))
        rule.onNode(hasText("Start") and hasClickAction()).assertDoesNotExist() // read-only
    }

    /** View trip history, failure 3a: none of the period's trips were completed, so the totals say so. */
    @Test
    fun periodWithoutCompletedTripsSaysSo() {
        val cutoff = Instant.now().minus(Duration.ofDays(DEFAULT_PERIOD_DAYS))
        val recentCompleted = trips.all().any { trip ->
            trip.status == TripStatus.COMPLETED && trip.actualStart?.isAfter(cutoff) == true
        }
        assumeTrue("The account has completed trips in the last 14 days", !recentCompleted)
        val planned = trips.planned("history no completed")
        openHistory()

        app.waitFor(row(planned.origin.label))
        rule.onNodeWithText(NO_COMPLETED_TRIPS).assertIsDisplayed()
    }

    /** View trip history, failure 2b: loading fails without a connection, and Retry loads the trips once it's back. */
    @Test
    fun loadingFailureOffersRetry() {
        val planned = trips.planned("history retry")
        app.setNetworkEnabled(false)
        openHistory()

        app.waitFor(hasText(TRIP_HISTORY_FAILED))
        app.setNetworkEnabled(true)
        rule.onNodeWithText("Retry").performClick()
        app.waitFor(row(planned.origin.label))
    }

    /** View trip history, failure 2a: an account with no trips sees "No trips yet." */
    @Test
    fun accountWithoutTripsSaysNoTripsYet() {
        assumeTrue("The account already has trips", trips.all().isEmpty())
        openHistory()

        app.waitFor(hasText("No trips yet."))
    }

    // opens the History tab and waits for it to load
    private fun openHistory() {
        rule.onNode(HISTORY_TAB).performClick()
        app.waitFor(hasText("Last 14 days", substring = true))
    }

    // opens the date range and sort menu, whose pill reads [pill], and picks [option]
    private fun chooseOption(pill: String, option: String) {
        rule.onNodeWithText(pill).performClick()
        rule.onNodeWithText(option).performClick()
    }

    // scrolls the History tab until [matcher] is on screen
    private fun scrollTo(matcher: SemanticsMatcher) {
        rule.onNode(hasScrollToNodeAction()).performScrollToNode(matcher)
    }

    // the row of the trip that starts at [origin]
    private fun row(origin: String) = hasText("$origin to ", substring = true) and hasClickAction()
}
