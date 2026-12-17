package zako.zako.zako.zakoui.screen.moreSettings

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.Android
import androidx.compose.material.icons.twotone.BlurOn
import androidx.compose.material.icons.twotone.Brush
import androidx.compose.material.icons.twotone.Check
import androidx.compose.material.icons.twotone.ColorLens
import androidx.compose.material.icons.twotone.Contrast
import androidx.compose.material.icons.twotone.DarkMode
import androidx.compose.material.icons.twotone.DesignServices
import androidx.compose.material.icons.twotone.Draw
import androidx.compose.material.icons.twotone.FormatColorFill
import androidx.compose.material.icons.twotone.FormatSize
import androidx.compose.material.icons.twotone.Info
import androidx.compose.material.icons.twotone.LightMode
import androidx.compose.material.icons.twotone.Opacity
import androidx.compose.material.icons.twotone.Palette
import androidx.compose.material.icons.twotone.Translate
import androidx.compose.material.icons.twotone.VisibilityOff
import androidx.compose.material.icons.twotone.Wallpaper
import androidx.compose.material.icons.twotone.Animation
import androidx.compose.material.icons.twotone.DashboardCustomize
import androidx.compose.material.icons.twotone.SwapHoriz
import androidx.compose.material.icons.twotone.Style
import androidx.compose.material.icons.twotone.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.core.content.edit
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import anhiutangerinee.kittisu.R
import anhiutangerinee.kittisu.ui.MainActivity
import anhiutangerinee.kittisu.ui.component.ConfirmResult
import anhiutangerinee.kittisu.ui.component.rememberConfirmDialog
import anhiutangerinee.kittisu.ui.component.rememberCustomDialog
import anhiutangerinee.kittisu.ui.component.settings.AppBackButton
import anhiutangerinee.kittisu.ui.component.settings.SegmentedColumn
import anhiutangerinee.kittisu.ui.component.settings.SegmentedColumnScope
import anhiutangerinee.kittisu.ui.component.settings.SettingsBaseWidget
import anhiutangerinee.kittisu.ui.component.settings.SettingsDropdownWidget
import anhiutangerinee.kittisu.ui.component.settings.SettingsJumpPageWidget
import anhiutangerinee.kittisu.ui.component.settings.SettingsSwitchWidget
import anhiutangerinee.kittisu.ui.navigation.LocalNavigator
import anhiutangerinee.kittisu.ui.navigation.Route
import anhiutangerinee.kittisu.ui.theme.AppUiTheme
import anhiutangerinee.kittisu.ui.theme.BackgroundManager
import anhiutangerinee.kittisu.ui.theme.CardConfig
import anhiutangerinee.kittisu.ui.theme.ThemeColors
import anhiutangerinee.kittisu.ui.theme.ThemeConfig
import anhiutangerinee.kittisu.ui.theme.ThemeManager
import anhiutangerinee.kittisu.ui.theme.blurEffect
import anhiutangerinee.kittisu.ui.theme.blurSource
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import zako.zako.zako.zakoui.screen.moreSettings.component.ColorCircle
import zako.zako.zako.zakoui.screen.moreSettings.component.ImageCropDialog
import zako.zako.zako.zakoui.screen.moreSettings.component.LanguageSelectionDialog
import zako.zako.zako.zakoui.screen.moreSettings.component.MoreSettingsDialogs
import zako.zako.zako.zakoui.screen.moreSettings.state.MoreSettingsState
import zako.zako.zako.zakoui.screen.moreSettings.util.LocaleHelper
import java.io.File
import kotlin.math.roundToInt

private fun PaletteStyle.displayName(): String = when (this) {
    PaletteStyle.TonalSpot -> "Tonal Spot"
    PaletteStyle.Neutral -> "Neutral"
    PaletteStyle.Vibrant -> "Vibrant"
    PaletteStyle.Expressive -> "Expressive"
    PaletteStyle.Rainbow -> "Rainbow"
    PaletteStyle.FruitSalad -> "Fruit Salad"
    PaletteStyle.Monochrome -> "Monochrome"
    PaletteStyle.Fidelity -> "Fidelity"
    PaletteStyle.Content -> "Content"
}

private fun ColorSpec.SpecVersion.displayName(): String = when (this) {
    ColorSpec.SpecVersion.SPEC_2021 -> "Spec 2021"
    ColorSpec.SpecVersion.SPEC_2025 -> "Spec 2025"
}

