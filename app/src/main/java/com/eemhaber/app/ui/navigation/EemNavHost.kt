package com.eemhaber.app.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.eemhaber.app.ui.screens.AddEditJobScreen
import com.eemhaber.app.ui.screens.ArticleDetailScreen
import com.eemhaber.app.ui.screens.BookmarksScreen
import com.eemhaber.app.ui.screens.BursaJobsScreen
import com.eemhaber.app.ui.screens.JobDetailScreen
import com.eemhaber.app.ui.screens.NewsFeedScreen
import com.eemhaber.app.ui.screens.SettingsScreen
import com.eemhaber.app.ui.state.EemViewModel
import kotlinx.coroutines.flow.flowOf

sealed class AppRoute(val route: String) {
    data object News : AppRoute("news")
    data object Jobs : AppRoute("jobs")
    data object Bookmarks : AppRoute("bookmarks")
    data object Settings : AppRoute("settings")
    data object ArticleDetail : AppRoute("article/{articleId}") {
        fun create(articleId: String) = "article/${Uri.encode(articleId)}"
    }
    data object JobDetail : AppRoute("job/{jobId}") {
        fun create(jobId: String) = "job/${Uri.encode(jobId)}"
    }
    data object AddJob : AppRoute("job_editor?jobId={jobId}") {
        fun create(jobId: String? = null) =
            if (jobId == null) "job_editor" else "job_editor?jobId=${Uri.encode(jobId)}"
    }
}

private data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(AppRoute.News.route, "Haberler", Icons.Rounded.Newspaper),
    BottomNavItem(AppRoute.Jobs.route, "İş İlanları", Icons.Rounded.Work),
    BottomNavItem(AppRoute.Bookmarks.route, "Kaydedilenler", Icons.Rounded.Bookmark),
    BottomNavItem(AppRoute.Settings.route, "Ayarlar", Icons.Rounded.Settings)
)

