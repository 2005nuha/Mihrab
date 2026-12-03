package com.example.mihrab.ui.navigation

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.example.mihrab.ui.screens.athkar.AthkarMode
import com.example.mihrab.ui.screens.settings.MihrabSettings
import com.example.mihrab.ui.sensors.LightCondition
import com.example.mihrab.ui.sensors.RotationDirection
import com.example.mihrab.ui.sensors.SmartSensorEvent
import com.example.mihrab.ui.sensors.SmartSensorsViewModel
import kotlinx.coroutines.flow.StateFlow

private const val TransitionCooldownMs = 1_200L
private const val LightPriorityDelayMs = 220L

internal class SmartNavigationCoordinator(
    private val navController: NavHostController,
    private val sensors: SmartSensorsViewModel,
    private val settings: StateFlow<MihrabSettings?>,
    private val postReminder: (AthkarMode) -> Unit
) {
    private val handler = Handler(Looper.getMainLooper())
    private var started = false
    private var route: String? = null
    private var navigatingAutomatically = false
    private var blockedUntil = 0L
    private var pendingLight: SmartSensorEvent.LightChanged? = null

    private val destinationListener = NavController.OnDestinationChangedListener { _, destination, _ ->
        val previous = route
        route = destination.route
        // System Back and other explicit route changes use the same cooldown as on-screen controls.
        if (previous != null && previous != SplashRoute && previous != route && !navigatingAutomatically) {
            startCooldown()
        }
        sensors.setActive(route.allowsSmartNavigation())
    }

    private val applyLight = Runnable {
        val event = pendingLight ?: return@Runnable
        pendingLight = null
        val preferences = settings.value
        if (canNavigate() && preferences?.lightNavigation == true && sensors.isCurrent(event) &&
            !(preferences.gyroscopeNavigation && sensors.hasGyroscopeCandidate())
        ) {
            val target = event.condition.athkarMode()?.destination() ?: return@Runnable
            if (route != target.route) navigateAutomatically(target)
        }
    }

    fun start() {
        started = true
        navController.addOnDestinationChangedListener(destinationListener)
    }

    fun stop() {
        started = false
        cancelPendingLight()
        navController.removeOnDestinationChangedListener(destinationListener)
        sensors.setActive(false)
    }

    fun openManually(entry: NavBackStackEntry, destination: Destination) {
        if (navController.currentBackStackEntry != entry) return
        startCooldown()
        navController.navigate(destination.route)
    }

    fun backManually(entry: NavBackStackEntry) {
        if (navController.currentBackStackEntry != entry) return
        startCooldown()
        navController.popBackStack()
    }

    fun openReminder(mode: AthkarMode): Boolean {
        val current = navController.currentDestination?.route ?: return false
        if (current == SplashRoute) return false
        startCooldown()
        val target = mode.destination()
        if (current != target.route) openAthkar(target)
        return true
    }

    fun onSensorEvent(event: SmartSensorEvent) {
        if (!isEligible()) return
        val preferences = settings.value ?: return
        when (event) {
            is SmartSensorEvent.LightChanged -> {
                if (!sensors.isCurrent(event)) return
                val mode = event.condition.athkarMode() ?: return
                val remindersEnabled = when (mode) {
                    AthkarMode.Morning -> preferences.morningReminder
                    AthkarMode.Evening -> preferences.eveningReminder
                }
                // The first stable classification establishes a baseline for reminders.
                if (event.previous != null && remindersEnabled && route != mode.destination().route) {
                    postReminder(mode)
                }
                if (!preferences.lightNavigation || !canNavigate()) return
                cancelPendingLight()
                pendingLight = event
                handler.postDelayed(applyLight, LightPriorityDelayMs)
            }
            is SmartSensorEvent.Gesture -> {
                if (!preferences.gyroscopeNavigation || !canNavigate() || !sensors.isCurrent(event)) return
                val target = when (event.direction) {
                    RotationDirection.PositiveY -> Destination.Evening
                    RotationDirection.NegativeY -> Destination.Morning
                    RotationDirection.Stable -> return
                }
                if (route == target.route) startCooldown() else navigateAutomatically(target)
            }
        }
    }

    private fun navigateAutomatically(target: Destination) {
        startCooldown()
        navigatingAutomatically = true
        try {
            openAthkar(target)
        } finally {
            navigatingAutomatically = false
        }
    }

    private fun openAthkar(target: Destination) {
        navController.navigate(target.route) {
            popUpTo(HomeRoute) { inclusive = false }
            launchSingleTop = true
        }
    }

    private fun isEligible(): Boolean =
        started && route.allowsSmartNavigation() &&
            navController.currentDestination?.route == route

    private fun canNavigate(): Boolean = isEligible() && SystemClock.elapsedRealtime() >= blockedUntil

    private fun startCooldown() {
        cancelPendingLight()
        blockedUntil = SystemClock.elapsedRealtime() + TransitionCooldownMs
    }

    private fun cancelPendingLight() {
        handler.removeCallbacks(applyLight)
        pendingLight = null
    }
}

private fun String?.allowsSmartNavigation(): Boolean =
    this == HomeRoute || this == Destination.Morning.route || this == Destination.Evening.route

private fun LightCondition.athkarMode(): AthkarMode? = when (this) {
    LightCondition.High -> AthkarMode.Morning
    LightCondition.Low -> AthkarMode.Evening
    LightCondition.Medium -> null
}

private fun AthkarMode.destination(): Destination = when (this) {
    AthkarMode.Morning -> Destination.Morning
    AthkarMode.Evening -> Destination.Evening
}
