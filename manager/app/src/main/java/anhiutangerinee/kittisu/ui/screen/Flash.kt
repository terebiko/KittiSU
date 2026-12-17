package anhiutangerinee.kittisu.ui.screen

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.os.Parcelable
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.Close
import androidx.compose.material.icons.twotone.ContentCopy
import androidx.compose.material.icons.twotone.Error
import androidx.compose.material.icons.twotone.Refresh
import androidx.compose.material.icons.twotone.Save
import androidx.compose.material.icons.twotone.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import anhiutangerinee.kittisu.Natives
import anhiutangerinee.kittisu.R
import anhiutangerinee.kittisu.ksuApp
import anhiutangerinee.kittisu.ui.component.KeyEventBlocker
import anhiutangerinee.kittisu.ui.component.SwipeableSnackbarHost
import anhiutangerinee.kittisu.ui.component.rememberCustomDialog
import anhiutangerinee.kittisu.ui.component.settings.AppBackButton
import anhiutangerinee.kittisu.ui.navigation.LocalNavigator
import anhiutangerinee.kittisu.ui.navigation.Route
import anhiutangerinee.kittisu.ui.theme.CardConfig
import anhiutangerinee.kittisu.ui.theme.ThemeConfig
import anhiutangerinee.kittisu.ui.theme.blurEffect
import anhiutangerinee.kittisu.ui.theme.blurSource
import anhiutangerinee.kittisu.ui.util.FolkPatchMode
import anhiutangerinee.kittisu.ui.util.LkmSelection
import anhiutangerinee.kittisu.ui.util.LocalSnackbarHost
import anhiutangerinee.kittisu.ui.util.flashModule
import anhiutangerinee.kittisu.ui.util.hasMetaModule
import anhiutangerinee.kittisu.ui.util.installBoot
import anhiutangerinee.kittisu.ui.util.patchBootImageFolkPatch
import anhiutangerinee.kittisu.ui.util.module.ModuleUtils
import anhiutangerinee.kittisu.ui.util.module.PostInstallScript
import anhiutangerinee.kittisu.ui.util.module.PresetPostInstallManager
import anhiutangerinee.kittisu.ui.util.reboot
import anhiutangerinee.kittisu.ui.util.restoreBoot
import anhiutangerinee.kittisu.ui.util.uninstallPermanently
import anhiutangerinee.kittisu.ui.viewmodel.ModuleViewModel
import com.topjohnwu.superuser.io.SuFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.parcelize.Parcelize
import okhttp3.HttpUrl.Companion.toHttpUrl
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * @author ShirkNeko
 * @date 2025/5/31.
 */
enum class FlashingStatus {
    FLASHING,
    SUCCESS,
    FAILED
}

private var currentFlashingStatus = mutableStateOf(FlashingStatus.FLASHING)

// 添加模块安装状态跟踪
data class ModuleInstallStatus(
    val totalModules: Int = 0,
    val currentModule: Int = 0,
    val currentModuleName: String = "",
    val failedModules: MutableList<String> = mutableListOf(),
    val verifiedModules: MutableList<String> = mutableListOf() // 添加已验证模块列表
)

private var moduleInstallStatus = mutableStateOf(ModuleInstallStatus())

fun setFlashingStatus(status: FlashingStatus) {
    currentFlashingStatus.value = status
}

