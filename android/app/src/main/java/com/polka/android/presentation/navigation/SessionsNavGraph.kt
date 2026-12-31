package com.polka.android.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.polka.android.presentation.coreScreens.SessionsScreen
import com.polka.android.presentation.sessionsSys.SessionScreen

fun NavGraphBuilder.sessionsNavGraph(
    navController: NavController
){
    navigation(
        startDestination = Destination.SessionsSessions.route,
        route = "sessions"
    ) {
        composable(Destination.SessionsSessions.route) {
            SessionsScreen(navController = navController)
        }

        composable(
            route = Destination.Session.route,
            arguments = listOf(
                navArgument("sessionId") {
                    type = NavType.LongType
                }
            )
        ) {
            SessionScreen(navController = navController)
        }
    }
}