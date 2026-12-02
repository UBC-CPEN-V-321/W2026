package com.example.cpen321application.testing

import com.example.cpen321application.data.BackendApi
import com.example.cpen321application.data.PlanPlace
import com.example.cpen321application.data.PlanRequest
import com.example.cpen321application.data.RouteOption
import com.example.cpen321application.data.Trip
import com.example.cpen321application.data.TripMode
import com.example.cpen321application.data.TripStatus
import com.google.android.gms.maps.model.LatLng
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.runBlocking

/** Every place in a trip these helpers save starts with it, so cleanup finds only the tests' own trips. */
const val TEST_TRIP_PREFIX = "Trailmix e2e"

private val UBC = LatLng(49.2606, -123.2460)
private val WATERFRONT = LatLng(49.2857, -123.1115)
private const val TRIP_MINUTES = 45L // how long a completed test trip took

// the one route these helpers plan per test run: each plan counts against the user's 20 a day (NFR 2)
private var sharedRoute: RouteOption? = null

/**
 * Saves trips for the end-to-end tests straight through the backend, the way another device would, so a test can
 * start from the history it needs instead of assuming the account has one.
 *
 * Every trip reuses one transit route from UBC to Waterfront, planned once per run, renamed so each test can find
 * its own trips.
 *
 * Planned trips are deleted afterwards. Completed and cancelled trips can't be deleted through the API, so they stay
 * in the account; [completedLongAgo] dates its trip [daysAgo] days back, so it only shows under "All time".
 */
class TestTrips(private val token: String) {
    /** A transit route from UBC to Waterfront whose places are named "[TEST_TRIP_PREFIX] [name] from/to". */
    fun plan(name: String): RouteOption {
        val route = sharedRoute ?: planUbcToWaterfront().also { sharedRoute = it }
        val legs = route.legs.toMutableList()
        legs[0] = legs.first().copy(from = legs.first().from.copy(label = "$TEST_TRIP_PREFIX $name from"))
        legs[legs.lastIndex] = legs.last().copy(to = legs.last().to.copy(label = "$TEST_TRIP_PREFIX $name to"))
        return route.copy(legs = legs)
    }

    private fun planUbcToWaterfront(): RouteOption = runBlocking {
        val request = PlanRequest(
            origin = PlanPlace("UBC", UBC),
            destination = PlanPlace("Waterfront", WATERFRONT),
            arriveBy = null,
            modes = setOf(TripMode.TRANSIT),
        )
        BackendApi.planTrip(token, request).options.first()
    }

    /** Saves a planned trip named [name] for later. */
    fun planned(name: String): Trip = runBlocking {
        BackendApi.saveTrip(token, plan(name), TripStatus.PLANNED, arriveBy = null, at = Instant.now())
    }

    /** Saves an active trip named [name], started now. */
    fun active(name: String): Trip = runBlocking {
        BackendApi.saveTrip(token, plan(name), TripStatus.ACTIVE, arriveBy = null, at = Instant.now())
    }

    /** Saves a trip named [name] that started [daysAgo] days ago and was completed. */
    fun completedLongAgo(name: String, daysAgo: Long): Trip = runBlocking {
        val start = Instant.now().minus(Duration.ofDays(daysAgo))
        val trip = BackendApi.saveTrip(token, plan(name), TripStatus.ACTIVE, arriveBy = null, at = start)
        BackendApi.changeTripStatus(token, trip.id, TripStatus.COMPLETED, start.plus(Duration.ofMinutes(TRIP_MINUTES)))
    }

    /** All of the account's trips. */
    fun all(): List<Trip> = runBlocking { BackendApi.getTripHistory(token) }

    /** Cancels the account's active trip, if any, so the next test starts without one. */
    fun cancelActive() = runBlocking {
        BackendApi.getTripHistory(token)
            .filter { it.status == TripStatus.ACTIVE }
            .forEach { BackendApi.changeTripStatus(token, it.id, TripStatus.CANCELLED, Instant.now()) }
    }

    /** Deletes the planned trips these helpers saved. */
    fun deletePlanned() = runBlocking {
        BackendApi.getTripHistory(token)
            .filter { it.status == TripStatus.PLANNED && it.origin.label.startsWith(TEST_TRIP_PREFIX) }
            .forEach { BackendApi.deleteTrip(token, it.id) }
    }
}
