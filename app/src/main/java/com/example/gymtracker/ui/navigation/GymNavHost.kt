package com.example.gymtracker.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.gymtracker.ui.screens.backup.BackupScreen
import com.example.gymtracker.ui.screens.routine.RoutineEditorScreen
import com.example.gymtracker.ui.screens.routine.RoutineScreen
import com.example.gymtracker.ui.screens.session.ActiveSessionScreen
import com.example.gymtracker.ui.screens.session.SessionScreen
import com.example.gymtracker.ui.screens.stats.StatsScreen

private const val ROUTINE_ID_ARG = "routineId"
private const val ROUTINE_EDITOR_ROUTE = "rutina/{$ROUTINE_ID_ARG}"

private const val SESSION_ID_ARG = "sessionId"
const val ACTIVE_SESSION_ROUTE = "sesion/{$SESSION_ID_ARG}"

fun routineEditorRoute(routineId: String): String = "rutina/$routineId"

fun activeSessionRoute(sessionId: String): String = "sesion/$sessionId"

@Composable
fun GymNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = GymDestination.Routine.route,
        modifier = modifier.fillMaxSize(),
    ) {
        composable(GymDestination.Routine.route) {
            RoutineScreen(
                onOpenRoutine = { routineId ->
                    navController.navigate(routineEditorRoute(routineId))
                },
            )
        }
        composable(
            route = ROUTINE_EDITOR_ROUTE,
            arguments = listOf(
                navArgument(ROUTINE_ID_ARG) { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val routineId = backStackEntry.arguments?.getString(ROUTINE_ID_ARG).orEmpty()
            RoutineEditorScreen(
                routineId = routineId,
                onBack = { navController.popBackStack() },
            )
        }
        composable(GymDestination.Session.route) {
            SessionScreen(
                onOpenSession = { sessionId ->
                    navController.navigate(activeSessionRoute(sessionId))
                },
                onOpenRoutines = {
                    navController.navigate(GymDestination.Routine.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
            )
        }
        composable(
            route = ACTIVE_SESSION_ROUTE,
            arguments = listOf(
                navArgument(SESSION_ID_ARG) { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val sessionId = backStackEntry.arguments?.getString(SESSION_ID_ARG).orEmpty()
            ActiveSessionScreen(
                sessionId = sessionId,
                onBack = { navController.popBackStack() },
            )
        }
        composable(GymDestination.Stats.route) { StatsScreen() }
        composable(GymDestination.Backup.route) { BackupScreen() }
    }
}
