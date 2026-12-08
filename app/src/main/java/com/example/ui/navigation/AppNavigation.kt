package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.CurriculumCatalog
import com.example.data.ForumRepository
import com.example.data.LearningRepository
import com.example.data.NetworkStatusMonitor
import com.example.data.OfflineAndReminderPrefs
import com.example.data.OfflinePreferencesRepository
import com.example.data.local.ServisLabDatabase
import com.example.model.UiState
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.AndroidNormalFlowScreen
import com.example.ui.screens.BasicElectronicsScreen
import com.example.ui.screens.BasicToolsScreen
import com.example.ui.screens.BlockDiagramScreen
import com.example.ui.screens.ComponentMeasurementScreen
import com.example.ui.screens.ForumScreen
import com.example.ui.screens.HardwareMenuScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ModuleDetailScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SchematicDictionaryScreen
import com.example.ui.screens.SchematicReadingScreen
import com.example.ui.screens.SimulatorScreen
import com.example.ui.screens.WorkingVoltageScreen
import com.example.ui.theme.ServisLabTheme
import com.example.viewmodel.ServisLabViewModel

private data class TopLevelNavItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val topLevelDestinations = listOf(
    TopLevelNavItem(
        route = Routes.ROUTE_HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home",
    ),
    TopLevelNavItem(
        route = Routes.ROUTE_SIMULATOR,
        labelRes = R.string.nav_simulator,
        selectedIcon = Icons.Filled.Build,
        unselectedIcon = Icons.Outlined.Build,
        testTag = "nav_simulator",
    ),
    TopLevelNavItem(
        route = Routes.ROUTE_FORUM,
        labelRes = R.string.nav_forum,
        selectedIcon = Icons.Filled.Forum,
        unselectedIcon = Icons.Outlined.Forum,
        testTag = "nav_forum",
    ),
    TopLevelNavItem(
        route = Routes.ROUTE_ANALYTICS,
        labelRes = R.string.nav_analytics,
        selectedIcon = Icons.Filled.Analytics,
        unselectedIcon = Icons.Outlined.Analytics,
        testTag = "nav_analytics",
    ),
    TopLevelNavItem(
        route = Routes.ROUTE_PROFILE,
        labelRes = R.string.nav_profile,
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_profile",
    ),
)

@Composable
fun ServisLabApp() {
    val context = LocalContext.current
    val prefsRepo = remember(context) { OfflinePreferencesRepository(context) }
    val globalPrefs by prefsRepo.preferences.collectAsStateWithLifecycle(
        initialValue = OfflineAndReminderPrefs()
    )

    ServisLabTheme(darkTheme = globalPrefs.darkThemeEnabled) {
        ServisLabMainShell(
            currentUserId = LearningRepository.LOCAL_USER_ID,
            userDisplayName = globalPrefs.technicianName,
        )
    }
}

