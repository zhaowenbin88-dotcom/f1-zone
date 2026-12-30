package com.example.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.F1Calendar2027Archive
import com.example.data.local.F1ChampionBios
import com.example.data.local.F1ChampionsArchive
import com.example.data.local.F1CircuitArchive
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.ChampionDetailScreen
import com.example.ui.screens.CircuitDetailScreen
import com.example.ui.screens.DriverProfileScreen
import com.example.ui.screens.FanChatScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.LiveRaceScreen
import com.example.ui.screens.LiveTimingScreen
import com.example.ui.screens.RaceResultDetailScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.StandingsScreen
import com.example.ui.screens.TeamProfileScreen
import com.example.ui.screens.TeamsHubScreen
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RacingRed
import com.example.ui.theme.SurfaceCarbon
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.F1ViewModel

object F1Routes {
    const val LIVE = "live"
    const val SCHEDULE = "schedule"
    const val STANDINGS = "standings"
    const val TEAMS = "teams"
    const val HISTORY = "history"
    const val DRIVER_DETAIL = "driver/{driverId}"
    const val TEAM_DETAIL = "team/{constructorId}"
    const val CIRCUIT_DETAIL = "circuit/{round}"
    const val CHAMPION_DETAIL = "champion/{championId}"
    const val RACE_RESULT_DETAIL = "race_result/{season}/{round}"
    const val ABOUT = "about"
    const val LIVE_TIMING = "live_timing"
    const val FAN_CHAT = "fan_chat"

    fun driverDetail(driverId: String) = "driver/$driverId"
    fun teamDetail(constructorId: String) = "team/$constructorId"
    fun circuitDetail(round: Int) = "circuit/$round"
    fun championDetail(championId: String) = "champion/$championId"
    fun raceResultDetail(season: String, round: Int) = "race_result/$season/$round"
}

private data class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val topLevelDestinations = listOf(
    TopLevelDestination(
        route = F1Routes.LIVE,
        label = "赛况",
        selectedIcon = Icons.Rounded.Speed,
        unselectedIcon = Icons.Outlined.Speed,
        testTag = "nav_tab_live",
    ),
    TopLevelDestination(
        route = F1Routes.SCHEDULE,
        label = "赛程",
        selectedIcon = Icons.Rounded.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_tab_schedule",
    ),
    TopLevelDestination(
        route = F1Routes.STANDINGS,
        label = "积分榜",
        selectedIcon = Icons.Rounded.EmojiEvents,
        unselectedIcon = Icons.Outlined.EmojiEvents,
        testTag = "nav_tab_standings",
    ),
    TopLevelDestination(
        route = F1Routes.TEAMS,
        label = "车队",
        selectedIcon = Icons.Rounded.Groups,
        unselectedIcon = Icons.Outlined.Groups,
        testTag = "nav_tab_teams",
    ),
    TopLevelDestination(
        route = F1Routes.HISTORY,
        label = "历史",
        selectedIcon = Icons.Rounded.HistoryEdu,
        unselectedIcon = Icons.Outlined.HistoryEdu,
        testTag = "nav_tab_history",
    ),
)