fun updateModuleInstallStatus(
    totalModules: Int? = null,
    currentModule: Int? = null,
    currentModuleName: String? = null,
    failedModule: String? = null,
    verifiedModule: String? = null
) {
    val current = moduleInstallStatus.value
    moduleInstallStatus.value = current.copy(
        totalModules = totalModules ?: current.totalModules,
        currentModule = currentModule ?: current.currentModule,
        currentModuleName = currentModuleName ?: current.currentModuleName
    )

    if (failedModule != null) {
        val updatedFailedModules = current.failedModules.toMutableList()
        updatedFailedModules.add(failedModule)
        moduleInstallStatus.value = moduleInstallStatus.value.copy(
            failedModules = updatedFailedModules
        )
    }

    if (verifiedModule != null) {
        val updatedVerifiedModules = current.verifiedModules.toMutableList()
        updatedVerifiedModules.add(verifiedModule)
        moduleInstallStatus.value = moduleInstallStatus.value.copy(
            verifiedModules = updatedVerifiedModules
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FlashScreen(flashIt: FlashIt) {
    val context = LocalContext.current

    // 是否通过从外部启动的模块安装
    val isExternalInstall = remember {
        when (flashIt) {
            is FlashIt.FlashModule -> {
                (context as? ComponentActivity)?.intent?.let { intent ->
                    intent.action == Intent.ACTION_VIEW || intent.action == Intent.ACTION_SEND
                } ?: false
            }
            is FlashIt.FlashModules -> {
                (context as? ComponentActivity)?.intent?.let { intent ->
                    intent.action == Intent.ACTION_VIEW || intent.action == Intent.ACTION_SEND
                } ?: false
            }
            else -> false
        }
    }

    val navigator = LocalNavigator.current
    var text by rememberSaveable { mutableStateOf("") }
    var tempText: String
    val logContent = remember { StringBuilder() }
    var showFloatAction by rememberSaveable { mutableStateOf(false) }
    var shouldWarningUserMetaModule by rememberSaveable { mutableStateOf(false) }
    // 添加状态跟踪是否已经完成刷写
    var hasFlashCompleted by rememberSaveable { mutableStateOf(false) }
    var hasExecuted by rememberSaveable { mutableStateOf(false) }
    // 更新模块状态管理
    var hasUpdateExecuted by rememberSaveable { mutableStateOf(false) }
    var hasUpdateCompleted by rememberSaveable { mutableStateOf(false) }
    var showRebootDialog by remember { mutableStateOf(false) }
    var showPostInstallDialog by remember { mutableStateOf(false) }

    val snackBarHost = LocalSnackbarHost.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val scrollBehavior =
        TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val viewModel: ModuleViewModel = viewModel()

    val errorCodeString = stringResource(R.string.error_code)
    val checkLogString = stringResource(R.string.check_log)
    val logSavedString = stringResource(R.string.log_saved)
    val installingModuleString = stringResource(R.string.installing_module)

    val alertDialog = rememberCustomDialog { dismiss: () -> Unit ->
        val uriHandler = LocalUriHandler.current
        AlertDialog(
            onDismissRequest = { dismiss() },
            icon = {
                Icon(Icons.TwoTone.Info, contentDescription = null)
            },
            title = {
                Row(modifier = Modifier
                    .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(text = stringResource(R.string.warning_of_meta_module_title))
                }
            },
            text = {
                Text(text = stringResource(R.string.warning_of_meta_module_summary))
            },
            confirmButton = {
                FilledTonalButton(onClick = { dismiss() }) {
                    Text(text = stringResource(id = android.R.string.ok))
                }
            },
            dismissButton = {
                OutlinedButton(onClick = {
                        uriHandler.openUri("https://kernelsu.org/guide/metamodule.html")
                }) {
                    Text(text = stringResource(id = R.string.learn_more))
                }
            },
        )
    }

    // 当前模块安装状态
    val currentStatus = moduleInstallStatus.value

    LaunchedEffect(Unit) {
        scrollBehavior.state.heightOffset = scrollBehavior.state.heightOffsetLimit
    }

    // 重置状态
    LaunchedEffect(flashIt) {
        when (flashIt) {
            is FlashIt.FlashModules -> {
                if (flashIt.currentIndex == 0) {
                    moduleInstallStatus.value = ModuleInstallStatus(
                        totalModules = flashIt.uris.size,
                        currentModule = 1
                    )
                    shouldWarningUserMetaModule = false
                    hasFlashCompleted = false
                    hasExecuted = false
                }
            }
            is FlashIt.FlashScripts -> {
                if (flashIt.currentIndex == 0) {
                    moduleInstallStatus.value = ModuleInstallStatus(
                        totalModules = flashIt.scripts.size,
                        currentModule = 1
                    )
                    shouldWarningUserMetaModule = false
                    hasFlashCompleted = false
                    hasExecuted = false
                }
            }
            is FlashIt.FlashModuleUpdate -> {
                shouldWarningUserMetaModule = false
                hasUpdateCompleted = false
                hasUpdateExecuted = false
            }
            else -> {
                shouldWarningUserMetaModule = false
                hasFlashCompleted = false
                hasExecuted = false
            }
        }
    }

    var antiBrickScanDone by remember(flashIt) { mutableStateOf(false) }
    var antiBrickApproved by remember(flashIt) { mutableStateOf(false) }
    var antiBrickFindings by remember(flashIt) {
        mutableStateOf<List<anhiutangerinee.kittisu.ui.util.AntiBrickFinding>>(emptyList())
    }
    val antiBrickTimeoutMsg = stringResource(R.string.anti_brick_blocked_timeout)
    val antiBrickCancelMsg = stringResource(R.string.anti_brick_blocked_cancel)

    LaunchedEffect(flashIt) {
        if (!anhiutangerinee.kittisu.ui.util.AntiBrickGuard.isEnabled(context)) {
            antiBrickApproved = true
            antiBrickScanDone = true
            return@LaunchedEffect
        }
        val scan = withContext(Dispatchers.IO) {
            when (flashIt) {
                is FlashIt.FlashModule -> anhiutangerinee.kittisu.ui.util.AntiBrickGuard.scanModuleZip(context, flashIt.uri)
                is FlashIt.FlashModuleUpdate -> anhiutangerinee.kittisu.ui.util.AntiBrickGuard.scanModuleZip(context, flashIt.uri)
                is FlashIt.FlashModules -> {
                    val uri = flashIt.uris.getOrNull(flashIt.currentIndex)
                    if (uri != null) {
                        anhiutangerinee.kittisu.ui.util.AntiBrickGuard.scanModuleZip(context, uri)
                    } else {
                        anhiutangerinee.kittisu.ui.util.AntiBrickScanResult()
                    }
                }
                is FlashIt.FlashScripts -> {
                    val script = flashIt.scripts.getOrNull(flashIt.currentIndex)
                    if (script != null) {
                        val content = runCatching {
                            downloadScript(resolveScriptUrl(script.path, flashIt.baseUrl))
                        }.getOrNull()
                        if (!content.isNullOrBlank()) {
                            anhiutangerinee.kittisu.ui.util.AntiBrickGuard.scanText(script.name, content)
                        } else {
                            anhiutangerinee.kittisu.ui.util.AntiBrickScanResult()
                        }
                    } else {
                        anhiutangerinee.kittisu.ui.util.AntiBrickScanResult()
                    }
                }
                else -> anhiutangerinee.kittisu.ui.util.AntiBrickScanResult()
            }
        }
        antiBrickFindings = scan.findings
        if (!scan.isDangerous) {
            antiBrickApproved = true
        }
        antiBrickScanDone = true
    }

    if (antiBrickScanDone && antiBrickFindings.isNotEmpty() && !antiBrickApproved) {
        val targetLabel = when (flashIt) {
            is FlashIt.FlashScripts -> flashIt.scripts.getOrNull(flashIt.currentIndex)?.name ?: "script.sh"
            else -> "Module ZIP"
        }
        anhiutangerinee.kittisu.ui.component.AntiBrickConfirmDialog(
            targetLabel = targetLabel,
            findings = antiBrickFindings,
            onConfirm = { antiBrickApproved = true },
            onTimeoutOrCancel = { timedOut ->
                android.widget.Toast.makeText(
                    context,
                    if (timedOut) antiBrickTimeoutMsg else antiBrickCancelMsg,
                    android.widget.Toast.LENGTH_LONG
                ).show()
                navigator.pop()
            }
        )
    }

    // 处理更新模块安装
    LaunchedEffect(flashIt, antiBrickScanDone, antiBrickApproved) {
        if (flashIt !is FlashIt.FlashModuleUpdate) return@LaunchedEffect
        if (!antiBrickScanDone || !antiBrickApproved) return@LaunchedEffect
        if (hasUpdateExecuted || hasUpdateCompleted || text.isNotEmpty()) {
            return@LaunchedEffect
        }

        hasUpdateExecuted = true

        withContext(Dispatchers.IO) {
            setFlashingStatus(FlashingStatus.FLASHING)

            try {
                logContent.append(text).append("\n")
            } catch (_: Exception) {
                logContent.append(text).append("\n")
            }

            flashModuleUpdate(
                flashIt.uri,
                antiBrickConfirmed = antiBrickFindings.isNotEmpty() && antiBrickApproved,
                onFinish = { showReboot, code ->
                if (code != 0) {
                    text += "$errorCodeString $code.\n$checkLogString\n"
                    setFlashingStatus(FlashingStatus.FAILED)
                } else {
                    setFlashingStatus(FlashingStatus.SUCCESS)

                    viewModel.markNeedRefresh()

                    // Opt-in source ZIP cleanup after successful module update (ported from SukiSU-Nova)
                    scope.launch(Dispatchers.IO) {
                        val enabled = anhiutangerinee.kittisu.ui.util.ModuleZipDeletion.isEnabled(context)
                        if (anhiutangerinee.kittisu.ui.util.ModuleZipDeletion.shouldDeleteSourceAfterInstall(enabled, true)) {
                            anhiutangerinee.kittisu.ui.util.ModuleZipDeletion.deleteInstalledModuleZip(context, flashIt.uri)
                        }
                    }
                }
                if (showReboot) {
                    text += "\n\n\n"
                    showFloatAction = true

                    // 如果是内部安装，显示重启按钮后不自动返回
                    if (isExternalInstall) {
                        return@flashModuleUpdate
                    }
                }
                hasUpdateCompleted = true

                if (!hasMetaModule() && code == 0) {
                    // 如果没安装 MetaModule，且此模块需要挂载，并且当前模块安装成功，警告用户
                    scope.launch {
                        val mountOldDirectory = SuFile.open("/data/adb/modules/${getModuleIdFromUri(context,flashIt.uri)}/system")
                        val mountNewDirectory = SuFile.open("/data/adb/modules_update/${getModuleIdFromUri(context,flashIt.uri)}/system")
                        if (!(mountNewDirectory.isDirectory) && !(mountOldDirectory.isDirectory)) return@launch
                        shouldWarningUserMetaModule = true

                        alertDialog.show()
                        shouldWarningUserMetaModule = false
                    }
                }
            }, onStdout = {
                tempText = "$it\n"
                if (tempText.startsWith("[H[J")) { // clear command
                    text = tempText.substring(6)
                } else {
                    text += tempText
                }
                logContent.append(it).append("\n")
            }, onStderr = {
                logContent.append(it).append("\n")
            })
        }
    }

    var flashEnabled by rememberSaveable { mutableStateOf(false) }

    val needJailbreakWarning = flashIt is FlashIt.FlashBoot && Natives.isLateLoadMode

    if (needJailbreakWarning && !flashEnabled) {
        JailbreakFlashWarningDialog(
            onConfirm = { flashEnabled = true },
            onDismiss = { navigator.pop() }
        )
    }

    // 安装但排除更新模块
    LaunchedEffect(flashIt, flashEnabled, antiBrickScanDone, antiBrickApproved) {
        if (flashIt is FlashIt.FlashModuleUpdate) return@LaunchedEffect
        if (!antiBrickScanDone || !antiBrickApproved) return@LaunchedEffect
        if (hasExecuted || hasFlashCompleted || text.isNotEmpty()) {
            return@LaunchedEffect
        }

        if (needJailbreakWarning && !flashEnabled) return@LaunchedEffect

        hasExecuted = true

        withContext(Dispatchers.IO) {
            setFlashingStatus(FlashingStatus.FLASHING)

            if (flashIt is FlashIt.FlashModules) {
                try {
                    val currentUri = flashIt.uris[flashIt.currentIndex]
                    val moduleName = getModuleNameFromUri(context, currentUri)
                    updateModuleInstallStatus(
                        currentModuleName = moduleName
                    )
                    text = installingModuleString.format(flashIt.currentIndex + 1, flashIt.uris.size, moduleName)
                    logContent.append(text).append("\n")
                } catch (_: Exception) {
                    text = installingModuleString.format(flashIt.currentIndex + 1, flashIt.uris.size, "Module")
                    logContent.append(text).append("\n")
                }
            }

            if (flashIt is FlashIt.FlashScripts) {
                val scriptName = flashIt.scripts[flashIt.currentIndex].name
                updateModuleInstallStatus(
                    currentModuleName = scriptName
                )
                val runningScriptString = context.getString(R.string.preset_running_script)
                text = runningScriptString.format(flashIt.currentIndex + 1, flashIt.scripts.size, scriptName)
                logContent.append(text).append("\n")
            }

            flashIt(
                flashIt,
                antiBrickConfirmed = antiBrickFindings.isNotEmpty() && antiBrickApproved,
                onFinish = { showReboot, code ->
                if (code != 0) {
                    text += "$errorCodeString $code.\n$checkLogString\n"
                    setFlashingStatus(FlashingStatus.FAILED)

                    if (flashIt is FlashIt.FlashModules) {
                        updateModuleInstallStatus(
                            failedModule = moduleInstallStatus.value.currentModuleName
                        )
                    }
                } else {
                    setFlashingStatus(FlashingStatus.SUCCESS)

                    viewModel.markNeedRefresh()

                    // Opt-in source ZIP cleanup after successful module installation (ported from SukiSU-Nova)
                    val zipUriToDelete = when (flashIt) {
                        is FlashIt.FlashModule -> flashIt.uri
                        is FlashIt.FlashModules -> flashIt.uris.getOrNull(flashIt.currentIndex)
                        else -> null
                    }
                    if (zipUriToDelete != null) {
                        scope.launch(Dispatchers.IO) {
                            val enabled = anhiutangerinee.kittisu.ui.util.ModuleZipDeletion.isEnabled(context)
                            if (anhiutangerinee.kittisu.ui.util.ModuleZipDeletion.shouldDeleteSourceAfterInstall(enabled, true)) {
                                anhiutangerinee.kittisu.ui.util.ModuleZipDeletion.deleteInstalledModuleZip(context, zipUriToDelete)
                            }
                        }
                    }
                }
                if (showReboot && !(flashIt is FlashIt.FlashModules && flashIt.fromPreset)) {
                    text += "\n\n\n"
                    showFloatAction = true
                } else if (code == 0 && !(flashIt is FlashIt.FlashModules && flashIt.fromPreset)) {
                    text += "\n\n\n"
                }

                hasFlashCompleted = true
                if (!hasMetaModule() && code == 0) {
                    // 没有 MetaModule，且安装成功，检查此模块是否有自动挂载
                    scope.launch {
                        var mountOldDirectory : File
                        var mountNewDirectory : File
                        when (flashIt) {
                            is FlashIt.FlashModules -> {
                                mountOldDirectory = SuFile.open("/data/adb/modules/${getModuleIdFromUri(context,flashIt.uris[flashIt.currentIndex])}/system")
                                mountNewDirectory = SuFile.open("/data/adb/modules_update/${getModuleIdFromUri(context,flashIt.uris[flashIt.currentIndex])}/system")
                            }

                            is FlashIt.FlashModule -> {
                                mountOldDirectory = SuFile.open("/data/adb/modules/${getModuleIdFromUri(context,flashIt.uri)}/system")
                                mountNewDirectory = SuFile.open("/data/adb/modules_update/${getModuleIdFromUri(context,flashIt.uri)}/system")
                            }

                            is FlashIt.FlashModuleUpdate -> {
                                mountOldDirectory = SuFile.open("/data/adb/modules/${getModuleIdFromUri(context,flashIt.uri)}/system")
                                mountNewDirectory = SuFile.open("/data/adb/modules_update/${getModuleIdFromUri(context,flashIt.uri)}/system")
                            }

                            else -> return@launch
                        }
                        if (!mountNewDirectory.isDirectory && !mountOldDirectory.isDirectory) return@launch
                        shouldWarningUserMetaModule = true

                        if (!hasMetaModule() && (flashIt !is FlashIt.FlashModules || flashIt.currentIndex >= flashIt.uris.size - 1)) {
                            // 如果没有 MetaModule，且当前不是多模块刷写或是最后一个需要自动刷写的模块，而且有模块需要挂载，警告用户
                            alertDialog.show()
                        }
                    }
                }

                if (flashIt is FlashIt.FlashModules && flashIt.currentIndex < flashIt.uris.size - 1) {
                    val nextFlashIt = flashIt.copy(
                        currentIndex = flashIt.currentIndex + 1
                    )
                    scope.launch {
                        delay(500)
                        navigator.replace(Route.Flash(nextFlashIt))
                    }
                } else if (flashIt is FlashIt.FlashScripts && flashIt.currentIndex < flashIt.scripts.size - 1) {
                    val nextFlashIt = flashIt.copy(
                        currentIndex = flashIt.currentIndex + 1
                    )
                    scope.launch {
                        delay(500)
                        navigator.replace(Route.Flash(nextFlashIt))
                    }
                } else if (flashIt is FlashIt.FlashScripts) {
                    if (code != 0) {
                        setFlashingStatus(FlashingStatus.FAILED)
                    } else {
                        viewModel.markNeedRefresh()
                    }
                    if (flashIt.fromPending) {
                        PresetPostInstallManager.clearPendingScripts()
                    }
                    hasFlashCompleted = true
                } else if (flashIt is FlashIt.FlashModules && flashIt.fromPreset && code == 0) {
                    if (flashIt.postInstalls.isNotEmpty()) {
                        showPostInstallDialog = true
                    } else {
                        showRebootDialog = true
                    }
                }
            }, onStdout = {
                tempText = "$it\n"
                if (tempText.startsWith("[H[J")) { // clear command
                    text = tempText.substring(6)
                } else {
                    text += tempText
                }
                logContent.append(it).append("\n")
            }, onStderr = {
                logContent.append(it).append("\n")
            })
        }
    }

    val onBack: () -> Unit = {
        val canGoBack = when (flashIt) {
            is FlashIt.FlashModuleUpdate -> currentFlashingStatus.value != FlashingStatus.FLASHING
            else -> currentFlashingStatus.value != FlashingStatus.FLASHING
        }

        if (canGoBack) {
            if (isExternalInstall) {
                (context as? ComponentActivity)?.finish()
            } else {
                if (flashIt is FlashIt.FlashModules || flashIt is FlashIt.FlashModuleUpdate) {
                    viewModel.markNeedRefresh()
                    viewModel.fetchModuleList()
                    navigator.replaceAll(listOf(Route.Module))
                } else {
                    viewModel.markNeedRefresh()
                    viewModel.fetchModuleList()
                    navigator.pop()
                }
            }
        }
    }

    BackHandler(enabled = true) {
        onBack()
    }

    val hasCustomBackdrop = ThemeConfig.isFullScreenBackgroundEnabled

    Box(modifier = Modifier.fillMaxSize()) {
        // Backdrop scrim overlay so custom backgrounds never clash with installer UI
        if (hasCustomBackdrop) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.44f))
            )
        }

        val logCopiedString = stringResource(R.string.log_copied)
        Scaffold(
            topBar = {
                TopBar(
                    currentFlashingStatus.value,
                    currentStatus,
                    onBack = onBack,
                    onCopy = {
                        val content = logContent.toString()
                        if (content.isNotBlank()) {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("SovaSU Flash Log", content))
                            scope.launch {
                                snackBarHost.showSnackbar(logCopiedString)
                            }
                        }
                    },
                    onSave = {
                        scope.launch {
                            val format = SimpleDateFormat("yyyy-MM-dd-HH-mm-ss", Locale.getDefault())
                            val date = format.format(Date())
                            val file = File(
                                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                                "KernelSU_install_log_${date}.log"
                            )
                            file.writeText(logContent.toString())
                            snackBarHost.showSnackbar(logSavedString.format(file.absolutePath))
                        }
                    },
                    scrollBehavior = scrollBehavior
                )
            },
            floatingActionButton = {
                val isSuccessNoPreset = currentFlashingStatus.value == FlashingStatus.SUCCESS &&
                    hasFlashCompleted &&
                    !(flashIt is FlashIt.FlashModules && flashIt.fromPreset)
                if (showFloatAction || isSuccessNoPreset) {
                    var actionInProgress by rememberSaveable { mutableStateOf(false) }
                    ExtendedFloatingActionButton(
                        onClick = {
                            if (actionInProgress) return@ExtendedFloatingActionButton
                            if (showFloatAction) {
                                actionInProgress = true
                                scope.launch {
                                    withContext(Dispatchers.IO) {
                                        reboot()
                                    }
                                }
                            } else {
                                onBack()
                            }
                        },
                        icon = {
                            if (actionInProgress) {
                                CircularWavyProgressIndicator(modifier = Modifier.size(22.dp))
                            } else {
                                Icon(
                                    if (showFloatAction) Icons.TwoTone.Refresh else Icons.TwoTone.Close,
                                    contentDescription = stringResource(
                                        id = if (showFloatAction) R.string.reboot else R.string.close
                                    )
                                )
                            }
                        },
                        text = {
                            Text(
                                text = stringResource(
                                    id = if (showFloatAction) R.string.reboot else R.string.close
                                )
                            )
                        },
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        expanded = !actionInProgress
                    )
                }
            },
            snackbarHost = { SwipeableSnackbarHost(hostState = snackBarHost) },
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) { innerPadding ->
            KeyEventBlocker {
                it.key == Key.VolumeDown || it.key == Key.VolumeUp
            }

            Column(
                modifier = Modifier
                    .fillMaxSize(1f)
                    .padding(top = innerPadding.calculateTopPadding())
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .blurSource(),
            ) {
                val progressInfo = when (flashIt) {
                    is FlashIt.FlashModules -> flashIt.currentIndex + 1 to flashIt.uris.size
                    is FlashIt.FlashScripts -> flashIt.currentIndex + 1 to flashIt.scripts.size
                    else -> null
                }
                progressInfo?.let { (currentIndex, totalCount) ->
                    ModuleInstallProgressBar(
                        currentIndex = currentIndex,
                        totalCount = totalCount,
                        currentModuleName = currentStatus.currentModuleName,
                        status = currentFlashingStatus.value,
                        failedModules = currentStatus.failedModules
                    )
                }

                // Floating Console Island — high-contrast surface so log text never blends into custom backgrounds
                val islandStatusColor = when (currentFlashingStatus.value) {
                    FlashingStatus.FLASHING -> MaterialTheme.colorScheme.primary
                    FlashingStatus.SUCCESS -> MaterialTheme.colorScheme.tertiary
                    FlashingStatus.FAILED -> MaterialTheme.colorScheme.error
                }
                val islandStatusLabel = stringResource(
                    when (currentFlashingStatus.value) {
                        FlashingStatus.FLASHING -> R.string.flashing
                        FlashingStatus.SUCCESS -> R.string.flash_success
                        FlashingStatus.FAILED -> R.string.flash_failed
                    }
                )

                val consoleContainer = if (ThemeConfig.isNovaTheme) {
                    MaterialTheme.colorScheme.surfaceContainerLowest
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                            bottom = innerPadding.calculateBottomPadding() + 16.dp
                        ),
                    shape = if (ThemeConfig.isNovaTheme) MaterialTheme.shapes.large else MaterialTheme.shapes.extraLarge,
                    color = consoleContainer.copy(
                        alpha = if (hasCustomBackdrop) 0.94f else 1f
                    ),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    tonalElevation = if (ThemeConfig.isNovaTheme) 1.dp else 4.dp,
                    shadowElevation = if (hasCustomBackdrop) 6.dp else if (ThemeConfig.isNovaTheme) 0.dp else 2.dp,
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(
                            alpha = if (ThemeConfig.isNovaTheme) 0.9f else 0.45f
                        )
                    )
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Island header bar with status pill
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(islandStatusColor)
                            )
                            Text(
                                text = islandStatusLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = islandStatusColor
                            )
                        }
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .verticalScroll(scrollState)
                        ) {
                            LaunchedEffect(text) {
                                // Only auto-scroll when the user is already near the bottom
                                val nearBottom = scrollState.maxValue - scrollState.value <= 120
                                if (nearBottom || scrollState.value == 0) {
                                    scrollState.animateScrollTo(scrollState.maxValue)
                                }
                            }
                            SelectionContainer {
                                Text(
                                    modifier = Modifier.padding(16.dp),
                                    text = text,
                                    style = if (ThemeConfig.isNovaTheme) {
                                        MaterialTheme.typography.bodySmall
                                    } else {
                                        MaterialTheme.typography.bodyMedium
                                    },
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRebootDialog) {
        AlertDialog(
            onDismissRequest = { showRebootDialog = false },
            title = { Text(stringResource(R.string.preset_reboot_title)) },
            text = { Text(stringResource(R.string.preset_reboot_content)) },
            confirmButton = {
                TextButton(onClick = {
                    showRebootDialog = false
                    scope.launch { withContext(Dispatchers.IO) { reboot() } }
                }) { Text(stringResource(R.string.preset_reboot_now)) }
            },
            dismissButton = {
                TextButton(onClick = { showRebootDialog = false }) {
                    Text(stringResource(R.string.preset_reboot_later))
                }
            }
        )
    }

    if (showPostInstallDialog && flashIt is FlashIt.FlashModules) {
        val count = flashIt.postInstalls.size
        val firstName = flashIt.postInstalls.firstOrNull()?.name?.takeIf { it.isNotBlank() }
            ?: stringResource(R.string.preset_post_install_default_name)
        AlertDialog(
            onDismissRequest = {
                showPostInstallDialog = false
                showRebootDialog = true
            },
            title = { Text(stringResource(R.string.preset_post_install_confirm_title)) },
            text = { Text(stringResource(R.string.preset_post_install_confirm_content, count, firstName)) },
            confirmButton = {
                TextButton(onClick = {
                    showPostInstallDialog = false
                    PresetPostInstallManager.savePendingScripts(
                        context = context,
                        presetId = flashIt.presetId,
                        presetDestination = flashIt.presetDestination,
                        baseUrl = flashIt.baseUrl,
                        scripts = flashIt.postInstalls
                    )
                    scope.launch {
                        snackBarHost.showSnackbar(
                            context.getString(
                                R.string.preset_post_install_saved,
                                count
                            )
                        )
                    }
                    showRebootDialog = true
                }) { Text(stringResource(android.R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPostInstallDialog = false
                    showRebootDialog = true
                }) { Text(stringResource(android.R.string.cancel)) }
            }
        )
    }
}

private const val JAILBREAK_WARNING_COUNTDOWN = 10

@Composable
fun JailbreakFlashWarningDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    var countdown by remember { mutableIntStateOf(JAILBREAK_WARNING_COUNTDOWN) }

    LaunchedEffect(Unit) {
        while (countdown > 0) {
            delay(1000)
            countdown--
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(android.R.string.dialog_alert_title)) },
        text = {
            Text(
                stringResource(R.string.jailbreak_flash_warning),
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = countdown == 0
            ) {
                Text(
                    if (countdown > 0)
                        stringResource(R.string.jailbreak_flash_warning_countdown, countdown)
                    else
                        stringResource(R.string.install_next)
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(android.R.string.cancel))
            }
        }
    )
}

