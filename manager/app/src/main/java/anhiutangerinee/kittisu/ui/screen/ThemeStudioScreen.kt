package anhiutangerinee.kittisu.ui.screen

import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.AutoAwesome
import androidx.compose.material.icons.twotone.Check
import androidx.compose.material.icons.twotone.Clear
import androidx.compose.material.icons.twotone.CloudDownload
import androidx.compose.material.icons.twotone.ColorLens
import androidx.compose.material.icons.twotone.Delete
import androidx.compose.material.icons.twotone.Download
import androidx.compose.material.icons.twotone.FileOpen
import androidx.compose.material.icons.twotone.Image
import androidx.compose.material.icons.twotone.MusicNote
import androidx.compose.material.icons.twotone.Palette
import androidx.compose.material.icons.twotone.Refresh
import androidx.compose.material.icons.twotone.RestartAlt
import androidx.compose.material.icons.twotone.SaveAlt
import androidx.compose.material.icons.twotone.Search
import androidx.compose.material.icons.twotone.Storefront
import androidx.compose.material.icons.twotone.TaskAlt
import androidx.compose.material.icons.twotone.Tune
import androidx.compose.material.icons.twotone.Visibility
import androidx.compose.material.icons.twotone.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import anhiutangerinee.kittisu.R
import anhiutangerinee.kittisu.data.theme.FptThemeCodec
import anhiutangerinee.kittisu.data.theme.FptThemeService
import anhiutangerinee.kittisu.data.theme.NovaThemeCodec
import anhiutangerinee.kittisu.data.theme.NovaThemeStoreService
import anhiutangerinee.kittisu.ui.component.settings.AppBackButton
import anhiutangerinee.kittisu.ui.navigation.LocalNavigator
import anhiutangerinee.kittisu.ui.theme.BackgroundManager
import anhiutangerinee.kittisu.ui.theme.ButtonCornerStyle
import anhiutangerinee.kittisu.ui.theme.ButtonFillStyle
import anhiutangerinee.kittisu.ui.theme.CardConfig
import anhiutangerinee.kittisu.ui.theme.CustomThemeConfig
import anhiutangerinee.kittisu.ui.theme.ThemeConfig
import anhiutangerinee.kittisu.ui.theme.ThemeManager
import anhiutangerinee.kittisu.ui.theme.ThemedActionButton
import anhiutangerinee.kittisu.ui.theme.m3CardContainerColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import zako.zako.zako.zakoui.screen.moreSettings.component.ImageCropDialog
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeStudioScreen() {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val scope = rememberCoroutineScope()

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })
    val selectedTab = pagerState.currentPage
    var activeStoreSource by rememberSaveable {
        mutableStateOf(if (ThemeConfig.isNovaTheme) "nova" else "finasu")
    }
    var onlineThemes by remember { mutableStateOf<List<FptThemeCodec.RemoteFinaTheme>>(emptyList()) }
    var onlineLoading by remember { mutableStateOf(false) }
    var onlineError by remember { mutableStateOf<String?>(null) }

    // SukiSU-Nova Theme Store state
    var novaBaseUrl by remember { mutableStateOf(NovaThemeStoreService.getConfiguredBaseUrl(context)) }
    var novaThemes by remember { mutableStateOf<List<NovaThemeCodec.NovaStoreEntry>>(emptyList()) }
    var novaActiveToken by remember { mutableStateOf(NovaThemeStoreService.cachedTokenForBase(novaBaseUrl)) }
    var novaHealth by remember { mutableStateOf<NovaThemeStoreService.StoreHealth?>(null) }
    var novaSavedAccount by remember { mutableStateOf(NovaThemeStoreService.getSavedAccount(context)) }
    var novaLoading by remember { mutableStateOf(false) }
    var novaError by remember { mutableStateOf<String?>(null) }
    var novaDeviceLimitError by remember { mutableStateOf(false) }
    var novaFromCache by remember { mutableStateOf(false) }
    var showNovaLoginDialog by remember { mutableStateOf(false) }
    var showNovaConfigDialog by remember { mutableStateOf(false) }

    var localThemes by remember { mutableStateOf<List<FptThemeCodec.LocalFinaTheme>>(emptyList()) }
    var busyMessage by remember { mutableStateOf<String?>(null) }
    val downloadProgressMap = remember { mutableStateMapOf<String, Float>() }

    // Dialog states
    var selectedRemoteDetail by remember { mutableStateOf<FptThemeCodec.RemoteFinaTheme?>(null) }
    var pendingDeleteLocal by remember { mutableStateOf<FptThemeCodec.LocalFinaTheme?>(null) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var exportMeta by remember {
        mutableStateOf(
            FptThemeCodec.FptMetadata(
                name = CustomThemeConfig.activeThemeName.ifBlank { "SovaSU Custom" },
                author = CustomThemeConfig.activeThemeAuthor.ifBlank { "SovaSU" },
                version = CustomThemeConfig.activeThemeVersion.ifBlank { "1.0" },
                description = CustomThemeConfig.activeThemeDescription,
            )
        )
    }

    // Working card crop state
    var pendingWorkingCropUri by remember { mutableStateOf<Uri?>(null) }
    var pendingFullScreenCropUri by remember { mutableStateOf<Uri?>(null) }

    val appliedMsg = stringResource(R.string.theme_applied_toast)
    val importedMsg = stringResource(R.string.theme_imported_toast)
    val exportedMsg = stringResource(R.string.theme_exported_toast)
    val resetMsg = stringResource(R.string.theme_reset_toast)
    val opFailedPrefix = stringResource(R.string.operation_failed)

    fun refreshLocal() {
        scope.launch {
            localThemes = FptThemeService.listLocalThemes(context)
        }
    }

    fun refreshOnline() {
        scope.launch {
            onlineLoading = true
            onlineError = null
            FptThemeService.fetchOnlineThemes()
                .onSuccess { list -> onlineThemes = list }
                .onFailure { err -> onlineError = err.message ?: "Network error" }
            onlineLoading = false
        }
    }

    fun refreshNovaStore() {
        scope.launch {
            novaLoading = true
            novaError = null
            novaDeviceLimitError = false
            val targetUrl = NovaThemeStoreService.getConfiguredBaseUrl(context)
            novaBaseUrl = targetUrl
            novaSavedAccount = NovaThemeStoreService.getSavedAccount(context)
            launch {
                NovaThemeStoreService.checkHealth(targetUrl)
                    .onSuccess { novaHealth = it }
            }
            NovaThemeStoreService.fetchCatalog(context, targetUrl)
                .onSuccess { res ->
                    novaThemes = res.catalog.themes
                    novaActiveToken = res.activeToken
                    novaFromCache = res.fromCache
                }
                .onFailure { err ->
                    novaError = err.message ?: "Network error"
                    novaDeviceLimitError = err is NovaThemeStoreService.DeviceLimitReachedException ||
                        err is NovaThemeStoreService.UnauthorizedStoreException
                }
            novaLoading = false
        }
    }

    LaunchedEffect(Unit) {
        refreshLocal()
        refreshOnline()
    }

    LaunchedEffect(activeStoreSource) {
        if (activeStoreSource == "nova" && novaThemes.isEmpty() && !novaLoading) {
            refreshNovaStore()
        }
    }

    val importFptLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            busyMessage = context.getString(R.string.theme_importing_busy)
            val fallbackName = queryDisplayName(context, uri)?.substringBeforeLast('.') ?: "Imported Theme"
            FptThemeService.importFptToLibrary(context, uri, fallbackName)
                .onSuccess { imported ->
                    localThemes = FptThemeService.listLocalThemes(context)
                    FptThemeService.applyLocalTheme(context, imported)
                        .onSuccess {
                            Toast.makeText(context, importedMsg, Toast.LENGTH_SHORT).show()
                        }
                        .onFailure { err ->
                            Toast.makeText(context, "$opFailedPrefix: ${err.message}", Toast.LENGTH_LONG).show()
                        }
                }
                .onFailure { err ->
                    Toast.makeText(context, "$opFailedPrefix: ${err.message}", Toast.LENGTH_LONG).show()
                }
            busyMessage = null
        }
    }

    val exportFptLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            busyMessage = context.getString(R.string.theme_exporting_busy)
            FptThemeService.exportCurrentTheme(context, uri, exportMeta)
                .onSuccess {
                    Toast.makeText(context, exportedMsg, Toast.LENGTH_SHORT).show()
                }
                .onFailure { err ->
                    Toast.makeText(context, "$opFailedPrefix: ${err.message}", Toast.LENGTH_LONG).show()
                }
            busyMessage = null
        }
    }

    val pickFullScreenBgLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        pendingFullScreenCropUri = uri
    }

    val pickWorkingBgLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        pendingWorkingCropUri = uri
    }

    val pickBgmLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch(Dispatchers.IO) {
            runCatching {
                val rawName = queryDisplayName(context, uri) ?: "background_music.mp3"
                val ext = rawName.substringAfterLast('.', "mp3").lowercase().take(8)
                val safeStem = FptThemeCodec.sanitizeFilename(rawName.substringBeforeLast('.'))
                val bgmDir = CustomThemeConfig.getBgmDir(context)
                bgmDir.listFiles()?.forEach { it.delete() }
                val dst = File(bgmDir, "$safeStem.$ext")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(dst).use { output -> input.copyTo(output) }
                } ?: error("Cannot read selected audio file")
                withContext(Dispatchers.Main) {
                    CustomThemeConfig.bgmEnabled = true
                    CustomThemeConfig.bgmFilename = dst.name
                    if (CustomThemeConfig.bgmTrackName.isBlank()) {
                        CustomThemeConfig.bgmTrackName = rawName.substringBeforeLast('.')
                    }
                    CustomThemeConfig.save(context)
                }
            }.onFailure { err ->
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "$opFailedPrefix: ${err.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    pendingWorkingCropUri?.let { cropUri ->
        ImageCropDialog(
            imageUri = cropUri,
            aspectRatio = 16f / 9f,
            title = stringResource(R.string.settings_custom_background),
            onDismiss = { pendingWorkingCropUri = null },
            onConfirm = { transformation ->
                pendingWorkingCropUri = null
                scope.launch(Dispatchers.IO) {
                    BackgroundManager.saveAndApplyCustomBackground(context, cropUri, transformation)
                }
            }
        )
    }

    pendingFullScreenCropUri?.let { cropUri ->
        val dm = context.resources.displayMetrics
        val ratio = (dm.widthPixels.toFloat() / dm.heightPixels.coerceAtLeast(1).toFloat()).coerceIn(0.4f, 0.8f)
        ImageCropDialog(
            imageUri = cropUri,
            aspectRatio = ratio,
            title = stringResource(R.string.theme_fullscreen_bg_title),
            onDismiss = { pendingFullScreenCropUri = null },
            onConfirm = { transformation ->
                pendingFullScreenCropUri = null
                scope.launch(Dispatchers.IO) {
                    BackgroundManager.saveFullScreenBackground(context, cropUri, transformation)
                }
            }
        )
    }

    fun downloadAndApplyRemote(theme: FptThemeCodec.RemoteFinaTheme) {
        if (downloadProgressMap.containsKey(theme.id)) return
        scope.launch {
            downloadProgressMap[theme.id] = 0.02f
            val dl = FptThemeService.downloadOnlineTheme(context, theme) { frac ->
                downloadProgressMap[theme.id] = frac.coerceIn(0.02f, 1f)
            }
            downloadProgressMap.remove(theme.id)
            dl.onSuccess { local ->
                localThemes = FptThemeService.listLocalThemes(context)
                busyMessage = context.getString(R.string.theme_applying_busy)
                FptThemeService.applyLocalTheme(context, local)
                    .onSuccess {
                        Toast.makeText(context, appliedMsg, Toast.LENGTH_SHORT).show()
                    }
                    .onFailure { err ->
                        Toast.makeText(context, "$opFailedPrefix: ${err.message}", Toast.LENGTH_LONG).show()
                    }
                busyMessage = null
            }.onFailure { err ->
                Toast.makeText(context, "$opFailedPrefix: ${err.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun applyLocal(local: FptThemeCodec.LocalFinaTheme) {
        scope.launch {
            busyMessage = context.getString(R.string.theme_applying_busy)
            FptThemeService.applyLocalTheme(context, local)
                .onSuccess {
                    Toast.makeText(context, appliedMsg, Toast.LENGTH_SHORT).show()
                }
                .onFailure { err ->
                    Toast.makeText(context, "$opFailedPrefix: ${err.message}", Toast.LENGTH_LONG).show()
                }
            busyMessage = null
        }
    }

    fun downloadAndApplyNova(entry: NovaThemeCodec.NovaStoreEntry) {
        val progressKey = "nova_${entry.id}"
        if (downloadProgressMap.containsKey(progressKey)) return
        scope.launch {
            downloadProgressMap[progressKey] = 0.02f
            val res = NovaThemeStoreService.downloadThemeToLibrary(
                context = context,
                entry = entry,
                baseUrl = novaBaseUrl,
            ) { progress ->
                downloadProgressMap[progressKey] = progress.coerceIn(0f, 1f)
            }
            downloadProgressMap.remove(progressKey)
            res.onSuccess { local ->
                localThemes = FptThemeService.listLocalThemes(context)
                busyMessage = context.getString(R.string.theme_applying_busy)
                FptThemeService.applyLocalTheme(context, local)
                    .onSuccess {
                        Toast.makeText(context, appliedMsg, Toast.LENGTH_SHORT).show()
                    }
                    .onFailure { err ->
                        Toast.makeText(context, "$opFailedPrefix: ${err.message}", Toast.LENGTH_LONG).show()
                    }
                busyMessage = null
            }.onFailure { err ->
                Toast.makeText(context, "$opFailedPrefix: ${err.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    if (showNovaLoginDialog) {
        NovaAccountLoginDialog(
            baseUrl = novaBaseUrl,
            savedAccount = novaSavedAccount,
            onDismiss = { showNovaLoginDialog = false },
            onSignedIn = { info ->
                novaSavedAccount = info
                showNovaLoginDialog = false
                refreshNovaStore()
            },
            onSignedOut = {
                novaSavedAccount = null
                novaThemes = emptyList()
                novaActiveToken = ""
                showNovaLoginDialog = false
                refreshNovaStore()
            }
        )
    }

    if (showNovaConfigDialog) {
        NovaStoreConfigDialog(
            initialBaseUrl = novaBaseUrl,
            initialToken = NovaThemeStoreService.getManualToken(context),
            onDismiss = { showNovaConfigDialog = false },
            onSave = { newUrl, newToken ->
                NovaThemeStoreService.setConfiguredBaseUrl(context, newUrl)
                NovaThemeStoreService.setManualToken(context, newToken)
                novaBaseUrl = newUrl
                novaThemes = emptyList()
                novaHealth = null
                showNovaConfigDialog = false
                refreshNovaStore()
            }
        )
    }

    if (busyMessage != null) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {},
            text = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    Text(text = busyMessage.orEmpty(), style = MaterialTheme.typography.bodyMedium)
                }
            }
        )
    }

    selectedRemoteDetail?.let { detail ->
        val localMatch = localThemes.firstOrNull { it.id == detail.id }
        val progress = downloadProgressMap[detail.id]
        AlertDialog(
            onDismissRequest = { selectedRemoteDetail = null },
            shape = MaterialTheme.shapes.extraLarge,
            title = {
                Text(
                    text = detail.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (detail.previewUrl.isNotBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(detail.previewUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = detail.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(MaterialTheme.shapes.large)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        )
                    }
                    Text(
                        text = "${detail.author} · v${detail.version} · ${detail.type}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (detail.description.isNotBlank()) {
                        Text(
                            text = detail.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (progress != null) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                ThemedActionButton(
                    enabled = progress == null,
                    onClick = {
                        selectedRemoteDetail = null
                        if (localMatch != null) {
                            applyLocal(localMatch)
                        } else {
                            downloadAndApplyRemote(detail)
                        }
                    }
                ) {
                    Text(
                        text = if (localMatch != null) {
                            stringResource(R.string.theme_apply)
                        } else {
                            stringResource(R.string.theme_download_and_apply)
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedRemoteDetail = null }) {
                    Text(stringResource(R.string.close))
                }
            }
        )
    }

    pendingDeleteLocal?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteLocal = null },
            title = { Text(stringResource(R.string.theme_delete_title)) },
            text = { Text(stringResource(R.string.theme_delete_msg, target.name)) },
            confirmButton = {
                Button(
                    onClick = {
                        pendingDeleteLocal = null
                        scope.launch {
                            FptThemeService.deleteLocalTheme(target)
                            localThemes = FptThemeService.listLocalThemes(context)
                        }
                    }
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteLocal = null }) {
                    Text(stringResource(android.R.string.cancel))
                }
            }
        )
    }

    if (showExportDialog) {
        var nameInput by remember(showExportDialog) {
            mutableStateOf(CustomThemeConfig.activeThemeName.ifBlank { "SovaSU Theme" })
        }
        var authorInput by remember(showExportDialog) {
            mutableStateOf(CustomThemeConfig.activeThemeAuthor.ifBlank { "SovaSU User" })
        }
        var descInput by remember(showExportDialog) {
            mutableStateOf(CustomThemeConfig.activeThemeDescription)
        }
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text(stringResource(R.string.theme_export_fpt)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        singleLine = true,
                        label = { Text(stringResource(R.string.theme_meta_name)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = authorInput,
                        onValueChange = { authorInput = it },
                        singleLine = true,
                        label = { Text(stringResource(R.string.theme_meta_author)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = descInput,
                        onValueChange = { descInput = it },
                        maxLines = 3,
                        label = { Text(stringResource(R.string.theme_meta_desc)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                ThemedActionButton(
                    enabled = nameInput.isNotBlank(),
                    onClick = {
                        val safeName = FptThemeCodec.sanitizeFilename(nameInput)
                        exportMeta = FptThemeCodec.FptMetadata(
                            name = nameInput.trim(),
                            author = authorInput.trim().ifBlank { "SovaSU" },
                            version = "1.0",
                            description = descInput.trim(),
                        )
                        showExportDialog = false
                        exportFptLauncher.launch("$safeName.fpt")
                    }
                ) {
                    Text(stringResource(R.string.theme_export_action))
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text(stringResource(android.R.string.cancel))
                }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text(stringResource(R.string.theme_reset_all)) },
            text = { Text(stringResource(R.string.theme_reset_confirm_msg)) },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        scope.launch {
                            FptThemeService.resetAllThemeCustomizations(context)
                            Toast.makeText(context, resetMsg, Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(stringResource(android.R.string.cancel))
                }
            }
        )
    }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val headerSurfaceColor = if (ThemeConfig.isFullScreenBackgroundEnabled || ThemeConfig.isEnableBlur) {
        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.82f)
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                scrollBehavior = scrollBehavior,
                title = {
                    Text(
                        text = stringResource(R.string.ui_theme_title),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    AppBackButton(onClick = { navigator.pop() })
                },
                actions = {
                    IconButton(onClick = { importFptLauncher.launch(arrayOf("*/*")) }) {
                        Icon(
                            imageVector = Icons.TwoTone.FileOpen,
                            contentDescription = stringResource(R.string.theme_import_fpt)
                        )
                    }
                    IconButton(onClick = { showExportDialog = true }) {
                        Icon(
                            imageVector = Icons.TwoTone.SaveAlt,
                            contentDescription = stringResource(R.string.theme_export_fpt)
                        )
                    }
                    if (selectedTab == 0) {
                        IconButton(onClick = {
                            if (activeStoreSource == "nova") refreshNovaStore() else refreshOnline()
                        }) {
                            Icon(
                                imageVector = Icons.TwoTone.Refresh,
                                contentDescription = stringResource(R.string.network_retry)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = headerSurfaceColor,
                    scrolledContainerColor = headerSurfaceColor,
                )
            )
        },
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
        ) {
            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = headerSurfaceColor,
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(
                                0,
                                animationSpec = spring(dampingRatio = 0.88f, stiffness = 420f)
                            )
                        }
                    },
                    text = {
                        Text(
                            stringResource(R.string.theme_tab_store),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    icon = { Icon(Icons.TwoTone.Storefront, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = {
                        refreshLocal()
                        scope.launch {
                            pagerState.animateScrollToPage(
                                1,
                                animationSpec = spring(dampingRatio = 0.88f, stiffness = 420f)
                            )
                        }
                    },
                    text = {
                        Text(
                            stringResource(R.string.theme_tab_library),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    icon = { Icon(Icons.TwoTone.Palette, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(
                                2,
                                animationSpec = spring(dampingRatio = 0.88f, stiffness = 420f)
                            )
                        }
                    },
                    text = {
                        Text(
                            stringResource(R.string.theme_tab_customize),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    icon = { Icon(Icons.TwoTone.Tune, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }

            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                when (page) {
                    0 -> Column(modifier = Modifier.fillMaxSize()) {
                        // Store provider pill switcher: FinaSU Store <-> SukiSU-Nova Store
                        Surface(
                            shape = CircleShape,
                            color = m3CardContainerColor().copy(alpha = CardConfig.cardAlpha.coerceAtLeast(0.90f)),
                            border = BorderStroke(
                                0.6.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(
                                    "finasu" to stringResource(R.string.theme_store_finasu),
                                    "nova" to stringResource(R.string.theme_store_nova),
                                ).forEach { (key, label) ->
                                    val selected = activeStoreSource == key
                                    Surface(
                                        onClick = { activeStoreSource = key },
                                        shape = CircleShape,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            Color.Transparent
                                        },
                                        contentColor = if (selected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp, horizontal = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (activeStoreSource == "nova") {
                            NovaOnlineStoreTab(
                                themes = novaThemes,
                                localThemes = localThemes,
                                activeBaseUrl = novaBaseUrl,
                                activeToken = novaActiveToken,
                                health = novaHealth,
                                savedAccount = novaSavedAccount,
                                isLoading = novaLoading,
                                error = novaError,
                                isDeviceLimitError = novaDeviceLimitError,
                                isFromCache = novaFromCache,
                                downloadProgress = downloadProgressMap,
                                bottomPadding = innerPadding.calculateBottomPadding(),
                                onRetry = { refreshNovaStore() },
                                onOpenLogin = { showNovaLoginDialog = true },
                                onOpenConfig = { showNovaConfigDialog = true },
                                onImportLocalSukisu = { importFptLauncher.launch(arrayOf("*/*")) },
                                onDownloadAndApply = { downloadAndApplyNova(it) },
                                onApplyLocal = { applyLocal(it) },
                            )
                        } else {
                            OnlineStoreTab(
                                themes = onlineThemes,
                                localThemes = localThemes,
                                isLoading = onlineLoading,
                                error = onlineError,
                                downloadProgress = downloadProgressMap,
                                bottomPadding = innerPadding.calculateBottomPadding(),
                                onRetry = { refreshOnline() },
                                onCardClick = { selectedRemoteDetail = it },
                                onDownloadAndApply = { downloadAndApplyRemote(it) },
                                onApplyLocal = { applyLocal(it) },
                            )
                        }
                    }
                    1 -> LocalLibraryTab(
                        localThemes = localThemes,
                        bottomPadding = innerPadding.calculateBottomPadding(),
                        onImportClick = { importFptLauncher.launch(arrayOf("*/*")) },
                        onExportClick = { showExportDialog = true },
                        onResetClick = { showResetConfirm = true },
                        onApply = { applyLocal(it) },
                        onDelete = { pendingDeleteLocal = it },
                    )
                    else -> CustomizeStudioTab(
                        bottomPadding = innerPadding.calculateBottomPadding(),
                        onPickFullScreenBg = { pickFullScreenBgLauncher.launch("image/*") },
                        onClearFullScreenBg = { BackgroundManager.clearFullScreenBackground(context) },
                        onPickWorkingBg = { pickWorkingBgLauncher.launch("image/*") },
                        onClearWorkingBg = { BackgroundManager.clearCustomBackground(context) },
                        onPickBgmFile = { pickBgmLauncher.launch(arrayOf("audio/*")) },
                        onClearBgmFile = {
                            CustomThemeConfig.bgmEnabled = false
                            CustomThemeConfig.bgmFilename = null
                            CustomThemeConfig.bgmTrackName = ""
                            runCatching { CustomThemeConfig.getBgmDir(context).deleteRecursively() }
                            CustomThemeConfig.save(context)
                        },
                        onExportClick = { showExportDialog = true },
                        onResetClick = { showResetConfirm = true },
                    )
                }
            }
        }
    }
}

@Composable
private fun OnlineStoreTab(
    themes: List<FptThemeCodec.RemoteFinaTheme>,
    localThemes: List<FptThemeCodec.LocalFinaTheme>,
    isLoading: Boolean,
    error: String?,
    downloadProgress: Map<String, Float>,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onRetry: () -> Unit,
    onCardClick: (FptThemeCodec.RemoteFinaTheme) -> Unit,
    onDownloadAndApply: (FptThemeCodec.RemoteFinaTheme) -> Unit,
    onApplyLocal: (FptThemeCodec.LocalFinaTheme) -> Unit,
) {
    val context = LocalContext.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var typeFilter by rememberSaveable { mutableStateOf("all") }

    val filtered = remember(themes, searchQuery, typeFilter) {
        val q = searchQuery.trim().lowercase()
        themes.filter { t ->
            val typeOk = when (typeFilter) {
                "phone" -> t.type.equals("phone", ignoreCase = true)
                "tablet" -> t.type.equals("tablet", ignoreCase = true)
                else -> true
            }
            val queryOk = q.isEmpty() ||
                t.name.lowercase().contains(q) ||
                t.author.lowercase().contains(q) ||
                t.description.lowercase().contains(q)
            typeOk && queryOk
        }
    }

    val localById = remember(localThemes) { localThemes.associateBy { it.id } }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 152.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = bottomPadding + 24.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }, contentType = "store_header") {
            val chipColors = studioFilterChipColors()
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    leadingIcon = { Icon(Icons.TwoTone.Search, contentDescription = null) },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.TwoTone.Clear, contentDescription = null)
                            }
                        }
                    } else null,
                    placeholder = { Text(stringResource(R.string.theme_store_search_hint), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = typeFilter == "all",
                        onClick = { typeFilter = "all" },
                        colors = chipColors,
                        label = { Text(stringResource(R.string.theme_filter_all)) }
                    )
                    FilterChip(
                        selected = typeFilter == "phone",
                        onClick = { typeFilter = "phone" },
                        colors = chipColors,
                        label = { Text(stringResource(R.string.theme_filter_phone)) }
                    )
                    FilterChip(
                        selected = typeFilter == "tablet",
                        onClick = { typeFilter = "tablet" },
                        colors = chipColors,
                        label = { Text(stringResource(R.string.theme_filter_tablet)) }
                    )
                }
            }
        }

        if (isLoading && themes.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        } else if (error != null && themes.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = m3CardContainerColor().copy(alpha = CardConfig.cardAlpha),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.theme_store_load_failed, error),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        ThemedActionButton(onClick = onRetry) {
                            Text(stringResource(R.string.network_retry))
                        }
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }, contentType = { "store_card" }) { theme ->
                val localMatch = localById[theme.id]
                val isActive = CustomThemeConfig.activeThemeId == theme.id
                val progress = downloadProgress[theme.id]
                val cardAlpha = studioCardAlpha()
                val previewRequest = remember(theme.previewUrl) {
                    if (theme.previewUrl.isNotBlank()) {
                        ImageRequest.Builder(context)
                            .data(theme.previewUrl)
                            .size(420, 600)
                            .precision(coil.size.Precision.INEXACT)
                            .crossfade(180)
                            .build()
                    } else null
                }

                Surface(
                    onClick = { onCardClick(theme) },
                    shape = MaterialTheme.shapes.large,
                    color = m3CardContainerColor().copy(alpha = cardAlpha),
                    border = if (isActive) {
                        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                    } else if (ThemeConfig.isFullScreenBackgroundEnabled) {
                        BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(9f / 13f)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.TwoTone.Wallpaper,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.size(32.dp)
                            )
                            if (previewRequest != null) {
                                AsyncImage(
                                    model = previewRequest,
                                    contentDescription = theme.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            if (isActive) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.TwoTone.Check,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .padding(4.dp)
                                            .size(16.dp)
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = theme.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = theme.author,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )

                            if (progress != null) {
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                Spacer(Modifier.height(6.dp))
                                ThemedActionButton(
                                    onClick = {
                                        if (localMatch != null) {
                                            onApplyLocal(localMatch)
                                        } else {
                                            onDownloadAndApply(theme)
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 36.dp)
                                ) {
                                    Icon(
                                        imageVector = if (localMatch != null) {
                                            Icons.TwoTone.Check
                                        } else {
                                            Icons.TwoTone.CloudDownload
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = when {
                                            isActive -> stringResource(R.string.theme_active)
                                            localMatch != null -> stringResource(R.string.theme_apply)
                                            else -> stringResource(R.string.theme_download_short)
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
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
private fun LocalLibraryTab(
    localThemes: List<FptThemeCodec.LocalFinaTheme>,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onImportClick: () -> Unit,
    onExportClick: () -> Unit,
    onResetClick: () -> Unit,
    onApply: (FptThemeCodec.LocalFinaTheme) -> Unit,
    onDelete: (FptThemeCodec.LocalFinaTheme) -> Unit,
) {
    val context = LocalContext.current
    val cardAlpha = studioCardAlpha()
    val outlinedBg = studioOutlinedButtonColors()
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 760.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = bottomPadding + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = m3CardContainerColor().copy(alpha = cardAlpha),
                border = if (ThemeConfig.isFullScreenBackgroundEnabled) {
                    BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                } else null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.theme_active_section),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = CustomThemeConfig.activeThemeName.ifBlank {
                            stringResource(R.string.theme_default_name)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (CustomThemeConfig.activeThemeAuthor.isNotBlank()) {
                        Text(
                            text = "${CustomThemeConfig.activeThemeAuthor} · v${CustomThemeConfig.activeThemeVersion}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemedActionButton(
                            onClick = onImportClick,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.TwoTone.FileOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.theme_import_fpt), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        FilledTonalButton(
                            onClick = onExportClick,
                            shape = CustomThemeConfig.effectiveButtonShape(),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.TwoTone.SaveAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.theme_export_fpt), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    OutlinedButton(
                        onClick = onResetClick,
                        shape = CustomThemeConfig.effectiveButtonShape(),
                        colors = outlinedBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.TwoTone.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.theme_reset_all), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        if (localThemes.isEmpty()) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = m3CardContainerColor().copy(alpha = cardAlpha),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.TwoTone.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = stringResource(R.string.theme_library_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(localThemes, key = { it.id }, contentType = { "local_theme" }) { item ->
                val isActive = CustomThemeConfig.activeThemeId == item.id
                val thumbRequest = remember(item.previewPath) {
                    item.previewPath?.let { path ->
                        ImageRequest.Builder(context)
                            .data(File(path))
                            .size(192, 192)
                            .precision(coil.size.Precision.INEXACT)
                            .crossfade(160)
                            .build()
                    }
                }
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = m3CardContainerColor().copy(alpha = cardAlpha),
                    border = if (isActive) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                    else if (ThemeConfig.isFullScreenBackgroundEnabled) {
                        BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(MaterialTheme.shapes.medium)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.TwoTone.Wallpaper, contentDescription = null)
                            if (thumbRequest != null) {
                                AsyncImage(
                                    model = thumbRequest,
                                    contentDescription = item.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${item.author} · v${item.version}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (!item.bgmTrackName.isNullOrBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.TwoTone.MusicNote,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = item.bgmTrackName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        ThemedActionButton(
                            onClick = { onApply(item) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 36.dp),
                        ) {
                            Text(
                                text = if (isActive) {
                                    stringResource(R.string.theme_active)
                                } else {
                                    stringResource(R.string.theme_apply)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                        IconButton(onClick = { onDelete(item) }) {
                            Icon(
                                imageVector = Icons.TwoTone.Delete,
                                contentDescription = stringResource(R.string.delete),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomizeStudioTab(
    bottomPadding: androidx.compose.ui.unit.Dp,
    onPickFullScreenBg: () -> Unit,
    onClearFullScreenBg: () -> Unit,
    onPickWorkingBg: () -> Unit,
    onClearWorkingBg: () -> Unit,
    onPickBgmFile: () -> Unit,
    onClearBgmFile: () -> Unit,
    onExportClick: () -> Unit,
    onResetClick: () -> Unit,
) {
    val context = LocalContext.current
    var showHexColorDialogFor by remember { mutableStateOf<String?>(null) } // "seed" or "button"

    showHexColorDialogFor?.let { target ->
        val initialHex = remember(target) {
            val argb = if (target == "button") {
                CustomThemeConfig.customButtonColorArgb
            } else {
                CustomThemeConfig.customSeedColorArgb
            }
            if (argb != 0) String.format("#%06X", argb and 0xFFFFFF) else "#4355B9"
        }
        var hexText by remember(target) { mutableStateOf(initialHex) }
        val parsed = remember(hexText) { parseHexColorOrNull(hexText) }

        AlertDialog(
            onDismissRequest = { showHexColorDialogFor = null },
            title = { Text(stringResource(R.string.theme_custom_hex_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = hexText,
                        onValueChange = { hexText = it },
                        singleLine = true,
                        label = { Text("#RRGGBB") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (parsed != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .clip(MaterialTheme.shapes.medium)
                                .background(Color(parsed))
                        )
                    }
                }
            },
            confirmButton = {
                ThemedActionButton(
                    enabled = parsed != null,
                    onClick = {
                        val colorInt = parsed ?: return@ThemedActionButton
                        if (target == "button") {
                            CustomThemeConfig.customButtonColorArgb = colorInt
                        } else {
                            ThemeManager.saveDynamicColorState(context, false)
                            CustomThemeConfig.customSeedColorArgb = colorInt
                        }
                        CustomThemeConfig.save(context)
                        showHexColorDialogFor = null
                    }
                ) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showHexColorDialogFor = null }) {
                    Text(stringResource(android.R.string.cancel))
                }
            }
        )
    }

    val cardAlpha = studioCardAlpha()
    val chipColors = studioFilterChipColors()
    val outlinedBg = studioOutlinedButtonColors()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 760.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = bottomPadding + 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Live Preview Card
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = m3CardContainerColor().copy(alpha = cardAlpha),
                border = if (ThemeConfig.isFullScreenBackgroundEnabled) {
                    BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                } else null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.TwoTone.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = stringResource(R.string.theme_live_preview),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondaryContainer,
                                MaterialTheme.colorScheme.tertiaryContainer,
                            ).forEach { swatch ->
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                        .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                )
                            }
                        }
                    }

                    // Mini Working Card preview reflecting corner radius & display toggles
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = CardConfig.cardAlpha),
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (CustomThemeConfig.showWorkingCardIcon) {
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.TwoTone.TaskAlt,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                if (CustomThemeConfig.showWorkingCardText) {
                                    Text(
                                        text = stringResource(R.string.home_working),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                    )
                                }
                                if (CustomThemeConfig.showWorkingCardMode) {
                                    Text(
                                        text = CustomThemeConfig.activeThemeName.ifBlank { "SovaSU · LKM" },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            ThemedActionButton(
                                onClick = {},
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.heightIn(min = 34.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.theme_preview_sample_btn),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    val previewBgm = CustomThemeConfig.displayBgmTitle()
                    if (CustomThemeConfig.bgmEnabled && previewBgm.isNotBlank()) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.75f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.TwoTone.MusicNote,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = previewBgm,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "BGM",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemedActionButton(
                            onClick = onExportClick,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.TwoTone.SaveAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.theme_export_fpt), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onResetClick,
                            shape = CustomThemeConfig.effectiveButtonShape(),
                            colors = outlinedBg,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Text(stringResource(R.string.theme_reset_short), maxLines = 1)
                        }
                    }
                }
            }
        }

        // Section 0: UI Layout Style (Default / BakaSU / SukiSU-Nova)
        item {
            StudioSectionCard(
                icon = Icons.TwoTone.Palette,
                title = stringResource(R.string.ui_theme_title),
            ) {
                Text(
                    text = stringResource(R.string.ui_theme_summary),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val styles = listOf(
                        anhiutangerinee.kittisu.ui.theme.AppUiTheme.DEFAULT to R.string.ui_theme_default,
                        anhiutangerinee.kittisu.ui.theme.AppUiTheme.BAKASU to R.string.ui_theme_bakasu,
                        anhiutangerinee.kittisu.ui.theme.AppUiTheme.NOVA to R.string.ui_theme_nova,
                    )
                    styles.forEach { (uiStyle, labelRes) ->
                        FilterChip(
                            selected = ThemeConfig.uiTheme == uiStyle,
                            onClick = {
                                anhiutangerinee.kittisu.ui.theme.ThemeManager.saveUiTheme(context, uiStyle)
                            },
                            colors = chipColors,
                            label = { Text(stringResource(labelRes)) }
                        )
                    }
                }
            }
        }

        // Section 1: Buttons
        item {
            StudioSectionCard(
                icon = Icons.TwoTone.Tune,
                title = stringResource(R.string.theme_section_buttons),
            ) {
                Text(
                    text = stringResource(R.string.theme_button_corner_style),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ButtonCornerStyle.entries.forEach { style ->
                        FilterChip(
                            selected = CustomThemeConfig.buttonCornerStyle == style,
                            onClick = {
                                CustomThemeConfig.buttonCornerStyle = style
                                CustomThemeConfig.save(context)
                            },
                            colors = chipColors,
                            label = {
                                Text(
                                    when (style) {
                                        ButtonCornerStyle.DEFAULT -> stringResource(R.string.theme_btn_default)
                                        ButtonCornerStyle.PILL -> stringResource(R.string.theme_btn_pill)
                                        ButtonCornerStyle.ROUNDED -> stringResource(R.string.theme_btn_rounded)
                                        ButtonCornerStyle.SOFT -> stringResource(R.string.theme_btn_soft)
                                        ButtonCornerStyle.SHARP -> stringResource(R.string.theme_btn_sharp)
                                    }
                                )
                            }
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.theme_button_fill_style),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ButtonFillStyle.entries.forEach { fill ->
                        FilterChip(
                            selected = CustomThemeConfig.buttonFillStyle == fill,
                            onClick = {
                                CustomThemeConfig.buttonFillStyle = fill
                                CustomThemeConfig.save(context)
                            },
                            colors = chipColors,
                            label = {
                                Text(
                                    when (fill) {
                                        ButtonFillStyle.FILLED -> stringResource(R.string.theme_fill_filled)
                                        ButtonFillStyle.TONAL -> stringResource(R.string.theme_fill_tonal)
                                        ButtonFillStyle.OUTLINED -> stringResource(R.string.theme_fill_outlined)
                                    }
                                )
                            }
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.theme_button_accent_color),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(onClick = { showHexColorDialogFor = "button" }) {
                        Text("#HEX")
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ColorSwatchCircle(
                        color = MaterialTheme.colorScheme.primary,
                        selected = CustomThemeConfig.customButtonColorArgb == 0,
                        isAuto = true,
                        onClick = {
                            CustomThemeConfig.customButtonColorArgb = 0
                            CustomThemeConfig.save(context)
                        }
                    )
                    FptThemeCodec.FINASU_COLORS.values.take(12).forEach { argb ->
                        ColorSwatchCircle(
                            color = Color(argb),
                            selected = CustomThemeConfig.customButtonColorArgb == argb,
                            onClick = {
                                CustomThemeConfig.customButtonColorArgb = argb
                                CustomThemeConfig.save(context)
                            }
                        )
                    }
                }
            }
        }

        // Section 2: Backgrounds & Surfaces
        item {
            StudioSectionCard(
                icon = Icons.TwoTone.Wallpaper,
                title = stringResource(R.string.theme_section_backgrounds),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemedActionButton(
                        onClick = onPickFullScreenBg,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.TwoTone.Wallpaper, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.theme_pick_fullscreen_bg), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (ThemeConfig.isFullScreenBackgroundEnabled) {
                        OutlinedButton(
                            onClick = onClearFullScreenBg,
                            shape = CustomThemeConfig.effectiveButtonShape(),
                            colors = outlinedBg,
                        ) {
                            Icon(Icons.TwoTone.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = onPickWorkingBg,
                        shape = CustomThemeConfig.effectiveButtonShape(),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.TwoTone.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.theme_pick_working_bg), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (ThemeConfig.customBackgroundUri != null) {
                        OutlinedButton(
                            onClick = onClearWorkingBg,
                            shape = CustomThemeConfig.effectiveButtonShape(),
                            colors = outlinedBg,
                        ) {
                            Icon(Icons.TwoTone.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                val hasAnyBg = ThemeConfig.isFullScreenBackgroundEnabled || ThemeConfig.customBackgroundUri != null
                if (hasAnyBg) {
                    Text(
                        text = stringResource(R.string.theme_overlay_presets),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val presets = listOf(
                            Triple(R.string.theme_overlay_frosted, 0.88f, 0.25f),
                            Triple(R.string.theme_overlay_balanced, 0.78f, 0.35f),
                            Triple(R.string.theme_overlay_dark, 0.84f, 0.55f),
                            Triple(R.string.theme_overlay_clear, 0.62f, 0.12f),
                        )
                        presets.forEach { (labelRes, presetAlpha, presetDim) ->
                            val isSelected = kotlin.math.abs(CardConfig.cardAlpha - presetAlpha) < 0.03f &&
                                kotlin.math.abs(ThemeConfig.fullScreenBackgroundDim - presetDim) < 0.04f
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    CardConfig.updateAlpha(presetAlpha, isCustom = true)
                                    CardConfig.save(context)
                                    BackgroundManager.saveFullScreenBackgroundDim(context, presetDim)
                                },
                                colors = chipColors,
                                label = { Text(stringResource(labelRes)) }
                            )
                        }
                    }
                }

                StudioSliderRow(
                    label = stringResource(R.string.settings_card_alpha),
                    valueText = if (hasAnyBg) {
                        "${(CardConfig.cardAlpha * 100f).roundToInt()}%"
                    } else {
                        stringResource(R.string.theme_card_alpha_needs_bg)
                    },
                    value = CardConfig.cardAlpha,
                    range = 0.15f..1f,
                    enabled = hasAnyBg,
                    onValueChange = {
                        CardConfig.updateAlpha(it, isCustom = true)
                        CardConfig.save(context)
                    }
                )

                StudioSliderRow(
                    label = stringResource(R.string.theme_fullscreen_dim),
                    valueText = "${(ThemeConfig.fullScreenBackgroundDim * 100f).roundToInt()}%",
                    value = ThemeConfig.fullScreenBackgroundDim,
                    range = 0f..0.85f,
                    onValueChange = {
                        BackgroundManager.saveFullScreenBackgroundDim(context, it)
                    }
                )

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    StudioSliderRow(
                        label = stringResource(R.string.theme_fullscreen_blur),
                        valueText = "${CustomThemeConfig.fullScreenBackgroundBlurDp.roundToInt()} dp",
                        value = CustomThemeConfig.fullScreenBackgroundBlurDp,
                        range = 0f..25f,
                        onValueChange = {
                            CustomThemeConfig.fullScreenBackgroundBlurDp = it
                            CustomThemeConfig.save(context)
                        }
                    )
                }

                StudioSliderRow(
                    label = stringResource(R.string.settings_background_dim),
                    valueText = "${(ThemeConfig.backgroundDim * 100f).roundToInt()}%",
                    value = ThemeConfig.backgroundDim,
                    range = 0f..0.85f,
                    onValueChange = {
                        BackgroundManager.saveBackgroundDim(context, it)
                    }
                )

                val cardRadiusVal = if (CustomThemeConfig.cardCornerRadiusDp < 0) 16f else CustomThemeConfig.cardCornerRadiusDp.toFloat()
                StudioSliderRow(
                    label = stringResource(R.string.theme_card_corner_radius),
                    valueText = if (CustomThemeConfig.cardCornerRadiusDp < 0) {
                        stringResource(R.string.theme_btn_default)
                    } else {
                        "${CustomThemeConfig.cardCornerRadiusDp} dp"
                    },
                    value = cardRadiusVal,
                    range = 0f..32f,
                    onValueChange = {
                        CustomThemeConfig.cardCornerRadiusDp = it.roundToInt()
                        CustomThemeConfig.save(context)
                    },
                    trailingAction = if (CustomThemeConfig.cardCornerRadiusDp >= 0) {
                        {
                            TextButton(
                                onClick = {
                                    CustomThemeConfig.cardCornerRadiusDp = -1
                                    CustomThemeConfig.save(context)
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.theme_btn_default),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    } else null
                )
            }
        }

        // Section 3: Colors & Theme Mode
        item {
            StudioSectionCard(
                icon = Icons.TwoTone.ColorLens,
                title = stringResource(R.string.theme_section_colors),
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val mode = ThemeConfig.forceDarkMode
                    FilterChip(
                        selected = mode == null,
                        onClick = { ThemeManager.saveThemeMode(context, null) },
                        colors = chipColors,
                        label = { Text(stringResource(R.string.theme_mode_system)) }
                    )
                    FilterChip(
                        selected = mode == false,
                        onClick = { ThemeManager.saveThemeMode(context, false) },
                        colors = chipColors,
                        label = { Text(stringResource(R.string.theme_mode_light)) }
                    )
                    FilterChip(
                        selected = mode == true,
                        onClick = { ThemeManager.saveThemeMode(context, true) },
                        colors = chipColors,
                        label = { Text(stringResource(R.string.theme_mode_dark)) }
                    )
                }

                StudioSwitchRow(
                    title = stringResource(R.string.dynamic_color_title),
                    checked = ThemeConfig.useDynamicColor,
                    onCheckedChange = { enabled ->
                        ThemeManager.saveDynamicColorState(context, enabled)
                        if (enabled) {
                            CustomThemeConfig.customSeedColorArgb = 0
                            CustomThemeConfig.save(context)
                        }
                    }
                )

                StudioSwitchRow(
                    title = stringResource(R.string.theme_use_wallpaper_seed),
                    checked = ThemeConfig.isUseBackgroundSeedColor,
                    onCheckedChange = { enabled ->
                        BackgroundManager.saveUseBackgroundSeedColor(context, enabled)
                    }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.theme_finasu_palette),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(onClick = { showHexColorDialogFor = "seed" }) {
                        Text("#HEX")
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FptThemeCodec.FINASU_COLORS.values.forEach { argb ->
                        ColorSwatchCircle(
                            color = Color(argb),
                            selected = !ThemeConfig.useDynamicColor && CustomThemeConfig.customSeedColorArgb == argb,
                            onClick = {
                                ThemeManager.saveDynamicColorState(context, false)
                                CustomThemeConfig.customSeedColorArgb = argb
                                CustomThemeConfig.save(context)
                            }
                        )
                    }
                }
            }
        }

        // Section 4: Every Displayable UI Element
        item {
            StudioSectionCard(
                icon = Icons.TwoTone.Visibility,
                title = stringResource(R.string.theme_section_visibility),
            ) {
                StudioSwitchRow(
                    title = stringResource(R.string.theme_vis_working_icon),
                    checked = CustomThemeConfig.showWorkingCardIcon,
                    onCheckedChange = {
                        CustomThemeConfig.showWorkingCardIcon = it
                        CustomThemeConfig.save(context)
                    }
                )
                StudioSwitchRow(
                    title = stringResource(R.string.theme_vis_working_text),
                    checked = CustomThemeConfig.showWorkingCardText,
                    onCheckedChange = {
                        CustomThemeConfig.showWorkingCardText = it
                        CustomThemeConfig.save(context)
                    }
                )
                StudioSwitchRow(
                    title = stringResource(R.string.theme_vis_working_mode),
                    checked = CustomThemeConfig.showWorkingCardMode,
                    onCheckedChange = {
                        CustomThemeConfig.showWorkingCardMode = it
                        CustomThemeConfig.save(context)
                    }
                )
                StudioSwitchRow(
                    title = stringResource(R.string.settings_classic_home_ui),
                    checked = ThemeConfig.isClassicHomeUi,
                    onCheckedChange = { BackgroundManager.saveClassicHomeUi(context, it) }
                )
                StudioSwitchRow(
                    title = stringResource(R.string.theme_vis_home_subtitle),
                    checked = CustomThemeConfig.showHomeSubtitle,
                    onCheckedChange = {
                        CustomThemeConfig.showHomeSubtitle = it
                        CustomThemeConfig.save(context)
                    }
                )
                StudioSwitchRow(
                    title = stringResource(R.string.theme_vis_info_card),
                    checked = CustomThemeConfig.showInfoCard,
                    onCheckedChange = {
                        CustomThemeConfig.showInfoCard = it
                        CustomThemeConfig.save(context)
                    }
                )
                StudioSwitchRow(
                    title = stringResource(R.string.theme_vis_donate_card),
                    checked = CustomThemeConfig.showDonateCard,
                    onCheckedChange = {
                        CustomThemeConfig.showDonateCard = it
                        CustomThemeConfig.save(context)
                    }
                )
                StudioSwitchRow(
                    title = stringResource(R.string.theme_vis_learn_more_card),
                    checked = CustomThemeConfig.showLearnMoreCard,
                    onCheckedChange = {
                        CustomThemeConfig.showLearnMoreCard = it
                        CustomThemeConfig.save(context)
                    }
                )
                StudioSwitchRow(
                    title = stringResource(R.string.theme_vis_bottom_labels),
                    checked = CustomThemeConfig.showBottomBarLabels,
                    onCheckedChange = {
                        CustomThemeConfig.showBottomBarLabels = it
                        CustomThemeConfig.save(context)
                    }
                )
                StudioSwitchRow(
                    title = stringResource(R.string.settings_switch_icon),
                    checked = ThemeConfig.showSwitchIcon,
                    onCheckedChange = { BackgroundManager.saveShowSwitchIcon(context, it) }
                )
            }
        }

        // Section 5: Background Music (Display-Only)
        item {
            StudioSectionCard(
                icon = Icons.TwoTone.MusicNote,
                title = stringResource(R.string.theme_section_bgm_display),
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.theme_bgm_display_only_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                StudioSwitchRow(
                    title = stringResource(R.string.theme_bgm_enable_display),
                    checked = CustomThemeConfig.bgmEnabled,
                    onCheckedChange = {
                        CustomThemeConfig.bgmEnabled = it
                        CustomThemeConfig.save(context)
                    }
                )

                StudioSwitchRow(
                    title = stringResource(R.string.theme_bgm_show_home_badge),
                    checked = CustomThemeConfig.showBgmIndicator,
                    onCheckedChange = {
                        CustomThemeConfig.showBgmIndicator = it
                        CustomThemeConfig.save(context)
                    }
                )

                OutlinedTextField(
                    value = CustomThemeConfig.bgmTrackName,
                    onValueChange = {
                        CustomThemeConfig.bgmTrackName = it
                        CustomThemeConfig.save(context)
                    },
                    singleLine = true,
                    label = { Text(stringResource(R.string.theme_bgm_track_name)) },
                    placeholder = { Text(stringResource(R.string.theme_bgm_track_placeholder)) },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = onPickBgmFile,
                        shape = CustomThemeConfig.effectiveButtonShape(),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.TwoTone.MusicNote, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = CustomThemeConfig.bgmFilename
                                ?: stringResource(R.string.theme_bgm_pick_audio),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (!CustomThemeConfig.bgmFilename.isNullOrBlank() || CustomThemeConfig.bgmTrackName.isNotBlank()) {
                        OutlinedButton(
                            onClick = onClearBgmFile,
                            shape = CustomThemeConfig.effectiveButtonShape(),
                            colors = outlinedBg,
                        ) {
                            Icon(Icons.TwoTone.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                StudioSwitchRow(
                    title = stringResource(R.string.theme_bgm_loop_meta),
                    checked = CustomThemeConfig.bgmLooping,
                    onCheckedChange = {
                        CustomThemeConfig.bgmLooping = it
                        CustomThemeConfig.save(context)
                    }
                )

                StudioSliderRow(
                    label = stringResource(R.string.theme_bgm_volume_meta),
                    valueText = "${(CustomThemeConfig.bgmVolume * 100f).roundToInt()}%",
                    value = CustomThemeConfig.bgmVolume,
                    range = 0f..1f,
                    onValueChange = {
                        CustomThemeConfig.bgmVolume = it
                        CustomThemeConfig.save(context)
                    }
                )
            }
        }
    }
    }
}

@Composable
private fun studioCardAlpha(): Float =
    if (ThemeConfig.isFullScreenBackgroundEnabled) {
        CardConfig.cardAlpha.coerceAtLeast(0.74f)
    } else {
        CardConfig.cardAlpha
    }

@Composable
private fun studioFilterChipColors() = FilterChipDefaults.filterChipColors(
    containerColor = if (ThemeConfig.isFullScreenBackgroundEnabled) {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.76f)
    } else {
        Color.Transparent
    },
    labelColor = MaterialTheme.colorScheme.onSurface,
    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
)

@Composable
private fun studioOutlinedButtonColors() = ButtonDefaults.outlinedButtonColors(
    containerColor = if (ThemeConfig.isFullScreenBackgroundEnabled) {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.76f)
    } else {
        Color.Transparent
    },
    contentColor = MaterialTheme.colorScheme.onSurface,
)

@Composable
private fun StudioSectionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = m3CardContainerColor().copy(alpha = studioCardAlpha()),
        border = if (ThemeConfig.isFullScreenBackgroundEnabled) {
            BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
        } else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            content()
        }
    }
}

@Composable
private fun StudioSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun StudioSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    enabled: Boolean = true,
    trailingAction: (@Composable () -> Unit)? = null,
    onValueChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                trailingAction?.invoke()
            }
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ColorSwatchCircle(
    color: Color,
    selected: Boolean,
    isAuto: Boolean = false,
    onClick: () -> Unit,
) {
    val iconTint = if (color.luminance() > 0.48f) Color(0xFF121212) else Color.White
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.TwoTone.Check,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        } else if (isAuto) {
            Text(
                text = "A",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = iconTint
            )
        }
    }
}

private fun parseHexColorOrNull(raw: String): Int? {
    val cleaned = raw.trim().removePrefix("#")
    if (cleaned.length != 6 && cleaned.length != 8) return null
    val parsed = cleaned.toLongOrNull(16) ?: return null
    return if (cleaned.length == 6) {
        (0xFF000000L or parsed).toInt()
    } else {
        parsed.toInt()
    }
}

private fun queryDisplayName(context: Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }.getOrNull()
}
