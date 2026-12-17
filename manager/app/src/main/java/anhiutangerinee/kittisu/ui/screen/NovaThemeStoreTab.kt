package anhiutangerinee.kittisu.ui.screen

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.twotone.OpenInNew
import androidx.compose.material.icons.twotone.AccountCircle
import androidx.compose.material.icons.twotone.CheckCircle
import androidx.compose.material.icons.twotone.Clear
import androidx.compose.material.icons.twotone.CloudOff
import androidx.compose.material.icons.twotone.Download
import androidx.compose.material.icons.twotone.FileOpen
import androidx.compose.material.icons.twotone.Key
import androidx.compose.material.icons.twotone.Logout
import androidx.compose.material.icons.twotone.Palette
import androidx.compose.material.icons.twotone.Refresh
import androidx.compose.material.icons.twotone.Search
import androidx.compose.material.icons.twotone.Settings
import androidx.compose.material.icons.twotone.Visibility
import androidx.compose.material.icons.twotone.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import anhiutangerinee.kittisu.R
import anhiutangerinee.kittisu.data.theme.FptThemeCodec
import anhiutangerinee.kittisu.data.theme.NovaThemeCodec
import anhiutangerinee.kittisu.data.theme.NovaThemeStoreService
import anhiutangerinee.kittisu.ui.theme.CardConfig
import anhiutangerinee.kittisu.ui.theme.CustomThemeConfig
import anhiutangerinee.kittisu.ui.theme.ThemeConfig
import anhiutangerinee.kittisu.ui.theme.ThemedActionButton
import anhiutangerinee.kittisu.ui.theme.m3CardContainerColor
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import kotlinx.coroutines.launch
import java.util.Locale