// TODO Rename this screen to ThemeSettingsScreen, and drop SELinux config, rewrite dynamic manager
@SuppressLint(
    "LocalContextConfigurationRead", "LocalContextResourcesRead", "ObsoleteSdkInt",
    "RestrictedApi"
)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MoreSettingsScreen() {
    // 顶部滚动行为
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(topAppBarState)
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("settings", Context.MODE_PRIVATE) }
    val systemIsDark = isSystemInDarkTheme()

    // 创建设置状态管理器
    val settingsState = remember { MoreSettingsState(context, prefs, systemIsDark) }
    val activity = LocalActivity.current as MainActivity
    val settingsHandlers = remember { MoreSettingsHandlers(activity, prefs, settingsState) }

    // Pending URI for interactive in-app cropping (Working card 16:9)
    var pendingWorkingCropUri by remember { mutableStateOf<Uri?>(null) }

    val pickImageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        pendingWorkingCropUri = uri
    }

    pendingWorkingCropUri?.let { cropUri ->
        ImageCropDialog(
            imageUri = cropUri,
            aspectRatio = 16f / 9f,
            title = stringResource(id = R.string.settings_custom_background),
            onDismiss = { pendingWorkingCropUri = null },
            onConfirm = { transformation ->
                pendingWorkingCropUri = null
                settingsHandlers.handleCustomBackground(cropUri, transformation)
            }
        )
    }

    // 初始化设置
    LaunchedEffect(Unit) {
        settingsHandlers.initializeSettings()
    }

    // 各种设置对话框
    MoreSettingsDialogs(
        state = settingsState,
        handlers = settingsHandlers
    )

    val navigator = LocalNavigator.current

    LaunchedEffect(Unit) {
        scrollBehavior.state.heightOffset = scrollBehavior.state.heightOffsetLimit
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
    Scaffold(
        modifier = Modifier
            .widthIn(max = 920.dp)
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeFlexibleTopAppBar(
                modifier = Modifier
                    .blurEffect(),
                title = {
                    Text(
                        text = stringResource(R.string.more_settings)
                    )
                },
                navigationIcon = {
                    AppBackButton(
                        onClick = {
                            navigator.pop()
                        }
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor =
                        if (ThemeConfig.isEnableBlur || ThemeConfig.isFullScreenBackgroundEnabled)
                            Color.Transparent
                        else
                            MaterialTheme.colorScheme.surfaceContainer,
                    scrolledContainerColor =
                        if (ThemeConfig.isEnableBlur || ThemeConfig.isFullScreenBackgroundEnabled)
                            Color.Transparent
                        else
                            MaterialTheme.colorScheme.surfaceContainer,
                ),
                windowInsets = TopAppBarDefaults.windowInsets.add(WindowInsets(left = 12.dp)),
                scrollBehavior = scrollBehavior
            )
        },
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding())
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .blurSource()
        ) {
            item {
                // 外观设置
                AppearanceSettings(
                    state = settingsState,
                    handlers = settingsHandlers,
                    pickImageLauncher = pickImageLauncher,
                    coroutineScope = coroutineScope
                )
            }

            item {
                // Predictive Back Settings
                val transition = LocalNavAnimatedContentScope.current.transition
                val uiState by activity.settingsStateFlow.collectAsStateWithLifecycle()

                val predictiveBackAnimationDialog = rememberCustomDialog { dismiss ->
                    PredictiveBackAnimationDialog(
                        currentAnimation = uiState.predictiveBackAnimation,
                        onDismiss = dismiss,
                        onSelect = { animation ->
                            // Hey Google
                            // Why you keep playing the animation even we are already play completed?

                            // This is very dirty, We are using RestrictedApi, but we don't have other choice
                            transition.setPlaytimeAfterInitialAndTargetStateEstablished(
                                transition.targetState,
                                transition.targetState,
                                transition.playTimeNanos
                            )

                            activity.settingsStateFlow.value =
                                activity.settingsStateFlow.value.copy(
                                    predictiveBackAnimation = animation
                                )

                            prefs.edit(commit = true) {
                                putString("predictive_back_animation", animation.value)
                            }

                            dismiss()
                        }
                    )
                }

                val predictiveBackExitDirectionDialog = rememberCustomDialog { dismiss ->
                    PredictiveBackExitDirectionDialog(
                        currentDirection = uiState.predictiveBackExitDirection,
                        onDismiss = dismiss,
                        onSelect = { direction ->
                            activity.settingsStateFlow.value =
                                activity.settingsStateFlow.value.copy(
                                    predictiveBackExitDirection = direction
                                )

                            prefs.edit(commit = true) {
                                putString("predictive_back_exit_direction", direction.value)
                            }

                            dismiss()
                        }
                    )
                }

                SegmentedColumn(
                    title = stringResource(R.string.predictive_back_settings)
                ) {
                    item { PredictiveBackAnimationWidget(uiState) { predictiveBackAnimationDialog.show() } }
                    item(
                        visible = uiState.predictiveBackAnimation == MainActivity.PredictiveBackAnimation.Scale ||
                                uiState.predictiveBackAnimation == MainActivity.PredictiveBackAnimation.AOSP
                    ) {
                        PredictiveBackAnimationDirectionWidget(uiState) { predictiveBackExitDirectionDialog.show() }
                    }
                }
            }

            item {
                // 自定义设置
                CustomizationSettings(
                    state = settingsState,
                    handlers = settingsHandlers
                )
            }

            item {
                // 系统导航栏padding计算
                Spacer(modifier = Modifier.height(paddingValues.calculateBottomPadding()))
            }
        }
    }
    }
}

