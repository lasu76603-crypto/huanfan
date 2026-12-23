/*
 * Copyright (C) 2024-2026 OpenAni and contributors.
 *
 * 此源代码的使用受 GNU AFFERO GENERAL PUBLIC LICENSE version 3 许可证的约束, 可以在以下链接找到该许可证.
 * Use of this source code is governed by the GNU AGPLv3 license, which can be found at the following link.
 *
 * https://github.com/open-ani/ani/blob/main/LICENSE
 */

package me.him188.ani.app.ui.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch
import me.him188.ani.app.navigation.LocalNavigator
import me.him188.ani.app.navigation.MainScreenPage
import me.him188.ani.app.navigation.SettingsTab
import me.him188.ani.app.navigation.SubjectDetailPlaceholder
import me.him188.ani.app.navigation.getIcon
import me.him188.ani.app.navigation.getText
import me.him188.ani.app.platform.LocalContext
import me.him188.ani.app.ui.adaptive.navigation.AniNavigationSuite
import me.him188.ani.app.ui.adaptive.navigation.AniNavigationSuiteDefaults
import me.him188.ani.app.ui.adaptive.navigation.AniNavigationSuiteLayout
import me.him188.ani.app.ui.bangumi.merge.BangumiConflictNotifier
import me.him188.ani.app.ui.exploration.ExplorationPageViewModel
import me.him188.ani.app.ui.download.DownloadManagementScreen
import me.him188.ani.app.ui.download.DownloadManagementViewModel
import me.him188.ani.app.ui.download.createDownloadManagementViewModel
import me.him188.ani.app.ui.exploration.ExplorationScreen
import me.him188.ani.app.ui.exploration.schedule.ScheduleScreen
import me.him188.ani.app.ui.exploration.schedule.ScheduleViewModel
import me.him188.ani.app.ui.foundation.LocalPlatform
import me.him188.ani.app.ui.foundation.animation.LocalAniMotionScheme
import me.him188.ani.app.ui.foundation.ifThen
import me.him188.ani.app.ui.foundation.layout.AniWindowInsets
import me.him188.ani.app.ui.foundation.layout.LocalPlatformWindow
import me.him188.ani.app.ui.foundation.layout.currentWindowAdaptiveInfo1
import me.him188.ani.app.ui.foundation.layout.desktopCaptionButton
import me.him188.ani.app.ui.foundation.layout.desktopTitleBar
import me.him188.ani.app.ui.foundation.layout.desktopTitleBarPadding
import me.him188.ani.app.ui.foundation.layout.isHeightAtLeastMedium
import me.him188.ani.app.ui.foundation.layout.isTopRight
import me.him188.ani.app.ui.foundation.layout.setRequestFullScreen
import me.him188.ani.app.ui.foundation.session.LocalSelfAvatarUnreadDot
import me.him188.ani.app.ui.foundation.theme.AniThemeDefaults
import me.him188.ani.app.ui.foundation.theme.LocalAppChromeHazeState
import me.him188.ani.app.ui.foundation.theme.LocalAppChromeOverlayInsets
import me.him188.ani.app.ui.foundation.widgets.LocalToaster
import me.him188.ani.app.ui.foundation.widgets.showLoadError
import me.him188.ani.app.ui.lang.Lang
import me.him188.ani.app.ui.lang.exploration_search
import me.him188.ani.app.ui.lang.settings
import me.him188.ani.app.ui.settings.account.ProfilePopup
import me.him188.ani.app.ui.settings.account.ProfileViewModel
import me.him188.ani.app.ui.subject.collection.CollectionPage
import me.him188.ani.app.ui.subject.collection.UserCollectionsViewModel
import me.him188.ani.app.ui.update.AppUpdateViewModel
import me.him188.ani.app.ui.update.UpdateNotifier
import me.him188.ani.app.ui.user.SelfInfoUiState
import me.him188.ani.utils.platform.isAndroid
import org.jetbrains.compose.resources.stringResource


@Composable
fun MainScreen(
    page: MainScreenPage,
    selfInfo: SelfInfoUiState,
    modifier: Modifier = Modifier,
    onNavigateToPage: (MainScreenPage) -> Unit,
    onNavigateToSettings: (tab: SettingsTab?) -> Unit,
    onNavigateToSearch: () -> Unit,
    showNotificationDot: Boolean,
    navigationLayoutType: NavigationSuiteType = AniNavigationSuiteDefaults.calculateLayoutType(
        currentWindowAdaptiveInfo1(),
    ),
) {
    if (LocalPlatform.current.isAndroid()) {
        val context = LocalContext.current
        val window = LocalPlatformWindow.current
        LaunchedEffect(true) {
            context.setRequestFullScreen(window, false)
        }
    }

    MainScreenContent(
        page,
        selfInfo,
        onNavigateToPage,
        onNavigateToSettings,
        onNavigateToSearch,
        showNotificationDot,
        modifier,
        navigationLayoutType,
    )
}

