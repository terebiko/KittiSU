package anhiutangerinee.kittisu.ui.screen.main

import android.content.pm.ApplicationInfo
import android.text.format.DateUtils
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.twotone.Article
import androidx.compose.material.icons.twotone.Add
import androidx.compose.material.icons.twotone.ChevronRight
import androidx.compose.material.icons.twotone.Close
import androidx.compose.material.icons.twotone.GridView
import androidx.compose.material.icons.twotone.History
import androidx.compose.material.icons.twotone.MoreVert
import androidx.compose.material.icons.twotone.Refresh
import androidx.compose.material.icons.twotone.RestoreFromTrash
import androidx.compose.material.icons.twotone.Save
import androidx.compose.material.icons.twotone.Visibility
import androidx.compose.material.icons.twotone.VisibilityOff
import androidx.compose.material.icons.twotone.Archive
import androidx.compose.material.icons.twotone.SearchOff
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import anhiutangerinee.kittisu.Natives
import anhiutangerinee.kittisu.R
import anhiutangerinee.kittisu.ksuApp
import anhiutangerinee.kittisu.ui.activity.component.LocalBottomBarVisible
import anhiutangerinee.kittisu.ui.component.EmptyState
import anhiutangerinee.kittisu.ui.component.FabMenuPresets
import anhiutangerinee.kittisu.ui.component.SearchAppBar
import anhiutangerinee.kittisu.ui.component.SwipeableSnackbarHost
import anhiutangerinee.kittisu.ui.component.VerticalExpandableFab
import anhiutangerinee.kittisu.ui.component.settings.SettingsBaseWidget
import anhiutangerinee.kittisu.ui.component.settings.lazySegmentColumn
import anhiutangerinee.kittisu.ui.navigation.LocalNavigator
import anhiutangerinee.kittisu.ui.navigation.Route
import anhiutangerinee.kittisu.ui.screen.LabelText
import anhiutangerinee.kittisu.ui.theme.blurSource
import anhiutangerinee.kittisu.ui.util.LocalSnackbarHost
import anhiutangerinee.kittisu.ui.util.module.ModuleModify
import anhiutangerinee.kittisu.ui.viewmodel.AppCategory
import anhiutangerinee.kittisu.ui.viewmodel.SortType
import anhiutangerinee.kittisu.ui.viewmodel.SuperUserViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

enum class AppPriority(val value: Int) {
    ROOT(1), CUSTOM(2), DEFAULT(3)
}