// 显示模块安装进度条和状态
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ModuleInstallProgressBar(
    currentIndex: Int,
    totalCount: Int,
    currentModuleName: String,
    status: FlashingStatus,
    failedModules: List<String>
) {
    val progressColor = when(status) {
        FlashingStatus.FLASHING -> MaterialTheme.colorScheme.primary
        FlashingStatus.SUCCESS -> MaterialTheme.colorScheme.tertiary
        FlashingStatus.FAILED -> MaterialTheme.colorScheme.error
    }

    val progress = animateFloatAsState(
        targetValue = currentIndex.toFloat() / totalCount.toFloat(),
        label = "InstallProgress"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                alpha = if (ThemeConfig.isFullScreenBackgroundEnabled) 0.94f else 1f
            ),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // 模块名称和进度
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = currentModuleName.ifEmpty { stringResource(R.string.module) },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "$currentIndex/$totalCount",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 进度条
            LinearWavyProgressIndicator(
                progress = { progress.value },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = progressColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 失败模块列表
            AnimatedVisibility(
                visible = failedModules.isNotEmpty(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.TwoTone.Error,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )

                        Spacer(modifier = Modifier.width(4.dp))

                        Text(
                            text = stringResource(R.string.module_failed_count, failedModules.size),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // 失败模块列表
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f),
                                shape = MaterialTheme.shapes.small
                            )
                            .padding(8.dp)
                    ) {
                        failedModules.forEach { moduleName ->
                            Text(
                                text = "• $moduleName",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TopBar(
    status: FlashingStatus,
    moduleStatus: ModuleInstallStatus = ModuleInstallStatus(),
    onBack: () -> Unit,
    onCopy: () -> Unit = {},
    onSave: () -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior
) {
    MaterialTheme.colorScheme

    val statusColor = when(status) {
        FlashingStatus.FLASHING -> MaterialTheme.colorScheme.primary
        FlashingStatus.SUCCESS -> MaterialTheme.colorScheme.tertiary
        FlashingStatus.FAILED -> MaterialTheme.colorScheme.error
    }

    LargeFlexibleTopAppBar(
        modifier = Modifier.blurEffect(
        ),
        title = {
            Text(
                text = stringResource(
                    when (status) {
                        FlashingStatus.FLASHING -> R.string.flashing
                        FlashingStatus.SUCCESS -> R.string.flash_success
                        FlashingStatus.FAILED -> R.string.flash_failed
                    }
                ),
                color = statusColor
            )
        },
        subtitle = {
            if (moduleStatus.failedModules.isNotEmpty()) {
                Text(
                    text = stringResource(
                        R.string.module_failed_count,
                        moduleStatus.failedModules.size
                    ),
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        navigationIcon = {
            AppBackButton(
                onClick = onBack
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
        actions = {
            IconButton(onClick = onCopy) {
                Icon(
                    imageVector = Icons.TwoTone.ContentCopy,
                    contentDescription = stringResource(id = R.string.copy_log),
                )
            }
            IconButton(onClick = onSave) {
                Icon(
                    imageVector = Icons.TwoTone.Save,
                    contentDescription = stringResource(id = R.string.save_log),
                )
            }
        },
        windowInsets = TopAppBarDefaults.windowInsets.add(WindowInsets(left = 12.dp)),
        scrollBehavior = scrollBehavior
    )
}

suspend fun getModuleNameFromUri(context: Context, uri: Uri): String {
    return withContext(Dispatchers.IO) {
        try {
            if (uri == Uri.EMPTY) {
                return@withContext context.getString(R.string.unknown_module)
            }
            if (!ModuleUtils.isUriAccessible(context, uri)) {
                return@withContext context.getString(R.string.unknown_module)
            }
            ModuleUtils.extractModuleName(context, uri)
        } catch (_: Exception) {
            context.getString(R.string.unknown_module)
        }
    }
}

suspend fun getModuleIdFromUri(context: Context, uri: Uri): String? {
    return withContext(Dispatchers.IO) {
        try {
            if (uri == Uri.EMPTY) {
                return@withContext null
            }
            if (!ModuleUtils.isUriAccessible(context, uri)) {
                return@withContext null
            }
            ModuleUtils.extractModuleId(context, uri)
        } catch (_: Exception) {
            null
        }
    }
}

@Parcelize
sealed class FlashIt : Parcelable {
    data class FlashBoot(
        val boot: Uri? = null,
        val lkm: LkmSelection,
        val ota: Boolean,
        val partition: String? = null,
        val backup: Boolean = false,
    ) : FlashIt()
    data class FlashFolkPatchBoot(
        val boot: Uri? = null,
        val kpimg: Uri? = null,
        val superKey: String,
        val mode: FolkPatchMode,
    ) : FlashIt()
    data class FlashModule(val uri: Uri) : FlashIt()
    data class FlashModules(
        val uris: List<Uri>,
        val currentIndex: Int = 0,
        val fromPreset: Boolean = false,
        val postInstalls: List<PostInstallScript> = emptyList(),
        val presetId: String = "",
        val presetDestination: String = "",
        val baseUrl: String = ""
    ) : FlashIt()
    data class FlashModuleUpdate(val uri: Uri) : FlashIt() // 模块更新
    data class FlashScripts(
        val scripts: List<PostInstallScript>,
        val currentIndex: Int = 0,
        val fromPending: Boolean = false,
        val baseUrl: String = ""
    ) : FlashIt()
    data object FlashRestore : FlashIt()
    data object FlashUninstall : FlashIt()
}

// 模块更新刷写
fun flashModuleUpdate(
    uri: Uri,
    onFinish: (Boolean, Int) -> Unit,
    onStdout: (String) -> Unit,
    onStderr: (String) -> Unit,
    antiBrickConfirmed: Boolean = false,
) {
    flashModule(uri, onFinish, onStdout, onStderr, antiBrickConfirmed = antiBrickConfirmed)
}

private fun resolveScriptUrl(path: String, baseUrl: String): String {
    val url = if (path.startsWith("http://", ignoreCase = true) || path.startsWith("https://", ignoreCase = true)) {
        path.toHttpUrl()
    } else {
        baseUrl.toHttpUrl().newBuilder().addPathSegments(path.trimStart('/')).build()
    }
    require(url.isHttps) { "Post-install script URL must use HTTPS" }
    return url.toString()
}

private const val MAX_POST_INSTALL_SCRIPT_BYTES = 1024 * 1024L

private fun downloadScript(urlString: String): String {
    val request = okhttp3.Request.Builder().url(urlString).build()
    return ksuApp.okhttpClient.newCall(request).execute().use { response ->
        if (!response.isSuccessful) {
            throw IllegalStateException("HTTP ${response.code} for $urlString")
        }
        val body = response.body ?: throw IllegalStateException("Empty response for $urlString")
        val contentLength = body.contentLength()
        if (contentLength > MAX_POST_INSTALL_SCRIPT_BYTES) {
            throw IllegalStateException("Script exceeds 1 MiB")
        }
        body.byteStream().buffered().use { input ->
            val bytes = input.readNBytes((MAX_POST_INSTALL_SCRIPT_BYTES + 1).toInt())
            if (bytes.size > MAX_POST_INSTALL_SCRIPT_BYTES) {
                throw IllegalStateException("Script exceeds 1 MiB")
            }
            bytes.toString(Charsets.UTF_8)
        }
    }
}

fun flashIt(
    flashIt: FlashIt,
    onFinish: (Boolean, Int) -> Unit,
    onStdout: (String) -> Unit,
    onStderr: (String) -> Unit,
    antiBrickConfirmed: Boolean = false,
) {
    when (flashIt) {
        is FlashIt.FlashBoot -> installBoot(
            flashIt.boot,
            flashIt.lkm,
            flashIt.ota,
            flashIt.partition,
            flashIt.backup,
            onFinish,
            onStdout,
            onStderr
        )
        is FlashIt.FlashFolkPatchBoot -> patchBootImageFolkPatch(
            bootUri = flashIt.boot,
            kpimgUri = flashIt.kpimg,
            superKey = flashIt.superKey,
            mode = flashIt.mode,
            onFinish = onFinish,
            onStdout = onStdout,
            onStderr = onStderr
        )
        is FlashIt.FlashModule -> flashModule(flashIt.uri, onFinish, onStdout, onStderr, antiBrickConfirmed = antiBrickConfirmed)
        is FlashIt.FlashModules -> {
            if (flashIt.uris.isEmpty() || flashIt.currentIndex >= flashIt.uris.size) {
                onFinish(false, 0)
                return
            }

            val currentUri = flashIt.uris[flashIt.currentIndex]
            onStdout("\n")

            flashModule(currentUri, onFinish, onStdout, onStderr, antiBrickConfirmed = antiBrickConfirmed)
        }
        is FlashIt.FlashModuleUpdate -> {
            onFinish(false, 0)
        }
        is FlashIt.FlashScripts -> {
            if (flashIt.scripts.isEmpty() || flashIt.currentIndex >= flashIt.scripts.size) {
                onFinish(false, 0)
                return
            }
            val currentScript = flashIt.scripts[flashIt.currentIndex]
            onStdout("\n")
            val scriptUrl = runCatching {
                resolveScriptUrl(currentScript.path, flashIt.baseUrl)
            }.getOrElse {
                onStderr("Invalid script URL: ${it.message}\n")
                onFinish(false, 1)
                return
            }
            onStdout("Downloading script from: $scriptUrl\n")
            val scriptContent = runCatching { downloadScript(scriptUrl) }.getOrElse {
                onStderr("Failed to download script: $scriptUrl\n${it.message}\n")
                onFinish(false, 1)
                return
            }
            if (scriptContent.isBlank()) {
                onStderr("Downloaded script is empty\n")
                onFinish(false, 1)
                return
            }
            onStdout("Running script (${scriptContent.length} bytes)\n")
            val result = PresetPostInstallManager.runScript(scriptContent, onStdout, onStderr)
            onFinish(false, result.code)
        }
        FlashIt.FlashRestore -> restoreBoot(onFinish, onStdout, onStderr)
        FlashIt.FlashUninstall -> uninstallPermanently(onFinish, onStdout, onStderr)
    }
}

@Preview
@Composable
fun FlashScreenPreview() {
    FlashScreen(FlashIt.FlashUninstall)
}
