package com.example.mihrab.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.mihrab.notifications.AthkarReminders
import com.example.mihrab.ui.components.LiveSensorStatusCard
import com.example.mihrab.ui.screens.athkar.AthkarMode
import com.example.mihrab.ui.screens.athkar.AthkarRoute
import com.example.mihrab.ui.screens.athkar.AthkarViewModel
import com.example.mihrab.ui.screens.home.HomeScreen
import com.example.mihrab.ui.screens.qibla.QiblaRoute
import com.example.mihrab.ui.screens.qibla.QiblaViewModel
import com.example.mihrab.ui.screens.settings.SettingsRoute
import com.example.mihrab.ui.screens.settings.SettingsViewModel
import com.example.mihrab.ui.screens.splash.SplashScreen
import com.example.mihrab.ui.sensors.SmartSensorsViewModel
import com.example.mihrab.ui.theme.Ivory
import kotlinx.coroutines.flow.collect

internal const val SplashRoute = "splash"
internal const val HomeRoute = "home"

internal enum class Destination(val route: String) {
    Qibla("qibla"),
    Morning("morning_athkar"),
    Evening("evening_athkar"),
    Settings("settings")
}

@Composable
internal fun MihrabNavHost(
    sensors: SmartSensorsViewModel,
    settings: SettingsViewModel,
    navController: NavHostController = rememberNavController(),
    reminder: AthkarMode? = null,
    onReminderHandled: (AthkarMode) -> Unit = {}
) {
    val appContext = LocalContext.current.applicationContext
    val coordinator = remember(navController, sensors, settings, appContext) {
        SmartNavigationCoordinator(navController, sensors, settings.settings) { mode ->
            AthkarReminders.post(appContext, mode)
        }
    }
    NavHost(
        navController = navController,
        startDestination = SplashRoute,
        modifier = Modifier.fillMaxSize().background(Ivory),
        enterTransition = { fadeIn(tween(240)) },
        exitTransition = { fadeOut(tween(240)) }
    ) {
        composable(SplashRoute) {
            SplashScreen(
                onComplete = {
                    navController.navigate(HomeRoute) {
                        popUpTo(SplashRoute) { inclusive = true }
                    }
                }
            )
        }
        composable(HomeRoute) { entry ->
            HomeScreen(
                sensorStatus = { LiveSensorStatusCard(sensors.readings, Modifier.fillMaxWidth()) },
                onQibla = { coordinator.openManually(entry, Destination.Qibla) },
                onMorningAthkar = { coordinator.openManually(entry, Destination.Morning) },
                onEveningAthkar = { coordinator.openManually(entry, Destination.Evening) },
                onSettings = { coordinator.openManually(entry, Destination.Settings) }
            )
        }
        Destination.entries.forEach { destination ->
            composable(destination.route) { entry ->
                val onBack: () -> Unit = { coordinator.backManually(entry) }
                when (destination) {
                    Destination.Qibla -> {
                        val viewModel = remember(entry) {
                            ViewModelProvider(entry)[QiblaViewModel::class.java]
                        }
                        QiblaRoute(viewModel, onBack)
                    }
                    Destination.Morning, Destination.Evening -> {
                        val mode = if (destination == Destination.Morning) AthkarMode.Morning
                        else AthkarMode.Evening
                        val viewModel = remember(entry) {
                            ViewModelProvider(entry)[AthkarViewModel::class.java]
                        }
                        AthkarRoute(mode, viewModel, sensors.readings, settings.settings, onBack)
                    }
                    Destination.Settings -> {
                        SettingsRoute(settings, sensors, onBack)
                    }
                }
            }
        }
    }
    LaunchedEffect(coordinator) {
        sensors.events.collect(coordinator::onSensorEvent)
    }
    LifecycleResumeEffect(coordinator) {
        coordinator.start()
        onPauseOrDispose { coordinator.stop() }
    }
    val entry by navController.currentBackStackEntryAsState()
    LaunchedEffect(coordinator, reminder, entry) {
        if (reminder != null && coordinator.openReminder(reminder)) onReminderHandled(reminder)
    }
}