data class BottomSheetMenuItem(
    val icon: ImageVector,
    val titleRes: Int,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SuperUserPage(bottomPadding: Dp) {
    val context = LocalContext.current
    val viewModel = viewModel<SuperUserViewModel>(
        viewModelStoreOwner = ksuApp
    )
    val isBakaSu = anhiutangerinee.kittisu.ui.theme.ThemeConfig.isBakaSuTheme
    val scope = rememberCoroutineScope()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(topAppBarState)
    val listState = rememberLazyListState()
    val snackBarHostState = LocalSnackbarHost.current

    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showBottomSheet by remember { mutableStateOf(false) }
    var showBakaDropdown by remember { mutableStateOf(false) }

    val backupLauncher = ModuleModify.rememberAllowlistBackupLauncher(context, snackBarHostState)
    val restoreLauncher = ModuleModify.rememberAllowlistRestoreLauncher(context, snackBarHostState)

    val navigator = LocalNavigator.current

    LaunchedEffect(Unit) {
        viewModel.search = ""
    }

    LaunchedEffect(viewModel.selectedApps, viewModel.showBatchActions) {
        if (viewModel.showBatchActions && viewModel.selectedApps.isEmpty()) {
            viewModel.showBatchActions = false
        }
    }

    val filteredAndSortedAppGroups = remember(
        viewModel.appGroupList,
        viewModel.selectedCategory,
        viewModel.currentSortType,
        viewModel.search,
        viewModel.showSystemApps
    ) {
        var groups = viewModel.appGroupList

        // 按分类筛选
        groups = when (viewModel.selectedCategory) {
            AppCategory.ALL -> groups
            AppCategory.ROOT -> groups.filter { it.allowSu }
            AppCategory.CUSTOM -> groups.filter { !it.allowSu && it.hasCustomProfile }
            AppCategory.DEFAULT -> groups.filter { !it.allowSu && !it.hasCustomProfile }
        }

            // 排序
        groups.sortedWith { group1, group2 ->
            val priority1 = when {
                group1.allowSu -> AppPriority.ROOT
                group1.hasCustomProfile -> AppPriority.CUSTOM
                else -> AppPriority.DEFAULT
            }
            val priority2 = when {
                group2.allowSu -> AppPriority.ROOT
                group2.hasCustomProfile -> AppPriority.CUSTOM
                else -> AppPriority.DEFAULT
            }

            val priorityComparison = priority1.value.compareTo(priority2.value)
            if (priorityComparison != 0) {
                priorityComparison
            } else {
                when (viewModel.currentSortType) {
                    SortType.NAME_ASC -> group1.mainApp.lowerLabel
                        .compareTo(group2.mainApp.lowerLabel)
                    SortType.NAME_DESC -> group2.mainApp.lowerLabel
                        .compareTo(group1.mainApp.lowerLabel)
                    SortType.INSTALL_TIME_NEW -> group2.mainApp.packageInfo.firstInstallTime
                        .compareTo(group1.mainApp.packageInfo.firstInstallTime)
                    SortType.INSTALL_TIME_OLD -> group1.mainApp.packageInfo.firstInstallTime
                        .compareTo(group2.mainApp.packageInfo.firstInstallTime)
                    else -> group1.mainApp.lowerLabel
                        .compareTo(group2.mainApp.lowerLabel)
                }
            }
        }
    }

    val appCounts = remember(viewModel.appGroupList, viewModel.showSystemApps) {
        mapOf(
            AppCategory.ALL to viewModel.appGroupList.size,
            AppCategory.ROOT to viewModel.appGroupList.count { it.allowSu },
            AppCategory.CUSTOM to viewModel.appGroupList.count { !it.allowSu && it.hasCustomProfile },
            AppCategory.DEFAULT to viewModel.appGroupList.count { !it.allowSu && !it.hasCustomProfile }
        )
    }

    Scaffold(
        topBar = {
            SearchAppBar(
                title = stringResource(R.string.superuser),
                searchText = viewModel.search,
                onSearchTextChange = { viewModel.search = it },
                dropdownContent = {
                    if (isBakaSu) {
                        IconButton(onClick = { showBakaDropdown = true }) {
                            Icon(
                                imageVector = Icons.TwoTone.MoreVert,
                                contentDescription = stringResource(id = R.string.settings),
                            )
                            DropdownMenuPopup(
                                expanded = showBakaDropdown,
                                onDismissRequest = { showBakaDropdown = false }
                            ) {
                                DropdownMenuGroup(shapes = MenuDefaults.groupShapes()) {
                                    SortType.entries.forEachIndexed { index, sortType ->
                                        DropdownMenuItem(
                                            selected = viewModel.currentSortType == sortType,
                                            onClick = {
                                                viewModel.updateCurrentSortType(sortType)
                                            },
                                            text = { Text(stringResource(sortType.displayNameRes)) },
                                            shapes = MenuDefaults.itemShape(
                                                index = index,
                                                count = SortType.entries.size
                                            )
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                DropdownMenuGroup(shapes = MenuDefaults.groupShapes()) {
                                    DropdownMenuItem(
                                        selected = viewModel.showSystemApps,
                                        onClick = {
                                            viewModel.updateShowSystemApps(!viewModel.showSystemApps)
                                        },
                                        text = { Text(stringResource(R.string.show_system_apps)) },
                                        shapes = MenuDefaults.itemShape(index = 0, count = 3)
                                    )
                                    DropdownMenuItem(
                                        selected = false,
                                        onClick = {
                                            showBakaDropdown = false
                                            backupLauncher.launch(ModuleModify.createAllowlistBackupIntent())
                                        },
                                        text = { Text(stringResource(R.string.backup_allowlist)) },
                                        shapes = MenuDefaults.itemShape(index = 1, count = 3)
                                    )
                                    DropdownMenuItem(
                                        selected = false,
                                        onClick = {
                                            showBakaDropdown = false
                                            restoreLauncher.launch(ModuleModify.createAllowlistRestoreIntent())
                                        },
                                        text = { Text(stringResource(R.string.restore_allowlist)) },
                                        shapes = MenuDefaults.itemShape(index = 2, count = 3)
                                    )
                                }
                            }
                        }
                    } else {
                        IconButton(onClick = { showBottomSheet = true }) {
                            Icon(
                                imageVector = Icons.TwoTone.MoreVert,
                                contentDescription = stringResource(id = R.string.settings),
                            )
                        }
                    }
                },
                navigationContent = {
                    IconButton(onClick = {
                        navigator.push(Route.Sulog)
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.TwoTone.Article,
                            contentDescription = stringResource(R.string.sulog)
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
                searchBarPlaceHolderText = stringResource(R.string.search_apps),
            )
        },
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        snackbarHost = {
            SwipeableSnackbarHost(hostState = snackBarHostState)
        },
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        floatingActionButton = {
            if (!isBakaSu || (viewModel.showBatchActions && viewModel.selectedApps.isNotEmpty())) {
                SuperUserFab(viewModel, filteredAndSortedAppGroups, listState, scope, bottomPadding)
            }
        }
    ) { innerPadding ->
        SuperUserContent(
            innerPadding = innerPadding,
            viewModel = viewModel,
            filteredAndSortedAppGroups = filteredAndSortedAppGroups,
            listState = listState,
            scrollBehavior = scrollBehavior,
            scope = scope,
            bottomPadding = bottomPadding,
        )

        if (showBottomSheet) {
            SuperUserBottomSheet(
                bottomSheetState = bottomSheetState,
                onDismiss = { showBottomSheet = false },
                viewModel = viewModel,
                appCounts = appCounts,
                backupLauncher = backupLauncher,
                restoreLauncher = restoreLauncher
            )
        }
    }
}

@Composable
private fun SuperUserFab(
    viewModel: SuperUserViewModel,
    filteredAndSortedAppGroups: List<SuperUserViewModel.AppGroup>,
    listState: androidx.compose.foundation.lazy.LazyListState,
    scope: CoroutineScope,
    bottomPadding: Dp
) {
    val isBakaSu = anhiutangerinee.kittisu.ui.theme.ThemeConfig.isBakaSuTheme
    val bottomBarVisible = LocalBottomBarVisible.current
    val isBatchMode = viewModel.showBatchActions && viewModel.selectedApps.isNotEmpty()
    val fabVisible = isBakaSu || isBatchMode || bottomBarVisible
    val animatedBottomPadding by animateDpAsState(
        targetValue = when {
            isBakaSu -> bottomPadding + 5.dp
            bottomBarVisible -> (bottomPadding - 12.dp).coerceAtLeast(0.dp)
            else -> 16.dp
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "superUserFabBottomPadding"
    )

    AnimatedVisibility(
        visible = fabVisible,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
        ) + fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + scaleIn(initialScale = 0.88f),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
        ) + fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMedium)) + scaleOut(targetScale = 0.88f)
    ) {
        VerticalExpandableFab(
            modifier = Modifier.padding(bottom = animatedBottomPadding),
            menuItems = if (isBatchMode) {
                FabMenuPresets.getBatchActionMenuItems(
                    onCancel = {
                        viewModel.selectedApps = emptySet()
                        viewModel.showBatchActions = false
                    },
                    onDeny = { scope.launch { viewModel.updateBatchPermissions(false) } },
                    onAllow = { scope.launch { viewModel.updateBatchPermissions(true) } },
                    onUnmountModules = {
                        scope.launch { viewModel.updateBatchPermissions(
                            allowSu = false,
                            umountModules = true
                        ) }
                    },
                    onDisableUnmount = {
                        scope.launch { viewModel.updateBatchPermissions(
                            allowSu = false,
                            umountModules = false
                        ) }
                    }
                )
            } else {
                FabMenuPresets.getScrollMenuItems(
                    onScrollToTop = { scope.launch { listState.animateScrollToItem(0) } },
                    onScrollToBottom = {
                        scope.launch {
                            val lastIndex = filteredAndSortedAppGroups.size - 1
                            if (lastIndex >= 0) listState.animateScrollToItem(lastIndex)
                        }
                    }
                )
            },
            mainButtonIcon = if (isBatchMode) {
                Icons.TwoTone.GridView
            } else {
                Icons.TwoTone.Add
            },
            mainButtonExpandedIcon = Icons.TwoTone.Close
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SuperUserContent(
    innerPadding: PaddingValues,
    viewModel: SuperUserViewModel,
    filteredAndSortedAppGroups: List<SuperUserViewModel.AppGroup>,
    listState: androidx.compose.foundation.lazy.LazyListState,
    scrollBehavior: TopAppBarScrollBehavior,
    scope: CoroutineScope,
    bottomPadding: Dp,
) {
    val navigator = LocalNavigator.current
    val pullRefreshState = rememberPullToRefreshState()

    if (filteredAndSortedAppGroups.isEmpty()) {
        if (viewModel.isRefreshing && viewModel.search.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                LoadingIndicator()
            }
        } else {
            val selectedCategory = viewModel.selectedCategory
            val isSearchEmpty = viewModel.search.isNotEmpty()
            EmptyState(
                icon = if (isSearchEmpty) Icons.TwoTone.SearchOff else Icons.TwoTone.Archive,
                title = if (isSearchEmpty || selectedCategory == AppCategory.ALL) {
                    stringResource(R.string.no_apps_found)
                } else {
                    stringResource(R.string.no_apps_in_category)
                },
            )
        }
        return
    }

    PullToRefreshBox(
        state = pullRefreshState,
        onRefresh = { scope.launch { viewModel.fetchAppList() } },
        isRefreshing = viewModel.isRefreshing,
        modifier = Modifier
            .fillMaxSize()
            .blurSource(),
        indicator = {
            PullToRefreshDefaults.LoadingIndicator(
                modifier = Modifier
                    .padding(top = innerPadding.calculateTopPadding())
                    .align(Alignment.TopCenter),
                state = pullRefreshState,
                isRefreshing = viewModel.isRefreshing,
            )
        },
    ) {
        val recentlyInstalledGroups = remember(viewModel.appGroupList, viewModel.search, viewModel.selectedCategory) {
            if (viewModel.search.isNotEmpty() || viewModel.selectedCategory != AppCategory.ALL) {
                emptyList()
            } else {
                viewModel.appGroupList
                    .filter { group ->
                        group.apps.any { app ->
                            val flags = app.packageInfo.applicationInfo?.flags ?: 0
                            (flags and ApplicationInfo.FLAG_SYSTEM) == 0 &&
                                app.packageInfo.firstInstallTime > 0L
                        }
                    }
                    .sortedByDescending { group ->
                        group.apps.maxOfOrNull { it.packageInfo.firstInstallTime } ?: 0L
                    }
                    .take(8)
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = remember {
                PaddingValues(
                    start = 0.dp,
                    top = 4.dp,
                    end = 0.dp,
                    bottom = 72.dp + 5.dp + 5.dp // FAB + bottom padding of FAB x2
                )
            },
        ) {
            if (!anhiutangerinee.kittisu.ui.theme.ThemeConfig.isBakaSuTheme && recentlyInstalledGroups.isNotEmpty()) {
                item(key = "recently_installed_section") {
                    RecentlyInstalledAppsSection(
                        groups = recentlyInstalledGroups,
                        onAppClick = { appGroup ->
                            if (viewModel.showBatchActions) {
                                appGroup.packageNames.forEach { viewModel.toggleAppSelection(it) }
                            } else {
                                navigator.push(Route.AppProfile(appGroup))
                            }
                        }
                    )
                }
            }

            lazySegmentColumn(
                items = filteredAndSortedAppGroups,
                key = { _, appGroup -> "${appGroup.uid}-${appGroup.mainApp.packageName}" },
                contentType = { _, _ -> "AppGroupItem" }
            ) { _, appGroup ->
                AppGroupItem(
                    appGroup = appGroup,
                    isSelected = appGroup.packageNames.any {
                        viewModel.selectedApps.contains(
                            it
                        )
                    },
                    onToggleSelection = {
                        appGroup.packageNames.forEach {
                            viewModel.toggleAppSelection(
                                it
                            )
                        }
                    },
                    onClick = {
                        if (viewModel.showBatchActions) {
                            appGroup.packageNames.forEach { viewModel.toggleAppSelection(it) }
                        } else {
                            navigator.push(Route.AppProfile(appGroup))
                        }
                    },
                    onLongClick = {
                        if (!viewModel.showBatchActions) {
                            viewModel.toggleBatchMode()
                            appGroup.packageNames.forEach { viewModel.toggleAppSelection(it) }
                        }
                    },
                    viewModel = viewModel
                )
            }

            item {
                Spacer(modifier = Modifier.height(bottomPadding + innerPadding.calculateBottomPadding()))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SuperUserBottomSheet(
    bottomSheetState: SheetState,
    onDismiss: () -> Unit,
    viewModel: SuperUserViewModel,
    appCounts: Map<AppCategory, Int>,
    backupLauncher: androidx.activity.result.ActivityResultLauncher<android.content.Intent>,
    restoreLauncher: androidx.activity.result.ActivityResultLauncher<android.content.Intent>
) {
    val bottomSheetMenuItems = remember(viewModel.showSystemApps) {
        listOf(
            BottomSheetMenuItem(
                icon = Icons.TwoTone.Refresh,
                titleRes = R.string.refresh,
                onClick = {
                    viewModel.viewModelScope.launch { viewModel.fetchAppList() }
                }
            ),
            BottomSheetMenuItem(
                icon = if (viewModel.showSystemApps) Icons.TwoTone.VisibilityOff else Icons.TwoTone.Visibility,
                titleRes = if (viewModel.showSystemApps) R.string.hide_system_apps else R.string.show_system_apps,
                onClick = {
                    viewModel.updateShowSystemApps(!viewModel.showSystemApps)
                }
            ),
            BottomSheetMenuItem(
                icon = Icons.TwoTone.Save,
                titleRes = R.string.backup_allowlist,
                onClick = {
                    backupLauncher.launch(ModuleModify.createAllowlistBackupIntent())
                }
            ),
            BottomSheetMenuItem(
                icon = Icons.TwoTone.RestoreFromTrash,
                titleRes = R.string.restore_allowlist,
                onClick = {
                    restoreLauncher.launch(ModuleModify.createAllowlistRestoreIntent())
                }
            )
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = bottomSheetState,
        dragHandle = {
            Surface(
                modifier = Modifier.padding(vertical = 11.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                shape = MaterialTheme.shapes.large
            ) {
                Box(Modifier.size(width = 32.dp, height = 4.dp))
            }
        }
    ) {
        BottomSheetContent(
            menuItems = bottomSheetMenuItems,
            currentSortType = viewModel.currentSortType,
            onSortTypeChanged = { newSortType ->
                viewModel.updateCurrentSortType(newSortType)
            },
            selectedCategory = viewModel.selectedCategory,
            onCategorySelected = { newCategory ->
                viewModel.updateSelectedCategory(newCategory)
            },
            appCounts = appCounts
        )
    }
}

@Composable
private fun BottomSheetContent(
    menuItems: List<BottomSheetMenuItem>,
    currentSortType: SortType,
    onSortTypeChanged: (SortType) -> Unit,
    selectedCategory: AppCategory,
    onCategorySelected: (AppCategory) -> Unit,
    appCounts: Map<AppCategory, Int>
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp)
    ) {
        Text(
            text = stringResource(R.string.menu_options),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(menuItems) { menuItem ->
                BottomSheetMenuItemView(menuItem = menuItem)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider(modifier = Modifier.padding(horizontal = 24.dp))

        Text(
            text = stringResource(R.string.sort_options),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SortType.entries.toTypedArray()) { sortType ->
                FilterChip(
                    onClick = { onSortTypeChanged(sortType) },
                    label = { Text(stringResource(sortType.displayNameRes)) },
                    selected = currentSortType == sortType
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider(modifier = Modifier.padding(horizontal = 24.dp))

        Text(
            text = stringResource(R.string.app_categories),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AppCategory.entries.toTypedArray()) { category ->
                CategoryChip(
                    category = category,
                    isSelected = selectedCategory == category,
                    onClick = { onCategorySelected(category) },
                    appCount = appCounts[category] ?: 0
                )
            }
        }
    }
}

@Composable
private fun CategoryChip(
    category: AppCategory,
    isSelected: Boolean,
    onClick: () -> Unit,
    appCount: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = if (isSelected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(category.displayNameRes),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "$appCount apps",
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@Composable
private fun BottomSheetMenuItemView(menuItem: BottomSheetMenuItem) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable { menuItem.onClick() }
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(48.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = menuItem.icon,
                    contentDescription = stringResource(menuItem.titleRes),
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(menuItem.titleRes),
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun AppGroupItem(
    appGroup: SuperUserViewModel.AppGroup,
    isSelected: Boolean,
    onToggleSelection: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    viewModel: SuperUserViewModel,
) {
    val mainApp = appGroup.mainApp

    SettingsBaseWidget(
        onClick = {
            onClick()
        },
        onLongClick = {
            onLongClick()
        },
        title = mainApp.label,
        description = if (appGroup.apps.size > 1) {
            stringResource(R.string.group_contains_apps, appGroup.apps.size)
        } else {
            mainApp.packageName
        },
        descriptionColumnContent = {
            Spacer(modifier = Modifier.height(5.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val isBakaSu = anhiutangerinee.kittisu.ui.theme.ThemeConfig.isBakaSuTheme
                if (appGroup.allowSu) {
                    LabelText(
                        label = "ROOT",
                        containerColor = if (isBakaSu) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
                    )
                } else if (appGroup.shouldUmount) {
                    LabelText(
                        label = "UMOUNT",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    )
                }
                if (appGroup.hasCustomProfile) {
                    LabelText(
                        label = "CUSTOM",
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    )
                } else if (!appGroup.allowSu) {
                    LabelText(
                        label = "DEFAULT",
                        containerColor = if (isBakaSu) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                }
                if (appGroup.apps.size > 1) {
                    appGroup.userName?.let {
                        LabelText(
                            label = it,
                            containerColor = if (isBakaSu) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                        )
                    }
                }
                if (isBakaSu) {
                    val isRecent = remember(mainApp.packageInfo.firstInstallTime) {
                        val t = mainApp.packageInfo.firstInstallTime
                        t > 0L && (System.currentTimeMillis() - t) < 7L * 24L * 60L * 60L * 1000L
                    }
                    if (isRecent) {
                        LabelText(
                            label = stringResource(R.string.superuser_recently_installed),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        )
                    }
                }
            }
        },
        leadingContent = {
            val context = LocalContext.current
            val imageRequest = remember(mainApp.packageName) {
                ImageRequest.Builder(context)
                    .data(mainApp.packageInfo)
                    .crossfade(false)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .build()
            }
            AsyncImage(
                model = imageRequest,
                contentDescription = mainApp.label,
                modifier = Modifier
                    .padding(4.dp)
                    .size(48.dp)
                    .clip(MaterialTheme.shapes.medium)
            )
        },
        iconPlaceholder = false,
    ) {
        AnimatedContent(
            targetState = viewModel.showBatchActions,
            transitionSpec = {
                fadeIn(tween(200)) togetherWith
                        fadeOut(tween(200))
            },
            label = "BatchActionTransition"
        ) { showBatchActions ->
            if (showBatchActions) {
                val checkboxInteractionSource = remember { MutableInteractionSource() }
                val isCheckboxPressed by checkboxInteractionSource.collectIsPressedAsState()

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    AnimatedVisibility(
                        visible = isCheckboxPressed,
                        enter = expandHorizontally() + fadeIn(),
                        exit = shrinkHorizontally() + fadeOut()
                    ) {
                        Text(
                            text = if (isSelected) stringResource(R.string.selected) else stringResource(R.string.select),
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                    }
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = { onToggleSelection() },
                        interactionSource = checkboxInteractionSource,
                    )
                }

                BackHandler {
                    viewModel.showBatchActions = false
                }
            } else {
                Icon(
                    imageVector = Icons.TwoTone.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun RecentlyInstalledAppsSection(
    groups: List<SuperUserViewModel.AppGroup>,
    onAppClick: (SuperUserViewModel.AppGroup) -> Unit,
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.TwoTone.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.superuser_recently_installed),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "${groups.size}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(
                items = groups,
                key = { "recent-${it.uid}-${it.mainApp.packageName}" }
            ) { appGroup ->
                val mainApp = appGroup.mainApp
                val installTime = remember(appGroup.uid, mainApp.packageInfo.firstInstallTime) {
                    DateUtils.getRelativeTimeSpanString(
                        mainApp.packageInfo.firstInstallTime,
                        System.currentTimeMillis(),
                        DateUtils.MINUTE_IN_MILLIS,
                        DateUtils.FORMAT_ABBREV_RELATIVE
                    ).toString()
                }
                val imageRequest = remember(mainApp.packageName) {
                    ImageRequest.Builder(context)
                        .data(mainApp.packageInfo)
                        .crossfade(false)
                        .memoryCachePolicy(CachePolicy.ENABLED)
                        .build()
                }

                Surface(
                    onClick = { onAppClick(appGroup) },
                    shape = MaterialTheme.shapes.large,
                    color = anhiutangerinee.kittisu.ui.theme.m3CardContainerColor().copy(
                        alpha = anhiutangerinee.kittisu.ui.theme.CardConfig.cardAlpha
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        width = if (appGroup.allowSu) 1.dp else 0.5.dp,
                        color = if (appGroup.allowSu) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        }
                    ),
                    modifier = Modifier.width(126.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            AsyncImage(
                                model = imageRequest,
                                contentDescription = mainApp.label,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(MaterialTheme.shapes.small)
                            )
                            if (appGroup.allowSu) {
                                LabelText(
                                    label = "ROOT",
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            } else if (appGroup.shouldUmount) {
                                LabelText(
                                    label = "UMOUNT",
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        Text(
                            text = mainApp.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = installTime,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(R.string.superuser_all_apps),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )
    }
}