@Composable
private fun MainScreenContent(
    page: MainScreenPage,
    selfInfo: SelfInfoUiState,
    onNavigateToPage: (MainScreenPage) -> Unit,
    onNavigateToSettings: (tab: SettingsTab?) -> Unit,
    onNavigateToSearch: () -> Unit,
    showNotificationDot: Boolean,
    modifier: Modifier = Modifier,
    navigationLayoutType: NavigationSuiteType = AniNavigationSuiteDefaults.calculateLayoutType(
        currentWindowAdaptiveInfo1(),
    ),
) {
    val explorationPageViewModel = viewModel { ExplorationPageViewModel() }
    val userCollectionsViewModel = viewModel<UserCollectionsViewModel> { UserCollectionsViewModel() }
    val downloadManagementViewModel = viewModel { createDownloadManagementViewModel() }

    var showAccountSettingsPopup: Boolean by remember { mutableStateOf(false) }
    val profileViewModel = viewModel { ProfileViewModel() }

    val navigatorState = rememberUpdatedState(LocalNavigator.current)
    val navigator by navigatorState

    // 未读红点显示在各 tab 页面顶栏的头像上和头像菜单的“通知”上, 两处用同一个值.
    // 与 SelfAvatar 一致: 顶栏显示“登录”按钮时 (包括 token 过期且因网络错误未能刷新) 两处都不显示红点.
    val notificationDotVisible = showNotificationDot && selfInfo.isSessionValid == true && selfInfo.selfInfo != null

    // 毛玻璃 app chrome 仅在主页面启用: 各 tab 页面通过 appChromeHazeSource 标记模糊来源,
    // 其他页面不提供 HazeState, 保持不透明的 chrome.
    CompositionLocalProvider(
        LocalAppChromeHazeState provides rememberHazeState(),
        LocalSelfAvatarUnreadDot provides notificationDotVisible,
    ) {
        MainScreenNavigationLayout(
            page = page,
            selfInfo = selfInfo,
            onNavigateToPage = onNavigateToPage,
            onNavigateToSettings = onNavigateToSettings,
            onNavigateToSearch = onNavigateToSearch,
            onLogin = { showAccountSettingsPopup = true },
            explorationPageViewModel = explorationPageViewModel,
            userCollectionsViewModel = userCollectionsViewModel,
            downloadManagementViewModel = downloadManagementViewModel,
            modifier = modifier,
            navigationLayoutType = navigationLayoutType,
        )
    }

    if (showAccountSettingsPopup) {
        ProfilePopup(
            vm = profileViewModel,
            onDismissRequest = { showAccountSettingsPopup = false },
            onNavigateToSettings = {
                showAccountSettingsPopup = false
                onNavigateToSettings(null)
            },
            onNavigateToAccountSettings = {
                showAccountSettingsPopup = false
                onNavigateToSettings(SettingsTab.PROFILE)
            },
            showNotificationDot = notificationDotVisible,
            onNavigateToNotifications = {
                showAccountSettingsPopup = false
                navigator.navigateNotifications()
            },
            onNavigateToPlaybackHistory = {
                showAccountSettingsPopup = false
                navigator.navigatePlaybackHistory()
            },
            onNavigateToLogin = {
                showAccountSettingsPopup = false
                navigator.navigateEmailLoginStart()
            },
        )
    }
}

