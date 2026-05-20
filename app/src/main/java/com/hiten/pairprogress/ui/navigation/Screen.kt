package com.hiten.pairprogress.ui.navigation

sealed class Screen(val route: String) {
	object Splash : Screen("splash_screen")
	object Login : Screen("login_screen")
	object Main : Screen("main_graph")
	object AddHabit : Screen("add_habit_flow")
}
