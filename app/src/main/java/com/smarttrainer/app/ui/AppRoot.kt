package com.smarttrainer.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.smarttrainer.app.R
import com.smarttrainer.app.data.repo.Settings
import com.smarttrainer.app.ui.screens.ArmProgramScreen
import com.smarttrainer.app.ui.screens.DataScreen
import com.smarttrainer.app.ui.screens.ExerciseDetailScreen
import com.smarttrainer.app.ui.screens.ExercisesScreen
import com.smarttrainer.app.ui.screens.GymScreen
import com.smarttrainer.app.ui.screens.HomeScreen
import com.smarttrainer.app.ui.screens.NutritionScreen
import com.smarttrainer.app.ui.screens.OnboardingScreen
import com.smarttrainer.app.ui.screens.PrivacyScreen
import com.smarttrainer.app.ui.screens.ProfileScreen
import com.smarttrainer.app.ui.screens.ProgressScreen
import com.smarttrainer.app.ui.screens.SettingsScreen
import com.smarttrainer.app.ui.screens.StandaloneTimerScreen
import com.smarttrainer.app.ui.screens.TrainScreen
import com.smarttrainer.app.ui.screens.WorkoutScreen

object Routes {
    const val ONBOARDING = "onboarding"; const val EDIT_PROFILE = "edit_profile"
    const val HOME = "home"; const val TRAIN = "train"; const val EXERCISES = "exercises"; const val PROGRESS = "progress"; const val PROFILE = "profile"
    const val EXERCISE = "exercise/{id}"; fun exercise(id: String) = "exercise/$id"
    const val WORKOUT = "workout"; const val TIMER = "timer"; const val SETTINGS = "settings"; const val GYM = "gym"
    const val NUTRITION = "nutrition"; const val DATA = "data"; const val PRIVACY = "privacy"; const val ARMS = "arms"
}

private data class Tab(val route: String, val label: Int, val icon: ImageVector)

private val tabs = listOf(
    Tab(Routes.HOME, R.string.tab_home, Icons.Default.Home),
    Tab(Routes.TRAIN, R.string.tab_train, Icons.Default.FitnessCenter),
    Tab(Routes.EXERCISES, R.string.tab_exercises, Icons.Default.ViewList),
    Tab(Routes.PROGRESS, R.string.tab_progress, Icons.Default.Insights),
    Tab(Routes.PROFILE, R.string.tab_profile, Icons.Default.Person),
)

@Composable
fun AppRoot(settings: Settings) {
    val updVm: com.smarttrainer.app.ui.ProfileViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    androidx.compose.runtime.LaunchedEffect(Unit) { updVm.checkForUpdates(manual = false) }
    UpdateDialog(updVm)
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val showBar = tabs.any { it.route == route }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBar) NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = route == tab.route,
                        onClick = {
                            nav.navigate(tab.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true; restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, null) },
                        label = { Text(stringResource(tab.label), maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                            indicatorColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                        ),
                    )
                }
            }
        },
    ) { pad ->
        NavHost(nav, startDestination = if (settings.onboardingDone) Routes.HOME else Routes.ONBOARDING, modifier = Modifier.padding(pad)) {
            composable(Routes.ONBOARDING) { OnboardingScreen(editing = false, onDone = { nav.navigate(Routes.HOME) { popUpTo(Routes.ONBOARDING) { inclusive = true } } }) }
            composable(Routes.EDIT_PROFILE) { OnboardingScreen(editing = true, onDone = { nav.popBackStack() }) }
            composable(Routes.HOME) { HomeScreen(nav) }
            composable(Routes.TRAIN) { TrainScreen(nav) }
            composable(Routes.EXERCISES) { ExercisesScreen(nav) }
            composable(Routes.PROGRESS) { ProgressScreen(nav) }
            composable(Routes.PROFILE) { ProfileScreen(nav) }
            composable(Routes.EXERCISE, arguments = listOf(navArgument("id") { type = NavType.StringType })) {
                ExerciseDetailScreen(it.arguments?.getString("id").orEmpty(), nav)
            }
            composable(Routes.WORKOUT) { WorkoutScreen(nav) }
            composable(Routes.TIMER) { StandaloneTimerScreen(nav) }
            composable(Routes.SETTINGS) { SettingsScreen(nav) }
            composable(Routes.GYM) { GymScreen(nav) }
            composable(Routes.NUTRITION) { NutritionScreen(nav) }
            composable(Routes.DATA) { DataScreen(nav) }
            composable(Routes.PRIVACY) { PrivacyScreen(nav) }
            composable(Routes.ARMS) { ArmProgramScreen(nav) }
        }
    }
}
