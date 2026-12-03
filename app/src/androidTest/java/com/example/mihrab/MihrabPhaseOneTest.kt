package com.example.mihrab

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mihrab.ui.components.SensorStatusCard
import com.example.mihrab.ui.navigation.MihrabNavHost
import com.example.mihrab.ui.screens.home.HomeScreen
import com.example.mihrab.ui.screens.settings.SettingsViewModel
import com.example.mihrab.ui.sensors.SensorReadings
import com.example.mihrab.ui.sensors.SmartSensorsViewModel
import com.example.mihrab.ui.theme.MihrabTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class MihrabPhaseOneTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun splashOpensHomeAndEveryDestinationReturnsToHome() {
        lateinit var controller: NavHostController
        val visitedRoutes = mutableListOf<String>()
        compose.setContent {
            MihrabTheme {
                controller = rememberNavController()
                LaunchedEffect(controller) {
                    controller.currentBackStackEntryFlow.collect { entry ->
                        entry.destination.route?.let { visitedRoutes.add(it) }
                    }
                }
                val activity = checkNotNull(LocalActivity.current as? ComponentActivity)
                val viewModels = remember(activity) { ViewModelProvider(activity) }
                val navigationLifecycle = remember {
                    object : LifecycleOwner {
                        override val lifecycle = LifecycleRegistry(this).apply {
                            currentState = Lifecycle.State.STARTED
                        }
                    }
                }
                CompositionLocalProvider(LocalLifecycleOwner provides navigationLifecycle) {
                    MihrabNavHost(
                        sensors = viewModels[SmartSensorsViewModel::class.java],
                        settings = viewModels[SettingsViewModel::class.java],
                        navController = controller
                    )
                }
            }
        }

        val welcome = text(R.string.home_welcome)
        compose.waitUntil(timeoutMillis = 7_000) {
            compose.onAllNodesWithText(welcome).fetchSemanticsNodes().isNotEmpty()
        }
        compose.runOnIdle {
            assertEquals(listOf("splash", "home"), visitedRoutes)
            assertNull(controller.previousBackStackEntry)
        }

        val destinations = listOf(
            R.string.qibla_title to "qibla",
            R.string.morning_title to "morning_athkar",
            R.string.evening_title to "evening_athkar",
            R.string.settings_title to "settings"
        )
        for ((title, route) in destinations) {
            val destination = if (title == R.string.settings_title) {
                compose.onNodeWithContentDescription(text(title))
            } else {
                compose.onNodeWithText(text(title))
            }
            destination.performScrollTo().performClick()
            compose.onNodeWithText(text(title)).assertIsDisplayed()
            compose.runOnIdle { assertEquals(route, controller.currentDestination?.route) }

            compose.onNodeWithContentDescription(text(R.string.navigate_back)).performClick()
            compose.onNodeWithText(welcome).performScrollTo().assertIsDisplayed()
            compose.runOnIdle { assertNull(controller.previousBackStackEntry) }
        }
    }

    @Test
    fun sensorStatusRemainsReachableInCompactViewportWithLargeText() {
        compose.setContent {
            val largeText = Density(density = LocalDensity.current.density, fontScale = 1.6f)
            CompositionLocalProvider(LocalDensity provides largeText) {
                MihrabTheme {
                    Box(Modifier.size(width = 300.dp, height = 420.dp)) {
                        HomeScreen(
                            sensorStatus = { SensorStatusCard(SensorReadings(), Modifier.fillMaxWidth()) },
                            onQibla = {},
                            onMorningAthkar = {},
                            onEveningAthkar = {},
                            onSettings = {}
                        )
                    }
                }
            }
        }

        compose.onNodeWithText(text(R.string.sensor_title)).performScrollTo().assertIsDisplayed()
        compose.onAllNodesWithContentDescription(
            text(R.string.sensor_unavailable),
            useUnmergedTree = true
        ).assertCountEquals(3)
    }

    private fun text(id: Int): String =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id)
}
