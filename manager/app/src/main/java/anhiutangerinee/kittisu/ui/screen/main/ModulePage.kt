package anhiutangerinee.kittisu.ui.screen.main

import android.annotation.SuppressLint
import android.app.Activity.CLIPBOARD_SERVICE
import android.app.Activity.MODE_PRIVATE
import android.app.Activity.RESULT_OK
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.twotone.Wysiwyg
import androidx.compose.material.icons.automirrored.twotone.Undo
import androidx.compose.material.icons.twotone.Check
import androidx.compose.material.icons.twotone.ChevronRight
import androidx.compose.material.icons.twotone.Close
import androidx.compose.material.icons.twotone.MoreVert
import androidx.compose.material.icons.twotone.Cloud
import androidx.compose.material.icons.twotone.Delete
import androidx.compose.material.icons.twotone.Download
import androidx.compose.material.icons.twotone.Extension
import androidx.compose.material.icons.twotone.Link
import androidx.compose.material.icons.twotone.PlayArrow
import androidx.compose.material.icons.twotone.Refresh
import androidx.compose.material.icons.twotone.Warning
import androidx.compose.material.icons.twotone.Photo
import androidx.compose.material.icons.twotone.Restore
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallExtendedFloatingActionButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.FixedScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kyant.capsule.ContinuousRoundedRectangle
import anhiutangerinee.kittisu.Natives
import anhiutangerinee.kittisu.R
import anhiutangerinee.kittisu.ksuApp
import anhiutangerinee.kittisu.ui.activity.component.LocalBottomBarVisible
import anhiutangerinee.kittisu.ui.component.EmptyState
import anhiutangerinee.kittisu.ui.component.ConfirmResult
import anhiutangerinee.kittisu.ui.component.InstallConfirmationDialog
import anhiutangerinee.kittisu.ui.component.SearchAppBar
import anhiutangerinee.kittisu.ui.component.SwipeableSnackbarHost
import anhiutangerinee.kittisu.ui.component.WarningCard
import anhiutangerinee.kittisu.ui.component.ZipFileDetector.parseModuleInfo
import anhiutangerinee.kittisu.ui.component.ZipFileInfo
import anhiutangerinee.kittisu.ui.component.ZipType
import anhiutangerinee.kittisu.ui.component.rememberConfirmDialog
import anhiutangerinee.kittisu.ui.component.rememberLoadingDialog
import anhiutangerinee.kittisu.ui.component.settings.SegmentedColumn
import anhiutangerinee.kittisu.ui.component.settings.SettingsBaseWidget
import anhiutangerinee.kittisu.ui.component.settings.SettingsJumpPageWidget
import anhiutangerinee.kittisu.ui.component.settings.SettingsTextFieldWidget
import anhiutangerinee.kittisu.ui.navigation.DeepLinkResolver
import anhiutangerinee.kittisu.ui.navigation.LocalNavigator
import anhiutangerinee.kittisu.ui.navigation.Route
import anhiutangerinee.kittisu.ui.screen.FlashIt
import anhiutangerinee.kittisu.ui.screen.LabelText
import anhiutangerinee.kittisu.ui.theme.CardConfig
import anhiutangerinee.kittisu.ui.theme.blurSource
import anhiutangerinee.kittisu.ui.util.LocalPermissionRequestInterface
import anhiutangerinee.kittisu.ui.util.LocalSnackbarHost
import anhiutangerinee.kittisu.ui.util.downloader.download
import anhiutangerinee.kittisu.ui.util.hasMagisk
import anhiutangerinee.kittisu.ui.util.module.ModuleUtils
import anhiutangerinee.kittisu.ui.util.module.Shortcut
import anhiutangerinee.kittisu.ui.util.reboot
import anhiutangerinee.kittisu.ui.util.toggleModule
import anhiutangerinee.kittisu.ui.util.undoUninstallModule
import anhiutangerinee.kittisu.ui.util.uninstallModule
import anhiutangerinee.kittisu.ui.viewmodel.ModuleViewModel
import anhiutangerinee.kittisu.ui.webui.WebUIActivity
import com.topjohnwu.superuser.io.SuFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class ShortcutType {
    Action,
    WebUI
}

/**
 * @author ShirkNeko
 * @date 2025/9/29.
 */
