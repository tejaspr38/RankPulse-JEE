package com.vajrajee.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.vajrajee.app.ui.screens.backlogs.BacklogsScreen
import com.vajrajee.app.ui.screens.focus.FocusScreen
import com.vajrajee.app.ui.screens.focus.FocusViewModel
import com.vajrajee.app.ui.screens.quiz.QuizScreen
import com.vajrajee.app.ui.screens.shield.ShieldScreen
import com.vajrajee.app.ui.screens.stats.StatsScreen
import com.vajrajee.app.ui.screens.today.TodayScreen
import com.vajrajee.app.ui.theme.MutedText
import com.vajrajee.app.ui.theme.ObsidianCard
import com.vajrajee.app.ui.theme.PhysicsCyan
import com.vajrajee.app.ui.theme.PrimaryText
import com.vajrajee.app.ui.theme.SubtleBorder
import com.vajrajee.app.ui.theme.VoidBlack

sealed class VajraRoute(val route: String, val label: String, val icon: ImageVector? = null) {
    data object Today : VajraRoute("today", "Today", Icons.Rounded.Home)
    data object Focus : VajraRoute("focus", "Focus", Icons.Rounded.Timer)
    data object Shield : VajraRoute("shield", "Shield", Icons.Rounded.Shield)
    data object Backlogs : VajraRoute("backlogs", "Backlogs", Icons.Rounded.Checklist)
    data object Stats : VajraRoute("stats", "Stats", Icons.Rounded.BarChart)
    data object Quiz : VajraRoute("quiz?mistakesOnly={mistakesOnly}", "Quiz") {
        fun createRoute(mistakesOnly: Boolean = false) = "quiz?mistakesOnly=$mistakesOnly"
    }
}

private val bottomNavItems = listOf(
    VajraRoute.Today,
    VajraRoute.Focus,
    VajraRoute.Shield,
    VajraRoute.Backlogs,
    VajraRoute.Stats
)

@Composable
fun VajraNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showNavChrome = bottomNavItems.any { item ->
        currentDestination?.hierarchy?.any { it.route == item.route } == true
    }

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        val isTablet = maxWidth >= 600.dp

        Scaffold(
            containerColor = VoidBlack,
            bottomBar = {
                if (showNavChrome && !isTablet) {
                    Column {
                        HorizontalDivider(thickness = 1.dp, color = SubtleBorder)
                        NavigationBar(
                            containerColor = ObsidianCard,
                            tonalElevation = 0.dp
                        ) {
                            bottomNavItems.forEach { destination ->
                                val selected = currentDestination?.hierarchy?.any {
                                    it.route == destination.route
                                } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTab(destination.route) },
                                    icon = {
                                        destination.icon?.let {
                                            Icon(imageVector = it, contentDescription = destination.label)
                                        }
                                    },
                                    label = { Text(destination.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PhysicsCyan,
                                        selectedTextColor = PhysicsCyan,
                                        indicatorColor = PhysicsCyan.copy(alpha = 0.14f),
                                        unselectedIconColor = MutedText,
                                        unselectedTextColor = MutedText
                                    )
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showNavChrome && isTablet) {
                    NavigationRail(
                        containerColor = ObsidianCard,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "Vajra JEE",
                            tint = PhysicsCyan,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "RANKPULSE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        bottomNavItems.forEach { destination ->
                            val selected = currentDestination?.hierarchy?.any {
                                it.route == destination.route
                            } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(destination.route) },
                                icon = {
                                    destination.icon?.let {
                                        Icon(imageVector = it, contentDescription = destination.label)
                                    }
                                },
                                label = { Text(destination.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = PhysicsCyan,
                                    selectedTextColor = PhysicsCyan,
                                    indicatorColor = PhysicsCyan.copy(alpha = 0.14f),
                                    unselectedIconColor = MutedText,
                                    unselectedTextColor = MutedText
                                )
                            )
                        }
                    }
                    VerticalDivider(thickness = 1.dp, color = SubtleBorder)
                }

                NavHost(
                    navController = navController,
                    startDestination = VajraRoute.Today.route,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(VajraRoute.Today.route) {
                        val focusViewModel: FocusViewModel = hiltViewModel()
                        TodayScreen(
                            onStartFocusForSubject = { subject ->
                                focusViewModel.selectSubject(subject)
                                navigateTab(VajraRoute.Focus.route)
                            },
                            onOpenQuiz = { mistakesOnly ->
                                navController.navigate(VajraRoute.Quiz.createRoute(mistakesOnly))
                            },
                            onOpenBacklogs = {
                                navigateTab(VajraRoute.Backlogs.route)
                            }
                        )
                    }

                    composable(VajraRoute.Focus.route) {
                        FocusScreen()
                    }

                    composable(VajraRoute.Shield.route) {
                        ShieldScreen(
                            onOpenFocus = { navigateTab(VajraRoute.Focus.route) }
                        )
                    }

                    composable(VajraRoute.Backlogs.route) {
                        BacklogsScreen(
                            onOpenQuiz = {
                                navController.navigate(VajraRoute.Quiz.createRoute(false))
                            }
                        )
                    }

                    composable(VajraRoute.Stats.route) {
                        StatsScreen()
                    }

                    composable(
                        route = VajraRoute.Quiz.route,
                        arguments = listOf(
                            navArgument("mistakesOnly") {
                                type = NavType.BoolType
                                defaultValue = false
                            }
                        )
                    ) { entry ->
                        val mistakesOnly = entry.arguments?.getBoolean("mistakesOnly") ?: false
                        QuizScreen(
                            initialMistakesOnly = mistakesOnly,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
