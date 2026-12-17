package anhiutangerinee.kittisu.ui.screen.main

import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.system.OsConstants
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.twotone.Undo
import androidx.compose.material.icons.automirrored.twotone.Article
import androidx.compose.material.icons.twotone.Adb
import androidx.compose.material.icons.twotone.BookmarkBorder
import androidx.compose.material.icons.twotone.BugReport
import androidx.compose.material.icons.twotone.Code
import androidx.compose.material.icons.twotone.Delete
import androidx.compose.material.icons.twotone.DeleteForever
import androidx.compose.material.icons.twotone.Fence
import androidx.compose.material.icons.twotone.FolderOff
import androidx.compose.material.icons.twotone.Info
import androidx.compose.material.icons.twotone.Memory
import androidx.compose.material.icons.twotone.NewReleases
import androidx.compose.material.icons.twotone.NotificationsActive
import androidx.compose.material.icons.twotone.ColorLens
import androidx.compose.material.icons.twotone.Palette
import androidx.compose.material.icons.twotone.Policy
import androidx.compose.material.icons.twotone.RadioButtonChecked
import androidx.compose.material.icons.twotone.RadioButtonUnchecked
import androidx.compose.material.icons.twotone.Save
import androidx.compose.material.icons.twotone.Security
import androidx.compose.material.icons.twotone.Settings
import androidx.compose.material.icons.twotone.Share
import androidx.compose.material.icons.twotone.Terminal
import androidx.compose.material.icons.twotone.Update
import androidx.compose.material.icons.twotone.ElectricalServices
import androidx.compose.material.icons.twotone.FolderDelete
import androidx.compose.material.icons.twotone.RemoveCircle
import androidx.compose.material.icons.twotone.RemoveModerator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.core.content.edit
import com.maxkeppeker.sheets.core.models.base.IconSource
import com.maxkeppeler.sheets.list.models.ListOption
import anhiutangerinee.kittisu.BuildConfig
import anhiutangerinee.kittisu.Natives
import anhiutangerinee.kittisu.R
import anhiutangerinee.kittisu.data.update.UpdateChannel
import anhiutangerinee.kittisu.ksuApp
import anhiutangerinee.kittisu.magica.BootCompletedReceiver
import anhiutangerinee.kittisu.ui.component.ConfirmResult
import anhiutangerinee.kittisu.ui.component.DialogHandle
import anhiutangerinee.kittisu.ui.component.SwipeableSnackbarHost
import anhiutangerinee.kittisu.ui.component.ksuIsValid
import anhiutangerinee.kittisu.ui.component.rememberConfirmDialog
import anhiutangerinee.kittisu.ui.component.rememberCustomDialog
import anhiutangerinee.kittisu.ui.component.rememberLoadingDialog
import anhiutangerinee.kittisu.ui.component.settings.SegmentedColumn
import anhiutangerinee.kittisu.ui.component.settings.SettingsBaseWidget
import anhiutangerinee.kittisu.ui.component.settings.SettingsDropdownWidget
import anhiutangerinee.kittisu.ui.component.settings.SettingsJumpPageWidget
import anhiutangerinee.kittisu.ui.component.settings.SettingsSwitchWidget
import anhiutangerinee.kittisu.ui.navigation.LocalNavigator
import anhiutangerinee.kittisu.ui.navigation.Route
import anhiutangerinee.kittisu.ui.screen.FlashIt
import anhiutangerinee.kittisu.ui.theme.CardConfig
import anhiutangerinee.kittisu.ui.theme.ThemeConfig
import anhiutangerinee.kittisu.ui.theme.blurEffect
import anhiutangerinee.kittisu.ui.theme.blurSource
import anhiutangerinee.kittisu.ui.util.LocalSnackbarHost
import anhiutangerinee.kittisu.ui.util.BootRecoveryState
import anhiutangerinee.kittisu.ui.util.SettingsFeatureBatch
import anhiutangerinee.kittisu.ui.util.backupModules
import anhiutangerinee.kittisu.ui.util.execKsud
import anhiutangerinee.kittisu.ui.util.getBugreportFile
import anhiutangerinee.kittisu.ui.util.getBootRecoveryState
import anhiutangerinee.kittisu.ui.util.inspectModuleBackup
import anhiutangerinee.kittisu.ui.util.loadSettingsFeatureBatch
import anhiutangerinee.kittisu.ui.util.restoreModules
import anhiutangerinee.kittisu.ui.util.resetBootRecovery
import anhiutangerinee.kittisu.ui.webui.WebUIActivity
import androidx.core.net.toUri
import com.topjohnwu.superuser.ShellUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * @author ShirkNeko
 * @date 2025/9/29.
 */
private val SPACING_MEDIUM = 8.dp
private val SPACING_LARGE = 16.dp

private data class SettingsLoadedState(
    val batch: SettingsFeatureBatch = SettingsFeatureBatch(),
    val isKernelUmountEnabled: Boolean = false,
    val isSuEnabled: Boolean = true,
    val isSuLogEnabled: Boolean = false,
    val isSelinuxHideEnabled: Boolean = false,
    val isDefaultUmountModules: Boolean = true,
    val isLateLoadMode: Boolean = false,
    val isLkmMode: Boolean = false,
)