@SuppressLint("ResourceType", "AutoboxingStateCreation")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ModulePage(bottomPadding: Dp) {
    val isBakaSu = anhiutangerinee.kittisu.ui.theme.ThemeConfig.isBakaSuTheme
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val viewModel = viewModel<ModuleViewModel>(
        viewModelStoreOwner = ksuApp
    )
    val prefs = context.getSharedPreferences("settings", MODE_PRIVATE)
    val snackBarHost = LocalSnackbarHost.current
    val scope = rememberCoroutineScope()
    var lastClickTime by remember { mutableStateOf(0L) }

    val bottomSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    var showBottomSheet by remember { mutableStateOf(false) }
    var showBakaDropdown by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    var showConfirmationDialog by remember { mutableStateOf(false) }
    var pendingZipFiles by remember { mutableStateOf<List<ZipFileInfo>>(emptyList()) }
    InstallConfirmationDialog(
        show = showConfirmationDialog,
        zipFiles = pendingZipFiles,
        onConfirm = { info ->
            showConfirmationDialog = false
            navigator.push(
                Route.Flash(
                    FlashIt.FlashModules(ArrayList(info.filter { it.type == ZipType.MODULE }.map { it.uri }))
                )
            )
            viewModel.markNeedRefresh()
        },
        onDismiss = {
            showConfirmationDialog = false
            pendingZipFiles = emptyList()
        }
    )

    val selectZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        if (it.resultCode != RESULT_OK) {
            return@rememberLauncherForActivityResult
        }
        val data = it.data ?: return@rememberLauncherForActivityResult

        scope.launch {
            val zipFiles = mutableListOf<ZipFileInfo>()
            val clipData = data.clipData
            if (clipData != null) {
                val selectedModules = mutableListOf<Uri>()
                val selectedModuleNames = mutableMapOf<Uri, String>()

                fun processUri(uri: Uri) {
                    try {
                        if (!ModuleUtils.isUriAccessible(context, uri)) {
                            return
                        }
                        ModuleUtils.takePersistableUriPermission(context, uri)
                        val moduleName = ModuleUtils.extractModuleName(context, uri)
                        selectedModules.add(uri)
                        selectedModuleNames[uri] = moduleName
                    } catch (e: Exception) {
                        Log.e("ModuleScreen", "Error while processing URI: $uri, Error: ${e.message}")
                    }
                }

                for (i in 0 until clipData.itemCount) {
                    val uri = clipData.getItemAt(i).uri
                    processUri(uri)
                }

                if (selectedModules.isEmpty()) {
                    snackBarHost.showSnackbar("Unable to access selected module files")
                    return@launch
                }
                selectedModules.forEach { it ->
                    zipFiles.add(parseModuleInfo(context, it))
                }
                pendingZipFiles = zipFiles

                showConfirmationDialog = true
            } else {
                val uri = data.data ?: return@launch
                // 单个安装模块
                try {
                    if (!ModuleUtils.isUriAccessible(context, uri)) {
                        snackBarHost.showSnackbar("Unable to access selected module files")
                        return@launch
                    }

                    ModuleUtils.takePersistableUriPermission(context, uri)

                    zipFiles.add(parseModuleInfo(context, uri))
                    pendingZipFiles = zipFiles

                    showConfirmationDialog = true
                } catch (e: Exception) {
                    Log.e("ModuleScreen", "Error processing a single URI: $uri, Error: ${e.message}")
                    snackBarHost.showSnackbar("Error processing module file: ${e.message}")
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.search = ""
        viewModel.sortEnabledFirst = prefs.getBoolean("module_sort_enabled_first", false)
        viewModel.sortActionFirst = prefs.getBoolean("module_sort_action_first", false)
        if (viewModel.moduleList.isEmpty() || viewModel.isNeedRefresh) {
            viewModel.fetchModuleList()
        }
    }

    val isSafeMode = remember { Natives.isSafeMode }
    // hasMagisk() executes a shell command. It used to run synchronously during
    // composition on every recomposition, which made this page stutter badly.
    val magiskInstalled by produceState(initialValue = false) {
        value = withContext(Dispatchers.IO) { hasMagisk() }
    }
    val hideInstallButton = isSafeMode || magiskInstalled

    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(topAppBarState)

    Scaffold(
        topBar = {
            SearchAppBar(
                title = stringResource(R.string.module),
                searchText = viewModel.search,
                onSearchTextChange = { viewModel.search = it },
                dropdownContent = {
                    if (anhiutangerinee.kittisu.KernelPatchManager.isKernelPatchActive) {
                        IconButton(
                            onClick = { navigator.push(Route.Kpm) }
                        ) {
                            Icon(
                                imageVector = Icons.TwoTone.Extension,
                                contentDescription = stringResource(R.string.kpm_title),
                            )
                        }
                    }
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
                                    DropdownMenuItem(
                                        selected = viewModel.sortActionFirst,
                                        onClick = {
                                            val next = !viewModel.sortActionFirst
                                            viewModel.sortActionFirst = next
                                            prefs.edit { putBoolean("module_sort_action_first", next) }
                                        },
                                        text = { Text(stringResource(R.string.module_sort_action_first)) },
                                        shapes = MenuDefaults.itemShape(index = 0, count = 2)
                                    )
                                    DropdownMenuItem(
                                        selected = viewModel.sortEnabledFirst,
                                        onClick = {
                                            val next = !viewModel.sortEnabledFirst
                                            viewModel.sortEnabledFirst = next
                                            prefs.edit { putBoolean("module_sort_enabled_first", next) }
                                        },
                                        text = { Text(stringResource(R.string.module_sort_enabled_first)) },
                                        shapes = MenuDefaults.itemShape(index = 1, count = 2)
                                    )
                                }
                            }
                        }
                    } else {
                        IconButton(
                            onClick = { showBottomSheet = true },
                        ) {
                            Icon(
                                imageVector = Icons.TwoTone.MoreVert,
                                contentDescription = stringResource(id = R.string.settings),
                            )
                        }
                    }
                },
                navigationContent = {
                    IconButton(
                        onClick = {
                            navigator.push(Route.ModuleRepo)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.TwoTone.Cloud,
                            contentDescription = stringResource(id = R.string.module_repo),
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
                searchBarPlaceHolderText = stringResource(R.string.search_modules),
            )
        },
        floatingActionButton = {
            if (hideInstallButton) return@Scaffold

            if (isBakaSu) {
                FloatingActionButton(
                    modifier = Modifier.padding(bottom = bottomPadding + 5.dp),
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    containerColor = MaterialTheme.colorScheme.primary,
                    onClick = {
                        selectZipLauncher.launch(
                            Intent(Intent.ACTION_GET_CONTENT).apply {
                                type = "application/zip"
                                putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                            }
                        )
                    },
                    content = {
                        Icon(
                            painter = painterResource(id = R.drawable.package_import),
                            contentDescription = null
                        )
                    }
                )
            } else {
                val bottomBarVisible = LocalBottomBarVisible.current
                val threshold = with(LocalDensity.current) { 80.dp.toPx() }
                val fabExpanded by remember {
                    var lastIndex = 0
                    var lastOffset = 0
                    var scrollDelta = 0f
                    var expanded = true
                    derivedStateOf {
                        val currentIndex = listState.firstVisibleItemIndex
                        val currentOffset = listState.firstVisibleItemScrollOffset
                        val delta = when {
                            currentIndex == lastIndex -> (currentOffset - lastOffset).toFloat()
                            currentIndex > lastIndex -> 80f
                            else -> -80f
                        }
                        scrollDelta = (scrollDelta + delta).coerceIn(-threshold, threshold)
                        lastIndex = currentIndex
                        lastOffset = currentOffset
                        if (currentIndex == 0 && currentOffset < threshold) {
                            expanded = true
                            scrollDelta = 0f
                        } else if (expanded && scrollDelta >= threshold) {
                            expanded = false
                            scrollDelta = 0f
                        } else if (!expanded && scrollDelta <= -threshold) {
                            expanded = true
                            scrollDelta = 0f
                        }
                        expanded
                    }
                }

                AnimatedVisibility(
                    visible = bottomBarVisible,
                    enter = slideInVertically(
                        initialOffsetY = { it },
                        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
                    ) + fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + scaleIn(initialScale = 0.88f),
                    exit = slideOutVertically(
                        targetOffsetY = { it },
                        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
                    ) + fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMedium)) + scaleOut(targetScale = 0.88f)
                ) {
                    val customBtnArgb = anhiutangerinee.kittisu.ui.theme.CustomThemeConfig.customButtonColorArgb
                    val fabContainer = if (customBtnArgb != 0) Color(customBtnArgb) else MaterialTheme.colorScheme.secondaryContainer
                    val fabContent = if (customBtnArgb != 0) {
                        if (androidx.compose.ui.graphics.Color(customBtnArgb).let { (0.299f * it.red + 0.587f * it.green + 0.114f * it.blue) > 0.55f }) Color(0xFF121212) else Color.White
                    } else MaterialTheme.colorScheme.onSecondaryContainer
                    SmallExtendedFloatingActionButton(
                        modifier = Modifier.padding(bottom = (bottomPadding - 12.dp).coerceAtLeast(0.dp)),
                        expanded = fabExpanded,
                        shape = anhiutangerinee.kittisu.ui.theme.CustomThemeConfig.effectiveFabShape(),
                        containerColor = fabContainer,
                        contentColor = fabContent,
                        onClick = {
                            selectZipLauncher.launch(
                                Intent(Intent.ACTION_GET_CONTENT).apply {
                                    type = "application/zip"
                                    putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                                }
                            )
                        },
                        icon = {
                            Icon(
                                painter = painterResource(id = R.drawable.package_import),
                                contentDescription = stringResource(R.string.install)
                            )
                        },
                        text = {
                            Text(text = stringResource(R.string.install))
                        }
                    )
                }
            }
        },
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal
        ),
        snackbarHost = {
            SwipeableSnackbarHost(
                hostState = snackBarHost
            )
        }
    ) { innerPadding ->
        when {
            magiskInstalled -> {
                EmptyState(
                    icon = Icons.TwoTone.Warning,
                    title = stringResource(R.string.module_magisk_conflict),
                )
            }
            viewModel.isRefreshing && viewModel.moduleList.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingIndicator()
                }
            }
            viewModel.moduleList.isEmpty() -> {
                EmptyState(
                    icon = Icons.TwoTone.Extension,
                    title = stringResource(R.string.module_empty),
                    description = stringResource(R.string.module_empty_description),
                )
            }
            else -> {
                ModuleList(
                    viewModel = viewModel,
                    listState = listState,
                    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                    onUpdateModule = {
                        navigator.push(Route.Flash(FlashIt.FlashModuleUpdate(it)))
                    },
                    onClickModule = { id, name, hasWebUi ->
                        val currentTime = System.currentTimeMillis()
                        if (currentTime - lastClickTime < 600) {
                            Log.d("ModuleScreen", "Click too fast, ignoring")
                            return@ModuleList
                        }
                        lastClickTime = currentTime

                        if (hasWebUi) {
                            try {
                                context.startActivity(
                                    Intent(context, WebUIActivity::class.java)
                                    .setData("kernelsu://webui/$id".toUri())
                                    .putExtra("id", id)
                                        .putExtra("name", name)
                                )
                            } catch (e: Exception) {
                                Log.e("ModuleScreen", "Error launching WebUI: ${e.message}", e)
                                scope.launch {
                                    snackBarHost.showSnackbar("Error launching WebUI: ${e.message}")
                                }
                            }
                            return@ModuleList
                        }
                    },
                    context = context,
                    snackBarHost = snackBarHost,
                    bottomPadding = bottomPadding + innerPadding.calculateBottomPadding(),
                    topPadding = innerPadding.calculateTopPadding(),
                )
            }
        }

        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = {
                    showBottomSheet = false
                },
                sheetState = bottomSheetState,
                dragHandle = {
                    Surface(
                        modifier = Modifier.padding(vertical = 11.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Box(
                            Modifier.size(
                                width = 32.dp,
                                height = 4.dp
                            )
                        )
                    }
                }
            ) {
                ModuleBottomSheetContent(
                    viewModel = viewModel,
                    prefs = prefs
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModuleBottomSheetContent(
    viewModel: ModuleViewModel,
    prefs: android.content.SharedPreferences
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp)
    ) {
        // 标题
        Text(
            text = stringResource(R.string.menu_options),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
        )

        // 排序选项

        Text(
            text = stringResource(R.string.sort_options),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
        )

        Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 优先显示有操作的模块
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.module_sort_action_first),
                    style = MaterialTheme.typography.bodyMedium
                )
                Switch(
                    checked = viewModel.sortActionFirst,
                    onCheckedChange = { checked ->
                        viewModel.sortActionFirst = checked
                        prefs.edit {
                            putBoolean("module_sort_action_first", checked)
                        }
                    },
                    thumbContent = {
                        if (viewModel.sortActionFirst) {
                            Icon(
                                imageVector = Icons.TwoTone.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(SwitchDefaults.IconSize),
                            )
                        } else
                        {
                            Icon(
                                imageVector = Icons.TwoTone.Close,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.surfaceContainerHighest,
                                modifier = Modifier.size(SwitchDefaults.IconSize),
                            )
                        }
                    }
                )
            }

            // 优先显示已启用的模块
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.module_sort_enabled_first),
                    style = MaterialTheme.typography.bodyMedium
                )
                Switch(
                    checked = viewModel.sortEnabledFirst,
                    onCheckedChange = { checked ->
                        viewModel.sortEnabledFirst = checked
                        prefs.edit {
                            putBoolean("module_sort_enabled_first", checked)
                        }
                    },
                    thumbContent = {
                        if (viewModel.sortEnabledFirst) {
                            Icon(
                                imageVector = Icons.TwoTone.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(SwitchDefaults.IconSize),
                            )
                        } else
                        {
                            Icon(
                                imageVector = Icons.TwoTone.Close,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.surfaceContainerHighest,
                                modifier = Modifier.size(SwitchDefaults.IconSize),
                            )
                        }
                    }
                )
            }
        }
    }
}