@Composable
fun F1App(
    viewModel: F1ViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopLevelNav = currentRoute in topLevelDestinations.map { it.route }

    val liveState by viewModel.liveState.collectAsStateWithLifecycle()
    val standingsState by viewModel.standingsState.collectAsStateWithLifecycle()
    val selectedSeason by viewModel.selectedSeason.collectAsStateWithLifecycle()
    val seasonRacesState by viewModel.seasonRacesState.collectAsStateWithLifecycle()
    val raceDetailState by viewModel.raceDetailState.collectAsStateWithLifecycle()
    val teams by viewModel.teams.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    val navigateToTab: (String) -> Unit = { route ->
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
            .background(ObsidianBg),
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets.statusBars,
            floatingActionButtonPosition = FabPosition.Center,
            floatingActionButton = {
                if (showTopLevelNav && !useNavRail) {
                    FloatingActionButton(
                        onClick = { navController.navigate(F1Routes.FAN_CHAT) },
                        shape = CircleShape,
                        containerColor = RacingRed,
                        contentColor = Color.White,
                        elevation = FloatingActionButtonDefaults.elevation(
                            defaultElevation = 8.dp,
                            pressedElevation = 12.dp,
                        ),
                        modifier = Modifier
                            .offset(y = 10.dp)
                            .size(56.dp)
                            .testTag("center_chat_fab"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Forum,
                            contentDescription = "打开车迷聊天室",
                            modifier = Modifier.size(25.dp),
                        )
                    }
                }
            },
            bottomBar = {
                if (showTopLevelNav && !useNavRail) {
                    NavigationBar(
                        containerColor = SurfaceCarbon,
                        contentColor = TextPrimary,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1, softWrap = false) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = TextPrimary,
                                    selectedTextColor = TextPrimary,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                    indicatorColor = RacingRed.copy(alpha = 0.25f),
                                ),
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (showTopLevelNav && useNavRail) {
                    NavigationRail(
                        containerColor = SurfaceCarbon,
                        contentColor = TextPrimary,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.safeDrawing),
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1, softWrap = false) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = TextPrimary,
                                    selectedTextColor = TextPrimary,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                    indicatorColor = SurfaceElevated,
                                ),
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        FloatingActionButton(
                            onClick = { navController.navigate(F1Routes.FAN_CHAT) },
                            shape = CircleShape,
                            containerColor = RacingRed,
                            contentColor = Color.White,
                            modifier = Modifier
                                .padding(bottom = 16.dp)
                                .size(50.dp)
                                .testTag("rail_chat_fab"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Forum,
                                contentDescription = "打开车迷聊天室",
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }

                Box(
                    contentAlignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = F1Routes.LIVE,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = if (useNavRail) 780.dp else 640.dp),
                    ) {
                        composable(F1Routes.LIVE) {
                            LiveRaceScreen(
                                state = liveState,
                                isRefreshing = isRefreshing,
                                onRefresh = { viewModel.refreshLive() },
                                onDriverClick = { driverId ->
                                    navController.navigate(F1Routes.driverDetail(driverId))
                                },
                                onAboutClick = {
                                    navController.navigate(F1Routes.ABOUT)
                                },
                                onOpenLiveTiming = {
                                    navController.navigate(F1Routes.LIVE_TIMING)
                                },
                            )
                        }

                        composable(F1Routes.LIVE_TIMING) {
                            LiveTimingScreen(
                                state = liveState,
                                isRefreshing = isRefreshing,
                                onRefresh = { viewModel.refreshLive() },
                                onBack = { navController.popBackStack() },
                                onDriverClick = { driverId ->
                                    navController.navigate(F1Routes.driverDetail(driverId))
                                },
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                            )
                        }

                        composable(F1Routes.FAN_CHAT) {
                            FanChatScreen(
                                onBack = { navController.popBackStack() },
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                            )
                        }

                        composable(F1Routes.SCHEDULE) {
                            ScheduleScreen(
                                onRoundClick = { roundNum ->
                                    navController.navigate(F1Routes.circuitDetail(roundNum))
                                },
                            )
                        }

                        composable(F1Routes.STANDINGS) {
                            StandingsScreen(
                                availableSeasons = viewModel.availableSeasons,
                                selectedSeason = selectedSeason,
                                state = standingsState,
                                racesState = seasonRacesState,
                                isRefreshing = isRefreshing,
                                onSelectSeason = { viewModel.selectSeason(it) },
                                onRefresh = { viewModel.refreshAll() },
                                onDriverClick = { driverId ->
                                    navController.navigate(F1Routes.driverDetail(driverId))
                                },
                                onTeamClick = { constructorId ->
                                    navController.navigate(F1Routes.teamDetail(constructorId))
                                },
                                onRaceClick = { season, round ->
                                    viewModel.loadRaceDetail(season, round)
                                    navController.navigate(F1Routes.raceResultDetail(season, round))
                                },
                            )
                        }

                        composable(
                            route = F1Routes.RACE_RESULT_DETAIL,
                            arguments = listOf(
                                navArgument("season") { type = NavType.StringType },
                                navArgument("round") { type = NavType.IntType },
                            ),
                        ) { entry ->
                            val season = entry.arguments?.getString("season") ?: "2024"
                            val round = entry.arguments?.getInt("round") ?: 1
                            RaceResultDetailScreen(
                                state = raceDetailState,
                                onBack = { navController.popBackStack() },
                                onRetry = { viewModel.loadRaceDetail(season, round) },
                                onDriverClick = { driverId ->
                                    navController.navigate(F1Routes.driverDetail(driverId))
                                },
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                            )
                        }

                        composable(F1Routes.TEAMS) {
                            TeamsHubScreen(
                                teams = teams,
                                onTeamClick = { constructorId ->
                                    navController.navigate(F1Routes.teamDetail(constructorId))
                                },
                            )
                        }

                        composable(F1Routes.ABOUT) {
                            AboutScreen(
                                onBack = { navController.popBackStack() },
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                            )
                        }

                        composable(F1Routes.HISTORY) {
                            HistoryScreen(
                                onChampionClick = { championId ->
                                    navController.navigate(F1Routes.championDetail(championId))
                                },
                            )
                        }

                        composable(
                            route = F1Routes.CHAMPION_DETAIL,
                            arguments = listOf(navArgument("championId") { type = NavType.StringType }),
                        ) { entry ->
                            val championId = entry.arguments?.getString("championId") ?: "hamilton"
                            val bio = F1ChampionBios.findBio(championId)
                            val seasons = F1ChampionsArchive.seasonsForChampion(championId)
                            ChampionDetailScreen(
                                bio = bio,
                                seasons = seasons,
                                onBack = { navController.popBackStack() },
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                            )
                        }

                        composable(
                            route = F1Routes.CIRCUIT_DETAIL,
                            arguments = listOf(navArgument("round") { type = NavType.IntType }),
                        ) { entry ->
                            val roundNum = entry.arguments?.getInt("round") ?: 1
                            val round = F1Calendar2027Archive.findRound(roundNum)
                            val circuit = F1CircuitArchive.findCircuit(round.circuitId)
                            CircuitDetailScreen(
                                round = round,
                                circuit = circuit,
                                onBack = { navController.popBackStack() },
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                            )
                        }

                        composable(
                            route = F1Routes.DRIVER_DETAIL,
                            arguments = listOf(navArgument("driverId") { type = NavType.StringType }),
                        ) { entry ->
                            val driverId = entry.arguments?.getString("driverId") ?: "max_verstappen"
                            val driver = viewModel.getDriverProfile(driverId)
                            val team = viewModel.getTeamProfile(driver.constructorId)
                            DriverProfileScreen(
                                driver = driver,
                                team = team,
                                onBack = { navController.popBackStack() },
                                onOpenTeam = { constructorId ->
                                    navController.navigate(F1Routes.teamDetail(constructorId))
                                },
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                            )
                        }

                        composable(
                            route = F1Routes.TEAM_DETAIL,
                            arguments = listOf(navArgument("constructorId") { type = NavType.StringType }),
                        ) { entry ->
                            val constructorId = entry.arguments?.getString("constructorId") ?: "mclaren"
                            val team = viewModel.getTeamProfile(constructorId)
                            val roster = viewModel.getDriversForTeam(constructorId)
                            TeamProfileScreen(
                                team = team,
                                drivers = roster,
                                onBack = { navController.popBackStack() },
                                onDriverClick = { driverId ->
                                    navController.navigate(F1Routes.driverDetail(driverId))
                                },
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                            )
                        }
                    }
                }
            }
        }
    }
}