@Composable
private fun MainScreenNavigationLayout(
    page: MainScreenPage,
    selfInfo: SelfInfoUiState,
    onNavigateToPage: (MainScreenPage) -> Unit,
    onNavigateToSettings: (tab: SettingsTab?) -> Unit,
    onNavigateToSearch: () -> Unit,
    onLogin: () -> Unit,
    explorationPageViewModel: ExplorationPageViewModel,
    userCollectionsViewModel: UserCollectionsViewModel,
    downloadManagementViewModel: DownloadManagementViewModel,
    modifier: Modifier = Modifier,
    navigationLayoutType: NavigationSuiteType = AniNavigationSuiteDefaults.calculateLayoutType(
        currentWindowAdaptiveInfo1(),
    ),
) {
    val scope = rememberCoroutineScope()
    val navigatorState = rememberUpdatedState(LocalNavigator.current)
    val navigator by navigatorState

    AniNavigationSuiteLayout(
        navigationSuite = {
            AniNavigationSuite(
                layoutType = navigationLayoutType,
                colors = NavigationSuiteDefaults.colors(
                    navigationDrawerContainerColor = AniThemeDefaults.navigationContainerColor,
                    navigationBarContainerColor = AniThemeDefaults.navigationContainerColor,
                    navigationRailContainerColor = AniThemeDefaults.navigationContainerColor,
                ),
                navigationRailHeader = {
                    FloatingActionButton(
                        onNavigateToSearch,
                        Modifier
                            .desktopTitleBarPadding()
                            .ifThen(currentWindowAdaptiveInfo1().windowSizeClass.isHeightAtLeastMedium) {
                                // 移动端横屏不增加额外 padding
                                padding(vertical = 48.dp)
                            },
                        elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
                    ) {
                        Icon(Icons.Rounded.Search, stringResource(Lang.exploration_search))
                    }
                },
                navigationRailFooter = {
                    NavigationRailItem(
                        modifier = Modifier.padding(bottom = itemSpacing)
                            .ifThen(currentWindowAdaptiveInfo1().windowSizeClass.isHeightAtLeastMedium) {
                                // 移动端横屏不增加额外 padding
                                padding(vertical = 16.dp)
                            },
                        selected = false,
                        onClick = { onNavigateToSettings(null) },
                        icon = { Icon(Icons.Rounded.Settings, null) },
                        enabled = true,
                        label = { Text(stringResource(Lang.settings)) },
                        alwaysShowLabel = true,
                        colors = itemColors,
                    )
                },
                navigationRailItemSpacing = 8.dp,
            ) {
                for (entry in MainScreenPage.visibleEntries) {
                    item(
                        page == entry,
                        onClick = { onNavigateToPage(entry) },
                        onDoubleClick = {
                            scope.launch {
                                when (entry) {
                                    MainScreenPage.Exploration ->
                                        explorationPageViewModel.explorationPageState.pageScrollState.animateScrollToItem(
                                            0,
                                        )

                                    MainScreenPage.Collection ->
                                        userCollectionsViewModel.state.scrollToTop()

                                    MainScreenPage.CacheManagement -> {
                                        // downloadManagementViewModel.lazyGridState.animateScrollToItem(0)
                                    }

                                    MainScreenPage.Schedule,
                                    MainScreenPage.Profile -> {
                                    }
                                }
                            }
                        },
                        icon = { Icon(entry.getIcon(), null) },
                        label = {
                            Text(
                                text = entry.getText(),
                                fontFamily = FontFamily.Serif,
                                fontWeight = if (page == entry) FontWeight.Bold else FontWeight.Normal,
                            )
                        },
                    )
                }
            }
        },
        modifier,
        layoutType = navigationLayoutType,
    ) {
        val coroutineScope = rememberCoroutineScope()
        // Windows caption button 在右侧, 没有足够空间放置按钮, 需要保留 title bar insets
        val isRightCaptionButton = WindowInsets.desktopCaptionButton.isTopRight()
        val toaster = LocalToaster.current

        TabContent(
            layoutType = navigationLayoutType,
            selfInfo = selfInfo,
            modifier = Modifier.ifThen(navigationLayoutType != NavigationSuiteType.NavigationBar && !isRightCaptionButton) {
                // macos 标题栏只会在 NavigationRail 的区域内, TabContent 区域无需这些 padding.
                consumeWindowInsets(WindowInsets.desktopTitleBar())
            },
        ) {
            val aniMotionScheme = LocalAniMotionScheme.current
            // 毛玻璃导航栏覆盖在内容上方时, 页面内容需要额外的 bottom insets 才不会被遮挡.
            val pageWindowInsets = AniWindowInsets.forPageContent()
                .add(LocalAppChromeOverlayInsets.current)
            AnimatedContent(
                page,
                Modifier.fillMaxSize(),
                transitionSpec = {
                    aniMotionScheme.topLevelTransition
                },
            ) { page ->
                when (page) {
                    MainScreenPage.Exploration -> {
                        ExplorationScreen(
                            explorationPageViewModel.explorationPageState,
                            selfInfo,
                            onSearch = onNavigateToSearch,
                            onClickSettings = { navigator.navigateSettings() },
                            onClickLogin = onLogin,
                            modifier = Modifier.fillMaxSize(),
                            windowInsets = pageWindowInsets,
                        )
                    }

                    MainScreenPage.Schedule -> {
                        val scheduleViewModel = viewModel { ScheduleViewModel() }
                        val presentation by scheduleViewModel.presentationFlow.collectAsStateWithLifecycle()
                        ScheduleScreen(
                            presentation,
                            onRetry = { scheduleViewModel.refresh() },
                            onClickItem = {
                                navigator.navigateSubjectDetails(
                                    it.subjectId,
                                    placeholder = SubjectDetailPlaceholder(
                                        id = it.subjectId,
                                        name = it.subjectOriginalTitle,
                                        nameCN = it.subjectTitle,
                                        coverUrl = it.imageUrl,
                                    ),
                                )
                            },
                            Modifier.fillMaxSize(),
                            windowInsets = pageWindowInsets,
                            navigationIcon = { },
                            state = scheduleViewModel.pageState,
                        )
                    }

                    MainScreenPage.Profile -> {
                        MyPage(
                            watchedAnimeCount = userCollectionsViewModel.state.collectionCounts?.done ?: 0,
                            watchedEpisodeCount = 0,
                            onNavigateToPlaybackHistory = { navigator.navigatePlaybackHistory() },
                            onNavigateToPage = onNavigateToPage,
                            onNavigateToSettings = onNavigateToSettings,
                            modifier = Modifier.fillMaxSize(),
                            windowInsets = pageWindowInsets,
                        )
                    }

                    MainScreenPage.Collection -> {
                        CollectionPage(
                            state = userCollectionsViewModel.state,
                            selfInfo = selfInfo,
                            fullSyncState = userCollectionsViewModel.fullSyncState.collectAsStateWithLifecycle().value,
                            onClickSearch = onNavigateToSearch,
                            onClickLogin = onLogin,
                            onClickSettings = { navigator.navigateSettings() },
                            onCollectionUpdate = { subjectId, episode ->
                                coroutineScope.launch {
                                    userCollectionsViewModel.toggleEpisodeCollection(
                                        subjectId,
                                        episode.episodeId,
                                        episode.collectionType,
                                    )?.let { toaster.showLoadError(it) }
                                }
                            },
                            modifier = Modifier.fillMaxSize(),
                            windowInsets = pageWindowInsets,
                            enableAnimation = userCollectionsViewModel.myCollectionsSettings.enableListAnimation1,
                        )
                    }

                    MainScreenPage.CacheManagement -> {
                        DownloadManagementScreen(
                            downloadManagementViewModel,
                            selfInfo = selfInfo,
                            onPlay = { navigator.navigateEpisodeDetails(it.subjectId, it.episodeId) },
                            onNavigateCacheDetail = { navigator.navigateCacheDetails(it) },
                            onClickLogin = onLogin,
                            modifier = Modifier.fillMaxSize(),
                            navigationIcon = { },
                            windowInsets = pageWindowInsets,
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun TabContent(
    layoutType: NavigationSuiteType,
    selfInfo: SelfInfoUiState,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val shape = when (layoutType) {
        NavigationSuiteType.NavigationBar,
        NavigationSuiteType.None -> RectangleShape

        NavigationSuiteType.NavigationRail,
        NavigationSuiteType.NavigationDrawer -> MaterialTheme.shapes.extraLarge.copy(
            topEnd = CornerSize(0.dp),
            bottomEnd = CornerSize(0.dp),
        )

        else -> RectangleShape
    }
    Surface(
        modifier.clip(shape),
        shape = shape,
        color = AniThemeDefaults.pageContentBackgroundColor,
    ) {
        Box(Modifier.fillMaxWidth()) {
            content()

            // 毛玻璃导航栏覆盖在内容上时, 通知需要避开导航栏.
            // 注意不能用 windowInsetsPadding: 祖先已 consume 了系统导航栏 insets,
            // windowInsetsPadding 会减去已消耗的部分, 导致通知被导航栏遮挡一截.
            BottomNotifierStack(
                Modifier.matchParentSize()
                    .padding(LocalAppChromeOverlayInsets.current.asPaddingValues()),
                top = { UpdateNotifierEntry() },
                bottom = {
                    val navigator = LocalNavigator.current
                    BangumiConflictNotifier(
                        selfInfo = selfInfo,
                        onNavigateToMerge = { navigator.navigateBangumiMerge() },
                    )
                },
            )
        }
    }
}

/**
 * 主界面底部的通知堆叠: [top] (更新提示) 在上, [bottom] (Bangumi 收藏冲突提示) 在下, 竖向排列.
 * 两者各自持有 SnackbarHostState 且都是 Indefinite (手机上更新提示也是 snackbar), 若都锚在同一个 BottomCenter 会互相遮挡.
 */
@Composable
internal fun BottomNotifierStack(
    modifier: Modifier = Modifier,
    top: @Composable BoxScope.() -> Unit,
    bottom: @Composable BoxScope.() -> Unit,
) {
    Column(modifier, verticalArrangement = Arrangement.Bottom) {
        Box(Modifier.fillMaxWidth().weight(1f, fill = false), content = top)
        Box(Modifier.fillMaxWidth(), content = bottom)
    }
}

@Composable
private fun BoxScope.UpdateNotifierEntry() {
    UpdateNotifier(viewModel = viewModel { AppUpdateViewModel() })
}