private object SettingsStateCache {
    @Volatile
    var cached: SettingsLoadedState? = null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsPage(bottomPadding: Dp) {
    val navigator = LocalNavigator.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val snackBarHost = LocalSnackbarHost.current
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
    Scaffold(
        modifier = Modifier
            .widthIn(max = 920.dp)
            .fillMaxSize(),
        topBar = {
            TopBar(scrollBehavior = scrollBehavior)
        },
        snackbarHost = {
            SwipeableSnackbarHost(
                modifier = Modifier.padding(bottom = bottomPadding),
                hostState = snackBarHost
            )
        },
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
    ) { innerPadding ->
        val loadingDialog = rememberLoadingDialog()
        var showBottomsheet by remember { mutableStateOf(false) }
        val logSaved = stringResource(R.string.log_saved)
        val bugreportOpFailed = stringResource(R.string.operation_failed)
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        val exportBugreportLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/gzip")
        ) { uri: Uri? ->
            if (uri == null) return@rememberLauncherForActivityResult
            scope.launch(Dispatchers.IO) {
                loadingDialog.show()
                val message = try {
                    val output = context.contentResolver.openOutputStream(uri)
                        ?: error("Failed to open output stream for $uri")
                    output.use { out ->
                        getBugreportFile(context).inputStream().use { input ->
                            input.copyTo(out)
                        }
                    }
                    logSaved
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    e.message?.let { "$bugreportOpFailed: $it" } ?: bugreportOpFailed
                } finally {
                    loadingDialog.hide()
                }
                snackBarHost.showSnackbar(message)
            }
        }
        val moduleOperationFailed = stringResource(R.string.operation_failed)
        val moduleRestoreComplete = stringResource(R.string.module_restore_complete)
        var pendingRestoreArchive by remember { mutableStateOf<File?>(null) }
        var availableRestoreModules by remember { mutableStateOf(emptyList<String>()) }
        var selectedRestoreModules by remember { mutableStateOf(emptySet<String>()) }

        val initialCached = remember { SettingsStateCache.cached }
        var settingsState by remember { mutableStateOf(initialCached ?: SettingsLoadedState()) }
        var showBootRecoveryDialog by remember { mutableStateOf(false) }

        var isKernelUmountEnabled by remember { mutableStateOf(settingsState.isKernelUmountEnabled) }
        var suCompatMode by remember {
            mutableIntStateOf(
                settingsState.batch.suPersistValue?.let { v ->
                    if (v == 0L) 2 else if (!settingsState.isSuEnabled) 1 else 0
                } ?: if (!settingsState.isSuEnabled) 1 else 0
            )
        }
        var isAdbRootEnabled by remember { mutableStateOf(settingsState.batch.adbRootEnabled) }
        var isShellSuAdbOnlyEnabled by remember { mutableStateOf(settingsState.batch.shellSuAdbOnlyEnabled) }
        var isSuLogEnabled by remember { mutableStateOf(settingsState.isSuLogEnabled) }
        var isSelinuxHideEnabled by remember { mutableStateOf(settingsState.isSelinuxHideEnabled) }
        var umountChecked by remember { mutableStateOf(settingsState.isDefaultUmountModules) }
        var bootRecoveryState by remember { mutableStateOf(settingsState.batch.bootRecoveryState) }

        val ksuValid = remember(anhiutangerinee.kittisu.KernelPatchManager.isKernelPatchActive) { ksuIsValid() }
        val ksuNativeValid = remember { anhiutangerinee.kittisu.ui.component.isKsuNativeValid() }

        LaunchedEffect(Unit) {
            if (SettingsStateCache.cached != null) return@LaunchedEffect
            val loaded = withContext(Dispatchers.IO) {
                val batch = loadSettingsFeatureBatch()
                SettingsLoadedState(
                    batch = batch,
                    isKernelUmountEnabled = runCatching { Natives.isKernelUmountEnabled() }.getOrDefault(false),
                    isSuEnabled = runCatching { Natives.isSuEnabled() }.getOrDefault(true),
                    isSuLogEnabled = runCatching { Natives.isSuLogEnabled() }.getOrDefault(false),
                    isSelinuxHideEnabled = runCatching { Natives.isSelinuxHideEnabled() }.getOrDefault(false),
                    isDefaultUmountModules = runCatching { Natives.isDefaultUmountModules() }.getOrDefault(true),
                    isLateLoadMode = runCatching { Natives.isLateLoadMode }.getOrDefault(false),
                    isLkmMode = runCatching { Natives.isLkmMode }.getOrDefault(false),
                )
            }
            SettingsStateCache.cached = loaded
            settingsState = loaded
            isKernelUmountEnabled = loaded.isKernelUmountEnabled
            suCompatMode = loaded.batch.suPersistValue?.let { v ->
                if (v == 0L) 2 else if (!loaded.isSuEnabled) 1 else 0
            } ?: if (!loaded.isSuEnabled) 1 else 0
            isAdbRootEnabled = loaded.batch.adbRootEnabled
            isShellSuAdbOnlyEnabled = loaded.batch.shellSuAdbOnlyEnabled
            isSuLogEnabled = loaded.isSuLogEnabled
            isSelinuxHideEnabled = loaded.isSelinuxHideEnabled
            umountChecked = loaded.isDefaultUmountModules
            bootRecoveryState = loaded.batch.bootRecoveryState
        }
        val exportModulesLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/x-tar")
        ) { uri: Uri? ->
            if (uri == null) return@rememberLauncherForActivityResult
            scope.launch(Dispatchers.IO) {
                val archive = File(context.cacheDir, "kittisu-modules.tar")
                val success = backupModules(archive.absolutePath)
                if (success) {
                    context.contentResolver.openOutputStream(uri)?.use { output ->
                        archive.inputStream().use { it.copyTo(output) }
                    }
                }
                archive.delete()
                snackBarHost.showSnackbar(if (success) logSaved else moduleOperationFailed)
            }
        }
        val restoreModulesLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->
            if (uri == null) return@rememberLauncherForActivityResult
            scope.launch(Dispatchers.IO) {
                val archive = File(context.cacheDir, "kittisu-modules-restore.tar")
                val copied = runCatching {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        archive.outputStream().use { input.copyTo(it) }
                    } ?: error("cannot open module backup")
                }.isSuccess
                val modules = if (copied) inspectModuleBackup(archive.absolutePath) else null
                withContext(Dispatchers.Main) {
                    if (modules.isNullOrEmpty()) {
                        archive.delete()
                        snackBarHost.showSnackbar(moduleOperationFailed)
                    } else {
                        pendingRestoreArchive = archive
                        availableRestoreModules = modules
                        selectedRestoreModules = modules.toSet()
                    }
                }
            }
        }

        pendingRestoreArchive?.let { archive ->
            AlertDialog(
                onDismissRequest = {
                    archive.delete()
                    pendingRestoreArchive = null
                },
                title = { Text(stringResource(R.string.module_restore_select)) },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        availableRestoreModules.forEach { id ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedRestoreModules = if (id in selectedRestoreModules) {
                                            selectedRestoreModules - id
                                        } else {
                                            selectedRestoreModules + id
                                        }
                                    },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = id in selectedRestoreModules,
                                    onCheckedChange = null
                                )
                                Text(id)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = selectedRestoreModules.isNotEmpty(),
                        onClick = {
                            val selected = selectedRestoreModules
                            pendingRestoreArchive = null
                            scope.launch(Dispatchers.IO) {
                                val success = restoreModules(archive.absolutePath, selected)
                                archive.delete()
                                snackBarHost.showSnackbar(
                                    if (success) moduleRestoreComplete else moduleOperationFailed
                                )
                            }
                        }
                    ) { Text(stringResource(R.string.restore)) }
                },
                dismissButton = {
                    TextButton(onClick = {
                        archive.delete()
                        pendingRestoreArchive = null
                    }) { Text(stringResource(android.R.string.cancel)) }
                }
            )
        }

        if (showBootRecoveryDialog) {
            val state = bootRecoveryState
            AlertDialog(
                onDismissRequest = { showBootRecoveryDialog = false },
                title = { Text(stringResource(R.string.boot_recovery)) },
                text = {
                    Text(
                        if (state == null || state.modules.isEmpty()) {
                            stringResource(R.string.boot_recovery_empty)
                        } else {
                            stringResource(
                                R.string.boot_recovery_details,
                                state.failures,
                                state.modules.joinToString("\n"),
                            )
                        }
                    )
                },
                confirmButton = {
                    TextButton(
                        enabled = state != null && (state.failures > 0 || state.modules.isNotEmpty()),
                        onClick = {
                            scope.launch(Dispatchers.IO) {
                                if (resetBootRecovery()) {
                                    val state = getBootRecoveryState()
                                    withContext(Dispatchers.Main) { bootRecoveryState = state }
                                }
                            }
                            showBootRecoveryDialog = false
                        }
                    ) { Text(stringResource(R.string.boot_recovery_reset)) }
                },
                dismissButton = {
                    TextButton(onClick = { showBootRecoveryDialog = false }) {
                        Text(stringResource(android.R.string.cancel))
                    }
                }
            )
        }

        LazyColumn(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding())
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .blurSource(),
            contentPadding = PaddingValues(
                top = 5.dp,
                start = 0.dp,
                end = 0.dp,
                bottom = innerPadding.calculateBottomPadding() + bottomPadding + 15.dp
            )
        ) {
            // 配置卡片 (KernelSU kernel features only)
            if (ksuNativeValid) {
                item {
                    val modeItems = listOf(
                        stringResource(id = R.string.settings_mode_default),
                        stringResource(id = R.string.settings_mode_disable_until_reboot),
                        stringResource(id = R.string.settings_mode_disable_always),
                    )
                    val batch = settingsState.batch

                    SegmentedColumn(
                        title = stringResource(R.string.configuration),
                        content = {
                            item {
                                // 配置文件模板入口
                                SettingsJumpPageWidget(
                                    icon = Icons.TwoTone.Fence,
                                    title = stringResource(R.string.settings_profile_template),
                                    description = stringResource(R.string.settings_profile_template_summary),
                                    onClick = {
                                        navigator.push(Route.AppProfileTemplate)
                                    }
                                )
                            }

                            item {
                                val suStatus = batch.suStatus
                                val suSummary = when (suStatus) {
                                    "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
                                    "managed" -> stringResource(id = R.string.feature_status_managed_summary)
                                    else -> stringResource(id = R.string.settings_sucompat_summary)
                                }
                                SettingsDropdownWidget(
                                    icon = Icons.TwoTone.RemoveModerator,
                                    title = stringResource(id = R.string.settings_sucompat),
                                    description = suSummary,
                                    items = modeItems,
                                    enabled = suStatus == "supported",
                                    selectedIndex = suCompatMode,
                                    onSelectedIndexChange = { index ->
                                        scope.launch(Dispatchers.IO) {
                                            val ok = when (index) {
                                                // Default: enable and save to persist
                                                0 -> if (Natives.setSuEnabled(true)) {
                                                    execKsud("feature save", true)
                                                    prefs.edit { putInt("su_compat_mode", 0) }
                                                    true
                                                } else false

                                                // Temporarily disable: save enabled state first, then disable
                                                1 -> if (Natives.setSuEnabled(true)) {
                                                    execKsud("feature save", true)
                                                    if (Natives.setSuEnabled(false)) {
                                                        prefs.edit { putInt("su_compat_mode", 0) }
                                                        true
                                                    } else false
                                                } else false

                                                // Permanently disable: disable and save
                                                2 -> if (Natives.setSuEnabled(false)) {
                                                    execKsud("feature save", true)
                                                    prefs.edit { putInt("su_compat_mode", 2) }
                                                    true
                                                } else false

                                                else -> false
                                            }
                                            if (ok) {
                                                withContext(Dispatchers.Main) {
                                                    suCompatMode = index
                                                    SettingsStateCache.cached = SettingsStateCache.cached?.copy(
                                                        isSuEnabled = index == 0,
                                                        batch = settingsState.batch.copy(
                                                            suPersistValue = if (index == 2) 0L else 1L
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                )
                            }

                            item {
                                val umountStatus = batch.umountStatus
                                val umountSummary = when (umountStatus) {
                                    "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
                                    "managed" -> stringResource(id = R.string.feature_status_managed_summary)
                                    else -> stringResource(id = R.string.settings_kernel_umount_summary)
                                }
                                SettingsSwitchWidget(
                                    icon = Icons.TwoTone.RemoveCircle,
                                    title = stringResource(id = R.string.settings_kernel_umount),
                                    description = umountSummary,
                                    enabled = umountStatus == "supported",
                                    checked = isKernelUmountEnabled,
                                    onCheckedChange = { checked ->
                                        scope.launch(Dispatchers.IO) {
                                            if (Natives.setKernelUmountEnabled(checked)) {
                                                execKsud("feature save", true)
                                                withContext(Dispatchers.Main) {
                                                    isKernelUmountEnabled = checked
                                                    SettingsStateCache.cached = SettingsStateCache.cached?.copy(
                                                        isKernelUmountEnabled = checked
                                                    )
                                                }
                                            }
                                        }
                                    }
                                )
                            }

                            item(
                                visible = settingsState.isLateLoadMode
                            ) {
                                var savedAutoJailbreakStatus by rememberSaveable {
                                    mutableStateOf(
                                        prefs.getBoolean("auto_jailbreak", false)
                                    )
                                }

                                SettingsSwitchWidget(
                                    icon = Icons.TwoTone.ElectricalServices,
                                    title = stringResource(id = R.string.settings_auto_jailbreak),
                                    description = stringResource(id = R.string.settings_auto_jailbreak_summary),
                                    checked = savedAutoJailbreakStatus,
                                    onCheckedChange = { value ->
                                        runCatching {
                                            ksuApp.packageManager.setComponentEnabledSetting(
                                                ComponentName(
                                                    ksuApp,
                                                    BootCompletedReceiver::class.java
                                                ),
                                                if (value) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                                                PackageManager.DONT_KILL_APP
                                            )
                                        }.onFailure {
                                            Log.e(
                                                "Settings",
                                                "failed to change boot receiver state to $value",
                                                it
                                            )
                                        }
                                        prefs.edit {
                                            putBoolean("auto_jailbreak", value)
                                        }
                                        savedAutoJailbreakStatus = value
                                    }
                                )
                            }

                            item(
                                visible = Build.VERSION.SDK_INT > Build.VERSION_CODES.Q
                            ) {
                                val adbRootStatus = batch.adbRootStatus
                                val adbRootSummary = when (adbRootStatus) {
                                    "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
                                    "managed" -> stringResource(id = R.string.feature_status_managed_summary)
                                    else -> stringResource(id = R.string.settings_adb_root_summary)
                                }

                                SettingsSwitchWidget(
                                    icon = Icons.TwoTone.Adb,
                                    title = stringResource(id = R.string.settings_adb_root),
                                    description = adbRootSummary,
                                    checked = isAdbRootEnabled,
                                    enabled = adbRootStatus == "supported",
                                    onCheckedChange = { checked ->
                                        isAdbRootEnabled = checked
                                        scope.launch(Dispatchers.IO) {
                                            if (execKsud("feature set adb_root ${if (checked) 1 else 0}", true)) {
                                                runCatching { ShellUtils.fastCmd("setprop ctl.restart adbd") }
                                                execKsud("feature save", true)
                                                withContext(Dispatchers.Main) {
                                                    SettingsStateCache.cached = SettingsStateCache.cached?.copy(
                                                        batch = settingsState.batch.copy(adbRootEnabled = checked)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                )
                            }

                            item {
                                val shellSuAdbOnlyStatus = batch.shellSuAdbOnlyStatus
                                val shellSuAdbOnlySummary = when (shellSuAdbOnlyStatus) {
                                    "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
                                    "managed" -> stringResource(id = R.string.feature_status_managed_summary)
                                    else -> stringResource(id = R.string.settings_shell_su_adb_only_summary)
                                }

                                SettingsSwitchWidget(
                                    icon = Icons.TwoTone.Security,
                                    title = stringResource(id = R.string.settings_shell_su_adb_only),
                                    description = shellSuAdbOnlySummary,
                                    checked = isShellSuAdbOnlyEnabled,
                                    enabled = shellSuAdbOnlyStatus == "supported",
                                    onCheckedChange = { checked ->
                                        scope.launch(Dispatchers.IO) {
                                            if (execKsud("feature set shell_su_adb_only ${if (checked) 1 else 0}", true)) {
                                                execKsud("feature save", true)
                                                withContext(Dispatchers.Main) {
                                                    isShellSuAdbOnlyEnabled = checked
                                                    SettingsStateCache.cached = SettingsStateCache.cached?.copy(
                                                        batch = settingsState.batch.copy(shellSuAdbOnlyEnabled = checked)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                )
                            }

                            item {
                                val sulogStatus = batch.sulogStatus
                                val sulogSummary = when (sulogStatus) {
                                    "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
                                    "managed" -> stringResource(id = R.string.feature_status_managed_summary)
                                    else -> stringResource(id = R.string.settings_sulog_summary)
                                }
                                SettingsSwitchWidget(
                                    icon = Icons.AutoMirrored.TwoTone.Article,
                                    title = stringResource(id = R.string.settings_sulog),
                                    description = sulogSummary,
                                    enabled = sulogStatus == "supported",
                                    checked = isSuLogEnabled,
                                    onCheckedChange = { checked ->
                                        scope.launch(Dispatchers.IO) {
                                            if (Natives.setSuLogEnabled(checked)) {
                                                execKsud("feature save", true)
                                                withContext(Dispatchers.Main) {
                                                    isSuLogEnabled = checked
                                                    SettingsStateCache.cached = SettingsStateCache.cached?.copy(
                                                        isSuLogEnabled = checked
                                                    )
                                                }
                                            }
                                        }
                                    }
                                )
                            }

                            item {
                                val selinuxHideStatus = batch.selinuxHideStatus
                                val selinuxHideSummary = when (selinuxHideStatus) {
                                    "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
                                    "managed" -> stringResource(id = R.string.feature_status_managed_summary)
                                    else -> stringResource(id = R.string.settings_selinux_hide_summary)
                                }
                                SettingsSwitchWidget(
                                    icon = Icons.TwoTone.Policy,
                                    title = stringResource(id = R.string.settings_selinux_hide),
                                    description = selinuxHideSummary,
                                    enabled = selinuxHideStatus == "supported",
                                    checked = isSelinuxHideEnabled,
                                    onCheckedChange = { checked ->
                                        scope.launch(Dispatchers.IO) {
                                            val status = Natives.setSelinuxHideEnabled(checked)
                                            execKsud("feature save", true)
                                            withContext(Dispatchers.Main) {
                                                isSelinuxHideEnabled = checked
                                                SettingsStateCache.cached = SettingsStateCache.cached?.copy(
                                                    isSelinuxHideEnabled = checked
                                                )
                                                when (status) {
                                                    0 -> {}
                                                    -OsConstants.EAGAIN -> {
                                                        Toast.makeText(
                                                            context,
                                                            R.string.settings_selinux_hide_reboot_required,
                                                            Toast.LENGTH_LONG
                                                        ).show()
                                                    }
                                                    else -> {
                                                        Toast.makeText(
                                                            context,
                                                            ksuApp.getString(
                                                                R.string.settings_selinux_hide_failed,
                                                                status
                                                            ),
                                                            Toast.LENGTH_LONG
                                                        ).show()
                                                    }
                                                }
                                            }
                                        }
                                    }
                                )
                            }

                            item {
                                // 卸载模块开关
                                SettingsSwitchWidget(
                                    icon = Icons.TwoTone.FolderDelete,
                                    title = stringResource(id = R.string.settings_umount_modules_default),
                                    description = stringResource(id = R.string.settings_umount_modules_default_summary),
                                    checked = umountChecked,
                                    onCheckedChange = { checked ->
                                        scope.launch(Dispatchers.IO) {
                                            if (Natives.setDefaultUmountModules(checked)) {
                                                withContext(Dispatchers.Main) {
                                                    umountChecked = checked
                                                    SettingsStateCache.cached = SettingsStateCache.cached?.copy(
                                                        isDefaultUmountModules = checked
                                                    )
                                                }
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    )
                }
            }

            item {
                // 工具卡片
                SegmentedColumn(
                    title = stringResource(R.string.tools),
                    content = {
                        item {
                            SettingsJumpPageWidget(
                                icon = Icons.TwoTone.Terminal,
                                title = stringResource(R.string.root_console_title),
                                description = stringResource(R.string.root_console_summary),
                                onClick = {
                                    navigator.push(Route.RootConsole)
                                }
                            )
                        }

                        item {
                            SettingsJumpPageWidget(
                                icon = Icons.TwoTone.Code,
                                title = stringResource(R.string.script_runner_title),
                                description = stringResource(R.string.script_runner_summary),
                                onClick = {
                                    navigator.push(Route.ScriptRunner)
                                }
                            )
                        }

                        item {
                            val kpActive = anhiutangerinee.kittisu.KernelPatchManager.isKernelPatchActive
                            val kpVer = anhiutangerinee.kittisu.KernelPatchManager.formatVersion()
                            SettingsJumpPageWidget(
                                icon = Icons.TwoTone.Memory,
                                title = stringResource(R.string.kpm_title),
                                description = if (kpActive && kpVer.isNotEmpty()) {
                                    "KernelPatch $kpVer • ${stringResource(R.string.kpm_summary)}"
                                } else {
                                    stringResource(R.string.kpm_summary)
                                },
                                onClick = {
                                    navigator.push(Route.Kpm)
                                }
                            )
                        }

                        item {
                            SettingsJumpPageWidget(
                                icon = Icons.TwoTone.BugReport,
                                title = stringResource(R.string.send_log),
                                onClick = {
                                    showBottomsheet = true
                                }
                            )
                        }

                        if (ksuValid) {
                            item {
                                SettingsBaseWidget(
                                    icon = Icons.TwoTone.Save,
                                    title = stringResource(R.string.module_backup),
                                    onClick = { exportModulesLauncher.launch("kittisu-modules.tar") }
                                ) {}
                            }

                            item {
                                val state = bootRecoveryState
                                SettingsBaseWidget(
                                    icon = Icons.TwoTone.RemoveModerator,
                                    title = stringResource(R.string.boot_recovery),
                                    description = if (state == null || state.failures == 0) {
                                        stringResource(R.string.boot_recovery_empty)
                                    } else {
                                        stringResource(R.string.boot_recovery_summary, state.failures)
                                    },
                                    onClick = { showBootRecoveryDialog = true }
                                ) {}
                            }

                            item {
                                SettingsBaseWidget(
                                    icon = Icons.AutoMirrored.TwoTone.Undo,
                                    title = stringResource(R.string.module_restore),
                                    onClick = {
                                        restoreModulesLauncher.launch(
                                            arrayOf("application/x-tar", "application/octet-stream")
                                        )
                                    }
                                ) {}
                            }

                            item {
                                SettingsJumpPageWidget(
                                    icon = Icons.TwoTone.Security,
                                    title = stringResource(R.string.dynamic_manager_title),
                                    description = stringResource(R.string.dynamic_manager_settings_summary),
                                    onClick = { navigator.push(Route.DynamicManager) }
                                )
                            }

                            item(visible = isKernelUmountEnabled) {
                                SettingsJumpPageWidget(
                                    icon = Icons.TwoTone.FolderOff,
                                    title = stringResource(R.string.umount_path_manager),
                                    description = stringResource(R.string.umount_path_manager_summary),
                                    onClick = {
                                        navigator.push(Route.UmountManager)
                                    }
                                )
                            }

                            item(visible = settingsState.batch.isToolkitInstalled) {
                                SettingsJumpPageWidget(
                                    icon = Icons.TwoTone.Settings,
                                    title = stringResource(R.string.settings_kernelsu_toolkit),
                                    description = stringResource(R.string.settings_kernelsu_toolkit_summary),
                                    onClick = {
                                        context.startActivity(
                                            Intent(context, WebUIActivity::class.java)
                                                .setData("kernelsu://webui/ksu_toolkit".toUri())
                                                .putExtra("id", "ksu_toolkit")
                                                .putExtra("name", "KernelSU Toolkit")
                                        )
                                    }
                                )
                            }

                            item(visible = settingsState.batch.isKpatchNextInstalled) {
                                SettingsJumpPageWidget(
                                    icon = Icons.TwoTone.Settings,
                                    title = stringResource(R.string.settings_kpatch_next),
                                    description = stringResource(R.string.settings_kpatch_next_summary),
                                    onClick = {
                                        context.startActivity(
                                            Intent(context, WebUIActivity::class.java)
                                                .setData("kernelsu://webui/KPatch-Next".toUri())
                                                .putExtra("id", "KPatch-Next")
                                                .putExtra("name", "KPatch-Next")
                                        )
                                    }
                                )
                            }
                        }

                        if (settingsState.batch.isRootAvailable) {
                            item {
                                SettingsJumpPageWidget(
                                    icon = Icons.TwoTone.BookmarkBorder,
                                    title = stringResource(R.string.settings_module_presets),
                                    description = stringResource(R.string.settings_module_presets_summary),
                                    onClick = {
                                        navigator.push(Route.ModulePresets)
                                    }
                                )
                            }
                        }

                        if (settingsState.isLkmMode) {
                            item {
                                UninstallItem {
                                    loadingDialog.withLoading(it)
                                }
                            }
                        }
                    }
                )
            }

            item {
                // 应用设置卡片
                SegmentedColumn(
                    title = stringResource(R.string.app_settings),
                    content = {
                        item {
                            // 更新检查开关
                            var checkUpdate by rememberSaveable {
                                mutableStateOf(prefs.getBoolean("check_update", true))
                            }
                            SettingsSwitchWidget(
                                icon = Icons.TwoTone.NotificationsActive,
                                title = stringResource(R.string.settings_check_update),
                                description = stringResource(R.string.settings_check_update_summary),
                                checked = checkUpdate,
                                onCheckedChange = { enabled ->
                                    prefs.edit { putBoolean("check_update", enabled) }
                                    checkUpdate = enabled
                                }
                            )
                        }

                        item {
                            // 模块更新检查开关 (BakaSU)
                            var checkModuleUpdate by rememberSaveable {
                                mutableStateOf(
                                    prefs.getBoolean(
                                        "check_module_update",
                                        prefs.getBoolean("check_update", true)
                                    )
                                )
                            }
                            SettingsSwitchWidget(
                                icon = Icons.TwoTone.Update,
                                title = stringResource(R.string.settings_check_module_update),
                                description = stringResource(R.string.settings_check_module_update_summary),
                                checked = checkModuleUpdate,
                                onCheckedChange = { enabled ->
                                    prefs.edit { putBoolean("check_module_update", enabled) }
                                    checkModuleUpdate = enabled
                                }
                            )
                        }

                        item {
                            val channels = listOf(
                                stringResource(R.string.update_channel_stable),
                                stringResource(R.string.update_channel_beta),
                                stringResource(R.string.update_channel_nightly),
                            )
                            var selectedChannel by rememberSaveable {
                                mutableIntStateOf(
                                    UpdateChannel.entries.indexOf(
                                        UpdateChannel.fromPreference(
                                            prefs.getString("update_channel", null)
                                        )
                                    )
                                )
                            }
                            SettingsDropdownWidget(
                                icon = Icons.TwoTone.NewReleases,
                                title = stringResource(R.string.update_channel),
                                description = stringResource(R.string.update_channel_summary),
                                items = channels,
                                selectedIndex = selectedChannel,
                                onSelectedIndexChange = { index ->
                                    selectedChannel = index
                                    prefs.edit {
                                        putString(
                                            "update_channel",
                                            UpdateChannel.entries[index].preferenceValue
                                        )
                                    }
                                }
                            )
                        }

                        item {
                            // Anti-Brick Guard switch (default ON)
                            var antiBrickEnabled by rememberSaveable {
                                mutableStateOf(anhiutangerinee.kittisu.ui.util.AntiBrickGuard.isEnabled(context))
                            }
                            SettingsSwitchWidget(
                                icon = Icons.TwoTone.Security,
                                title = stringResource(R.string.settings_anti_brick_title),
                                description = stringResource(R.string.settings_anti_brick_summary),
                                checked = antiBrickEnabled,
                                onCheckedChange = { enabled ->
                                    antiBrickEnabled = enabled
                                    scope.launch(Dispatchers.IO) {
                                        anhiutangerinee.kittisu.ui.util.AntiBrickGuard.setEnabled(context, enabled)
                                    }
                                }
                            )
                        }

                        item {
                            // Auto-delete module ZIP after successful install (default OFF, ported from SukiSU-Nova)
                            var deleteZipEnabled by rememberSaveable {
                                mutableStateOf(anhiutangerinee.kittisu.ui.util.ModuleZipDeletion.isEnabled(context))
                            }
                            SettingsSwitchWidget(
                                icon = Icons.TwoTone.DeleteForever,
                                title = stringResource(R.string.settings_delete_zip_after_install),
                                description = stringResource(R.string.settings_delete_zip_after_install_summary),
                                checked = deleteZipEnabled,
                                onCheckedChange = { enabled ->
                                    deleteZipEnabled = enabled
                                    scope.launch(Dispatchers.IO) {
                                        anhiutangerinee.kittisu.ui.util.ModuleZipDeletion.setEnabled(context, enabled)
                                    }
                                }
                            )
                        }

                        item {
                            val uiThemes = listOf(
                                stringResource(R.string.ui_theme_default),
                                stringResource(R.string.ui_theme_bakasu),
                                stringResource(R.string.ui_theme_nova),
                            )
                            val selectedThemeIdx = anhiutangerinee.kittisu.ui.theme.AppUiTheme.entries
                                .indexOf(ThemeConfig.uiTheme)
                                .coerceAtLeast(0)
                            SettingsDropdownWidget(
                                icon = Icons.TwoTone.Palette,
                                title = stringResource(R.string.ui_theme_title),
                                description = stringResource(R.string.ui_theme_summary),
                                items = uiThemes,
                                selectedIndex = selectedThemeIdx,
                                onSelectedIndexChange = { index ->
                                    val chosen = anhiutangerinee.kittisu.ui.theme.AppUiTheme.entries
                                        .getOrElse(index) { anhiutangerinee.kittisu.ui.theme.AppUiTheme.DEFAULT }
                                    anhiutangerinee.kittisu.ui.theme.ThemeManager.saveUiTheme(context, chosen)
                                }
                            )
                        }

                        item {
                            // Themes & FinaSU Store
                            SettingsJumpPageWidget(
                                icon = Icons.TwoTone.ColorLens,
                                title = stringResource(R.string.theme_studio_title),
                                description = stringResource(R.string.theme_studio_summary),
                                onClick = {
                                    navigator.push(Route.Themes)
                                }
                            )
                        }

                        item {
                            // 更多设置
                            SettingsJumpPageWidget(
                                icon = Icons.TwoTone.Settings,
                                title = stringResource(R.string.more_settings),
                                onClick = {
                                    navigator.push(Route.MoreSettings)
                                }
                            )
                        }
                    }
                )
            }

            if (showBottomsheet) {
                item {
                    val sendLog = stringResource(R.string.send_log)
                    LogBottomSheet(
                        onDismiss = { showBottomsheet = false },
                        onSaveLog = {
                            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH_mm")
                            val current = LocalDateTime.now().format(formatter)
                            exportBugreportLauncher.launch("KernelSU_bugreport_${current}.tar.gz")
                            showBottomsheet = false
                        },
                        onShareLog = {
                            scope.launch {
                                val bugreport = loadingDialog.withLoading {
                                    withContext(Dispatchers.IO) {
                                        getBugreportFile(context)
                                    }
                                }

                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${BuildConfig.APPLICATION_ID}.fileprovider",
                                    bugreport
                                )

                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    setDataAndType(uri, "application/gzip")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }

                                context.startActivity(
                                    Intent.createChooser(
                                        shareIntent,
                                        sendLog
                                    )
                                )

                                showBottomsheet = false
                            }
                        }
                    )
                }
            }

            // 关于卡片
            item {
                SegmentedColumn(
                    title = stringResource(R.string.about),
                    content = {
                        item {
                            SettingsJumpPageWidget(
                                icon = Icons.TwoTone.Info,
                                title = stringResource(R.string.about),
                                onClick = {
                                    navigator.push(Route.About)
                                }
                            )
                        }
                    }
                )
            }
        }
    }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LogBottomSheet(
    onDismiss: () -> Unit,
    onSaveLog: () -> Unit,
    onShareLog: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SPACING_LARGE),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            LogActionButton(
                icon = Icons.TwoTone.Save,
                text = stringResource(R.string.save_log),
                onClick = onSaveLog
            )

            LogActionButton(
                icon = Icons.TwoTone.Share,
                text = stringResource(R.string.send_log),
                onClick = onShareLog
            )
        }
        Spacer(modifier = Modifier.height(SPACING_LARGE))
    }
}

@Composable
fun LogActionButton(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(SPACING_MEDIUM)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(SPACING_MEDIUM))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun UninstallItem(
    withLoading: suspend (suspend () -> Unit) -> Unit
) {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val uninstallConfirmDialog = rememberConfirmDialog()
    val uninstallDialog = rememberUninstallDialog { uninstallType ->
        scope.launch {
            val result = uninstallConfirmDialog.awaitConfirm(
                title = context.getString(uninstallType.title),
                content = context.getString(uninstallType.message)
            )
            if (result == ConfirmResult.Confirmed) {
                withLoading {
                    when (uninstallType) {
                        UninstallType.PERMANENT -> navigator.push(Route.Flash(FlashIt.FlashUninstall))
                        UninstallType.RESTORE_STOCK_IMAGE -> navigator.push(Route.Flash(FlashIt.FlashRestore))
                        UninstallType.NONE -> Unit
                    }
                }
            }
        }
    }

    SettingsJumpPageWidget(
        icon = Icons.TwoTone.Delete,
        title = stringResource(id = R.string.settings_uninstall),
        onClick = {
            uninstallDialog.show()
        }
    )
}

enum class UninstallType(val title: Int, val message: Int, val icon: ImageVector) {
    PERMANENT(
        R.string.settings_uninstall_permanent,
        R.string.settings_uninstall_permanent_message,
        Icons.TwoTone.DeleteForever
    ),
    RESTORE_STOCK_IMAGE(
        R.string.settings_restore_stock_image,
        R.string.settings_restore_stock_image_message,
        Icons.AutoMirrored.TwoTone.Undo
    ),
    NONE(0, 0, Icons.TwoTone.Delete)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun rememberUninstallDialog(onSelected: (UninstallType) -> Unit): DialogHandle {
    return rememberCustomDialog { dismiss ->
        val options = listOf(
            UninstallType.PERMANENT,
            UninstallType.RESTORE_STOCK_IMAGE
        )
        val listOptions = options.map {
            ListOption(
                titleText = stringResource(it.title),
                subtitleText = if (it.message != 0) stringResource(it.message) else null,
                icon = IconSource(it.icon)
            )
        }

        var selectedOption by remember { mutableStateOf<UninstallType?>(null) }

        AlertDialog(
            onDismissRequest = {
                dismiss()
            },
            title = {
                Text(
                    text = stringResource(R.string.settings_uninstall),
                    style = MaterialTheme.typography.headlineSmall,
                )
            },
            text = {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    options.forEachIndexed { index, option ->
                        val isSelected = selectedOption == option
                        val backgroundColor = if (isSelected)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            Color.Transparent
                        val contentColor = if (isSelected)
                            MaterialTheme.colorScheme.onPrimaryContainer
                        else
                            MaterialTheme.colorScheme.onSurface

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .background(backgroundColor)
                                .clickable {
                                    selectedOption = option
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(end = 16.dp)
                                    .size(24.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = listOptions[index].titleText,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                listOptions[index].subtitleText?.let {
                                    Text(
                                        text = it,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isSelected)
                                            contentColor.copy(alpha = 0.8f)
                                        else
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.TwoTone.RadioButtonChecked,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.TwoTone.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedOption?.let { onSelected(it) }
                        dismiss()
                    },
                    enabled = selectedOption != null,
                ) {
                    Text(
                        text = stringResource(android.R.string.ok)
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        dismiss()
                    }
                ) {
                    Text(
                        text = stringResource(android.R.string.cancel),
                    )
                }
            },
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 4.dp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TopBar(
    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    val isBakaSu = ThemeConfig.isBakaSuTheme
    LargeFlexibleTopAppBar(
        modifier = Modifier.blurEffect(
        ),
        title = {
            if (isBakaSu) {
                Text(text = stringResource(R.string.settings))
            } else {
                Text(
                    text = stringResource(R.string.settings),
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor =
                if (ThemeConfig.isEnableBlur || ThemeConfig.isFullScreenBackgroundEnabled)
                    Color.Transparent
                else
                    MaterialTheme.colorScheme.surfaceContainer.copy(
                        alpha = if (isBakaSu) anhiutangerinee.kittisu.ui.theme.CardConfig.cardAlpha else 1f
                    ),
            scrolledContainerColor =
                if (ThemeConfig.isEnableBlur || ThemeConfig.isFullScreenBackgroundEnabled)
                    Color.Transparent
                else
                    MaterialTheme.colorScheme.surfaceContainer.copy(
                        alpha = if (isBakaSu) anhiutangerinee.kittisu.ui.theme.CardConfig.cardAlpha else 1f
                    )
        ),
        windowInsets = TopAppBarDefaults.windowInsets.add(WindowInsets(left = 12.dp)),
        scrollBehavior = scrollBehavior
    )
}
