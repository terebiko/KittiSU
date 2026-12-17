package anhiutangerinee.kittisu.ui.screen.main

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.system.Os
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.twotone.MenuBook
import androidx.compose.material.icons.automirrored.twotone.OpenInNew
import androidx.compose.material.icons.twotone.Adb
import androidx.compose.material.icons.twotone.Android
import androidx.compose.material.icons.twotone.ChevronRight
import androidx.compose.material.icons.twotone.ContentCopy
import androidx.compose.material.icons.twotone.Download
import androidx.compose.material.icons.twotone.QrCode2
import androidx.compose.material.icons.twotone.Extension
import androidx.compose.material.icons.twotone.Favorite
import androidx.compose.material.icons.twotone.Group
import androidx.compose.material.icons.twotone.Info
import androidx.compose.material.icons.twotone.Key
import androidx.compose.material.icons.twotone.Link
import androidx.compose.material.icons.twotone.LocalPolice
import androidx.compose.material.icons.twotone.Memory
import androidx.compose.material.icons.twotone.MusicNote
import androidx.compose.material.icons.twotone.PhoneAndroid
import androidx.compose.material.icons.twotone.PowerSettingsNew
import androidx.compose.material.icons.twotone.Security
import androidx.compose.material.icons.twotone.SettingsSuggest
import androidx.compose.material.icons.twotone.Storage
import androidx.compose.material.icons.twotone.Storefront
import androidx.compose.material.icons.twotone.Tune
import androidx.compose.material.icons.twotone.Visibility
import androidx.compose.material.icons.twotone.VisibilityOff
import androidx.compose.material.icons.twotone.Block
import androidx.compose.material.icons.twotone.DeveloperBoard
import androidx.compose.material.icons.twotone.FilterList
import androidx.compose.material.icons.twotone.Settings
import androidx.compose.material.icons.twotone.Smartphone
import androidx.compose.material.icons.twotone.Tag
import androidx.compose.material.icons.twotone.TaskAlt
import androidx.compose.material.icons.twotone.VolunteerActivism
import androidx.compose.material.icons.twotone.Warning
import androidx.compose.material.icons.twotone.Error
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.pm.PackageInfoCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import anhiutangerinee.kittisu.BuildConfig
import anhiutangerinee.kittisu.KernelSUApplication
import anhiutangerinee.kittisu.KernelVersion
import anhiutangerinee.kittisu.Natives
import anhiutangerinee.kittisu.R
import anhiutangerinee.kittisu.data.update.UpdateChannel
import anhiutangerinee.kittisu.data.update.UpdateDownloadProgress
import anhiutangerinee.kittisu.data.update.UpdateDownloadStage
import anhiutangerinee.kittisu.data.update.checkManagerUpdate
import anhiutangerinee.kittisu.data.update.downloadAndPrepareManagerUpdate
import anhiutangerinee.kittisu.data.update.installDownloadedApk
import anhiutangerinee.kittisu.magica.MagicaService
import anhiutangerinee.kittisu.ui.component.KsuIsValid
import anhiutangerinee.kittisu.ui.component.SwipeableSnackbarHost
import anhiutangerinee.kittisu.ui.component.WarningCard
import anhiutangerinee.kittisu.ui.component.ksuIsValid
import anhiutangerinee.kittisu.ui.component.rememberConfirmDialog
import anhiutangerinee.kittisu.ui.component.rememberLoadingDialog
import anhiutangerinee.kittisu.ui.component.settings.LocalSegmentedItemShape
import anhiutangerinee.kittisu.ui.component.settings.SegmentedColumn
import anhiutangerinee.kittisu.ui.component.settings.SettingsBaseWidget
import anhiutangerinee.kittisu.ui.navigation.LocalNavigator
import anhiutangerinee.kittisu.ui.navigation.Route
import anhiutangerinee.kittisu.ui.screen.LabelText
import anhiutangerinee.kittisu.ui.theme.CardConfig
import anhiutangerinee.kittisu.ui.theme.CardConfig.cardElevation
import anhiutangerinee.kittisu.ui.theme.CustomThemeConfig
import anhiutangerinee.kittisu.ui.theme.ThemeConfig
import anhiutangerinee.kittisu.ui.theme.blurEffect
import anhiutangerinee.kittisu.ui.theme.blurSource
import anhiutangerinee.kittisu.ui.theme.getCardColors
import anhiutangerinee.kittisu.ui.theme.getCardElevation
import anhiutangerinee.kittisu.ui.theme.m3CardContainerColor
import anhiutangerinee.kittisu.ui.util.LocalSnackbarHost
import anhiutangerinee.kittisu.ui.util.module.LatestVersionInfo
import anhiutangerinee.kittisu.ui.util.reboot
import anhiutangerinee.kittisu.ui.viewmodel.HomeViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * @author ShirkNeko
 * @date 2025/9/29.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomePage(
    bottomPadding: Dp,
) {
    val context = LocalContext.current
    val viewModel = viewModel<HomeViewModel>(
        viewModelStoreOwner = context.applicationContext as KernelSUApplication
    )
    val coroutineScope = rememberCoroutineScope()

    val pullRefreshState = rememberPullToRefreshState()

    LaunchedEffect(Unit) {
        coroutineScope.launch {
            viewModel.refreshData(context, false)
        }
    }

    val isBakaSu = ThemeConfig.isBakaSuTheme
    val isNova = ThemeConfig.isNovaTheme
    val topAppBarState = rememberTopAppBarState(
        initialHeightOffset = if (isBakaSu) -154f else 0f,
        initialHeightOffsetLimit = if (isBakaSu) -154f else -Float.MAX_VALUE,
    )
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(topAppBarState)
    val scrollState = rememberScrollState()
    val navigator = LocalNavigator.current
    val loadingDialog = rememberLoadingDialog()
    val scope = rememberCoroutineScope()
    var showSuperKeyDialog by remember { mutableStateOf(false) }
    var showDonateReminderDialog by remember { mutableStateOf(false) }
    var showReminderDonateQr by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(1200)
        val bbgMayPrompt = !anhiutangerinee.kittisu.ui.util.AntiBrickGuard.isBbgRecommendationDismissed(context) &&
            !withContext(Dispatchers.IO) { anhiutangerinee.kittisu.ui.util.AntiBrickGuard.isBasebandGuardInstalled() }
        if (!bbgMayPrompt) {
            val shouldPrompt = withContext(Dispatchers.IO) {
                anhiutangerinee.kittisu.ui.util.DonateReminder.evaluateOnHomeOpened(context)
            }
            if (shouldPrompt) {
                showDonateReminderDialog = true
            }
        }
    }

    if (showDonateReminderDialog && !showSuperKeyDialog) {
        AlertDialog(
            onDismissRequest = { showDonateReminderDialog = false },
            shape = MaterialTheme.shapes.extraLarge,
            icon = {
                Icon(
                    imageVector = Icons.TwoTone.VolunteerActivism,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.donate_reminder_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.donate_reminder_message),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(
                        onClick = {
                            anhiutangerinee.kittisu.ui.util.DonateReminder.dismissPermanently(context)
                            showDonateReminderDialog = false
                        },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.donate_reminder_never),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            },
            confirmButton = {
                anhiutangerinee.kittisu.ui.theme.ThemedActionButton(
                    onClick = {
                        showDonateReminderDialog = false
                        showReminderDonateQr = true
                    }
                ) {
                    Text(stringResource(R.string.donate_reminder_support))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDonateReminderDialog = false }) {
                    Text(stringResource(R.string.donate_reminder_later))
                }
            }
        )
    }

    if (showReminderDonateQr) {
        DonateQrDialog(onDismiss = { showReminderDonateQr = false })
    }

    if (showSuperKeyDialog) {
        var inputKey by remember { mutableStateOf(anhiutangerinee.kittisu.KernelPatchManager.loadSavedSuperKey()) }
        var showKey by remember { mutableStateOf(false) }
        var isVerifying by remember { mutableStateOf(false) }
        val unlockOkMsg = stringResource(R.string.home_superkey_unlock_success)
        val unlockFailMsg = stringResource(R.string.home_superkey_unlock_failed)

        AlertDialog(
            onDismissRequest = { if (!isVerifying) showSuperKeyDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.TwoTone.Key,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text(stringResource(R.string.home_superkey_dialog_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.home_superkey_dialog_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = inputKey,
                        onValueChange = { inputKey = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.install_folkpatch_superkey_title)) },
                        visualTransformation = if (showKey) {
                            androidx.compose.ui.text.input.VisualTransformation.None
                        } else {
                            androidx.compose.ui.text.input.PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            IconButton(onClick = { showKey = !showKey }) {
                                Icon(
                                    imageVector = if (showKey) Icons.TwoTone.VisibilityOff else Icons.TwoTone.Visibility,
                                    contentDescription = null
                                )
                            }
                        }
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = inputKey.isNotBlank() && !isVerifying,
                    onClick = {
                        isVerifying = true
                        viewModel.unlockKernelPatch(context, inputKey.trim()) { ok ->
                            isVerifying = false
                            if (ok) {
                                showSuperKeyDialog = false
                                Toast.makeText(context, unlockOkMsg, Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, unlockFailMsg, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                ) {
                    Text(stringResource(R.string.home_superkey_unlock_action))
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isVerifying,
                    onClick = { showSuperKeyDialog = false }
                ) {
                    Text(stringResource(android.R.string.cancel))
                }
            }
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
    Scaffold(
        modifier = Modifier
            .widthIn(max = 920.dp)
            .fillMaxSize(),
        topBar = {
            TopBar(
                viewModel = viewModel,
                scrollBehavior = scrollBehavior,
            )
        },
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal
        ),
        snackbarHost = {
            SwipeableSnackbarHost(
                modifier = Modifier.padding(bottom = bottomPadding),
                hostState = LocalSnackbarHost.current
            )
        }
    ) { innerPadding ->
        PullToRefreshBox(
            state = pullRefreshState,
            isRefreshing = viewModel.isRefreshing,
            onRefresh = { viewModel.refreshData(context) },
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding() + 14.dp)
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .verticalScroll(scrollState)
                    .padding(
                        start = 16.dp,
                        end = 16.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(if (isBakaSu) 0.dp else 12.dp)
            ) {
                // 状态卡片
                if (viewModel.isCoreDataLoaded) {
                    val apdInstallSuccess = stringResource(R.string.home_apd_install_success)
                    val apdInstallFailed = stringResource(R.string.home_apd_install_failed)
                    val onClickInstallAction = {
                        navigator.push(Route.Install(preselectedKernelUri = null))
                    }
                    val onClickSuperKeyAction = {
                        showSuperKeyDialog = true
                    }
                    val onClickKpmAction = {
                        navigator.push(Route.Kpm)
                    }
                    val onClickInstallApdAction = {
                        loadingDialog.showLoading()
                        viewModel.installApdDaemon(context) { ok ->
                            loadingDialog.hide()
                            Toast.makeText(
                                context,
                                if (ok) apdInstallSuccess else apdInstallFailed,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    val onClickJailbreakAction: () -> Unit = {
                        loadingDialog.showLoading()
                        context.startService(Intent(context, MagicaService::class.java))
                        scope.launch(Dispatchers.IO) {
                            delay(30_000)
                            withContext(Dispatchers.Main) {
                                loadingDialog.hide()
                                Toast.makeText(
                                    context,
                                    R.string.jailbreak_timeout,
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }

                    if (isNova) {
                        NovaStatusCard(
                            systemStatus = viewModel.systemStatus,
                            onClickInstall = onClickInstallAction,
                            onClickSuperKey = onClickSuperKeyAction,
                            onClickKpm = onClickKpmAction,
                            onClickInstallApd = onClickInstallApdAction,
                            onClickJailbreak = onClickJailbreakAction
                        )

                        // Display-only BGM card (no playback — visual theme badge)
                        val bgmTitle = CustomThemeConfig.displayBgmTitle()
                        if (CustomThemeConfig.bgmEnabled &&
                            CustomThemeConfig.showBgmIndicator &&
                            bgmTitle.isNotBlank()
                        ) {
                            ThemeBgmDisplayBanner(
                                trackTitle = bgmTitle,
                                themeName = CustomThemeConfig.activeThemeName,
                                looping = CustomThemeConfig.bgmLooping,
                                volumePercent = (CustomThemeConfig.bgmVolume * 100f).toInt(),
                                onClick = { navigator.push(Route.Themes) },
                            )
                        }
                    } else if (!isBakaSu) {
                        StatusCard(
                            systemStatus = viewModel.systemStatus,
                            onClickInstall = onClickInstallAction,
                            onClickSuperKey = onClickSuperKeyAction,
                            onClickKpm = onClickKpmAction,
                            onClickInstallApd = onClickInstallApdAction,
                            onClickJailbreak = onClickJailbreakAction
                        )

                        // Display-only BGM card (no playback — visual theme badge)
                        val bgmTitle = CustomThemeConfig.displayBgmTitle()
                        if (CustomThemeConfig.bgmEnabled &&
                            CustomThemeConfig.showBgmIndicator &&
                            bgmTitle.isNotBlank()
                        ) {
                            ThemeBgmDisplayBanner(
                                trackTitle = bgmTitle,
                                themeName = CustomThemeConfig.activeThemeName,
                                looping = CustomThemeConfig.bgmLooping,
                                volumePercent = (CustomThemeConfig.bgmVolume * 100f).toInt(),
                                onClick = { navigator.push(Route.Themes) },
                            )
                        }
                    }

                    if (viewModel.systemStatus.requireNewKernel) {
                        WarningCard(
                            message = stringResource(
                                id = R.string.incompatible_kernel_msg,
                                Natives.version,
                                Natives.MINIMAL_SUPPORTED_KERNEL
                            ),
                            icon = {
                                Icon(
                                    imageVector = Icons.TwoTone.Error,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                        if (isBakaSu) Spacer(modifier = Modifier.height(10.dp))
                    }

                    // 警告信息
                    if (BuildConfig.DEBUG) {
                        WarningCard(
                            message = stringResource(R.string.debug_version_notice),
                            icon = {
                                Icon(
                                    imageVector = Icons.TwoTone.Error,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                        if (isBakaSu) Spacer(modifier = Modifier.height(10.dp))
                    }

                    if (!viewModel.systemStatus.isOfficialSignature) {
                        WarningCard(
                            message = stringResource(
                                R.string.unofficial_version_notice,
                                stringResource(R.string.app_name)
                            ),
                            icon = {
                                Icon(
                                    imageVector = Icons.TwoTone.Error,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                        if (isBakaSu) Spacer(modifier = Modifier.height(10.dp))
                    }

                    if (BuildConfig.IS_PR_BUILD || Natives.isPrBuild) {
                        WarningCard(
                            message = stringResource(
                                id = R.string.home_pr_build_warning
                            ),
                            icon = {
                                Icon(
                                    imageVector = Icons.TwoTone.Error,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                        if (isBakaSu) Spacer(modifier = Modifier.height(10.dp))
                    }

                    if (viewModel.systemStatus.ksuVersion != null &&
                        viewModel.systemStatus.kernelPatchImplement == Natives.KernelPatchImplement.KERNEL_PATCH_OFFICIAL
                    ) {
                        WarningCard(
                            message = stringResource(
                                R.string.conflict_with_apatch,
                            ),
                            icon = {
                                Icon(
                                    imageVector = Icons.TwoTone.Error,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                        if (isBakaSu) Spacer(modifier = Modifier.height(10.dp))
                    }

                    if (viewModel.systemStatus.ksuVersion != null && !viewModel.systemStatus.isRootAvailable) {
                        WarningCard(
                            message = stringResource(id = R.string.grant_root_failed),
                            icon = {
                                Icon(
                                    imageVector = Icons.TwoTone.Error,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                        if (isBakaSu) Spacer(modifier = Modifier.height(10.dp))
                    }

                    if (isBakaSu) {
                        BakaSuStatusCard(
                            systemStatus = viewModel.systemStatus,
                            systemInfo = viewModel.systemInfo,
                            onClickInstall = onClickInstallAction,
                            onClickSuperKey = onClickSuperKeyAction,
                            onClickKpm = onClickKpmAction,
                            onClickInstallApd = onClickInstallApdAction,
                            onClickJailbreak = onClickJailbreakAction
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }

                val checkUpdate = remember {
                    context.getSharedPreferences("settings", Context.MODE_PRIVATE)
                        .getBoolean("check_update", true)
                }
                if (checkUpdate) {
                    UpdateCard()
                    if (isBakaSu) Spacer(modifier = Modifier.height(4.dp))
                }

                AnimatedVisibility(
                    visible = viewModel.isExtendedDataLoaded,
                    enter = fadeIn(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) + expandVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    if (isBakaSu) {
                        BakaSuInfoCard(
                            systemStatus = viewModel.systemStatus,
                            systemInfo = viewModel.systemInfo,
                            isSimpleMode = viewModel.isSimpleMode,
                            isHideSusfsStatus = viewModel.isHideSusfsStatus,
                            isHideZygiskImplement = viewModel.isHideZygiskImplement,
                            isHideMetaModuleImplement = viewModel.isHideMetaModuleImplement,
                        )
                    } else if (isNova) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            NovaStatsRow(
                                systemStatus = viewModel.systemStatus,
                                systemInfo = viewModel.systemInfo,
                                onOpenKpm = { navigator.push(Route.Kpm) }
                            )
                            if (CustomThemeConfig.showInfoCard) {
                                NovaInfoCard(
                                    systemInfo = viewModel.systemInfo,
                                    isSimpleMode = viewModel.isSimpleMode,
                                    isHideSusfsStatus = viewModel.isHideSusfsStatus,
                                    isHideZygiskImplement = viewModel.isHideZygiskImplement,
                                    isHideMetaModuleImplement = viewModel.isHideMetaModuleImplement,
                                )
                            }
                        }
                    } else if (CustomThemeConfig.showInfoCard) {
                        InfoCard(
                            systemInfo = viewModel.systemInfo,
                            isSimpleMode = viewModel.isSimpleMode,
                            isHideSusfsStatus = viewModel.isHideSusfsStatus,
                            isHideZygiskImplement = viewModel.isHideZygiskImplement,
                            isHideMetaModuleImplement = viewModel.isHideMetaModuleImplement,
                        )
                    }
                }

                // 链接卡片
                if (viewModel.isCoreDataLoaded && !viewModel.isSimpleMode && !viewModel.isHideLinkCard) {
                    if (isBakaSu) {
                        BakaSuDonateCard()
                        BakaSuLearnMoreCard()
                    } else if (isNova) {
                        NovaSupportLinks()
                    } else {
                        if (CustomThemeConfig.showDonateCard) DonateCard()
                        if (CustomThemeConfig.showLearnMoreCard) LearnMoreCard()
                    }
                }

                Spacer(Modifier.height(if (isBakaSu) bottomPadding else bottomPadding + 16.dp))
            }
        }
    }
    }
}

@Composable
fun UpdateCard() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("settings", Context.MODE_PRIVATE) }
    var channel by remember {
        mutableStateOf(UpdateChannel.fromPreference(prefs.getString("update_channel", null)))
    }

    DisposableEffect(prefs) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { sp, key ->
            if (key == "update_channel") {
                channel = UpdateChannel.fromPreference(sp.getString("update_channel", null))
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    val newVersion by produceState(initialValue = LatestVersionInfo(), channel) {
        value = withContext(Dispatchers.IO) {
            checkManagerUpdate(channel)
        }
    }

    val currentVersionCode = remember { getManagerVersion(context).second }
    val newVersionUrl = newVersion.downloadUrl
    val changelog = newVersion.changelog
    val versionLabel = newVersion.versionName.ifBlank { newVersion.versionCode.toString() }

    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()

    var showUpdateDialog by remember { mutableStateOf(false) }
    var showBbgRecommendDialog by remember { mutableStateOf(false) }
    var downloadJob by remember { mutableStateOf<Job?>(null) }
    var downloadProgress by remember { mutableStateOf<UpdateDownloadProgress?>(null) }
    var downloadError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (!anhiutangerinee.kittisu.ui.util.AntiBrickGuard.isBbgRecommendationDismissed(context)) {
            val hasBbg = withContext(Dispatchers.IO) {
                anhiutangerinee.kittisu.ui.util.AntiBrickGuard.isBasebandGuardInstalled()
            }
            if (!hasBbg) {
                showBbgRecommendDialog = true
            }
        }
    }

    if (showBbgRecommendDialog && !showUpdateDialog) {
        AlertDialog(
            onDismissRequest = { showBbgRecommendDialog = false },
            shape = MaterialTheme.shapes.extraLarge,
            icon = {
                Icon(
                    imageVector = Icons.TwoTone.Security,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.settings_bbg_recommend_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.settings_bbg_recommend_summary),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showBbgRecommendDialog = false
                        uriHandler.openUri(anhiutangerinee.kittisu.ui.util.AntiBrickGuard.BBG_GITHUB_URL)
                    }
                ) {
                    Text(stringResource(R.string.bbg_recommend_open_github))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        anhiutangerinee.kittisu.ui.util.AntiBrickGuard.dismissBbgRecommendation(context)
                        showBbgRecommendDialog = false
                    }
                ) {
                    Text(stringResource(R.string.bbg_recommend_dismiss))
                }
            }
        )
    }

    val isDownloading = downloadJob?.isActive == true

    fun startInAppUpdate() {
        if (isDownloading) return
        downloadError = null
        downloadProgress = UpdateDownloadProgress(UpdateDownloadStage.DOWNLOADING, 0L, -1L)
        downloadJob = scope.launch {
            try {
                val result = downloadAndPrepareManagerUpdate(context, newVersion) { progress ->
                    downloadProgress = progress
                }
                result.onSuccess { apkFile ->
                    downloadProgress = null
                    showUpdateDialog = false
                    installDownloadedApk(context, apkFile).onFailure { err ->
                        Toast.makeText(
                            context,
                            err.message ?: "Failed to launch APK installer",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }.onFailure { err ->
                    if (err !is CancellationException) {
                        downloadProgress = null
                        downloadError = err.message ?: err.javaClass.simpleName
                    }
                }
            } finally {
                downloadJob = null
            }
        }
    }

    if (showUpdateDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isDownloading) {
                    showUpdateDialog = false
                    downloadError = null
                }
            },
            shape = MaterialTheme.shapes.extraLarge,
            icon = {
                Icon(
                    imageVector = Icons.TwoTone.Download,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.module_update),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ) {
                        Text(
                            text = versionLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (changelog.isNotBlank()) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = changelog,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    downloadProgress?.let { progress ->
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val statusText = when (progress.stage) {
                                UpdateDownloadStage.DOWNLOADING -> {
                                    val dlMb = progress.downloadedBytes / (1024.0 * 1024.0)
                                    if (progress.totalBytes > 0L) {
                                        val totalMb = progress.totalBytes / (1024.0 * 1024.0)
                                        val pct = ((progress.fraction ?: 0f) * 100f).toInt()
                                        String.format(
                                            Locale.US,
                                            "%s (%.1f / %.1f MB · %d%%)",
                                            stringResource(R.string.update_downloading),
                                            dlMb,
                                            totalMb,
                                            pct
                                        )
                                    } else {
                                        String.format(
                                            Locale.US,
                                            "%s (%.1f MB)",
                                            stringResource(R.string.update_downloading),
                                            dlMb
                                        )
                                    }
                                }
                                UpdateDownloadStage.EXTRACTING ->
                                    stringResource(R.string.update_extracting_apk)
                            }
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            val frac = progress.fraction
                            if (progress.stage == UpdateDownloadStage.DOWNLOADING && frac != null) {
                                LinearProgressIndicator(
                                    progress = { frac },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }

                    downloadError?.let { err ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.update_download_failed, err),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isDownloading,
                    onClick = { startInAppUpdate() }
                ) {
                    Text(
                        text = if (downloadError != null) {
                            stringResource(R.string.network_retry)
                        } else {
                            stringResource(R.string.update_download_and_install)
                        }
                    )
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (!isDownloading && newVersionUrl.isNotBlank()) {
                        TextButton(
                            onClick = {
                                showUpdateDialog = false
                                runCatching { uriHandler.openUri(newVersionUrl) }
                            }
                        ) {
                            Text(stringResource(R.string.update_open_browser))
                        }
                    }
                    TextButton(
                        onClick = {
                            downloadJob?.cancel()
                            downloadJob = null
                            downloadProgress = null
                            downloadError = null
                            showUpdateDialog = false
                        }
                    ) {
                        Text(stringResource(android.R.string.cancel))
                    }
                }
            }
        )
    }

    AnimatedVisibility(
        visible = newVersion.isNewerThan(currentVersionCode, BuildConfig.GIT_COMMIT),
        enter = fadeIn() + expandVertically(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        ),
        exit = shrinkVertically() + fadeOut()
    ) {
        WarningCard(
            message = stringResource(
                R.string.manager_update_available,
                versionLabel
            ),
            color = MaterialTheme.colorScheme.secondaryContainer,
            icon = {
                Icon(
                    imageVector = Icons.TwoTone.Download,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            },
            onClick = {
                downloadError = null
                showUpdateDialog = true
            }
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RebootDropdownItems(items: Map<Int, String>) {
    items.onEachIndexed { index, (id, reason) ->
        DropdownMenuItem(
            selected = false,
            text = { Text(stringResource(id)) },
            onClick = { reboot(reason) },
            shapes = MenuDefaults.itemShape(
                index = index,
                count = items.size
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TopBar(
    viewModel: HomeViewModel,
    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    val navigator = LocalNavigator.current
    val appName = stringResource(R.string.app_name)
    val primaryColor = MaterialTheme.colorScheme.primary
    val isBakaSu = ThemeConfig.isBakaSuTheme
    val isNova = ThemeConfig.isNovaTheme

    LargeFlexibleTopAppBar(
        modifier = Modifier.blurEffect(),
        navigationIcon = {
            if (isNova) {
                IconButton(onClick = { navigator.push(Route.Themes) }) {
                    Icon(
                        imageVector = Icons.TwoTone.Storefront,
                        contentDescription = stringResource(R.string.theme_studio_title),
                    )
                }
            }
        },
        title = {
            if (isBakaSu) {
                Text(text = appName)
            } else {
                val styledTitle = remember(appName, primaryColor) {
                    androidx.compose.ui.text.buildAnnotatedString {
                        if (appName.endsWith("SU", ignoreCase = true) && appName.length > 2) {
                            val prefix = appName.dropLast(2)
                            val suffix = appName.takeLast(2)
                            pushStyle(
                                androidx.compose.ui.text.SpanStyle(
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold
                                )
                            )
                            append(prefix)
                            pop()
                            pushStyle(
                                androidx.compose.ui.text.SpanStyle(
                                    color = primaryColor,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Black
                                )
                            )
                            append(suffix)
                            pop()
                        } else {
                            pushStyle(
                                androidx.compose.ui.text.SpanStyle(
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold
                                )
                            )
                            append(appName)
                            pop()
                        }
                    }
                }
                Text(
                    text = styledTitle,
                    letterSpacing = androidx.compose.ui.unit.TextUnit(
                        -0.5f,
                        androidx.compose.ui.unit.TextUnitType.Sp
                    )
                )
            }
        },
        subtitle = if (isBakaSu || !CustomThemeConfig.showHomeSubtitle) null else {
            {
                if (viewModel.isExtendedDataLoaded) {
                    Text(
                        text = "${viewModel.systemInfo.managerVersion.first} (${viewModel.systemInfo.managerVersion.second.toInt()})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor =
                if (ThemeConfig.isEnableBlur || ThemeConfig.isFullScreenBackgroundEnabled)
                    Color.Transparent
                else
                    MaterialTheme.colorScheme.surfaceContainer.copy(
                        alpha = if (isBakaSu) CardConfig.cardAlpha else 1f
                    ),
            scrolledContainerColor =
                if (ThemeConfig.isEnableBlur || ThemeConfig.isFullScreenBackgroundEnabled)
                    Color.Transparent
                else
                    MaterialTheme.colorScheme.surfaceContainer.copy(
                        alpha = if (isBakaSu) CardConfig.cardAlpha else 1f
                    ),
        ),
        actions = {
            if (viewModel.isCoreDataLoaded) {
                if (viewModel.systemInfo.susfsVersionSupported) {
                    IconButton(onClick = {
                        navigator.push(Route.SuSFSConfig)
                    }) {
                        Icon(
                            imageVector = Icons.TwoTone.Tune,
                            contentDescription = stringResource(R.string.susfs_config_setting_title)
                        )
                    }
                }
                var showDropdown by remember { mutableStateOf(false) }
                KsuIsValid {
                    IconButton(onClick = { showDropdown = true }) {
                        Icon(
                            imageVector = Icons.TwoTone.PowerSettingsNew,
                            contentDescription = stringResource(id = R.string.reboot)
                        )
                        DropdownMenuPopup(expanded = showDropdown, onDismissRequest = { showDropdown = false }) {
                            DropdownMenuGroup(shapes = MenuDefaults.groupShapes()) {
                                val pm = LocalContext.current.getSystemService(Context.POWER_SERVICE) as PowerManager?
                                var methods = mapOf(
                                    R.string.reboot to "",
                                    R.string.reboot_soft to "soft_reboot",
                                    R.string.reboot_recovery to "recovery",
                                    R.string.reboot_bootloader to "bootloader",
                                    R.string.reboot_download to "download",
                                    R.string.reboot_edl to "edl"
                                )
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && pm?.isRebootingUserspaceSupported == true) {
                                    methods = methods + (R.string.reboot_userspace to "userspace")
                                }
                                RebootDropdownItems(methods)
                            }
                        }
                    }
                }
            }
        },
        windowInsets = TopAppBarDefaults.windowInsets.add(WindowInsets(left = 12.dp)),
        scrollBehavior = scrollBehavior
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StatusCard(
    systemStatus: HomeViewModel.SystemStatus,
    onClickInstall: () -> Unit = {},
    onClickSuperKey: () -> Unit = {},
    onClickKpm: () -> Unit = {},
    onClickInstallApd: () -> Unit = {},
    onClickJailbreak: () -> Unit = {}
) {
    // These values are static for the lifetime of the process; read them once
    // instead of doing JNI/uname work on every recomposition.
    val isSafeMode = remember { Natives.isSafeMode } || anhiutangerinee.kittisu.KernelPatchManager.isSafeMode
    val isLateLoadMode = remember { Natives.isLateLoadMode }
    val machine = remember { Os.uname().machine }
    val statusContext = LocalContext.current
    val isHideVersion = remember {
        statusContext.getSharedPreferences("settings", Context.MODE_PRIVATE)
            .getBoolean("is_hide_version", false)
    }
    val isWorking = systemStatus.ksuVersion != null || systemStatus.isKernelPatchActive

    // Container role drives the content role: secondaryContainer -> onSecondaryContainer,
    // errorContainer -> onErrorContainer. Using onSurface here broke contrast in dark mode.
    val statusContainer = if (isWorking) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.errorContainer
    }
    val hasCustomCardBg = ThemeConfig.customBackgroundUri != null
    val statusOnContainer = when {
        hasCustomCardBg -> Color.White
        isWorking -> MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.onErrorContainer
    }
    val hasAnyCustomBg = hasCustomCardBg || ThemeConfig.isFullScreenBackgroundEnabled
    val badgeContainerColor = when {
        hasCustomCardBg -> Color.Black.copy(alpha = 0.42f)
        hasAnyCustomBg -> MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.56f)
    }
    val badgeBorder: androidx.compose.foundation.BorderStroke? = remember(hasCustomCardBg) {
        if (hasCustomCardBg) {
            androidx.compose.foundation.BorderStroke(
                width = 0.8.dp,
                color = Color.White.copy(alpha = 0.36f)
            )
        } else {
            null
        }
    }
    val customBgTextShadow = remember(hasCustomCardBg) {
        if (hasCustomCardBg) {
            androidx.compose.ui.graphics.Shadow(
                color = Color.Black.copy(alpha = 0.75f),
                offset = androidx.compose.ui.geometry.Offset(0f, 2f),
                blurRadius = 8f
            )
        } else null
    }

    ElevatedCard(
        shape = MaterialTheme.shapes.largeIncreased,
        colors = getCardColors(statusContainer).let {
            if (hasCustomCardBg) {
                CardDefaults.elevatedCardColors(
                    containerColor = Color.Transparent,
                    contentColor = statusOnContainer
                )
            } else {
                CardDefaults.elevatedCardColors(
                    containerColor = statusContainer.copy(alpha = CardConfig.cardAlpha),
                    contentColor = statusOnContainer
                )
            }
        },
        elevation = getCardElevation(),
    ) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            val customBgUri = ThemeConfig.customBackgroundUri
            if (customBgUri != null) {
                val context = LocalContext.current
                val tick = ThemeConfig.backgroundRefreshTick
                val bgFile = remember(customBgUri, tick) {
                    if (customBgUri.scheme == "file" && customBgUri.path != null) {
                        java.io.File(customBgUri.path!!)
                    } else {
                        customBgUri
                    }
                }
                val cacheKey = remember(customBgUri, tick) {
                    if (bgFile is java.io.File) {
                        "${bgFile.absolutePath}_${bgFile.lastModified()}_${bgFile.length()}_$tick"
                    } else {
                        "${customBgUri}_$tick"
                    }
                }
                val bgRequest = remember(bgFile, cacheKey) {
                    coil.request.ImageRequest.Builder(context)
                        .data(bgFile)
                        .size(960, 540)
                        .precision(coil.size.Precision.INEXACT)
                        .memoryCacheKey("${cacheKey}_960x540")
                        .diskCacheKey(cacheKey)
                        .crossfade(200)
                        .build()
                }
                coil.compose.AsyncImage(
                    model = bgRequest,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
                val dimAlpha = ThemeConfig.backgroundDim.coerceIn(0f, 0.85f)
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(
                                        alpha = (0.32f + dimAlpha * 0.50f).coerceIn(0f, 0.88f)
                                    ),
                                    Color.Black.copy(
                                        alpha = (0.56f + dimAlpha * 0.40f).coerceIn(0f, 0.92f)
                                    )
                                )
                            )
                        )
                )
            }

            val isClassicUi = ThemeConfig.isClassicHomeUi
            val isClickableStatus = true
            val statusIcon = when {
                isWorking && isSafeMode -> Icons.TwoTone.Warning
                isWorking -> Icons.TwoTone.TaskAlt
                systemStatus.kernelVersion.isGKI() -> Icons.TwoTone.Download
                else -> Icons.TwoTone.Download
            }

            if (isClassicUi) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = isClickableStatus) {
                            onClickInstall()
                        }
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (CustomThemeConfig.showWorkingCardIcon) {
                        Surface(
                            modifier = Modifier.size(48.dp),
                            shape = CircleShape,
                            color = badgeContainerColor,
                            border = badgeBorder
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = statusIcon,
                                    contentDescription = null,
                                    tint = statusOnContainer,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(16.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        when {
                            isWorking -> {
                                val workingModeText = if (isSafeMode) {
                                    stringResource(id = R.string.safe_mode)
                                } else {
                                    stringResource(id = R.string.home_working)
                                }
                                val workingModeSurfaceText = when {
                                    systemStatus.isKernelPatchActive -> "KernelPatch"
                                    systemStatus.lkmMode == true -> "LKM"
                                    else -> "Built-in"
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    itemVerticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (CustomThemeConfig.showWorkingCardText) {
                                        Text(
                                            text = workingModeText,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                shadow = customBgTextShadow
                                            ),
                                            color = statusOnContainer,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (CustomThemeConfig.showWorkingCardMode) {
                                        LabelText(
                                            label = workingModeSurfaceText,
                                            containerColor = badgeContainerColor,
                                            contentColor = statusOnContainer,
                                            border = badgeBorder
                                        )
                                        if (systemStatus.isKernelPatchActive) {
                                            LabelText(
                                                label = "APatch",
                                                containerColor = badgeContainerColor,
                                                contentColor = statusOnContainer,
                                                border = badgeBorder
                                            )
                                        }
                                        if (isLateLoadMode) {
                                            LabelText(
                                                label = stringResource(id = R.string.jailbreak_mode),
                                                containerColor = badgeContainerColor,
                                                contentColor = statusOnContainer,
                                                border = badgeBorder
                                            )
                                        }
                                        if (machine != "aarch64") {
                                            LabelText(
                                                label = machine,
                                                containerColor = badgeContainerColor,
                                                contentColor = statusOnContainer,
                                                border = badgeBorder
                                            )
                                        }
                                    }
                                }
                                if (!isHideVersion) {
                                    Spacer(Modifier.height(4.dp))
                                    val versionDisplay = if (systemStatus.isKernelPatchActive) {
                                        systemStatus.kernelPatchVersion?.let { "KernelPatch $it" }
                                    } else {
                                        systemStatus.ksuFullVersion
                                    }
                                    versionDisplay?.let {
                                        Text(
                                            text = stringResource(R.string.home_working_version, it),
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                shadow = customBgTextShadow
                                            ),
                                            color = statusOnContainer.copy(alpha = 0.9f),
                                        )
                                    }
                                }
                            }
                            else -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = stringResource(R.string.home_not_installed),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            shadow = customBgTextShadow
                                        ),
                                        color = statusOnContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    LabelText(
                                        label = if (systemStatus.kernelVersion.isGKI()) "GKI" else "Boot Patch",
                                        containerColor = badgeContainerColor,
                                        contentColor = statusOnContainer,
                                        border = badgeBorder
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.home_click_to_install),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        shadow = customBgTextShadow
                                    ),
                                    color = statusOnContainer.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                    if (isClickableStatus) {
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.TwoTone.ChevronRight,
                            contentDescription = null,
                            tint = statusOnContainer.copy(alpha = 0.85f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            } else {
                // Default SovaSU M3 Hero Card (tall, distinct from Classic row layout, showcases custom Working bg)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 148.dp)
                        .clickable(enabled = isClickableStatus) {
                            onClickInstall()
                        }
                        .padding(horizontal = 22.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top header row: Status icon badge + mode tags + subtle chevron
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (CustomThemeConfig.showWorkingCardIcon) {
                            Surface(
                                modifier = Modifier.size(48.dp),
                                shape = MaterialTheme.shapes.large,
                                color = badgeContainerColor,
                                border = badgeBorder
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = statusIcon,
                                        contentDescription = null,
                                        tint = statusOnContainer,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.width(12.dp))
                        }

                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (CustomThemeConfig.showWorkingCardMode) {
                                if (isWorking) {
                                    val workingModeSurfaceText = when {
                                        systemStatus.isKernelPatchActive -> "KernelPatch"
                                        systemStatus.lkmMode == true -> "LKM"
                                        else -> "Built-in"
                                    }
                                    LabelText(
                                        label = workingModeSurfaceText,
                                        containerColor = badgeContainerColor,
                                        contentColor = statusOnContainer,
                                        border = badgeBorder
                                    )
                                    if (systemStatus.isKernelPatchActive) {
                                        LabelText(
                                            label = "APatch",
                                            containerColor = badgeContainerColor,
                                            contentColor = statusOnContainer,
                                            border = badgeBorder
                                        )
                                    }
                                    if (isLateLoadMode) {
                                        LabelText(
                                            label = stringResource(id = R.string.jailbreak_mode),
                                            containerColor = badgeContainerColor,
                                            contentColor = statusOnContainer,
                                            border = badgeBorder
                                        )
                                    }
                                    if (machine != "aarch64") {
                                        LabelText(
                                            label = machine,
                                            containerColor = badgeContainerColor,
                                            contentColor = statusOnContainer,
                                            border = badgeBorder
                                        )
                                    }
                                } else {
                                    LabelText(
                                        label = if (systemStatus.kernelVersion.isGKI()) "GKI 5.10+" else "Boot Patch",
                                        containerColor = badgeContainerColor,
                                        contentColor = statusOnContainer,
                                        border = badgeBorder
                                    )
                                }
                            }
                        }

                        Icon(
                            imageVector = Icons.TwoTone.ChevronRight,
                            contentDescription = null,
                            tint = statusOnContainer.copy(alpha = 0.72f),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    // Bottom hero headline + version subtitle + optional contextual actions
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        when {
                            isWorking -> {
                                val workingModeText = if (isSafeMode) {
                                    stringResource(id = R.string.safe_mode)
                                } else {
                                    stringResource(id = R.string.home_working)
                                }
                                if (CustomThemeConfig.showWorkingCardText) {
                                    Text(
                                        text = workingModeText,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            shadow = customBgTextShadow
                                        ),
                                        color = statusOnContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (!isHideVersion) {
                                    val versionDisplay = if (systemStatus.isKernelPatchActive) {
                                        systemStatus.kernelPatchVersion?.let { "KernelPatch $it" }
                                    } else {
                                        systemStatus.ksuFullVersion
                                    }
                                    versionDisplay?.let {
                                        Text(
                                            text = stringResource(R.string.home_working_version, it),
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                shadow = customBgTextShadow
                                            ),
                                            color = statusOnContainer.copy(alpha = 0.90f),
                                        )
                                    }
                                }

                                if (systemStatus.isKernelPatchActive) {
                                    Spacer(Modifier.height(6.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        FilledTonalButton(
                                            onClick = onClickKpm,
                                            shape = CustomThemeConfig.effectiveButtonShape(),
                                            colors = ButtonDefaults.filledTonalButtonColors(
                                                containerColor = badgeContainerColor,
                                                contentColor = statusOnContainer
                                            )
                                        ) {
                                            Icon(
                                                imageVector = Icons.TwoTone.Memory,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(text = "KPM")
                                        }
                                        if (!systemStatus.isApdInstalled) {
                                            Button(
                                                onClick = onClickInstallApd,
                                                shape = CustomThemeConfig.effectiveButtonShape(),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.primary,
                                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                                )
                                            ) {
                                                Icon(
                                                    imageVector = Icons.TwoTone.Download,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(text = stringResource(R.string.home_apd_install_button))
                                            }
                                        }
                                    }
                                }
                            }

                            else -> {
                                Text(
                                    text = stringResource(R.string.home_not_installed),
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        shadow = customBgTextShadow
                                    ),
                                    color = statusOnContainer,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(R.string.home_click_to_install),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        shadow = customBgTextShadow
                                    ),
                                    color = statusOnContainer.copy(alpha = 0.88f)
                                )
                                Spacer(Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Button(
                                        onClick = onClickInstall,
                                        shape = CustomThemeConfig.effectiveButtonShape(),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (hasCustomCardBg) {
                                                MaterialTheme.colorScheme.primaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.surface
                                            },
                                            contentColor = if (hasCustomCardBg) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.TwoTone.Download,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(text = stringResource(R.string.home_click_to_install))
                                    }
                                    FilledTonalButton(
                                        onClick = onClickSuperKey,
                                        shape = CustomThemeConfig.effectiveButtonShape(),
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = badgeContainerColor,
                                            contentColor = statusOnContainer
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.TwoTone.Key,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(text = "SuperKey")
                                    }
                                    if (systemStatus.kernelVersion.isGKI() && systemStatus.isSELinuxPermissive) {
                                        Button(
                                            onClick = onClickJailbreak,
                                            shape = CustomThemeConfig.effectiveButtonShape(),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.error,
                                                contentColor = MaterialTheme.colorScheme.onError
                                            )
                                        ) {
                                            Text(stringResource(R.string.home_jailbreak))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeBgmDisplayBanner(
    trackTitle: String,
    themeName: String,
    looping: Boolean,
    volumePercent: Int,
    onClick: () -> Unit = {},
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = m3CardContainerColor().copy(alpha = CardConfig.cardAlpha),
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.TwoTone.MusicNote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = trackTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val metaSubtitle = buildString {
                    if (themeName.isNotBlank()) {
                        append(themeName)
                        append(" · ")
                    }
                    append("${volumePercent}%")
                    if (looping) append(" · Loop")
                }
                Text(
                    text = metaSubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                Text(
                    text = "BGM",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
fun LearnMoreCard() {
    val uriHandler = LocalUriHandler.current
    val url = stringResource(R.string.home_learn_kernelsu_url)

    Surface(
        onClick = { uriHandler.openUri(url) },
        shape = MaterialTheme.shapes.large,
        color = m3CardContainerColor().copy(alpha = CardConfig.cardAlpha),
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.TwoTone.MenuBook,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.home_learn_kernelsu),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.home_click_to_learn_kernelsu),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(12.dp))
            Icon(
                imageVector = Icons.AutoMirrored.TwoTone.OpenInNew,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun DonateQrDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val accountNumber = "PSG263351660000037"
    val copiedMsg = stringResource(R.string.donate_account_copied, accountNumber)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .widthIn(min = 240.dp, max = 336.dp)
                .fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.donate_qr),
                    contentDescription = stringResource(R.string.home_support_title),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp)
                        .aspectRatio(948f / 1283f)
                        .clip(MaterialTheme.shapes.large)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("MoMo Account", accountNumber))
                            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                            Toast.makeText(context, copiedMsg, Toast.LENGTH_SHORT).show()
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.TwoTone.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.donate_copy_account),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    FilledTonalButton(
                        onClick = onDismiss,
                        shape = CustomThemeConfig.effectiveButtonShape(),
                    ) {
                        Text(stringResource(R.string.close), maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
fun DonateCard() {
    var showDonateDialog by remember { mutableStateOf(false) }
    if (showDonateDialog) {
        DonateQrDialog(onDismiss = { showDonateDialog = false })
    }

    Surface(
        onClick = { showDonateDialog = true },
        shape = MaterialTheme.shapes.large,
        color = m3CardContainerColor().copy(alpha = CardConfig.cardAlpha),
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.TwoTone.Favorite,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.home_support_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.home_support_content),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(12.dp))
            Icon(
                imageVector = Icons.TwoTone.QrCode2,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun InfoCard(
    systemInfo: HomeViewModel.SystemInfo,
    isSimpleMode: Boolean,
    isHideSusfsStatus: Boolean,
    isHideZygiskImplement: Boolean,
    isHideMetaModuleImplement: Boolean,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val hookType = remember { if (ksuIsValid()) Natives.getHookType() else "" }

    data class InfoEntry(
        val label: String,
        val content: String,
        val icon: ImageVector,
    )

    val entries = mutableListOf<InfoEntry>()
    entries += InfoEntry(
        stringResource(R.string.home_kernel),
        systemInfo.kernelRelease,
        Icons.TwoTone.Memory
    )
    if (!isSimpleMode) {
        entries += InfoEntry(
            stringResource(R.string.home_android_version),
            systemInfo.androidVersion,
            Icons.TwoTone.Android
        )
    }
    entries += InfoEntry(
        stringResource(R.string.home_device_model),
        systemInfo.deviceModel,
        Icons.TwoTone.PhoneAndroid
    )
    entries += InfoEntry(
        stringResource(R.string.home_manager_version),
        "${systemInfo.managerVersion.first} (${systemInfo.managerVersion.second.toInt()})",
        Icons.TwoTone.SettingsSuggest
    )
    if (!isSimpleMode && ksuIsValid()) {
        entries += InfoEntry(
            stringResource(R.string.home_hook_type),
            hookType,
            Icons.TwoTone.Link
        )
    }
    if (!isSimpleMode && systemInfo.managersList != null) {
        val signatureMap = systemInfo.managersList.managers.groupBy { it.signatureIndex }
        val managersText = buildString {
            signatureMap.toSortedMap().forEach { (signatureIndex, managers) ->
                append(managers.joinToString(", ") { "UID: ${it.uid}" })
                append(" ")
                append(
                    when (signatureIndex) {
                        0 -> "(${stringResource(R.string.app_name)})"
                        255 -> "(${stringResource(R.string.dynamic_managerature)})"
                        else -> if (signatureIndex >= 1) "(${
                            stringResource(R.string.signature_index, signatureIndex)
                        })" else "(${stringResource(R.string.unknown_signature)})"
                    }
                )
                append(" | ")
            }
        }.trimEnd(' ', '|')
        entries += InfoEntry(
            stringResource(R.string.multi_manager_list),
            managersText.ifEmpty { stringResource(R.string.no_active_manager) },
            Icons.TwoTone.Group
        )
    }
    entries += InfoEntry(
        stringResource(R.string.home_selinux_status),
        systemInfo.selinuxStatus,
        Icons.TwoTone.Security
    )
    val seccompDisplay = when (systemInfo.seccompStatus) {
        -1 -> stringResource(R.string.seccomp_status_not_supported)
        0 -> stringResource(R.string.seccomp_status_disabled)
        1 -> stringResource(R.string.seccomp_status_strict)
        2 -> stringResource(R.string.seccomp_status_filter)
        else -> stringResource(R.string.seccomp_status_unknown)
    }
    entries += InfoEntry(
        stringResource(R.string.home_seccomp_status),
        seccompDisplay,
        Icons.TwoTone.LocalPolice
    )
    if (!isHideZygiskImplement && !isSimpleMode && systemInfo.zygiskImplement.isNotEmpty() && systemInfo.zygiskImplement != "None") {
        entries += InfoEntry(
            stringResource(R.string.home_zygisk_implement),
            systemInfo.zygiskImplement,
            Icons.TwoTone.Adb
        )
    }
    if (!isHideMetaModuleImplement && !isSimpleMode && systemInfo.metaModuleImplement.isNotEmpty() && systemInfo.metaModuleImplement != "None") {
        entries += InfoEntry(
            stringResource(R.string.home_meta_module_implement),
            systemInfo.metaModuleImplement,
            Icons.TwoTone.Extension
        )
    }
    if (!isSimpleMode && !isHideSusfsStatus && systemInfo.susfsEnabled && systemInfo.susfsVersion.isNotEmpty()) {
        entries += InfoEntry(
            stringResource(R.string.home_susfs_version),
            systemInfo.susfsVersion,
            Icons.TwoTone.Storage
        )
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = m3CardContainerColor().copy(alpha = CardConfig.cardAlpha),
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
        ) {
            entries.forEachIndexed { index, entry ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = {},
                            onLongClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText(entry.label, entry.content))
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                Toast.makeText(context, "${entry.label}: ${entry.content}", Toast.LENGTH_SHORT).show()
                            }
                        )
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = entry.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = entry.content,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            softWrap = true
                        )
                    }
                }
                if (index < entries.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 56.dp, end = 20.dp),
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                    )
                }
            }
        }
    }
}

fun getManagerVersion(context: Context): Pair<String, Long> {
    val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)!!
    val versionCode = PackageInfoCompat.getLongVersionCode(packageInfo)
    return Pair(packageInfo.versionName!!, versionCode)
}

@Composable
private fun BakaSuStatusCard(
    systemStatus: HomeViewModel.SystemStatus,
    systemInfo: HomeViewModel.SystemInfo,
    onClickInstall: () -> Unit = {},
    onClickSuperKey: () -> Unit = {},
    onClickKpm: () -> Unit = {},
    onClickInstallApd: () -> Unit = {},
    onClickJailbreak: () -> Unit = {},
) {
    val isSafeMode = remember { Natives.isSafeMode } || anhiutangerinee.kittisu.KernelPatchManager.isSafeMode
    val isLateLoadMode = remember { Natives.isLateLoadMode }
    val machine = remember { Os.uname().machine }
    val isWorking = systemStatus.ksuVersion != null || systemStatus.isKernelPatchActive
    val cardShape = RoundedCornerShape(16.dp)

    androidx.compose.runtime.CompositionLocalProvider(
        LocalSegmentedItemShape provides cardShape
    ) {
        when {
            isWorking -> {
                val workingModeText = if (isSafeMode) {
                    stringResource(id = R.string.safe_mode)
                } else {
                    stringResource(id = R.string.home_working)
                }
                val workingModeSurfaceText = when {
                    systemStatus.isKernelPatchActive -> "KernelPatch"
                    systemStatus.lkmMode == true -> "LKM"
                    else -> "Built-in"
                }

                SettingsBaseWidget(
                    icon = Icons.TwoTone.TaskAlt,
                    iconSize = 18.dp,
                    title = workingModeText,
                    description = stringResource(
                        R.string.home_short_info,
                        systemInfo.superuserCount,
                        systemInfo.moduleCount
                    ),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleRowContent = {
                        Spacer(Modifier.width(8.dp))
                        LabelText(
                            label = workingModeSurfaceText,
                            containerColor = MaterialTheme.colorScheme.primary,
                        )
                        if (systemStatus.isKernelPatchActive) {
                            Spacer(Modifier.width(6.dp))
                            LabelText(
                                label = "APatch",
                                containerColor = MaterialTheme.colorScheme.primary,
                            )
                        }
                        if (isLateLoadMode) {
                            Spacer(Modifier.width(6.dp))
                            LabelText(
                                label = stringResource(id = R.string.jailbreak_mode),
                                containerColor = MaterialTheme.colorScheme.primary,
                            )
                        }
                        if (machine != "aarch64") {
                            Spacer(Modifier.width(6.dp))
                            LabelText(
                                label = machine,
                                containerColor = MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                    descriptionColumnContent = if (systemStatus.isKernelPatchActive) {
                        {
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = onClickKpm) {
                                    Text("KPM")
                                }
                                if (!systemStatus.isApdInstalled) {
                                    Button(onClick = onClickInstallApd) {
                                        Text(stringResource(R.string.home_apd_install_button))
                                    }
                                }
                            }
                        }
                    } else null,
                    onClick = { onClickInstall() },
                    onLongClick = null
                )
            }

            else -> {
                SettingsBaseWidget(
                    icon = if (systemStatus.kernelVersion.isGKI()) Icons.TwoTone.Warning else Icons.TwoTone.Block,
                    iconSize = 18.dp,
                    isError = true,
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    title = stringResource(R.string.home_not_installed),
                    description = stringResource(R.string.home_click_to_install),
                    onClick = { onClickInstall() },
                    onLongClick = null,
                    trailingContent = {
                        if (systemStatus.kernelVersion.isGKI() && systemStatus.isSELinuxPermissive) {
                            Button(
                                onClick = onClickJailbreak,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError,
                                ),
                            ) {
                                Text(stringResource(R.string.home_jailbreak))
                            }
                        } else {
                            TextButton(onClick = onClickSuperKey) {
                                Text("SuperKey")
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun BakaSuInfoCard(
    systemStatus: HomeViewModel.SystemStatus,
    systemInfo: HomeViewModel.SystemInfo,
    isSimpleMode: Boolean,
    isHideSusfsStatus: Boolean,
    isHideZygiskImplement: Boolean,
    isHideMetaModuleImplement: Boolean,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val hookType = remember { if (ksuIsValid()) Natives.getHookType() else "" }
    val managersList = systemInfo.managersList

    fun copyInfo(label: String, value: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText(label, value))
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        Toast.makeText(context, "$label: $value", Toast.LENGTH_SHORT).show()
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        SegmentedColumn(
            title = stringResource(R.string.home_version_info),
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
        ) {
            item {
                val label = stringResource(R.string.home_device_model)
                SettingsBaseWidget(
                    icon = Icons.TwoTone.Smartphone,
                    iconPlaceholder = false,
                    title = label,
                    description = systemInfo.deviceModel,
                    onClick = null,
                    onLongClick = { copyInfo(label, systemInfo.deviceModel) }
                )
            }

            item {
                val label = stringResource(R.string.home_kernel)
                SettingsBaseWidget(
                    icon = Icons.TwoTone.DeveloperBoard,
                    iconPlaceholder = false,
                    title = label,
                    description = systemInfo.kernelRelease,
                    onClick = null,
                    onLongClick = { copyInfo(label, systemInfo.kernelRelease) }
                )
            }

            item(visible = !isSimpleMode) {
                val label = stringResource(R.string.home_android_version)
                SettingsBaseWidget(
                    icon = Icons.TwoTone.Android,
                    iconPlaceholder = false,
                    title = label,
                    description = systemInfo.androidVersion,
                    onClick = null,
                    onLongClick = { copyInfo(label, systemInfo.androidVersion) }
                )
            }

            item(visible = systemStatus.isManager && !systemStatus.ksuFullVersion.isNullOrBlank()) {
                val label = stringResource(R.string.home_kernel_version)
                val value = systemStatus.ksuFullVersion.orEmpty()
                SettingsBaseWidget(
                    icon = Icons.TwoTone.Memory,
                    iconPlaceholder = false,
                    title = label,
                    description = value,
                    onClick = null,
                    onLongClick = { copyInfo(label, value) }
                )
            }

            item {
                val label = stringResource(R.string.home_manager_version)
                val value = "${systemInfo.managerVersion.first} (${systemInfo.managerVersion.second.toInt()})"
                SettingsBaseWidget(
                    icon = Icons.TwoTone.Tag,
                    iconPlaceholder = false,
                    title = label,
                    description = value,
                    onClick = null,
                    onLongClick = { copyInfo(label, value) }
                )
            }

            item(visible = !isSimpleMode && !isHideSusfsStatus && systemInfo.susfsEnabled && systemInfo.susfsVersion.isNotEmpty()) {
                val label = stringResource(R.string.home_susfs_version)
                SettingsBaseWidget(
                    icon = Icons.TwoTone.Settings,
                    iconPlaceholder = false,
                    title = label,
                    description = systemInfo.susfsVersion,
                    onClick = null,
                    onLongClick = { copyInfo(label, systemInfo.susfsVersion) }
                )
            }
        }

        SegmentedColumn(
            title = stringResource(R.string.home_status_info),
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
        ) {
            item {
                val label = stringResource(R.string.home_selinux_status)
                SettingsBaseWidget(
                    icon = Icons.TwoTone.Security,
                    iconPlaceholder = false,
                    title = label,
                    description = systemInfo.selinuxStatus,
                    onClick = null,
                    onLongClick = { copyInfo(label, systemInfo.selinuxStatus) }
                )
            }

            item {
                val seccompDisplay = when (systemInfo.seccompStatus) {
                    -1 -> stringResource(R.string.seccomp_status_not_supported)
                    0 -> stringResource(R.string.seccomp_status_disabled)
                    1 -> stringResource(R.string.seccomp_status_strict)
                    2 -> stringResource(R.string.seccomp_status_filter)
                    else -> stringResource(R.string.seccomp_status_unknown)
                }
                val label = stringResource(R.string.home_seccomp_status)
                SettingsBaseWidget(
                    icon = Icons.TwoTone.FilterList,
                    iconPlaceholder = false,
                    title = label,
                    description = seccompDisplay,
                    onClick = null,
                    onLongClick = { copyInfo(label, seccompDisplay) }
                )
            }

            item(visible = !isSimpleMode && managersList != null) {
                val signatureMap = managersList?.managers.orEmpty().groupBy { it.signatureIndex }
                val managersText = buildString {
                    signatureMap.toSortedMap().forEach { (signatureIndex, managers) ->
                        append(managers.joinToString(", ") { "UID: ${it.uid}" })
                        append(" ")
                        append(
                            when (signatureIndex) {
                                0 -> "(${stringResource(R.string.app_name)})"
                                255 -> "(${stringResource(R.string.dynamic_managerature)})"
                                else -> if (signatureIndex >= 1) {
                                    "(${stringResource(R.string.signature_index, signatureIndex)})"
                                } else {
                                    "(${stringResource(R.string.unknown_signature)})"
                                }
                            }
                        )
                        append(" | ")
                    }
                }.trimEnd(' ', '|').ifEmpty { stringResource(R.string.no_active_manager) }
                val label = stringResource(R.string.multi_manager_list)
                SettingsBaseWidget(
                    icon = Icons.TwoTone.Group,
                    iconPlaceholder = false,
                    title = label,
                    description = managersText,
                    onClick = null,
                    onLongClick = { copyInfo(label, managersText) }
                )
            }

            item(visible = !isSimpleMode && ksuIsValid() && hookType.isNotEmpty()) {
                val label = stringResource(R.string.home_hook_type)
                SettingsBaseWidget(
                    icon = Icons.TwoTone.Tune,
                    iconPlaceholder = false,
                    title = label,
                    description = hookType,
                    onClick = null,
                    onLongClick = { copyInfo(label, hookType) }
                )
            }

            item(visible = !isHideZygiskImplement && !isSimpleMode && systemInfo.zygiskImplement.isNotEmpty() && systemInfo.zygiskImplement != "None") {
                val label = stringResource(R.string.home_zygisk_implement)
                SettingsBaseWidget(
                    icon = Icons.TwoTone.Extension,
                    iconPlaceholder = false,
                    title = label,
                    description = systemInfo.zygiskImplement,
                    onClick = null,
                    onLongClick = { copyInfo(label, systemInfo.zygiskImplement) }
                )
            }

            item(visible = !isHideMetaModuleImplement && !isSimpleMode && systemInfo.metaModuleImplement.isNotEmpty() && systemInfo.metaModuleImplement != "None") {
                val label = stringResource(R.string.home_meta_module_implement)
                SettingsBaseWidget(
                    icon = Icons.TwoTone.Extension,
                    iconPlaceholder = false,
                    title = label,
                    description = systemInfo.metaModuleImplement,
                    onClick = null,
                    onLongClick = { copyInfo(label, systemInfo.metaModuleImplement) }
                )
            }
        }
    }
}

@Composable
private fun BakaSuDonateCard() {
    var showDonateDialog by remember { mutableStateOf(false) }
    if (showDonateDialog) {
        DonateQrDialog(onDismiss = { showDonateDialog = false })
    }
    SegmentedColumn(
        modifier = Modifier.fillMaxWidth(),
        title = stringResource(R.string.home_support_title),
        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
    ) {
        item {
            SettingsBaseWidget(
                icon = Icons.TwoTone.VolunteerActivism,
                iconPlaceholder = false,
                title = stringResource(R.string.home_support_title),
                description = stringResource(R.string.home_support_content),
                onClick = { showDonateDialog = true },
                onLongClick = null
            )
        }
    }
}

@Composable
private fun BakaSuLearnMoreCard() {
    val uriHandler = LocalUriHandler.current
    val url = stringResource(R.string.home_learn_kernelsu_url)
    SegmentedColumn(
        modifier = Modifier.fillMaxWidth(),
        title = stringResource(R.string.learn_more),
        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
    ) {
        item {
            SettingsBaseWidget(
                icon = Icons.AutoMirrored.TwoTone.MenuBook,
                iconPlaceholder = false,
                title = stringResource(R.string.home_learn_kernelsu),
                description = stringResource(R.string.home_click_to_learn_kernelsu),
                onClick = { uriHandler.openUri(url) },
                onLongClick = null
            )
        }
    }
}

@Preview
@Composable
private fun StatusCardPreview() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        StatusCard(
            HomeViewModel.SystemStatus(
                isManager = true,
                ksuVersion = 1,
                lkmMode = null,
                kernelVersion = KernelVersion(5, 10, 101),
                isRootAvailable = true
            )
        )

        StatusCard(
            HomeViewModel.SystemStatus(
                isManager = true,
                ksuVersion = 30000,
                lkmMode = true,
                kernelVersion = KernelVersion(5, 10, 101),
                isRootAvailable = true
            )
        )

        StatusCard(
            HomeViewModel.SystemStatus(
                isManager = false,
                ksuVersion = null,
                lkmMode = true,
                kernelVersion = KernelVersion(5, 10, 101),
                isRootAvailable = false
            )
        )

        StatusCard(
            HomeViewModel.SystemStatus(
                isManager = false,
                ksuVersion = null,
                lkmMode = false,
                kernelVersion = KernelVersion(4, 10, 101),
                isRootAvailable = false
            )
        )
    }
}
