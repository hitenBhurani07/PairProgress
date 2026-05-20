package com.hiten.pairprogress.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.hiten.pairprogress.ui.screens.dashboard.DashboardScreen
import com.hiten.pairprogress.ui.screens.habit.components.AmoledBlack
import com.hiten.pairprogress.ui.screens.habit.components.NeonGreen

sealed class BottomNavItem(val route: String, val title: String, val icon: ImageVector) {
    data object Dashboard : BottomNavItem("dashboard", "Home", Icons.Filled.Home)
    data object Tasks : BottomNavItem("tasks", "Tasks", Icons.Filled.Checklist)
    data object Stats : BottomNavItem("stats", "Stats", Icons.Filled.BarChart)
    data object Profile : BottomNavItem("profile", "Profile", Icons.Filled.Person)
}

@Composable
fun MainScreen(
    onOpenAddHabit: () -> Unit
) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            PairProgressBottomBar(
                navController = navController,
                onOpenAddHabit = onOpenAddHabit
            )
        },
        containerColor = AmoledBlack
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AmoledBlack)
                .padding(paddingValues)
        ) {
            NavHost(
                navController = navController,
                startDestination = BottomNavItem.Dashboard.route
            ) {
                composable(BottomNavItem.Dashboard.route) { DashboardScreen() }
                composable(BottomNavItem.Tasks.route) { PlaceholderScreen("Tasks") }
                composable(BottomNavItem.Stats.route) { PlaceholderScreen("Stats") }
                composable(BottomNavItem.Profile.route) { PlaceholderScreen("Profile") }
            }
        }
    }
}

@Composable
private fun PairProgressBottomBar(
    navController: NavHostController,
    onOpenAddHabit: () -> Unit
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val pulseTransition = rememberInfiniteTransition(label = "addHabitPulse")
    val addPulse by pulseTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "addHabitPulseScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(Color.White.copy(alpha = 0.065f))
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(26.dp))
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomItem(
                item = BottomNavItem.Dashboard,
                selected = currentDestination?.hierarchy?.any { it.route == BottomNavItem.Dashboard.route } == true,
                navController = navController,
                modifier = Modifier.weight(1f)
            )
            BottomItem(
                item = BottomNavItem.Tasks,
                selected = currentDestination?.hierarchy?.any { it.route == BottomNavItem.Tasks.route } == true,
                navController = navController,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.weight(1f))
            BottomItem(
                item = BottomNavItem.Stats,
                selected = currentDestination?.hierarchy?.any { it.route == BottomNavItem.Stats.route } == true,
                navController = navController,
                modifier = Modifier.weight(1f)
            )
            BottomItem(
                item = BottomNavItem.Profile,
                selected = currentDestination?.hierarchy?.any { it.route == BottomNavItem.Profile.route } == true,
                navController = navController,
                modifier = Modifier.weight(1f)
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-24).dp)
                .size(66.dp)
                .scale(addPulse)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            NeonGreen,
                            Color(0xFF22D3EE)
                        )
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                .clickable(onClick = onOpenAddHabit),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add habit", tint = Color.Black, modifier = Modifier.size(30.dp))
        }
    }
}

@Composable
private fun BottomItem(
    item: BottomNavItem,
    selected: Boolean,
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val tint by animateColorAsState(
        targetValue = if (selected) NeonGreen else Color.White.copy(alpha = 0.58f),
        animationSpec = tween(180),
        label = "bottomItemTint"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 0.96f,
        animationSpec = tween(180),
        label = "bottomItemScale"
    )

    Column(
        modifier = modifier
            .clickable {
                navController.navigate(item.route) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
            .padding(vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = item.title,
            tint = tint,
            modifier = Modifier
                .size(25.dp)
                .scale(scale)
        )
        Text(
            text = item.title,
            color = tint,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = title, color = Color.White.copy(alpha = 0.72f), style = MaterialTheme.typography.headlineMedium)
    }
}