@Composable
fun PredictiveBackAnimationWidget(
    uiState: MainActivity.SettingsState,
    onClick: () -> Unit
) {
    SettingsBaseWidget(
        icon = Icons.TwoTone.Animation,
        title = stringResource(R.string.predictive_back_animation),
        description = when (uiState.predictiveBackAnimation) {
            MainActivity.PredictiveBackAnimation.None -> stringResource(R.string.predictive_back_animation_none)
            MainActivity.PredictiveBackAnimation.AOSP -> stringResource(R.string.predictive_back_animation_aosp)
            MainActivity.PredictiveBackAnimation.MIUIX -> stringResource(R.string.predictive_back_animation_miuix)
            MainActivity.PredictiveBackAnimation.Scale -> stringResource(R.string.predictive_back_animation_scale)
            MainActivity.PredictiveBackAnimation.KernelSUClassic -> stringResource(R.string.predictive_back_animation_ksu_classic)
        },
        onClick = {
            onClick()
        }
    ) {}
}

@Composable
fun PredictiveBackAnimationDirectionWidget(
    uiState: MainActivity.SettingsState,
    onClick: () -> Unit
) {
    SettingsBaseWidget(
        icon = Icons.TwoTone.SwapHoriz,
        title = stringResource(R.string.predictive_back_exit_direction),
        description = when (uiState.predictiveBackExitDirection) {
            MainActivity.PredictiveBackExitDirection.FOLLOW_GESTURE -> stringResource(R.string.predictive_back_exit_direction_follow_gesture)
            MainActivity.PredictiveBackExitDirection.ALWAYS_RIGHT -> stringResource(R.string.predictive_back_exit_direction_always_right)
            MainActivity.PredictiveBackExitDirection.ALWAYS_LEFT -> stringResource(R.string.predictive_back_exit_direction_always_left)
        },
        onClick = {
            onClick()
        }
    ) {}
}

@Composable
fun PredictiveBackAnimationDialog(
    currentAnimation: MainActivity.PredictiveBackAnimation,
    onDismiss: () -> Unit,
    onSelect: (MainActivity.PredictiveBackAnimation) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.predictive_back_animation_desc)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                MainActivity.PredictiveBackAnimation.entries.forEach { animation ->
                    val animationText = when (animation) {
                        MainActivity.PredictiveBackAnimation.None -> stringResource(R.string.predictive_back_animation_none)
                        MainActivity.PredictiveBackAnimation.AOSP -> stringResource(R.string.predictive_back_animation_aosp)
                        MainActivity.PredictiveBackAnimation.MIUIX -> stringResource(R.string.predictive_back_animation_miuix)
                        MainActivity.PredictiveBackAnimation.Scale -> stringResource(R.string.predictive_back_animation_scale)
                        MainActivity.PredictiveBackAnimation.KernelSUClassic -> stringResource(R.string.predictive_back_animation_ksu_classic)
                    }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(animation) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (animation == currentAnimation),
                            onClick = { onSelect(animation) }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(animationText)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close))
            }
        }
    )
}

@Composable
fun PredictiveBackExitDirectionDialog(
    currentDirection: MainActivity.PredictiveBackExitDirection,
    onDismiss: () -> Unit,
    onSelect: (MainActivity.PredictiveBackExitDirection) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.predictive_back_exit_direction_desc)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                MainActivity.PredictiveBackExitDirection.entries.forEach { direction ->
                    val directionText = when (direction) {
                        MainActivity.PredictiveBackExitDirection.FOLLOW_GESTURE -> stringResource(R.string.predictive_back_exit_direction_follow_gesture)
                        MainActivity.PredictiveBackExitDirection.ALWAYS_RIGHT -> stringResource(R.string.predictive_back_exit_direction_always_right)
                        MainActivity.PredictiveBackExitDirection.ALWAYS_LEFT -> stringResource(R.string.predictive_back_exit_direction_always_left)
                    }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(direction) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (direction == currentDirection),
                            onClick = { onSelect(direction) }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(directionText)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close))
            }
        }
    )
}