@Composable
fun EemNavHost(viewModel: EemViewModel) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomNavItems.map { it.route }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoute.News.route,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable(AppRoute.News.route) {
                val articles by viewModel.filteredNews.collectAsStateWithLifecycle()
                val filter by viewModel.newsFilter.collectAsStateWithLifecycle()
                val isRefreshing by viewModel.isRefreshingNews.collectAsStateWithLifecycle()
                val isTranslating by viewModel.isTranslatingNews.collectAsStateWithLifecycle()
                val autoTranslate by viewModel.autoTranslateEn.collectAsStateWithLifecycle()
                val modelState by viewModel.translationModelState.collectAsStateWithLifecycle()
                val banner by viewModel.newsBanner.collectAsStateWithLifecycle()
                val lastSync by viewModel.lastNewsSyncAt.collectAsStateWithLifecycle()
                val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
                val availableUpdate by viewModel.availableUpdate.collectAsStateWithLifecycle()
                val updateProgress by viewModel.updateDownloadProgress.collectAsStateWithLifecycle()

                NewsFeedScreen(
                    articles = articles,
                    filterState = filter,
                    isRefreshing = isRefreshing,
                    isTranslating = isTranslating,
                    autoTranslateEn = autoTranslate,
                    translationModelState = modelState,
                    bannerMessage = banner,
                    lastSyncAt = lastSync,
                    themeMode = themeMode,
                    availableUpdate = availableUpdate,
                    updateDownloadProgress = updateProgress,
                    onQueryChange = viewModel::updateNewsQuery,
                    onCategoryChange = viewModel::updateNewsCategory,
                    onLanguageChange = viewModel::updateNewsLanguage,
                    onCompanyChange = viewModel::updateNewsCompany,
                    onResetFilters = viewModel::resetNewsFilters,
                    onRefresh = { viewModel.refreshNews() },
                    onToggleAutoTranslate = viewModel::toggleAutoTranslateEn,
                    onCycleTheme = viewModel::cycleThemeMode,
                    onInstallUpdate = { viewModel.downloadAndInstallUpdate(context) },
                    onDismissUpdate = viewModel::dismissUpdateBanner,
                    onArticleClick = { article ->
                        navController.navigate(AppRoute.ArticleDetail.create(article.id))
                    },
                    onBookmarkToggle = viewModel::toggleNewsBookmark
                )
            }

            composable(AppRoute.Jobs.route) {
                val jobs by viewModel.filteredJobs.collectAsStateWithLifecycle()
                val filter by viewModel.jobsFilter.collectAsStateWithLifecycle()
                val isRefreshing by viewModel.isRefreshingJobs.collectAsStateWithLifecycle()
                val banner by viewModel.jobsBanner.collectAsStateWithLifecycle()

                BursaJobsScreen(
                    jobs = jobs,
                    filterState = filter,
                    isRefreshing = isRefreshing,
                    bannerMessage = banner,
                    onQueryChange = viewModel::updateJobsQuery,
                    onCityChange = viewModel::updateJobsCity,
                    onDistrictChange = viewModel::updateJobsDistrict,
                    onExperienceChange = viewModel::updateJobsExperience,
                    onWorkModeChange = viewModel::updateJobsWorkMode,
                    onSourceFilterChange = viewModel::updateJobsSourceFilter,
                    onResetFilters = viewModel::resetJobsFilters,
                    onRefresh = { viewModel.refreshBursaJobs() },
                    onJobClick = { job ->
                        navController.navigate(AppRoute.JobDetail.create(job.id))
                    },
                    onBookmarkToggle = viewModel::toggleJobBookmark,
                    onAddJobClick = { navController.navigate(AppRoute.AddJob.create()) }
                )
            }

            composable(AppRoute.Bookmarks.route) {
                val savedNews by viewModel.bookmarkedNews.collectAsStateWithLifecycle()
                val savedJobs by viewModel.bookmarkedJobs.collectAsStateWithLifecycle()
                val autoTranslate by viewModel.autoTranslateEn.collectAsStateWithLifecycle()

                BookmarksScreen(
                    bookmarkedNews = savedNews,
                    bookmarkedJobs = savedJobs,
                    autoTranslateEn = autoTranslate,
                    onArticleClick = { article ->
                        navController.navigate(AppRoute.ArticleDetail.create(article.id))
                    },
                    onNewsBookmarkToggle = viewModel::toggleNewsBookmark,
                    onJobClick = { job ->
                        navController.navigate(AppRoute.JobDetail.create(job.id))
                    },
                    onJobBookmarkToggle = viewModel::toggleJobBookmark
                )
            }

            composable(AppRoute.Settings.route) {
                val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
                val autoTranslate by viewModel.autoTranslateEn.collectAsStateWithLifecycle()
                val modelState by viewModel.translationModelState.collectAsStateWithLifecycle()
                val isTranslating by viewModel.isTranslatingNews.collectAsStateWithLifecycle()
                val translatedCount by viewModel.translatedEnglishCount.collectAsStateWithLifecycle()
                val totalEnCount by viewModel.totalEnglishCount.collectAsStateWithLifecycle()
                val activeSources by viewModel.activeNewsSources.collectAsStateWithLifecycle()
                val disabledIds by viewModel.disabledSourceIds.collectAsStateWithLifecycle()
                val allNews by viewModel.allNews.collectAsStateWithLifecycle()
                val allJobs by viewModel.allJobs.collectAsStateWithLifecycle()
                val lastNewsSync by viewModel.lastNewsSyncAt.collectAsStateWithLifecycle()
                val lastJobsSync by viewModel.lastJobsSyncAt.collectAsStateWithLifecycle()
                val lastRemoteSync by viewModel.lastRemoteConfigSyncAt.collectAsStateWithLifecycle()
                val syncInterval by viewModel.syncIntervalHours.collectAsStateWithLifecycle()
                val availableUpdate by viewModel.availableUpdate.collectAsStateWithLifecycle()
                val isCheckingUpdate by viewModel.isCheckingUpdate.collectAsStateWithLifecycle()
                val updateProgress by viewModel.updateDownloadProgress.collectAsStateWithLifecycle()

                SettingsScreen(
                    themeMode = themeMode,
                    autoTranslateEn = autoTranslate,
                    translationModelState = modelState,
                    isTranslatingNews = isTranslating,
                    translatedEnglishCount = translatedCount,
                    totalEnglishCount = totalEnCount,
                    activeSources = activeSources,
                    disabledSourceIds = disabledIds,
                    totalNewsCount = allNews.size,
                    totalJobsCount = allJobs.size,
                    lastNewsSyncAt = lastNewsSync,
                    lastJobsSyncAt = lastJobsSync,
                    lastRemoteConfigSyncAt = lastRemoteSync,
                    syncIntervalHours = syncInterval,
                    availableUpdate = availableUpdate,
                    isCheckingUpdate = isCheckingUpdate,
                    updateDownloadProgress = updateProgress,
                    onThemeChange = viewModel::setThemeMode,
                    onAutoTranslateChange = viewModel::setAutoTranslateEn,
                    onTranslatePendingNow = viewModel::translateAllPendingNow,
                    onSyncIntervalChange = { hours -> viewModel.setSyncInterval(context, hours) },
                    onSyncRemoteCatalog = viewModel::syncRemoteCatalogNow,
                    onCheckUpdate = { viewModel.checkForAppUpdate(manual = true) },
                    onInstallUpdate = { viewModel.downloadAndInstallUpdate(context) },
                    onSourceToggle = viewModel::setSourceEnabled,
                    onRefreshAll = viewModel::refreshAll,
                    onClearCache = viewModel::clearCache
                )
            }

            composable(
                route = AppRoute.ArticleDetail.route,
                arguments = listOf(navArgument("articleId") { type = NavType.StringType })
            ) { backStackEntry ->
                val rawId = backStackEntry.arguments?.getString("articleId").orEmpty()
                val articleId = Uri.decode(rawId)
                val article by viewModel.observeArticle(articleId)
                    .collectAsStateWithLifecycle(initialValue = null)
                val fontScale by viewModel.readerFontScale.collectAsStateWithLifecycle()
                val autoTranslate by viewModel.autoTranslateEn.collectAsStateWithLifecycle()
                val translatingId by viewModel.translatingArticleId.collectAsStateWithLifecycle()

                ArticleDetailScreen(
                    article = article,
                    fontScale = fontScale,
                    autoTranslateEn = autoTranslate,
                    isTranslatingThisArticle = article != null && translatingId == article?.id,
                    onRequestTranslate = viewModel::ensureArticleTranslated,
                    onAdjustFontScale = viewModel::adjustReaderFontScale,
                    onBookmarkToggle = viewModel::toggleNewsBookmark,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = AppRoute.JobDetail.route,
                arguments = listOf(navArgument("jobId") { type = NavType.StringType })
            ) { backStackEntry ->
                val rawId = backStackEntry.arguments?.getString("jobId").orEmpty()
                val jobId = Uri.decode(rawId)
                val job by viewModel.observeJob(jobId)
                    .collectAsStateWithLifecycle(initialValue = null)

                JobDetailScreen(
                    job = job,
                    onBookmarkToggle = viewModel::toggleJobBookmark,
                    onEditClick = { target ->
                        navController.navigate(AppRoute.AddJob.create(target.id))
                    },
                    onDeleteConfirm = { id ->
                        viewModel.deleteUserJob(id) { navController.popBackStack() }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = AppRoute.AddJob.route,
                arguments = listOf(
                    navArgument("jobId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val rawId = backStackEntry.arguments?.getString("jobId")
                val jobId = rawId?.let { Uri.decode(it) }
                val existingJobFlow = remember(jobId) {
                    if (jobId != null) viewModel.observeJob(jobId) else flowOf(null)
                }
                val existingJob by existingJobFlow.collectAsStateWithLifecycle(initialValue = null)

                AddEditJobScreen(
                    existingJob = existingJob,
                    onSave = { id, title, company, city, district, osbZone, category, exp, mode, salary, desc, req, url, contact ->
                        viewModel.saveUserJob(
                            existingId = id,
                            title = title,
                            company = company,
                            city = city,
                            district = district,
                            osbZone = osbZone,
                            category = category,
                            experienceLevel = exp,
                            workMode = mode,
                            salaryRange = salary,
                            description = desc,
                            requirements = req,
                            applyUrl = url,
                            contactInfo = contact
                        ) { navController.popBackStack() }
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
