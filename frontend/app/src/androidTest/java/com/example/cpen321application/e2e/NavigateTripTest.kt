package com.example.cpen321application.e2e

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cpen321application.data.Trip
import com.example.cpen321application.data.TripStatus
import com.example.cpen321application.testing.AppDriver
import com.example.cpen321application.testing.HISTORY_TAB
import com.example.cpen321application.testing.TestTrips
import com.example.cpen321application.ui.main.TRIP_CHANGE_OFFLINE
import com.example.cpen321application.ui.navigation.NOT_LIVE_TEXT
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val LIVE_POLL_TIMEOUT_MS = 20_000L // the app asks for live updates every 15 s

private val FIRST_LEG = hasText("Leg 1 of ", substring = true)
private val SECOND_LEG = hasText("Leg 2 of ", substring = true)
private val NEXT_LEG = hasText("Next leg") and hasClickAction()

/**
 * End-to-end tests for the Navigate trip use case (Use Case 3), against the real backend and Google Routes.
 *
 * Before running, sign in inside the app on the emulator (`scripts/run-frontend-e2e-tests` waits for this). The
 * account must have no active trip. Each test saves its own planned transit trip through the backend, starts it from
 * History, and cancels whatever trip is still active afterwards. Moving along a leg needs the phone to move, so the
 * tests step through legs with Next leg; the turn-by-turn card and arriving are checked by hand (see Testing.md).
 */
@RunWith(AndroidJUnit4::class)
class NavigateTripTest {
    @get:Rule
    val rule = createEmptyComposeRule()

    private val app = AppDriver(rule)
    private val trips by lazy { TestTrips(app.token) }

    @Before
    fun setUp() {
        trips.cancelActive() // left behind by a run that stopped early
        trips.deletePlanned()
        app.grantLocation()
        app.launchApp()
    }

    @After
    fun tearDown() {
        app.setNetworkEnabled(true) // in case a test without a connection stopped early
        app.close()
        trips.cancelActive()
        trips.deletePlanned()
    }

    /**
     * Navigate trip, success 1–2 and failure 4a: starting a planned trip from History saves it as active and opens
     * Navigation, which the app reopens after it is closed; Next leg moves on by hand.
     */
    @Test
    fun startsAPlannedTripAndMovesOnWithNextLeg() {
        val planned = trips.planned("navigate start")
        startFromHistory(planned)

        app.waitFor(FIRST_LEG)
        assertEquals(TripStatus.ACTIVE, statusOf(planned))
        app.launchApp(screen = FIRST_LEG) // closed during the trip, the app reopens Navigation

        rule.onNode(NEXT_LEG).performClick()
        app.waitFor(SECOND_LEG)
    }

    /**
     * Navigate trip, failure 5a: End away from the destination asks first. Keep going returns to Navigation, and
     * End trip cancels the trip, so it isn't counted in the totals.
     */
    @Test
    fun endingEarlyAsksAndCancelsTheTrip() {
        val planned = trips.planned("navigate end early")
        startFromHistory(planned)
        app.waitFor(FIRST_LEG)

        rule.onNodeWithText("End").performClick()
        app.waitFor(hasText("End trip early?"))
        rule.onNodeWithText("Keep going").performClick()
        rule.onNode(FIRST_LEG).assertIsDisplayed()
        assertEquals(TripStatus.ACTIVE, statusOf(planned))

        rule.onNodeWithText("End").performClick()
        rule.onNodeWithText("End trip").performClick()
        app.waitFor(HISTORY_TAB)
        assertEquals(TripStatus.CANCELLED, statusOf(planned))
    }

    /**
     * Navigate trip, failure 2a: starting a trip while another is active asks first. Keep current trip changes
     * nothing, and End and start cancels the current trip and starts the new one.
     */
    @Test
    fun startingWhileATripIsActiveAsksFirst() {
        val next = trips.planned("navigate next")
        val current = trips.active("navigate current") // saved by "another device" after the app opened

        startFromHistory(next)
        app.waitFor(hasText("End your current trip?"))
        rule.onNodeWithText("Keep current trip").performClick()
        assertEquals(TripStatus.ACTIVE, statusOf(current))
        assertEquals(TripStatus.PLANNED, statusOf(next))

        startButtonOf(next).performClick()
        app.waitFor(hasText("End your current trip?"))
        rule.onNodeWithText("End and start").performClick()
        app.waitFor(FIRST_LEG)
        assertEquals(TripStatus.CANCELLED, statusOf(current))
        assertEquals(TripStatus.ACTIVE, statusOf(next))
    }

    /** Navigate trip, failure 2b: with no connection, starting says so and the trip stays planned. */
    @Test
    fun noConnectionKeepsTheTripPlanned() {
        val planned = trips.planned("navigate offline")
        openHistoryAt(planned)

        app.setNetworkEnabled(false)
        startButtonOf(planned).performClick()
        app.waitFor(hasText(TRIP_CHANGE_OFFLINE))
        rule.onNode(FIRST_LEG).assertDoesNotExist()
        app.setNetworkEnabled(true)

        assertEquals(TripStatus.PLANNED, statusOf(planned))
    }

    /** Navigate trip, failure 6a: when live data can't be reached, the transit leg says its times are scheduled. */
    @Test
    fun withoutLiveDataShowsScheduledTimes() {
        val planned = trips.planned("navigate not live")
        startFromHistory(planned)
        app.waitFor(FIRST_LEG)

        app.setNetworkEnabled(false)
        // steps to the transit leg, whose card shows whether its times are live
        while (!app.exists(hasText(NOT_LIVE_TEXT)) && app.exists(NEXT_LEG)) {
            runCatching { rule.waitUntil(LIVE_POLL_TIMEOUT_MS) { app.exists(hasText(NOT_LIVE_TEXT)) } }
                .onFailure { rule.onNode(NEXT_LEG).performClick() }
        }
        rule.onNode(hasText(NOT_LIVE_TEXT)).assertIsDisplayed()
    }

    // opens History and waits for [trip]'s row
    private fun openHistoryAt(trip: Trip) {
        rule.onNode(HISTORY_TAB).performClick()
        app.waitFor(row(trip))
    }

    // taps Start on [trip]'s row in History
    private fun startFromHistory(trip: Trip) {
        openHistoryAt(trip)
        startButtonOf(trip).performClick()
    }

    private fun startButtonOf(trip: Trip) = rule.onNode(hasText("Start") and hasClickAction() and hasAnyAncestor(row(trip)))

    private fun row(trip: Trip) = hasText("${trip.origin.label} to ", substring = true) and hasClickAction()

    private fun statusOf(trip: Trip): TripStatus = trips.all().single { it.id == trip.id }.status
}