private enum class NovaSortOrder {
    POPULAR,
    DOWNLOADS,
    NEWEST,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun NovaOnlineStoreTab(
    themes: List<NovaThemeCodec.NovaStoreEntry>,
    localThemes: List<FptThemeCodec.LocalFinaTheme>,
    activeBaseUrl: String,
    activeToken: String,
    health: NovaThemeStoreService.StoreHealth?,
    savedAccount: NovaThemeStoreService.AccountInfo?,
    isLoading: Boolean,
    error: String?,
    isDeviceLimitError: Boolean,
    isFromCache: Boolean,
    downloadProgress: Map<String, Float>,
    bottomPadding: Dp,
    onRetry: () -> Unit,
    onOpenLogin: () -> Unit,
    onOpenConfig: () -> Unit,
    onImportLocalSukisu: () -> Unit,
    onDownloadAndApply: (NovaThemeCodec.NovaStoreEntry) -> Unit,
    onApplyLocal: (FptThemeCodec.LocalFinaTheme) -> Unit,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var sortOrder by rememberSaveable { mutableStateOf(NovaSortOrder.POPULAR) }
    var onlyAdaptive by rememberSaveable { mutableStateOf(false) }
    var showR18 by rememberSaveable { mutableStateOf(false) }
    var detailEntry by remember { mutableStateOf<NovaThemeCodec.NovaStoreEntry?>(null) }

    val localById = remember(localThemes) { localThemes.associateBy { it.id } }

    val filtered = remember(themes, searchQuery, sortOrder, onlyAdaptive, showR18) {
        val q = searchQuery.trim().lowercase()
        val matched = themes.filter { t ->
            if (!showR18 && t.r18) return@filter false
            if (onlyAdaptive && !t.adaptive) return@filter false
            if (q.isEmpty()) return@filter true
            t.name.lowercase().contains(q) ||
                t.author.lowercase().contains(q) ||
                t.description.lowercase().contains(q) ||
                t.tags.any { it.lowercase().contains(q) }
        }
        when (sortOrder) {
            NovaSortOrder.POPULAR -> matched.sortedWith(
                compareByDescending<NovaThemeCodec.NovaStoreEntry> { it.heat }
                    .thenByDescending { it.downloads }
            )
            NovaSortOrder.DOWNLOADS -> matched.sortedByDescending { it.downloads }
            NovaSortOrder.NEWEST -> matched.sortedByDescending { it.updatedAt }
        }
    }

    detailEntry?.let { entry ->
        val localMatch = localById["nova_${entry.id}"]
        NovaThemeDetailDialog(
            entry = entry,
            baseUrl = activeBaseUrl,
            activeToken = activeToken,
            localMatch = localMatch,
            downloadProgress = downloadProgress["nova_${entry.id}"],
            onDismiss = { detailEntry = null },
            onDownloadAndApply = {
                detailEntry = null
                onDownloadAndApply(entry)
            },
            onApplyLocal = {
                detailEntry = null
                if (localMatch != null) onApplyLocal(localMatch)
            },
        )
    }

    val cardColor = m3CardContainerColor().copy(alpha = CardConfig.cardAlpha.coerceAtLeast(0.88f))
    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = m3CardContainerColor().copy(alpha = CardConfig.cardAlpha.coerceAtLeast(0.88f)),
        labelColor = MaterialTheme.colorScheme.onSurface,
        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
    )

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 152.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = bottomPadding + 24.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Mirror status bar + Account / Config actions
        item(span = { GridItemSpan(maxLineSpan) }, contentType = "nova_header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = cardColor,
                    border = BorderStroke(
                        0.7.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                health?.ok == true -> MaterialTheme.colorScheme.primary
                                                error != null -> MaterialTheme.colorScheme.error
                                                else -> MaterialTheme.colorScheme.outline
                                            }
                                        )
                                )
                                val hostLabel = remember(activeBaseUrl) {
                                    activeBaseUrl.removePrefix("https://").removePrefix("http://").trimEnd('/')
                                }
                                Column {
                                    Text(
                                        text = hostLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    val statusText = when {
                                        health != null -> stringResource(
                                            R.string.nova_store_health_summary,
                                            health.themesCount,
                                            health.latencyMs
                                        )
                                        isFromCache -> stringResource(R.string.nova_store_cached_label)
                                        else -> stringResource(R.string.nova_store_subtitle)
                                    }
                                    Text(
                                        text = statusText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(onClick = onOpenLogin) {
                                    Icon(
                                        imageVector = Icons.TwoTone.AccountCircle,
                                        contentDescription = stringResource(R.string.nova_store_account),
                                        tint = if (savedAccount != null) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                                IconButton(onClick = onOpenConfig) {
                                    Icon(
                                        imageVector = Icons.TwoTone.Settings,
                                        contentDescription = stringResource(R.string.nova_store_source_config),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (savedAccount != null) {
                            Text(
                                text = stringResource(R.string.nova_store_signed_in_as, savedAccount.displayName),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                if (themes.isNotEmpty()) {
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
                        placeholder = {
                            Text(
                                stringResource(R.string.nova_store_search_hint),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = sortOrder == NovaSortOrder.POPULAR,
                            onClick = { sortOrder = NovaSortOrder.POPULAR },
                            colors = chipColors,
                            label = { Text(stringResource(R.string.nova_store_sort_popular)) }
                        )
                        FilterChip(
                            selected = sortOrder == NovaSortOrder.DOWNLOADS,
                            onClick = { sortOrder = NovaSortOrder.DOWNLOADS },
                            colors = chipColors,
                            label = { Text(stringResource(R.string.nova_store_sort_downloads)) }
                        )
                        FilterChip(
                            selected = sortOrder == NovaSortOrder.NEWEST,
                            onClick = { sortOrder = NovaSortOrder.NEWEST },
                            colors = chipColors,
                            label = { Text(stringResource(R.string.nova_store_sort_newest)) }
                        )
                        FilterChip(
                            selected = onlyAdaptive,
                            onClick = { onlyAdaptive = !onlyAdaptive },
                            colors = chipColors,
                            label = { Text(stringResource(R.string.nova_store_filter_adaptive)) }
                        )
                        FilterChip(
                            selected = showR18,
                            onClick = { showR18 = !showR18 },
                            colors = chipColors,
                            label = { Text("R18") }
                        )
                    }
                }
            }
        }

        // Loading / Auth Needed / Error / Empty states
        if (isLoading && themes.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = stringResource(R.string.nova_store_loading),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else if (error != null && themes.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = cardColor,
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (isDeviceLimitError) Icons.TwoTone.Key else Icons.TwoTone.CloudOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                text = stringResource(
                                    if (isDeviceLimitError) {
                                        R.string.nova_store_auth_required_title
                                    } else {
                                        R.string.nova_store_load_failed_title
                                    }
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = if (isDeviceLimitError) {
                                stringResource(R.string.nova_store_auth_required_desc)
                            } else {
                                error
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemedActionButton(onClick = onOpenLogin) {
                                Icon(Icons.TwoTone.AccountCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.nova_store_sign_in))
                            }
                            FilledTonalButton(
                                onClick = onOpenConfig,
                                shape = CustomThemeConfig.effectiveButtonShape()
                            ) {
                                Icon(Icons.TwoTone.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.nova_store_source_config))
                            }
                            OutlinedButton(
                                onClick = onImportLocalSukisu,
                                shape = CustomThemeConfig.effectiveButtonShape()
                            ) {
                                Icon(Icons.TwoTone.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.nova_store_import_sukisu))
                            }
                            TextButton(onClick = onRetry) {
                                Icon(Icons.TwoTone.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(stringResource(R.string.network_retry))
                            }
                        }
                    }
                }
            }
        } else if (filtered.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.nova_store_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }, contentType = { "nova_card" }) { entry ->
                val localMatch = localById["nova_${entry.id}"]
                NovaStoreThemeCard(
                    entry = entry,
                    baseUrl = activeBaseUrl,
                    activeToken = activeToken,
                    isInstalled = localMatch != null,
                    isActive = CustomThemeConfig.activeThemeId == "nova_${entry.id}",
                    progress = downloadProgress["nova_${entry.id}"],
                    onClick = { detailEntry = entry },
                    onAction = {
                        if (localMatch != null) {
                            onApplyLocal(localMatch)
                        } else {
                            onDownloadAndApply(entry)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun NovaStoreThemeCard(
    entry: NovaThemeCodec.NovaStoreEntry,
    baseUrl: String,
    activeToken: String,
    isInstalled: Boolean,
    isActive: Boolean,
    progress: Float?,
    onClick: () -> Unit,
    onAction: () -> Unit,
) {
    val context = LocalContext.current
    val previewUrl = remember(baseUrl, entry.previewPath) {
        NovaThemeCodec.resolveAssetUrl(baseUrl, entry.previewPath)
    }
    val imageRequest = remember(previewUrl, activeToken) {
        previewUrl?.let { url ->
            ImageRequest.Builder(context)
                .data(url)
                .apply {
                    if (activeToken.isNotBlank()) {
                        addHeader(NovaThemeStoreService.TOKEN_HEADER, activeToken)
                    }
                }
                .size(420, 600)
                .precision(Precision.INEXACT)
                .crossfade(180)
                .build()
        }
    }
    val cardColor = m3CardContainerColor().copy(alpha = CardConfig.cardAlpha.coerceAtLeast(0.90f))

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = cardColor,
        border = BorderStroke(
            width = if (isActive) 1.6.dp else 0.6.dp,
            color = if (isActive) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.75f)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            ) {
                if (imageRequest != null) {
                    AsyncImage(
                        model = imageRequest,
                        contentDescription = entry.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.TwoTone.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                // Subtle bottom readability gradient
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))
                            )
                        )
                )

                // Top badges: Adaptive / Active
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (entry.adaptive) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.92f),
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        ) {
                            Text(
                                text = "L/D",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (isActive) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ) {
                            Icon(
                                imageVector = Icons.TwoTone.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier
                                    .padding(3.dp)
                                    .size(14.dp)
                            )
                        }
                    }
                }

                // Bottom-right size tag
                if (entry.size > 0L) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.52f),
                        contentColor = Color.White,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = formatByteSize(entry.size),
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = buildString {
                        append(entry.author.ifBlank { NovaThemeStoreService.SOURCE_LABEL })
                        if (entry.downloads > 0L) append(" · ↓${entry.downloads}")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(Modifier.height(2.dp))

                if (progress != null) {
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                    )
                } else {
                    ThemedActionButton(
                        onClick = onAction,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 34.dp)
                    ) {
                        Icon(
                            imageVector = if (isInstalled) Icons.TwoTone.CheckCircle else Icons.TwoTone.Download,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = stringResource(
                                if (isInstalled) R.string.theme_apply else R.string.theme_download_and_apply
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NovaThemeDetailDialog(
    entry: NovaThemeCodec.NovaStoreEntry,
    baseUrl: String,
    activeToken: String,
    localMatch: FptThemeCodec.LocalFinaTheme?,
    downloadProgress: Float?,
    onDismiss: () -> Unit,
    onDownloadAndApply: () -> Unit,
    onApplyLocal: () -> Unit,
) {
    val context = LocalContext.current
    val previewUrl = remember(baseUrl, entry.previewPath) {
        NovaThemeCodec.resolveAssetUrl(baseUrl, entry.previewPath)
    }
    val imageRequest = remember(previewUrl, activeToken) {
        previewUrl?.let { url ->
            ImageRequest.Builder(context)
                .data(url)
                .apply {
                    if (activeToken.isNotBlank()) {
                        addHeader(NovaThemeStoreService.TOKEN_HEADER, activeToken)
                    }
                }
                .size(720, 960)
                .precision(Precision.INEXACT)
                .crossfade(200)
                .build()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${entry.author.ifBlank { NovaThemeStoreService.SOURCE_LABEL }} · v${entry.version} · ${formatByteSize(entry.size)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (imageRequest != null) {
                    AsyncImage(
                        model = imageRequest,
                        contentDescription = entry.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp)
                            .clip(MaterialTheme.shapes.large)
                    )
                }
                if (entry.tags.isNotEmpty() || entry.adaptive) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (entry.adaptive) {
                            AssistChip(
                                onClick = {},
                                label = { Text(stringResource(R.string.nova_store_filter_adaptive)) }
                            )
                        }
                        entry.tags.take(6).forEach { tag ->
                            AssistChip(
                                onClick = {},
                                label = { Text("#$tag") }
                            )
                        }
                    }
                }
                if (entry.description.isNotBlank()) {
                    Text(
                        text = entry.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (entry.changelog.isNotBlank()) {
                    Text(
                        text = entry.changelog,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (entry.sha256.isNotBlank()) {
                    Text(
                        text = "SHA-256: ${entry.sha256.take(16)}…",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (downloadProgress != null) {
                    LinearProgressIndicator(
                        progress = { downloadProgress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            ThemedActionButton(
                enabled = downloadProgress == null,
                onClick = if (localMatch != null) onApplyLocal else onDownloadAndApply
            ) {
                Text(
                    stringResource(
                        if (localMatch != null) R.string.theme_apply else R.string.theme_download_and_apply
                    )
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

@Composable
internal fun NovaAccountLoginDialog(
    baseUrl: String,
    savedAccount: NovaThemeStoreService.AccountInfo?,
    onDismiss: () -> Unit,
    onSignedIn: (NovaThemeStoreService.AccountInfo) -> Unit,
    onSignedOut: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var loginInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        shape = MaterialTheme.shapes.extraLarge,
        icon = {
            Icon(
                imageVector = Icons.TwoTone.AccountCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = { Text(stringResource(R.string.nova_store_account)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (savedAccount != null) {
                    Text(
                        text = stringResource(R.string.nova_store_signed_in_as, savedAccount.displayName),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    OutlinedButton(
                        onClick = {
                            NovaThemeStoreService.signOutAccount(context)
                            onSignedOut()
                        },
                        shape = CustomThemeConfig.effectiveButtonShape(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.TwoTone.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.nova_store_sign_out))
                    }
                } else {
                    Text(
                        text = stringResource(R.string.nova_store_login_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = loginInput,
                        onValueChange = { loginInput = it },
                        label = { Text(stringResource(R.string.nova_store_username_email)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text(stringResource(R.string.nova_store_password)) },
                        singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.TwoTone.VisibilityOff else Icons.TwoTone.Visibility,
                                    contentDescription = null
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (errorMsg != null) {
                        Text(
                            text = errorMsg!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    TextButton(
                        onClick = {
                            val webUrl = NovaThemeStoreService.accountWebUrl(baseUrl)
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(webUrl)))
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        Icon(Icons.AutoMirrored.TwoTone.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.nova_store_open_web_account))
                    }
                }
            }
        },
        confirmButton = {
            if (savedAccount == null) {
                ThemedActionButton(
                    enabled = !busy && loginInput.isNotBlank() && passwordInput.isNotBlank(),
                    onClick = {
                        busy = true
                        errorMsg = null
                        scope.launch {
                            NovaThemeStoreService.loginAccount(context, baseUrl, loginInput, passwordInput)
                                .onSuccess { info ->
                                    busy = false
                                    onSignedIn(info)
                                }
                                .onFailure { err ->
                                    busy = false
                                    errorMsg = err.message ?: "Sign-in failed"
                                }
                        }
                    }
                ) {
                    Text(stringResource(R.string.nova_store_sign_in))
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(android.R.string.ok))
                }
            }
        },
        dismissButton = {
            if (savedAccount == null) {
                TextButton(enabled = !busy, onClick = onDismiss) {
                    Text(stringResource(android.R.string.cancel))
                }
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun NovaStoreConfigDialog(
    initialBaseUrl: String,
    initialToken: String,
    onDismiss: () -> Unit,
    onSave: (baseUrl: String, token: String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var urlInput by remember { mutableStateOf(initialBaseUrl) }
    var tokenInput by remember { mutableStateOf(initialToken) }
    var testing by remember { mutableStateOf(false) }
    var testSummary by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        title = { Text(stringResource(R.string.nova_store_source_config)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.nova_store_builtin_mirrors),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    NovaThemeStoreService.BUILT_IN_MIRRORS.forEach { (label, mirrorUrl) ->
                        FilterChip(
                            selected = NovaThemeCodec.normalizeBaseUrl(urlInput) == mirrorUrl,
                            onClick = { urlInput = mirrorUrl },
                            label = { Text(label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text(stringResource(R.string.nova_store_mirror_url)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = tokenInput,
                    onValueChange = { tokenInput = it },
                    label = { Text(stringResource(R.string.nova_store_access_token_optional)) },
                    placeholder = { Text("sa_... / JSON") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        enabled = !testing && urlInput.isNotBlank(),
                        onClick = {
                            testing = true
                            testSummary = null
                            scope.launch {
                                NovaThemeStoreService.checkHealth(urlInput)
                                    .onSuccess { h ->
                                        testSummary = context.getString(
                                            R.string.nova_store_health_summary,
                                            h.themesCount,
                                            h.latencyMs
                                        )
                                    }
                                    .onFailure { err ->
                                        testSummary = err.message ?: "Unreachable"
                                    }
                                testing = false
                            }
                        },
                        shape = CustomThemeConfig.effectiveButtonShape()
                    ) {
                        Text(stringResource(R.string.nova_store_test_mirror))
                    }
                    if (testSummary != null) {
                        Text(
                            text = testSummary!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            ThemedActionButton(
                enabled = NovaThemeCodec.normalizeBaseUrl(urlInput) != null,
                onClick = {
                    val normalized = NovaThemeCodec.normalizeBaseUrl(urlInput) ?: NovaThemeStoreService.MIRROR_INTERNATIONAL
                    onSave(normalized, tokenInput.trim())
                }
            ) {
                Text(stringResource(R.string.preset_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(android.R.string.cancel))
            }
        }
    )
}

private fun formatByteSize(bytes: Long): String {
    if (bytes <= 0L) return ""
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.ROOT, "%.0f KB", kb)
    val mb = kb / 1024.0
    return String.format(Locale.ROOT, "%.1f MB", mb)
}