@Composable
private fun ServisLabMainShell(
    currentUserId: String,
    userDisplayName: String,
) {
    val context = LocalContext.current

    val viewModel: ServisLabViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val dao = ServisLabDatabase.getInstance(app).servisLabDao()
                ServisLabViewModel(
                    learningRepository = LearningRepository(dao),
                    forumRepository = ForumRepository(dao, currentUserId),
                    offlinePrefsRepository = OfflinePreferencesRepository(app),
                    networkMonitor = NetworkStatusMonitor(app),
                    currentUserId = currentUserId,
                    userDisplayName = userDisplayName,
                )
            }
        },
    )

    val offlinePrefs by viewModel.offlinePrefs.collectAsStateWithLifecycle()
    val isNetworkOnline by viewModel.isNetworkOnline.collectAsStateWithLifecycle()
    val isEffectiveOffline by viewModel.isEffectiveOffline.collectAsStateWithLifecycle()
    val userProfileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val quizAttemptsState by viewModel.quizAttemptsState.collectAsStateWithLifecycle()
    val forumPostsState by viewModel.forumPostsState.collectAsStateWithLifecycle()
    val selectedPostId by viewModel.selectedPostId.collectAsStateWithLifecycle()
    val selectedPostRepliesState by viewModel.selectedPostRepliesState.collectAsStateWithLifecycle()
    val selectedPostLikes by viewModel.selectedPostLikes.collectAsStateWithLifecycle()
    val analytics by viewModel.analyticsSnapshot.collectAsStateWithLifecycle()
    val actionBanner by viewModel.actionBanner.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionBanner) {
        val msg = actionBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    val profile = (userProfileState as? UiState.Success)?.data
    val completedModules = remember(profile, offlinePrefs) {
        ((profile?.completedModuleIds.orEmpty()) + offlinePrefs.localCompletedModules).toSet()
    }
    val completedSims = remember(profile, offlinePrefs) {
        ((profile?.completedSimIds.orEmpty()) + offlinePrefs.localCompletedSims).toSet()
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopLevelNav = currentRoute in topLevelDestinations.map { it.route }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showTopLevelNav && !useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(dest.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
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
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.ROUTE_HOME,
                    ) {
                        composable(Routes.ROUTE_HOME) {
                            HomeScreen(
                                userName = userDisplayName,
                                modules = viewModel.modules,
                                analytics = analytics,
                                offlinePrefs = offlinePrefs,
                                isEffectiveOffline = isEffectiveOffline,
                                isNetworkOnline = isNetworkOnline,
                                completedModuleIds = completedModules,
                                onModuleClick = { moduleId ->
                                    navController.navigate(Routes.moduleDetail(moduleId))
                                },
                                onOpenSimulator = {
                                    navigateTopLevel(Routes.ROUTE_SIMULATOR)
                                },
                                onOpenHardwareMenu = {
                                    navController.navigate(Routes.ROUTE_HARDWARE_MENU)
                                },
                                onOpenNormalFlow = {
                                    navController.navigate(Routes.ROUTE_NORMAL_FLOW)
                                },
                                onOpenComponentMeasurement = {
                                    navController.navigate(Routes.ROUTE_COMPONENT_MEASUREMENT)
                                },
                                onOpenWorkingVoltage = {
                                    navController.navigate(Routes.ROUTE_WORKING_VOLTAGE)
                                },
                                onOpenBlockDiagram = {
                                    navController.navigate(Routes.ROUTE_BLOCK_DIAGRAM)
                                },
                                onToggleOfflineMode = { enabled ->
                                    viewModel.toggleOfflineMode(enabled)
                                },
                            )
                        }

                        composable(Routes.ROUTE_SIMULATOR) {
                            SimulatorScreen(
                                completedSimIds = completedSims,
                                onCompleteSimulation = { simId, xp ->
                                    viewModel.completeSimulation(simId, xp)
                                },
                            )
                        }

                        composable(Routes.ROUTE_FORUM) {
                            ForumScreen(
                                currentUserId = currentUserId,
                                postsState = forumPostsState,
                                selectedPostId = selectedPostId,
                                repliesState = selectedPostRepliesState,
                                selectedPostLikes = selectedPostLikes,
                                isEffectiveOffline = isEffectiveOffline,
                                onSelectPost = { postId -> viewModel.selectForumPost(postId) },
                                onCreatePost = { title, body, cat, device, onDone ->
                                    viewModel.createForumPost(title, body, cat, device, onDone)
                                },
                                onAddReply = { postId, body, onDone ->
                                    viewModel.addForumReply(postId, body, onDone)
                                },
                                onToggleLike = { postId, liked ->
                                    viewModel.toggleForumLike(postId, liked)
                                },
                                onDeletePost = { postId ->
                                    viewModel.deleteForumPost(postId) {}
                                },
                            )
                        }

                        composable(Routes.ROUTE_ANALYTICS) {
                            AnalyticsScreen(
                                analytics = analytics,
                                quizAttemptsState = quizAttemptsState,
                            )
                        }

                        composable(Routes.ROUTE_PROFILE) {
                            ProfileSettingsScreen(
                                userName = userDisplayName,
                                levelTitle = analytics.levelTitle,
                                modules = viewModel.modules,
                                offlinePrefs = offlinePrefs,
                                onToggleOfflineMode = { viewModel.toggleOfflineMode(it) },
                                onToggleModuleDownload = { viewModel.toggleModuleOfflineDownload(it) },
                                onDownloadAllOffline = { viewModel.downloadAllModulesOffline() },
                                onUpdateReminder = { enabled, hour, minute ->
                                    viewModel.updateDailyReminder(context, enabled, hour, minute)
                                },
                                onSendTestReminder = { viewModel.sendTestReminder(context) },
                                onToggleDarkTheme = { viewModel.toggleDarkTheme(it) },
                                onUpdateTechnicianName = { viewModel.updateTechnicianName(it) },
                            )
                        }

                        composable(
                            route = Routes.ROUTE_MODULE_DETAIL,
                            arguments = listOf(navArgument("moduleId") { type = NavType.StringType }),
                        ) { entry ->
                            val moduleId = entry.arguments?.getString("moduleId").orEmpty()
                            val module = CurriculumCatalog.findModule(moduleId)
                            if (module != null) {
                                ModuleDetailScreen(
                                    module = module,
                                    isCompleted = completedModules.contains(module.id),
                                    isDownloaded = offlinePrefs.downloadedModuleIds.contains(module.id),
                                    onBack = { navController.popBackStack() },
                                    onToggleDownload = { viewModel.toggleModuleOfflineDownload(module.id) },
                                    onMarkCompleted = { viewModel.markModuleCompleted(module) },
                                    onStartQuiz = {
                                        navController.navigate(Routes.quiz(module.id))
                                    },
                                )
                            }
                        }

                        composable(
                            route = Routes.ROUTE_QUIZ,
                            arguments = listOf(navArgument("moduleId") { type = NavType.StringType }),
                        ) { entry ->
                            val moduleId = entry.arguments?.getString("moduleId").orEmpty()
                            val module = CurriculumCatalog.findModule(moduleId)
                            if (module != null) {
                                QuizScreen(
                                    module = module,
                                    onBack = { navController.popBackStack() },
                                    onSubmitQuiz = { correct, duration ->
                                        viewModel.submitQuizResult(module, correct, duration)
                                    },
                                )
                            }
                        }
                        composable(Routes.ROUTE_NORMAL_FLOW) {
                            AndroidNormalFlowScreen(
                                onBack = { navController.popBackStack() },
                                onOpenMultimeterModule = {
                                    navController.navigate(Routes.moduleDetail("mod_multimeter"))
                                },
                                onOpenSimulator = {
                                    navigateTopLevel(Routes.ROUTE_SIMULATOR)
                                },
                                onOpenWorkingVoltage = {
                                    navController.navigate(Routes.ROUTE_WORKING_VOLTAGE)
                                },
                            )
                        }
                        composable(Routes.ROUTE_BASIC_ELECTRONICS) {
                            BasicElectronicsScreen(
                                onBack = { navController.popBackStack() },
                                onOpenSimulator = {
                                    navigateTopLevel(Routes.ROUTE_SIMULATOR)
                                },
                                onOpenMeasurement = {
                                    navController.navigate(Routes.ROUTE_COMPONENT_MEASUREMENT)
                                },
                            )
                        }
                        composable(Routes.ROUTE_COMPONENT_MEASUREMENT) {
                            ComponentMeasurementScreen(
                                onBack = { navController.popBackStack() },
                                onOpenSimulator = {
                                    navigateTopLevel(Routes.ROUTE_SIMULATOR)
                                },
                                onOpenBasicElectronics = {
                                    navController.navigate(Routes.ROUTE_BASIC_ELECTRONICS)
                                },
                            )
                        }
                        composable(Routes.ROUTE_SCHEMATIC_DICTIONARY) {
                            SchematicDictionaryScreen(
                                onBack = { navController.popBackStack() },
                                onOpenMeasurement = {
                                    navController.navigate(Routes.ROUTE_COMPONENT_MEASUREMENT)
                                },
                                onOpenMultimeterModule = {
                                    navController.navigate(Routes.moduleDetail("mod_multimeter"))
                                },
                            )
                        }
                        composable(Routes.ROUTE_BASIC_TOOLS) {
                            BasicToolsScreen(
                                onBack = { navController.popBackStack() },
                                onOpenSimulator = {
                                    navigateTopLevel(Routes.ROUTE_SIMULATOR)
                                },
                                onOpenSchematicDictionary = {
                                    navController.navigate(Routes.ROUTE_SCHEMATIC_DICTIONARY)
                                },
                            )
                        }
                        composable(Routes.ROUTE_WORKING_VOLTAGE) {
                            WorkingVoltageScreen(
                                onBack = { navController.popBackStack() },
                                onOpenNormalFlow = {
                                    navController.navigate(Routes.ROUTE_NORMAL_FLOW)
                                },
                                onOpenMeasurement = {
                                    navController.navigate(Routes.ROUTE_COMPONENT_MEASUREMENT)
                                },
                            )
                        }
                        composable(Routes.ROUTE_BLOCK_DIAGRAM) {
                            BlockDiagramScreen(
                                onBack = { navController.popBackStack() },
                                onOpenNormalFlow = {
                                    navController.navigate(Routes.ROUTE_NORMAL_FLOW)
                                },
                                onOpenWorkingVoltage = {
                                    navController.navigate(Routes.ROUTE_WORKING_VOLTAGE)
                                },
                            )
                        }
                        composable(Routes.ROUTE_HARDWARE_MENU) {
                            HardwareMenuScreen(
                                modules = viewModel.modules,
                                completedModuleIds = completedModules,
                                downloadedModuleIds = offlinePrefs.downloadedModuleIds,
                                onBack = { navController.popBackStack() },
                                onModuleClick = { moduleId ->
                                    navController.navigate(Routes.moduleDetail(moduleId))
                                },
                                onToggleDownload = { moduleId ->
                                    viewModel.toggleModuleOfflineDownload(moduleId)
                                },
                                onOpenBasicTools = {
                                    navController.navigate(Routes.ROUTE_BASIC_TOOLS)
                                },
                                onOpenBasicElectronics = {
                                    navController.navigate(Routes.ROUTE_BASIC_ELECTRONICS)
                                },
                                onOpenSchematicDictionary = {
                                    navController.navigate(Routes.ROUTE_SCHEMATIC_DICTIONARY)
                                },
                                onOpenSchematicReading = {
                                    navController.navigate(Routes.ROUTE_SCHEMATIC_READING)
                                },
                                onOpenComponentMeasurement = {
                                    navController.navigate(Routes.ROUTE_COMPONENT_MEASUREMENT)
                                },
                                onOpenWorkingVoltage = {
                                    navController.navigate(Routes.ROUTE_WORKING_VOLTAGE)
                                },
                                onOpenBlockDiagram = {
                                    navController.navigate(Routes.ROUTE_BLOCK_DIAGRAM)
                                },
                            )
                        }
                        composable(Routes.ROUTE_SCHEMATIC_READING) {
                            SchematicReadingScreen(
                                onBack = { navController.popBackStack() },
                                onOpenSchematicDictionary = {
                                    navController.navigate(Routes.ROUTE_SCHEMATIC_DICTIONARY)
                                },
                                onOpenBlockDiagram = {
                                    navController.navigate(Routes.ROUTE_BLOCK_DIAGRAM)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
