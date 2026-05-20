package com.hiten.pairprogress.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.hiten.pairprogress.ui.screens.MainScreen
import com.hiten.pairprogress.ui.screens.auth.LoginScreen
import com.hiten.pairprogress.ui.screens.auth.SplashScreen
import com.hiten.pairprogress.ui.screens.habit.AddHabitScreen

@Composable
fun PairProgressNavGraph(navController: NavHostController) {
	NavHost(
		navController = navController,
		startDestination = Screen.Splash.route
	) {
		composable(route = Screen.Splash.route) {
			SplashScreen(
				onSplashFinished = { isLoggedIn ->
					val destination = if (isLoggedIn) Screen.Main.route else Screen.Login.route

					navController.navigate(destination) {
						popUpTo(Screen.Splash.route) { inclusive = true }
					}
				}
			)
		}

		composable(route = Screen.Login.route) {
			LoginScreen(
				onLoginSuccess = {
					navController.navigate(Screen.Main.route) {
						popUpTo(Screen.Login.route) { inclusive = true }
					}
				}
			)
		}

		composable(route = Screen.Main.route) {
			MainScreen(
				onOpenAddHabit = {
					navController.navigate(Screen.AddHabit.route)
				}
			)
		}

		composable(
			route = Screen.AddHabit.route,
			enterTransition = {
				slideInVertically(animationSpec = tween(220)) { it } + fadeIn(tween(140))
			},
			exitTransition = {
				slideOutVertically(animationSpec = tween(180)) { it } + fadeOut(tween(120))
			},
			popEnterTransition = {
				slideInVertically(animationSpec = tween(220)) { it } + fadeIn(tween(140))
			},
			popExitTransition = {
				slideOutVertically(animationSpec = tween(180)) { it } + fadeOut(tween(120))
			}
		) {
			AddHabitScreen(
				onFinished = { navController.popBackStack() }
			)
		}
	}
}