var showMetamoduleWarning by mutableStateOf(true)

private fun getMetaModuleWarningText(
    viewModel: ModuleViewModel,
    context: Context
) : String? {
    if (!showMetamoduleWarning) return null
    if (!viewModel.hasModuleRequireMount) return null

    val metaProp = runCatching { SuFile.open("/data/adb/metamodule/module.prop").exists() }.getOrDefault(false)
    val metaRemoved = runCatching { SuFile.open("/data/adb/metamodule/remove").exists() }.getOrDefault(false)
    val metaDisabled = runCatching { SuFile.open("/data/adb/metamodule/disable").exists() }.getOrDefault(false)

    return when {
        !metaProp ->
            context.getString(R.string.no_meta_module_installed)

        metaProp && metaRemoved ->
            context.getString(R.string.meta_module_removed)

        metaProp && metaDisabled ->
            context.getString(R.string.meta_module_disabled)

        else -> null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MetaModuleWarningCard(
    text: String
) {
    AnimatedVisibility(
        visible = showMetamoduleWarning,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        WarningCard(
            shape = CardDefaults.elevatedShape,
            message = text,
            onClose = {
                showMetamoduleWarning = false
            }
        )

        Spacer(Modifier.height(8.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ModuleList(
    viewModel: ModuleViewModel,
    listState: LazyListState,
    modifier: Modifier = Modifier,
    boxModifier: Modifier = Modifier,
    onUpdateModule: (Uri) -> Unit,
    onClickModule: (id: String, name: String, hasWebUi: Boolean) -> Unit,
    context: Context,
    snackBarHost: SnackbarHostState,
    bottomPadding : Dp,
    topPadding : Dp,
) {
    val permissionRequestInterface = LocalPermissionRequestInterface.current
    val pullRefreshState = rememberPullToRefreshState()
    val failedEnable = stringResource(R.string.module_failed_to_enable)
    val failedDisable = stringResource(R.string.module_failed_to_disable)
    val failedUninstall = stringResource(R.string.module_uninstall_failed)
    val successUninstall = stringResource(R.string.module_uninstall_success)
    val reboot = stringResource(R.string.reboot)
    val rebootToApply = stringResource(R.string.reboot_to_apply)
    val moduleStr = stringResource(R.string.module)
    val uninstall = stringResource(R.string.uninstall)
    val cancel = stringResource(android.R.string.cancel)
    val moduleUninstallConfirm = stringResource(R.string.module_uninstall_confirm)
    val metaModuleUninstallConfirm = stringResource(R.string.metamodule_uninstall_confirm)
    val updateText = stringResource(R.string.module_update)
    val changelogText = stringResource(R.string.module_changelog)
    val downloadingText = stringResource(R.string.module_downloading)
    val startDownloadingText = stringResource(R.string.module_start_downloading)
    val fetchChangeLogFailed = stringResource(R.string.module_changelog_failed)

    val loadingDialog = rememberLoadingDialog()
    val confirmDialog = rememberConfirmDialog()

    var shortcutModuleId by rememberSaveable { mutableStateOf<String?>(null) }
    val textFieldState = rememberTextFieldState()
    var shortcutIconUri by rememberSaveable { mutableStateOf<String?>(null) }
    var defaultShortcutIconUri by rememberSaveable { mutableStateOf<String?>(null) }
    var defaultActionShortcutIconUri by rememberSaveable { mutableStateOf<String?>(null) }
    var defaultWebUiShortcutIconUri by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedShortcutType by rememberSaveable { mutableStateOf<ShortcutType?>(null) }
    val showShortcutDialog = remember { mutableStateOf(false) }
    val showShortcutTypeRow = remember { mutableStateOf(false) }

    fun openShortcutDialogForType(type: ShortcutType) {
        selectedShortcutType = type
        val defaultIcon = when (type) {
            ShortcutType.Action -> defaultActionShortcutIconUri ?: defaultWebUiShortcutIconUri
            ShortcutType.WebUI -> defaultWebUiShortcutIconUri ?: defaultActionShortcutIconUri
        }
        defaultShortcutIconUri = defaultIcon
        shortcutIconUri = defaultIcon
        showShortcutDialog.value = true
    }

    fun hasModuleShortcut(context: Context, moduleId: String, type: ShortcutType): Boolean {
        return when (type) {
            ShortcutType.Action -> Shortcut.hasModuleActionShortcut(context, moduleId)
            ShortcutType.WebUI -> Shortcut.hasModuleWebUiShortcut(context, moduleId)
        }
    }

    fun deleteModuleShortcut(context: Context, moduleId: String, type: ShortcutType) {
        when (type) {
            ShortcutType.Action -> Shortcut.deleteModuleActionShortcut(context, moduleId)
            ShortcutType.WebUI -> Shortcut.deleteModuleWebUiShortcut(context, moduleId)
        }
    }

    fun createModuleShortcut(
        context: Context,
        moduleId: String,
        name: String,
        iconUri: String?,
        type: ShortcutType
    ) {
        when (type) {
            ShortcutType.Action -> {
                Shortcut.createModuleActionShortcut(
                    context = context,
                    moduleId = moduleId,
                    name = name,
                    iconUri = iconUri
                )
            }

            ShortcutType.WebUI -> {
                Shortcut.createModuleWebUiShortcut(
                    context = context,
                    moduleId = moduleId,
                    name = name,
                    iconUri = iconUri
                )
            }
        }
    }

    val pickShortcutIconLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        shortcutIconUri = uri?.toString()
    }

    val shortcutPreviewIcon = remember { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(shortcutIconUri) {
        val uriStr = shortcutIconUri
        if (uriStr.isNullOrBlank()) {
            shortcutPreviewIcon.value = null
            return@LaunchedEffect
        }
        val bitmap = withContext(Dispatchers.IO) {
            Shortcut.loadShortcutBitmap(context, uriStr)
        }
        shortcutPreviewIcon.value = bitmap?.asImageBitmap()
    }

    var hasExistingShortcut by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(shortcutModuleId, selectedShortcutType, showShortcutDialog.value) {
        val moduleId = shortcutModuleId
        val type = selectedShortcutType
        if (!showShortcutDialog.value || moduleId.isNullOrBlank() || type == null) {
            hasExistingShortcut = false
            return@LaunchedEffect
        }
        val exists = withContext(Dispatchers.IO) {
            hasModuleShortcut(context, moduleId, type)
        }
        hasExistingShortcut = exists
    }

    suspend fun onModuleUpdate(
        module: ModuleViewModel.ModuleInfo,
        changelogUrl: String,
        downloadUrl: String,
        fileName: String
    ) {
        val request = okhttp3.Request.Builder()
            .url(changelogUrl)
            .build()

        val changelogResult = loadingDialog.withLoading {
            withContext(Dispatchers.IO) {
                runCatching {
                    ksuApp.okhttpClient.newCall(request).execute().body!!.string()
                }
            }
        }

        val showToast: suspend (String) -> Unit = { msg ->
            withContext(Dispatchers.Main) {
                Toast.makeText(
                    context,
                    msg,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        val changelog = changelogResult.getOrElse {
            showToast(fetchChangeLogFailed.format(it.message))
            return
        }

        val confirmResult = confirmDialog.awaitConfirm(
            changelogText,
            content = changelog,
            markdown = true,
            confirm = updateText,
        )

        if (confirmResult != ConfirmResult.Confirmed) {
            return
        }

        showToast(startDownloadingText.format(module.name))

        val downloading = downloadingText.format(module.name)
        withContext(Dispatchers.IO) {
            download(
                context,
                permissionRequestInterface,
                downloadUrl,
                fileName,
                onDownloaded = { uri ->
                    onUpdateModule(uri)
                },
                onDownloading = {
                    launch(Dispatchers.Main) {
                        Toast.makeText(context, downloading, Toast.LENGTH_SHORT).show()
                    }
                },
            )
        }
    }

    suspend fun onModuleUninstallClicked(module: ModuleViewModel.ModuleInfo) {
        val isUninstall = !module.remove
        if (isUninstall) {
            val formatter = if (module.metamodule) metaModuleUninstallConfirm else moduleUninstallConfirm
            val confirmResult = confirmDialog.awaitConfirm(
                moduleStr,
                content = formatter.format(module.name),
                confirm = uninstall,
                dismiss = cancel
            )
            if (confirmResult != ConfirmResult.Confirmed) {
                return
            }
        }

        val success = loadingDialog.withLoading {
            withContext(Dispatchers.IO) {
                if (isUninstall) {
                    Shortcut.deleteModuleActionShortcut(context, module.dirId)
                    Shortcut.deleteModuleWebUiShortcut(context, module.dirId)
                    uninstallModule(module.dirId)
                } else {
                    undoUninstallModule(module.dirId)
                }
            }
        }

        if (success) {
            viewModel.fetchModuleList()
            viewModel.markNeedRefresh()
        }
        if (!isUninstall) return
        val message = if (success) {
            successUninstall.format(module.name)
        } else {
            failedUninstall.format(module.name)
        }
        val actionLabel = if (success) {
            reboot
        } else {
            null
        }
        val result = snackBarHost.showSnackbar(
            message = message,
            actionLabel = actionLabel,
            duration = SnackbarDuration.Long
        )
        if (result == SnackbarResult.ActionPerformed) {
            reboot()
        }
    }

    fun onModuleAddShortcut(module: ModuleViewModel.ModuleInfo) {
        shortcutModuleId = module.dirId
        textFieldState.edit {
            replace(0, length, module.name)
        }
        shortcutIconUri = null
        defaultShortcutIconUri = null
        defaultActionShortcutIconUri = module.actionIconPath
            ?.takeIf { it.isNotBlank() }
            ?.let { "su:$it" }
        defaultWebUiShortcutIconUri = module.webUiIconPath
            ?.takeIf { it.isNotBlank() }
            ?.let { "su:$it" }
        if (module.hasActionScript && module.hasWebUi) {
            selectedShortcutType = null
            showShortcutTypeRow.value = true
            openShortcutDialogForType(ShortcutType.Action)
        } else if (module.hasActionScript) {
            openShortcutDialogForType(ShortcutType.Action)
        } else if (module.hasWebUi) {
            openShortcutDialogForType(ShortcutType.WebUI)
        }
    }

    PullToRefreshBox(
        state = pullRefreshState,
        onRefresh = {
            viewModel.fetchModuleList(true)
        },
        modifier = boxModifier
            .fillMaxSize()
            .blurSource(),
        indicator = {
            PullToRefreshDefaults.LoadingIndicator(
                modifier = Modifier
                    .padding(top = topPadding)
                    .align(Alignment.TopCenter),
                state = pullRefreshState,
                isRefreshing = viewModel.isRefreshing,
            )
        },
        isRefreshing = viewModel.isRefreshing
    ) {
        val metaModuleWarningText by produceState<String?>(
            initialValue = null,
            viewModel.hasModuleRequireMount,
            showMetamoduleWarning
        ) {
            value = withContext(Dispatchers.IO) {
                getMetaModuleWarningText(viewModel, context)
            }
        }

        LazyColumn(
            state = listState,
            modifier = modifier.padding(top = topPadding),
            contentPadding = remember {
                PaddingValues(
                    start = 16.dp,
                    top = 4.dp,
                    end = 16.dp,
                    bottom = 72.dp + 5.dp + 5.dp // FAB + bottom padding of FAB
                )
            },
        ) {
            if (metaModuleWarningText != null) {
                item(
                    key = "warning"
                ) {
                    MetaModuleWarningCard(metaModuleWarningText!!)
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            items(
                items = viewModel.moduleList,
                key = { "module-${it.dirId}" }
            ) { module ->
                ModuleItem(
                    viewModel = viewModel,
                    module = module,
                    updateUrl = module.moduleUpdate?.zipUrl.orEmpty(),
                    onUninstallClicked = {
                        viewModel.viewModelScope.launch {
                            withContext(Dispatchers.IO) {
                                onModuleUninstallClicked(module)
                            }
                        }
                    },
                    onCheckChanged = {
                        viewModel.viewModelScope.launch {
                            withContext(Dispatchers.IO) {
                                val success = withContext(Dispatchers.IO) {
                                    toggleModule(module.dirId, !module.enabled)
                                }
                                if (success) {
                                    viewModel.fetchModuleList()

                                    val result = snackBarHost.showSnackbar(
                                        message = rebootToApply,
                                        actionLabel = reboot,
                                        duration = SnackbarDuration.Long
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        reboot()
                                    }
                                } else {
                                    val message =
                                        if (module.enabled) failedDisable else failedEnable
                                    snackBarHost.showSnackbar(message.format(module.name))
                                }
                            }
                        }
                    },
                    onUpdate = {
                        viewModel.viewModelScope.launch {
                            withContext(Dispatchers.IO) {
                                onModuleUpdate(
                                    module,
                                    module.moduleUpdate!!.changelog,
                                    module.moduleUpdate.zipUrl,
                                    "${module.name}-${module.moduleUpdate.version}.zip"
                                )
                            }
                        }
                    },
                    onClick = {
                        onClickModule(it.dirId, it.name, it.hasWebUi)
                    },
                    onModuleAddShortcut = {
                        onModuleAddShortcut(it)
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                Spacer(modifier = Modifier.height(bottomPadding))
            }
        }
    }

    if (showShortcutDialog.value) {
        ModalBottomSheet(
            sheetState = rememberModalBottomSheetState(
                skipPartiallyExpanded = true
            ),
            onDismissRequest = {
                showShortcutDialog.value = false
                showShortcutTypeRow.value = false
            }
        ) {
            var error by remember { mutableStateOf("") }
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.module_shortcut_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                )
                if (showShortcutTypeRow.value) {
                    PrimaryTabRow(
                        selectedTabIndex = selectedShortcutType?.ordinal ?: 0,
                        containerColor = Color.Transparent,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Tab(
                            selected = selectedShortcutType == ShortcutType.Action,
                            onClick = {
                                selectedShortcutType = ShortcutType.Action
                                shortcutIconUri = defaultActionShortcutIconUri
                                defaultShortcutIconUri = defaultActionShortcutIconUri
                            },
                            unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            text = { Text("Action") }
                        )

                        Tab(
                            selected = selectedShortcutType == ShortcutType.WebUI,
                            onClick = {
                                selectedShortcutType = ShortcutType.WebUI
                                shortcutIconUri = defaultWebUiShortcutIconUri
                                defaultShortcutIconUri = defaultWebUiShortcutIconUri
                            },
                            unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            text = { Text("WebUI") }
                        )
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .padding(vertical = 16.dp)
                        .size(100.dp)
                        .clip(ContinuousRoundedRectangle(25.dp))
                ) {
                    val preview = shortcutPreviewIcon.value
                    if (preview != null) {
                        Image(
                            bitmap = preview,
                            modifier = Modifier.size(100.dp),
                            contentDescription = null,
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .background(Color.White)
                        )
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_foreground),
                            contentDescription = null,
                            contentScale = FixedScale(1.5f)
                        )
                    }
                }
                SegmentedColumn {
                    if (shortcutIconUri == defaultShortcutIconUri) {
                        item {
                            SettingsBaseWidget(
                                icon = Icons.TwoTone.Photo,
                                title = stringResource(id = R.string.module_shortcut_icon_pick),
                                onClick = {
                                    pickShortcutIconLauncher.launch("image/*")
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.TwoTone.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    } else {
                        item {
                            SettingsBaseWidget(
                                icon = Icons.TwoTone.Restore,
                                title = stringResource(id = R.string.restore),
                                onClick = {
                                    shortcutIconUri = defaultShortcutIconUri
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.TwoTone.Undo,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    item {
                        val shouldNotEmpty =
                            stringResource(R.string.module_shortcut_should_not_empty)
                        SettingsTextFieldWidget(
                            state = textFieldState,
                            title = stringResource(id = R.string.module_shortcut_name_label),
                            error = error,
                        )

                        LaunchedEffect(textFieldState.text) {
                            error = if (textFieldState.text.isBlank()) {
                                shouldNotEmpty
                            } else ""
                        }
                    }

                    if (hasExistingShortcut) {
                        item {
                            SettingsJumpPageWidget(
                                icon = Icons.TwoTone.Delete,
                                title = stringResource(id = R.string.module_shortcut_delete),
                                onClick = {
                                    val moduleId = shortcutModuleId
                                    val type = selectedShortcutType
                                    if (!moduleId.isNullOrBlank() && type != null) {
                                        deleteModuleShortcut(context, moduleId, type)
                                    }
                                    showShortcutDialog.value = false
                                },
                            )
                        }
                    }

                    item {
                        SettingsJumpPageWidget(
                            icon = Icons.TwoTone.Link,
                            title = stringResource(R.string.module_shortcut_copy_url),
                            onClick = {
                                val moduleId = shortcutModuleId ?: return@SettingsJumpPageWidget
                                val uri = when (selectedShortcutType) {
                                    ShortcutType.Action ->
                                        DeepLinkResolver.buildActionUri(context, moduleId)
                                    ShortcutType.WebUI ->
                                        DeepLinkResolver.buildWebUiUri(context, moduleId)
                                    null -> return@SettingsJumpPageWidget
                                }
                                val clipboard =
                                    context.getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(
                                    ClipData.newPlainText("SovaSU module URL", uri.toString())
                                )
                                Toast.makeText(
                                    context,
                                    R.string.module_shortcut_url_copied,
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { showShortcutDialog.value = false },
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 16.dp)
                    ) {
                        Text(
                            text = stringResource(id = android.R.string.cancel),
                        )
                    }

                    Button(
                        onClick = {
                            val moduleId = shortcutModuleId
                            val type = selectedShortcutType
                            if (!moduleId.isNullOrBlank() && textFieldState.text.isNotBlank() && type != null) {
                                createModuleShortcut(
                                    context = context,
                                    moduleId = moduleId,
                                    name = textFieldState.text.toString(),
                                    iconUri = shortcutIconUri,
                                    type = type
                                )
                            }
                            showShortcutDialog.value = false
                        },
                        enabled = error.isBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 16.dp)
                    ) {
                        Text(
                            text = if (hasExistingShortcut) {
                                stringResource(id = R.string.module_update)
                            } else {
                                stringResource(id = android.R.string.ok)
                            },
                        )
                    }
                }
            }
        }
    }
}

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun ModuleItem(
    viewModel: ModuleViewModel,
    module: ModuleViewModel.ModuleInfo,
    updateUrl: String,
    onUninstallClicked: (ModuleViewModel.ModuleInfo) -> Unit,
    onCheckChanged: (Boolean) -> Unit,
    onUpdate: (ModuleViewModel.ModuleInfo) -> Unit,
    onClick: (ModuleViewModel.ModuleInfo) -> Unit,
    onModuleAddShortcut: (ModuleViewModel.ModuleInfo) -> Unit,
) {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("settings", MODE_PRIVATE)
    val isHideTagRow = prefs.getBoolean("is_hide_tag_row", false)
    // 获取显示更多模块信息的设置
    val showMoreModuleInfo = prefs.getBoolean("show_more_module_info", false)
    // 获取是否显示模块横幅背景的设置
    val useBanner = prefs.getBoolean("use_banner", true)

    // 剪贴板管理器和触觉反馈
    val clipboardManager = context.getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
    val hapticFeedback = LocalHapticFeedback.current

    val isBakaSu = anhiutangerinee.kittisu.ui.theme.ThemeConfig.isBakaSuTheme
    val hasCustomBg = CardConfig.isCustomBackgroundEnabled || CardConfig.isFullScreenBackgroundEnabled
    Surface(
        color = anhiutangerinee.kittisu.ui.theme.m3CardContainerColor().copy(CardConfig.cardAlpha),
        shape = if (isBakaSu) RoundedCornerShape(16.dp) else MaterialTheme.shapes.large,
        border = if (!isBakaSu && hasCustomBg) androidx.compose.foundation.BorderStroke(
            width = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        ) else null
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (useBanner && !module.banner.isNullOrBlank()) {
                val banner = module.banner
                val alpha = 0.18f
                Box(
                    modifier = Modifier.matchParentSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (banner.startsWith("http", ignoreCase = true)) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(banner)
                                .crossfade(true)
                                .build(),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(),
                            contentScale = ContentScale.Crop,
                            alpha = alpha
                        )
                    } else {
                        val bannerData by produceState<ByteArray?>(key1 = banner, initialValue = null) {
                            value = withContext(Dispatchers.IO) {
                                runCatching {
                                    SuFile(banner).newInputStream().use { it.readBytes() }
                                }.getOrNull()
                            }
                        }

                        bannerData?.let { bytes ->
                            val bitmap = remember(bytes) {
                                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                            }
                            bitmap?.let {
                                Image(
                                    bitmap = it,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(),
                                    contentScale = ContentScale.Crop,
                                    alpha = alpha
                                )
                            }
                        }
                    }
                }
            }

            val textDecoration = if (!module.remove) null else TextDecoration.LineThrough
            val interactionSource = remember { MutableInteractionSource() }
    
            LaunchedEffect(module.dirId) {
                viewModel.loadSize(module.dirId)
            }
    
            val sizes by viewModel.moduleSize.collectAsStateWithLifecycle()
    
            val sizeStr = sizes[module.dirId]
    
            Column(
                modifier = Modifier
                    .run {
                        if (module.hasActionScript || module.hasWebUi) {
                            combinedClickable(
                                onLongClick = {
                                    onModuleAddShortcut(module)
                                },
                                onClick = {
                                    if (module.hasWebUi) {
                                        onClick(module)
                                    }
                                }
                            )
                        } else {
                            this
                        }
                    }
                    .then(
                        if (isBakaSu) {
                            Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp)
                        } else {
                            Modifier.padding(22.dp, 18.dp, 22.dp, 12.dp)
                        }
                    )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val moduleVersion = stringResource(id = R.string.module_version)
                    val moduleAuthor = stringResource(id = R.string.module_author)
    
                    Column(
                        modifier = Modifier.fillMaxWidth(0.8f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = module.name,
                                fontSize = MaterialTheme.typography.titleMedium.fontSize,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = MaterialTheme.typography.bodySmall.lineHeight,
                                fontFamily = MaterialTheme.typography.titleMedium.fontFamily,
                                textDecoration = textDecoration,
                                modifier = Modifier.weight(1f, false)
                            )
                        }
    
                        Text(
                            text = "$moduleVersion: ${module.version}",
                            fontSize = MaterialTheme.typography.bodySmall.fontSize,
                            lineHeight = MaterialTheme.typography.bodySmall.lineHeight,
                            fontFamily = MaterialTheme.typography.bodySmall.fontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textDecoration = textDecoration,
                        )
    
                        Text(
                            text = "$moduleAuthor: ${module.author}",
                            fontSize = MaterialTheme.typography.bodySmall.fontSize,
                            lineHeight = MaterialTheme.typography.bodySmall.lineHeight,
                            fontFamily = MaterialTheme.typography.bodySmall.fontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textDecoration = textDecoration,
                        )
    
                        // 显示更多模块信息时添加updateJson
                        if (showMoreModuleInfo && module.updateJson.isNotEmpty()) {
                            val updateJsonLabel = stringResource(R.string.module_update_json)
                            Text(
                                text = "$updateJsonLabel: ${module.updateJson}",
                                fontSize = MaterialTheme.typography.bodySmall.fontSize,
                                lineHeight = MaterialTheme.typography.bodySmall.lineHeight,
                                fontFamily = MaterialTheme.typography.bodySmall.fontFamily,
                                textDecoration = textDecoration,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 5,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .combinedClickable(
                                        onClick = { },
                                        onLongClick = {
                                            val clipData = ClipData.newPlainText(
                                                "Update JSON URL",
                                                module.updateJson
                                            )
                                            clipboardManager.setPrimaryClip(clipData)
                                            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
    
                                            Toast.makeText(
                                                context,
                                                context.getString(R.string.module_update_json_copied),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    ),
                            )
                        }
                    }
    
                    Spacer(modifier = Modifier.weight(1f))
    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        Switch(
                            enabled = !module.update,
                            checked = module.enabled,
                            onCheckedChange = onCheckChanged,
                            interactionSource = if (!module.hasWebUi) interactionSource else null,
                            thumbContent = {
                                if (module.enabled) {
                                    Icon(
                                        imageVector = Icons.TwoTone.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(SwitchDefaults.IconSize),
                                    )
                                } else
                                {
                                    Icon(
                                        imageVector = Icons.TwoTone.Close,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        modifier = Modifier.size(SwitchDefaults.IconSize),
                                    )
                                }
                            }
                        )
                    }
                }
    
                Spacer(modifier = Modifier.height(12.dp))
    
                Text(
                    text = module.description,
                    style = if (isBakaSu) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
                    color = if (isBakaSu) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 4,
                    textDecoration = textDecoration,
                )
    
                if (!isHideTagRow) {
                    Spacer(modifier = Modifier.height(12.dp))
                    // 文件夹名称和大小标签
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        LabelText(
                            label = module.dirId,
                            containerColor = MaterialTheme.colorScheme.primary,
                        )
                        if (module.metamodule) {
                            LabelText(
                                label = "META",
                                containerColor = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                        LabelText(
                            label = sizeStr ?: "0 KB",
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        )
                    }
                }
    
                Spacer(modifier = Modifier.height(16.dp))
    
                HorizontalDivider(thickness = Dp.Hairline)

                if (!isBakaSu) {
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (isBakaSu) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (module.hasActionScript) {
                            Surface(
                                modifier = Modifier
                                    .padding(vertical = 5.dp)
                                    .defaultMinSize(minWidth = 52.dp, minHeight = 32.dp)
                                    .clip(ButtonDefaults.filledTonalShape)
                                    .combinedClickable(
                                        enabled = !module.remove && module.enabled,
                                        onClick = {
                                            navigator.push(Route.ExecuteModuleAction(module.dirId))
                                            viewModel.markNeedRefresh()
                                        },
                                        onLongClick = { onModuleAddShortcut(module) }
                                    ),
                                color = if (!module.remove && module.enabled) {
                                    ButtonDefaults.filledTonalButtonColors().containerColor
                                } else {
                                    ButtonDefaults.filledTonalButtonColors().disabledContainerColor
                                },
                                contentColor = if (!module.remove && module.enabled) {
                                    ButtonDefaults.filledTonalButtonColors().contentColor
                                } else {
                                    ButtonDefaults.filledTonalButtonColors().disabledContentColor
                                }
                            ) {
                                Icon(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .padding(12.dp, 7.dp, 12.dp, 7.dp),
                                    imageVector = Icons.TwoTone.PlayArrow,
                                    contentDescription = stringResource(R.string.action)
                                )
                            }
                        }

                        if (module.hasWebUi) {
                            Surface(
                                modifier = Modifier
                                    .padding(vertical = 5.dp)
                                    .defaultMinSize(minWidth = 52.dp, minHeight = 32.dp)
                                    .clip(ButtonDefaults.filledTonalShape)
                                    .combinedClickable(
                                        enabled = !module.remove && module.enabled,
                                        onClick = { onClick(module) },
                                        onLongClick = { onModuleAddShortcut(module) }
                                    ),
                                color = if (!module.remove && module.enabled) {
                                    ButtonDefaults.filledTonalButtonColors().containerColor
                                } else {
                                    ButtonDefaults.filledTonalButtonColors().disabledContainerColor
                                },
                                contentColor = if (!module.remove && module.enabled) {
                                    ButtonDefaults.filledTonalButtonColors().contentColor
                                } else {
                                    ButtonDefaults.filledTonalButtonColors().disabledContentColor
                                }
                            ) {
                                Icon(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .padding(12.dp, 7.dp, 12.dp, 7.dp),
                                    imageVector = Icons.AutoMirrored.TwoTone.Wysiwyg,
                                    contentDescription = stringResource(R.string.open)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f, true))

                        if (updateUrl.isNotEmpty()) {
                            Surface(
                                modifier = Modifier
                                    .padding(vertical = 5.dp)
                                    .defaultMinSize(minWidth = 52.dp, minHeight = 32.dp)
                                    .clip(ButtonDefaults.filledTonalShape)
                                    .clickable(enabled = !module.remove) { onUpdate(module) },
                                color = if (!module.remove) {
                                    ButtonDefaults.filledTonalButtonColors().containerColor
                                } else {
                                    ButtonDefaults.filledTonalButtonColors().disabledContainerColor
                                },
                                contentColor = if (!module.remove) {
                                    ButtonDefaults.filledTonalButtonColors().contentColor
                                } else {
                                    ButtonDefaults.filledTonalButtonColors().disabledContentColor
                                }
                            ) {
                                Icon(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .padding(12.dp, 7.dp, 12.dp, 7.dp),
                                    imageVector = Icons.TwoTone.Download,
                                    contentDescription = stringResource(R.string.module_update)
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .padding(vertical = 5.dp)
                                .defaultMinSize(minWidth = 52.dp, minHeight = 32.dp)
                                .clip(ButtonDefaults.filledTonalShape)
                                .clickable { onUninstallClicked(module) },
                            color = if (!module.remove) {
                                ButtonDefaults.filledTonalButtonColors().containerColor
                            } else {
                                ButtonDefaults.filledTonalButtonColors().disabledContainerColor
                            },
                            contentColor = if (!module.remove) {
                                ButtonDefaults.filledTonalButtonColors().contentColor
                            } else {
                                ButtonDefaults.filledTonalButtonColors().disabledContentColor
                            }
                        ) {
                            if (!module.remove) {
                                Icon(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .padding(12.dp, 7.dp, 12.dp, 7.dp),
                                    imageVector = Icons.TwoTone.Delete,
                                    contentDescription = stringResource(R.string.uninstall),
                                )
                            } else {
                                Icon(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .rotate(180f)
                                        .padding(12.dp, 7.dp, 12.dp, 7.dp),
                                    imageVector = Icons.TwoTone.Refresh,
                                    contentDescription = stringResource(R.string.restore)
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (module.hasActionScript) {
                            FilledTonalButton(
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 40.dp),
                                enabled = !module.remove && module.enabled,
                                onClick = {
                                    navigator.push(Route.ExecuteModuleAction(module.dirId))
                                    viewModel.markNeedRefresh()
                                },
                                contentPadding = ButtonDefaults.TextButtonContentPadding,
                            ) {
                                Icon(
                                    modifier = Modifier.size(20.dp),
                                    imageVector = Icons.TwoTone.PlayArrow,
                                    contentDescription = stringResource(R.string.action)
                                )
                            }
                        }

                        if (module.hasWebUi) {
                            FilledTonalButton(
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 40.dp),
                                enabled = !module.remove && module.enabled,
                                onClick = { onClick(module) },
                                interactionSource = interactionSource,
                                contentPadding = ButtonDefaults.TextButtonContentPadding,
                            ) {
                                Icon(
                                    modifier = Modifier.size(20.dp),
                                    imageVector = Icons.AutoMirrored.TwoTone.Wysiwyg,
                                    contentDescription = stringResource(R.string.open)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f, true))

                        if (updateUrl.isNotEmpty()) {
                            Button(
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 40.dp),
                                enabled = !module.remove,
                                onClick = { onUpdate(module) },
                                shape = ButtonDefaults.textShape,
                                contentPadding = ButtonDefaults.TextButtonContentPadding,
                            ) {
                                Icon(
                                    modifier = Modifier.size(20.dp),
                                    imageVector = Icons.TwoTone.Download,
                                    contentDescription = stringResource(R.string.module_update)
                                )
                            }
                        }

                        FilledTonalButton(
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 40.dp),
                            onClick = { onUninstallClicked(module) },
                            colors = ButtonDefaults.filledTonalButtonColors(),
                            contentPadding = ButtonDefaults.TextButtonContentPadding,
                        ) {
                            if (!module.remove) {
                                Icon(
                                    modifier = Modifier.size(20.dp),
                                    imageVector = Icons.TwoTone.Delete,
                                    contentDescription = stringResource(R.string.uninstall),
                                )
                            } else {
                                Icon(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .rotate(180f),
                                    imageVector = Icons.TwoTone.Refresh,
                                    contentDescription = stringResource(R.string.restore)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun ModuleItemPreview() {
    val module = ModuleViewModel.ModuleInfo(
        id = "id",
        name = "name",
        version = "version",
        versionCode = 1,
        author = "author",
        description = "I am a test module and i do nothing but show a very long description",
        enabled = true,
        update = true,
        remove = false,
        updateJson = "",
        hasWebUi = true,
        hasActionScript = true,
        metamodule = true,
        actionIconPath = null,
        webUiIconPath = null,
        banner = null,
        dirId = "dirId",
        moduleUpdate = null
    )
    ModuleItem(
        viewModel<ModuleViewModel>(),
        module,
        "",
        {},
        {},
        {},
        {},
        {})
}