@Composable
private fun AppearanceSettings(
    state: MoreSettingsState,
    handlers: MoreSettingsHandlers,
    pickImageLauncher: ManagedActivityResultLauncher<String, Uri?>,
    coroutineScope: CoroutineScope
) {
    val navigator = LocalNavigator.current
    SegmentedColumn(title = stringResource(R.string.appearance_settings)) {
        item {
            SettingsJumpPageWidget(
                icon = Icons.TwoTone.Palette,
                title = stringResource(R.string.theme_studio_title),
                description = stringResource(R.string.theme_studio_summary),
                onClick = { navigator.push(Route.Themes) }
            )
        }

        item {
            UiThemeSelectorCard()
        }

        item {
            // 语言设置
            LanguageSetting(state = state)
        }

        item {
            // 主题模式
            SettingsDropdownWidget(
                icon = Icons.TwoTone.DarkMode,
                title = stringResource(R.string.theme_mode),
                items = state.themeOptions,
                selectedIndex = state.themeMode,
                onSelectedIndexChange = { index ->
                    handlers.handleThemeModeChange(index)
                }
            )
        }

        item {
            SettingsSwitchWidget(
                icon = Icons.TwoTone.ColorLens,
                title = stringResource(R.string.dynamic_color_title),
                description = stringResource(R.string.dynamic_color_summary),
                checked = state.useDynamicColor,
                onCheckedChange = handlers::handleDynamicColorChange
            )
        }

        item(
            visible = !state.useDynamicColor
        ) {
            ThemeColorSelection(state = state)
        }

        item {
            SettingsDropdownWidget(
                icon = Icons.TwoTone.Style,
                title = stringResource(R.string.dynamic_palette_style),
                items = PaletteStyle.entries.map { it.displayName() },
                selectedIndex = PaletteStyle.entries.indexOf(state.dynamicPaletteStyle),
                onSelectedIndexChange = { index ->
                    handlers.handleDynamicPaletteStyleChange(
                        PaletteStyle.entries.getOrElse(index) { PaletteStyle.TonalSpot }
                    )
                }
            )
        }

        item {
            SettingsDropdownWidget(
                icon = Icons.TwoTone.DesignServices,
                title = stringResource(R.string.dynamic_color_spec),
                items = ColorSpec.SpecVersion.entries.map { it.displayName() },
                selectedIndex = ColorSpec.SpecVersion.entries.indexOf(state.dynamicColorSpec),
                onSelectedIndexChange = { index ->
                    handlers.handleDynamicColorSpecChange(
                        ColorSpec.SpecVersion.entries.getOrElse(index) {
                            ColorSpec.SpecVersion.SPEC_2021
                        }
                    )
                }
            )
        }

        item {
            SettingsBaseWidget(
                icon = Icons.TwoTone.FormatSize,
                title = stringResource(R.string.app_dpi_title),
                description = stringResource(R.string.app_dpi_summary),
                onClick = {},
            ) {
                Text(
                    text = handlers.getDpiFriendlyName(state.tempDpi),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        item(
            topPadding = 1.dp,
        ) { shape ->
            Surface(
                color = anhiutangerinee.kittisu.ui.theme.m3CardContainerColor().copy(
                    alpha = CardConfig.cardAlpha
                ),
                shape = shape
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    DpiSliderControls(
                        state = state,
                        handlers = handlers,
                        coroutineScope = coroutineScope
                    )
                }
            }
        }

        expandableItem(
            expanded = state.isCustomBackgroundEnabled,
            topContent = {
                CustomBackgroundSettings(
                    state = state,
                    handlers = handlers,
                    pickImageLauncher = pickImageLauncher,
                )
            },
            bottomContent = {
                item(topPadding = 1.dp) {
                    WorkingCardDimSlider(state, handlers, coroutineScope)
                }
            }
        )

        item(topPadding = 1.dp) {
            val context = LocalContext.current
            SettingsSwitchWidget(
                icon = Icons.TwoTone.Contrast,
                title = stringResource(id = R.string.settings_custom_enable_high_contrast),
                description = stringResource(id = R.string.settings_custom_enable_high_contrast_summary),
                checked = ThemeConfig.isHighContrastMode,
                onCheckedChange = { isChecked ->
                    BackgroundManager.saveEnableHighContrastMode(context, isChecked)
                }
            )
        }

        expandableItem(
            expanded = ThemeConfig.isFullScreenBackgroundEnabled,
            topContent = {
                FullScreenBackgroundSettings(
                    state = state,
                    handlers = handlers,
                )
            },
            bottomContent = {
                fullScreenBackgroundAdjustmentControls(state, handlers, coroutineScope)
            }
        )

        // TODO Add HazeConfig and unify hazeState management
    }
}

@Composable
private fun CustomizationSettings(
    state: MoreSettingsState,
    handlers: MoreSettingsHandlers
) {
    val context = LocalContext.current
    SegmentedColumn(title = stringResource(R.string.custom_settings)) {
        item {
            // 图标切换
            SettingsSwitchWidget(
                icon = Icons.TwoTone.Android,
                title = stringResource(R.string.icon_switch_title),
                description = stringResource(R.string.icon_switch_summary),
                checked = state.useAltIcon,
                onCheckedChange = handlers::handleIconChange
            )
        }

        item {
            SettingsSwitchWidget(
                icon = Icons.TwoTone.DashboardCustomize,
                title = stringResource(R.string.settings_classic_home_ui),
                description = stringResource(R.string.settings_classic_home_ui_summary),
                checked = ThemeConfig.isClassicHomeUi,
                onCheckedChange = { enabled ->
                    BackgroundManager.saveClassicHomeUi(context, enabled)
                }
            )
        }

        item {
            SettingsSwitchWidget(
                icon = Icons.TwoTone.Tune,
                title = stringResource(R.string.settings_switch_icon),
                description = stringResource(R.string.settings_switch_icon_summary),
                checked = ThemeConfig.showSwitchIcon,
                onCheckedChange = { enabled ->
                    BackgroundManager.saveShowSwitchIcon(context, enabled)
                }
            )
        }

        item {
            // 显示更多模块信息
            SettingsSwitchWidget(
                icon = Icons.TwoTone.Info,
                title = stringResource(R.string.show_more_module_info),
                description = stringResource(R.string.show_more_module_info_summary),
                checked = state.showMoreModuleInfo,
                onCheckedChange = handlers::handleShowMoreModuleInfoChange
            )
        }

        item {
            // 模块横幅背景开关
            SettingsSwitchWidget(
                icon = Icons.TwoTone.Wallpaper,
                title = stringResource(R.string.use_module_banner),
                description = stringResource(R.string.use_module_banner_summary),
                checked = state.useBanner,
                onCheckedChange = handlers::handleUseBannerChange
            )
        }

        item {
            // 简洁模式开关
            SettingsSwitchWidget(
                icon = Icons.TwoTone.Brush,
                title = stringResource(R.string.simple_mode),
                description = stringResource(R.string.simple_mode_summary),
                checked = state.isSimpleMode,
                onCheckedChange = handlers::handleSimpleModeChange
            )
        }

        hideOptionsSettings(state = state, handlers = handlers)
    }
}

private fun SegmentedColumnScope.hideOptionsSettings(
    state: MoreSettingsState,
    handlers: MoreSettingsHandlers
) {
    item {
        // 隐藏内核版本号
        SettingsSwitchWidget(
            icon = Icons.TwoTone.VisibilityOff,
            title = stringResource(R.string.hide_kernel_kernelsu_version),
            description = stringResource(R.string.hide_kernel_kernelsu_version_summary),
            checked = state.isHideVersion,
            onCheckedChange = handlers::handleHideVersionChange
        )
    }

    item {
        // 隐藏模块数量等信息
        SettingsSwitchWidget(
            icon = Icons.TwoTone.VisibilityOff,
            title = stringResource(R.string.hide_other_info),
            description = stringResource(R.string.hide_other_info_summary),
            checked = state.isHideOtherInfo,
            onCheckedChange = handlers::handleHideOtherInfoChange
        )
    }

    item {
        // SuSFS 状态信息
        SettingsSwitchWidget(
            icon = Icons.TwoTone.VisibilityOff,
            title = stringResource(R.string.hide_susfs_status),
            description = stringResource(R.string.hide_susfs_status_summary),
            checked = state.isHideSusfsStatus,
            onCheckedChange = handlers::handleHideSusfsStatusChange
        )
    }

    item {
        // Zygisk 实现状态信息
        SettingsSwitchWidget(
            icon = Icons.TwoTone.VisibilityOff,
            title = stringResource(R.string.hide_zygisk_implement),
            description = stringResource(R.string.hide_zygisk_implement_summary),
            checked = state.isHideZygiskImplement,
            onCheckedChange = handlers::handleHideZygiskImplementChange
        )
    }

    item {
        // 元模块实现状态信息
        SettingsSwitchWidget(
            icon = Icons.TwoTone.VisibilityOff,
            title = stringResource(R.string.hide_meta_module_implement),
            description = stringResource(R.string.hide_meta_module_implement_summary),
            checked = state.isHideMetaModuleImplement,
            onCheckedChange = handlers::handleHideMetaModuleImplementChange
        )
    }

    item {
        // 隐藏链接信息
        SettingsSwitchWidget(
            icon = Icons.TwoTone.VisibilityOff,
            title = stringResource(R.string.hide_link_card),
            description = stringResource(R.string.hide_link_card_summary),
            checked = state.isHideLinkCard,
            onCheckedChange = handlers::handleHideLinkCardChange
        )
    }

    item {
        // 隐藏标签行
        SettingsSwitchWidget(
            icon = Icons.TwoTone.VisibilityOff,
            title = stringResource(R.string.hide_tag_card),
            description = stringResource(R.string.hide_tag_card_summary),
            checked = state.isHideTagRow,
            onCheckedChange = handlers::handleHideTagRowChange
        )
    }
}

@Composable
private fun ThemeColorSelection(state: MoreSettingsState) {
    SettingsBaseWidget(
        icon = Icons.TwoTone.Palette,
        title = stringResource(R.string.theme_color),
        description = when (ThemeConfig.currentTheme) {
            is ThemeColors.Green -> stringResource(R.string.color_green)
            is ThemeColors.Purple -> stringResource(R.string.color_purple)
            is ThemeColors.Orange -> stringResource(R.string.color_orange)
            is ThemeColors.Pink -> stringResource(R.string.color_pink)
            is ThemeColors.Gray -> stringResource(R.string.color_gray)
            is ThemeColors.Yellow -> stringResource(R.string.color_yellow)
            else -> stringResource(R.string.color_default)
        },
        onClick = { state.showThemeColorDialog = true },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 8.dp)
        ) {
            val theme = ThemeConfig.currentTheme
            val isDark = isSystemInDarkTheme()

            ColorCircle(
                color = if (isDark) theme.primaryDark else theme.primaryLight,
                isSelected = false,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
            ColorCircle(
                color = if (isDark) theme.secondaryDark else theme.secondaryLight,
                isSelected = false,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
            ColorCircle(
                color = if (isDark) theme.tertiaryDark else theme.tertiaryLight,
                isSelected = false,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }
    }
}

@Composable
private fun DpiSliderControls(
    state: MoreSettingsState,
    handlers: MoreSettingsHandlers,
    coroutineScope: CoroutineScope
) {
    val confirmDialog = rememberConfirmDialog()
    val dpiConfirmTitle = stringResource(R.string.dpi_confirm_title)
    val dpiConfirmMessage =
        stringResource(R.string.dpi_confirm_message, state.currentDpi, state.tempDpi)
    val confirmText = stringResource(R.string.confirm)
    val cancelText = stringResource(R.string.cancel)

    val sliderValue by animateFloatAsState(
        targetValue = state.tempDpi.toFloat(),
        label = "DPI Slider Animation"
    )

    Slider(
        value = sliderValue,
        onValueChange = { newValue ->
            state.tempDpi = newValue.toInt()
            state.isDpiCustom = !state.dpiPresets.containsValue(state.tempDpi)
        },
        valueRange = 160f..600f,
        colors = SliderDefaults.colors(
            thumbColor = MaterialTheme.colorScheme.primary,
            activeTrackColor = MaterialTheme.colorScheme.primary,
            inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    )

    // DPI 预设按钮行
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
    ) {
        state.dpiPresets.forEach { (name, dpi) ->
            val isSelected = state.tempDpi == dpi
            val buttonColor = if (isSelected)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surfaceVariant

            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 2.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(buttonColor)
                    .clickable {
                        state.tempDpi = dpi
                        state.isDpiCustom = false
                    }
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected)
                        MaterialTheme.colorScheme.onPrimaryContainer
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    Text(
        text = if (state.isDpiCustom)
            "${stringResource(R.string.dpi_size_custom)}: ${state.tempDpi}"
        else
            "${handlers.getDpiFriendlyName(state.tempDpi)}: ${state.tempDpi}",
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.padding(top = 8.dp)
    )

    Button(
        onClick = {
            coroutineScope.launch {
                val confirmResult = confirmDialog.awaitConfirm(
                    title = dpiConfirmTitle,
                    content = dpiConfirmMessage,
                    confirm = confirmText,
                    dismiss = cancelText
                )

                if (confirmResult != ConfirmResult.Confirmed) return@launch

                handlers.handleDpiApply()
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        enabled = state.tempDpi != state.currentDpi
    ) {
        Icon(
            Icons.TwoTone.Check,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(stringResource(R.string.dpi_apply_settings))
    }
}

@Composable
private fun CustomBackgroundSettings(
    state: MoreSettingsState,
    handlers: MoreSettingsHandlers,
    pickImageLauncher: ManagedActivityResultLauncher<String, Uri?>,
) {
    // TODO Portrait/Landscape wallpaper split

    SettingsSwitchWidget(
        icon = Icons.TwoTone.Wallpaper,
        title = stringResource(id = R.string.settings_custom_background),
        description = stringResource(id = R.string.settings_custom_background_summary),
        checked = state.isCustomBackgroundEnabled,
        onCheckedChange = { isChecked ->
            if (isChecked) {
                pickImageLauncher.launch("image/*")
            } else {
                handlers.handleRemoveCustomBackground()
            }
        },
    )
}

@Composable
private fun FullScreenBackgroundSettings(
    state: MoreSettingsState,
    handlers: MoreSettingsHandlers,
) {
    val context = LocalContext.current
    var pendingFullScreenCropUri by remember { mutableStateOf<Uri?>(null) }

    val fullScreenPickImageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        pendingFullScreenCropUri = uri
    }

    pendingFullScreenCropUri?.let { cropUri ->
        val dm = context.resources.displayMetrics
        val screenRatio = (dm.widthPixels.toFloat().coerceAtLeast(720f)) /
            (dm.heightPixels.toFloat().coerceAtLeast(1280f))
        ImageCropDialog(
            imageUri = cropUri,
            aspectRatio = screenRatio,
            title = stringResource(id = R.string.full_screen_background),
            onDismiss = { pendingFullScreenCropUri = null },
            onConfirm = { transformation ->
                pendingFullScreenCropUri = null
                handlers.handleFullScreenBackground(cropUri, transformation)
            }
        )
    }

    SettingsSwitchWidget(
        icon = Icons.TwoTone.Wallpaper,
        title = stringResource(id = R.string.full_screen_background),
        description = stringResource(id = R.string.full_screen_background_summary),
        checked = state.isFullScreenBackgroundEnabled,
        onCheckedChange = { isChecked ->
            if (isChecked) {
                fullScreenPickImageLauncher.launch("image/*")
            } else {
                handlers.handleRemoveFullScreenBackground()
            }
        },
    )
}

private fun SegmentedColumnScope.fullScreenBackgroundAdjustmentControls(
    state: MoreSettingsState,
    handlers: MoreSettingsHandlers,
    coroutineScope: CoroutineScope
) {
    item(topPadding = 1.dp) {
        DimSlider(state, handlers, coroutineScope)
    }

    item(topPadding = 1.dp) {
        AlphaSlider(state, handlers, coroutineScope)
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        item(
            visible = state.useDynamicColor,
            topPadding = 1.dp,
        ) {
            val context = LocalContext.current

            SettingsSwitchWidget(
                icon = Icons.TwoTone.FormatColorFill,
                title = stringResource(id = R.string.settings_config_use_custom_background_seed_color),
                description = stringResource(id = R.string.settings_config_use_custom_background_seed_color_summary),
                checked = ThemeConfig.isUseBackgroundSeedColor,
                onCheckedChange = { isChecked ->
                    BackgroundManager.saveUseBackgroundSeedColor(context, isChecked)
                }
            )
        }
    }
}

@Composable
private fun AlphaSlider(
    state: MoreSettingsState,
    handlers: MoreSettingsHandlers,
    coroutineScope: CoroutineScope
) {
    SettingsBaseWidget(
        icon = Icons.TwoTone.Opacity,
        title = stringResource(R.string.settings_card_alpha),
        descriptionColumnContent = {
            val alphaSliderValue by animateFloatAsState(
                targetValue = state.cardAlpha,
                label = "Alpha Slider Animation"
            )

            Slider(
                value = alphaSliderValue,
                onValueChange = { newValue ->
                    handlers.handleCardAlphaChange(newValue)
                },
                onValueChangeFinished = {
                    coroutineScope.launch(Dispatchers.IO) {
                        CardConfig.save(handlers.activity)
                    }
                },
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }
    ) {
        Box(contentAlignment = Alignment.CenterEnd) {
            Text( // Some stupid way to solve measure problem
                text = "100%",
                style = MaterialTheme.typography.labelMediumEmphasized,
                modifier = Modifier.alpha(0f)
            )
            Text(
                text = "${(state.cardAlpha * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelMediumEmphasized
            )
        }
    }
}

@Composable
private fun WorkingCardDimSlider(
    state: MoreSettingsState,
    handlers: MoreSettingsHandlers,
    coroutineScope: CoroutineScope
) {
    val context = LocalContext.current
    SettingsBaseWidget(
        icon = Icons.TwoTone.LightMode,
        title = stringResource(R.string.settings_background_dim),
        descriptionColumnContent = {
            val dimSliderValue by animateFloatAsState(
                targetValue = ThemeConfig.backgroundDim,
                label = "Working Card Dim Slider Animation"
            )

            Slider(
                value = dimSliderValue,
                onValueChange = { newValue ->
                    ThemeConfig.backgroundDim = newValue.coerceIn(0f, 0.85f)
                },
                onValueChangeFinished = {
                    coroutineScope.launch(Dispatchers.IO) {
                        BackgroundManager.saveBackgroundDim(context, ThemeConfig.backgroundDim)
                    }
                },
                valueRange = 0f..0.85f,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }
    ) {
        Box(contentAlignment = Alignment.CenterEnd) {
            Text(
                text = "100%",
                style = MaterialTheme.typography.labelMediumEmphasized,
                modifier = Modifier.alpha(0f)
            )
            Text(
                text = "${(ThemeConfig.backgroundDim * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelMediumEmphasized,
            )
        }
    }
}

@Composable
private fun DimSlider(
    state: MoreSettingsState,
    handlers: MoreSettingsHandlers,
    coroutineScope: CoroutineScope
) {
    SettingsBaseWidget(
        icon = Icons.TwoTone.LightMode,
        title = stringResource(R.string.settings_background_dim),
        descriptionColumnContent = {
            val dimSliderValue by animateFloatAsState(
                targetValue = state.fullScreenBackgroundDim,
                label = "Dim Slider Animation"
            )

            Slider(
                value = dimSliderValue,
                onValueChange = { newValue ->
                    handlers.handleFullScreenDimChange(newValue)
                },
                onValueChangeFinished = {
                    coroutineScope.launch(Dispatchers.IO) {
                        CardConfig.save(handlers.activity)
                    }
                },
                valueRange = 0f..0.9f,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }
    ) {
        Box(contentAlignment = Alignment.CenterEnd) {
            Text( // Some stupid way to solve measure problem
                text = "100%",
                style = MaterialTheme.typography.labelMediumEmphasized,
                modifier = Modifier.alpha(0f)
            )

            Text(
                text = "${(state.fullScreenBackgroundDim * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelMediumEmphasized,
            )
        }
    }
}

@Composable
private fun LanguageSetting(state: MoreSettingsState) {
    val context = LocalContext.current
    val language = stringResource(id = R.string.settings_language)
    val languageSystemDefault = stringResource(R.string.language_system_default)

    // Compute display name based on current app locale
    val currentLanguageDisplay = remember(state.currentAppLocale) {
        val locale = state.currentAppLocale
        if (locale != null) {
            locale.getDisplayName(locale)
        } else {
            languageSystemDefault
        }
    }

    SettingsJumpPageWidget(
        icon = Icons.TwoTone.Translate,
        title = language,
        description = currentLanguageDisplay,
        onClick = { state.showLanguageDialog = true }
    )

    // Language Selection Dialog
    if (state.showLanguageDialog) {
        LanguageSelectionDialog(
            onLanguageSelected = { newLocale ->
                // Update local state immediately
                state.currentAppLocale = LocaleHelper.getCurrentAppLocale(context)
                // Apply locale change immediately for Android < 13
                LocaleHelper.restartActivity(context)
            },
            onDismiss = { state.showLanguageDialog = false }
        )
    }
}

@Composable
private fun UiThemeSelectorCard() {
    val context = LocalContext.current
    val currentUiTheme = ThemeConfig.uiTheme
    val shape = anhiutangerinee.kittisu.ui.component.settings.LocalSegmentedItemShape.current

    Surface(
        color = anhiutangerinee.kittisu.ui.theme.m3CardContainerColor().copy(alpha = CardConfig.cardAlpha),
        shape = shape,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.TwoTone.Palette,
                    contentDescription = null,
                    tint = if (ThemeConfig.isBakaSuTheme) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.ui_theme_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.ui_theme_summary),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            androidx.compose.foundation.layout.BoxWithConstraints(
                modifier = Modifier.fillMaxWidth()
            ) {
                if (maxWidth >= 420.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)
                    ) {
                        UiThemePreviewTile(
                            title = stringResource(R.string.ui_theme_default),
                            subtitle = stringResource(R.string.ui_theme_default_desc),
                            selected = currentUiTheme == AppUiTheme.DEFAULT,
                            themeStyle = AppUiTheme.DEFAULT,
                            onClick = { ThemeManager.saveUiTheme(context, AppUiTheme.DEFAULT) },
                            modifier = Modifier.weight(1f)
                        )
                        UiThemePreviewTile(
                            title = stringResource(R.string.ui_theme_bakasu),
                            subtitle = stringResource(R.string.ui_theme_bakasu_desc),
                            selected = currentUiTheme == AppUiTheme.BAKASU,
                            themeStyle = AppUiTheme.BAKASU,
                            onClick = { ThemeManager.saveUiTheme(context, AppUiTheme.BAKASU) },
                            modifier = Modifier.weight(1f)
                        )
                        UiThemePreviewTile(
                            title = stringResource(R.string.ui_theme_nova),
                            subtitle = stringResource(R.string.ui_theme_nova_desc),
                            selected = currentUiTheme == AppUiTheme.NOVA,
                            themeStyle = AppUiTheme.NOVA,
                            onClick = { ThemeManager.saveUiTheme(context, AppUiTheme.NOVA) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)
                        ) {
                            UiThemePreviewTile(
                                title = stringResource(R.string.ui_theme_default),
                                subtitle = stringResource(R.string.ui_theme_default_desc),
                                selected = currentUiTheme == AppUiTheme.DEFAULT,
                                themeStyle = AppUiTheme.DEFAULT,
                                onClick = { ThemeManager.saveUiTheme(context, AppUiTheme.DEFAULT) },
                                modifier = Modifier.weight(1f)
                            )
                            UiThemePreviewTile(
                                title = stringResource(R.string.ui_theme_bakasu),
                                subtitle = stringResource(R.string.ui_theme_bakasu_desc),
                                selected = currentUiTheme == AppUiTheme.BAKASU,
                                themeStyle = AppUiTheme.BAKASU,
                                onClick = { ThemeManager.saveUiTheme(context, AppUiTheme.BAKASU) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        UiThemePreviewTile(
                            title = stringResource(R.string.ui_theme_nova),
                            subtitle = stringResource(R.string.ui_theme_nova_desc),
                            selected = currentUiTheme == AppUiTheme.NOVA,
                            themeStyle = AppUiTheme.NOVA,
                            onClick = { ThemeManager.saveUiTheme(context, AppUiTheme.NOVA) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UiThemePreviewTile(
    title: String,
    subtitle: String,
    selected: Boolean,
    themeStyle: AppUiTheme,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    }
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.7f)
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = androidx.compose.foundation.BorderStroke(
            width = if (selected) 1.8.dp else 0.8.dp,
            color = borderColor
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
        ) {
            // Mini UI wireframe preview
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                ) {
                    when (themeStyle) {
                        AppUiTheme.BAKASU -> {
                            // BakaSU: compact status row + segmented list + docked bottom bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                            )
                            Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(2.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                                        .background(MaterialTheme.colorScheme.surfaceBright)
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp, bottomStart = 5.dp, bottomEnd = 5.dp))
                                        .background(MaterialTheme.colorScheme.surfaceBright)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(11.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                            )
                        }

                        AppUiTheme.NOVA -> {
                            // SukiSU-Nova: bold primary hero card + 2 stat tiles + expanding pill bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(22.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(MaterialTheme.colorScheme.primary)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 4.dp, end = 6.dp)
                                        .size(10.dp)
                                        .align(Alignment.TopEnd)
                                        .clip(androidx.compose.foundation.shape.CircleShape)
                                        .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.28f))
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(14.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MaterialTheme.colorScheme.surfaceBright)
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(14.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MaterialTheme.colorScheme.surfaceBright)
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth(0.78f)
                                    .height(11.dp)
                                    .align(Alignment.CenterHorizontally)
                                    .clip(androidx.compose.foundation.shape.CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                    .padding(horizontal = 3.dp, vertical = 2.dp),
                                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(20.dp)
                                        .height(7.dp)
                                        .clip(androidx.compose.foundation.shape.CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(androidx.compose.foundation.shape.CircleShape)
                                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f))
                                )
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(androidx.compose.foundation.shape.CircleShape)
                                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f))
                                )
                            }
                        }

                        AppUiTheme.DEFAULT -> {
                            // SovaSU Default: hero card + info card + floating pill bottom bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(22.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(MaterialTheme.colorScheme.secondaryContainer)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.72f)
                                    .height(10.dp)
                                    .align(Alignment.CenterHorizontally)
                                    .clip(androidx.compose.foundation.shape.CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                            )
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.TwoTone.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

private tailrec fun gcd(a: Int, b: Int): Int =
    if (b == 0) a else gcd(b, a % b)
