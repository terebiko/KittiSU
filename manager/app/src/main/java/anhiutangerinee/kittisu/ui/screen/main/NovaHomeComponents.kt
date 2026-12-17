package anhiutangerinee.kittisu.ui.screen.main

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.system.Os
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.twotone.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.twotone.MenuBook
import androidx.compose.material.icons.twotone.Block
import androidx.compose.material.icons.twotone.Extension
import androidx.compose.material.icons.twotone.Key
import androidx.compose.material.icons.twotone.QrCode2
import androidx.compose.material.icons.twotone.Shield
import androidx.compose.material.icons.twotone.VolunteerActivism
import androidx.compose.material.icons.twotone.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import anhiutangerinee.kittisu.KernelPatchManager
import anhiutangerinee.kittisu.Natives
import anhiutangerinee.kittisu.R
import anhiutangerinee.kittisu.ui.component.ksuIsValid
import anhiutangerinee.kittisu.ui.component.settings.SegmentedColumn
import anhiutangerinee.kittisu.ui.component.settings.SettingsBaseWidget
import anhiutangerinee.kittisu.ui.screen.BottomBarDestination
import anhiutangerinee.kittisu.ui.theme.CardConfig
import anhiutangerinee.kittisu.ui.theme.CustomThemeConfig
import anhiutangerinee.kittisu.ui.theme.ThemeConfig
import anhiutangerinee.kittisu.ui.theme.ThemedActionButton
import anhiutangerinee.kittisu.ui.theme.m3CardContainerColor
import anhiutangerinee.kittisu.ui.util.LocalHandlePageChange
import anhiutangerinee.kittisu.ui.viewmodel.HomeViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import java.io.File

private val NovaHeroShape = RoundedCornerShape(28.dp)
private val NovaTileShape = RoundedCornerShape(22.dp)

@Composable
internal fun NovaStatusCard(
    systemStatus: HomeViewModel.SystemStatus,
    onClickInstall: () -> Unit,
    onClickSuperKey: () -> Unit,
    onClickKpm: () -> Unit,
    onClickInstallApd: () -> Unit,
    onClickJailbreak: () -> Unit,
) {
    val isWorking = systemStatus.ksuVersion != null || systemStatus.isKernelPatchActive
    val isSafeMode = remember { Natives.isSafeMode } || KernelPatchManager.isSafeMode
    val isLateLoadMode = remember { Natives.isLateLoadMode }
    val machine = remember { Os.uname().machine }
    val context = LocalContext.current
    val isHideVersion = remember {
        context.getSharedPreferences("settings", Context.MODE_PRIVATE)
            .getBoolean("is_hide_version", false)
    }

    when {
        isWorking && ThemeConfig.isClassicHomeUi -> {
            NovaImmersiveStatusPill(
                systemStatus = systemStatus,
                isSafeMode = isSafeMode,
                isLateLoadMode = isLateLoadMode,
                isHideVersion = isHideVersion,
                onClick = { if (!isLateLoadMode) onClickInstall() }
            )
        }

        isWorking -> {
            NovaActiveStatusCard(
                systemStatus = systemStatus,
                isSafeMode = isSafeMode,
                isLateLoadMode = isLateLoadMode,
                machine = machine,
                isHideVersion = isHideVersion,
                onClick = { if (!isLateLoadMode) onClickInstall() },
                onClickKpm = onClickKpm,
                onClickInstallApd = onClickInstallApd,
            )
        }

        else -> {
            NovaInactiveStatusCard(
                systemStatus = systemStatus,
                onClickInstall = onClickInstall,
                onClickSuperKey = onClickSuperKey,
                onClickJailbreak = onClickJailbreak,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NovaActiveStatusCard(
    systemStatus: HomeViewModel.SystemStatus,
    isSafeMode: Boolean,
    isLateLoadMode: Boolean,
    machine: String,
    isHideVersion: Boolean,
    onClick: () -> Unit,
    onClickKpm: () -> Unit,
    onClickInstallApd: () -> Unit,
) {
    val hasCustomCardBg = ThemeConfig.customBackgroundUri != null
    val hasAnyCustomBg = hasCustomCardBg || ThemeConfig.isFullScreenBackgroundEnabled
    val containerColor = MaterialTheme.colorScheme.primary.copy(
        alpha = if (hasAnyCustomBg) CardConfig.cardAlpha.coerceAtLeast(0.86f) else 1f
    )
    val contentColor = if (hasCustomCardBg) Color.White else MaterialTheme.colorScheme.onPrimary
    val workingModeText = when {
        systemStatus.isKernelPatchActive -> "KernelPatch"
        systemStatus.lkmMode == true -> "LKM"
        else -> "Built-in"
    }
    val textShadow = remember(hasCustomCardBg) {
        if (hasCustomCardBg) {
            Shadow(
                color = Color.Black.copy(alpha = 0.72f),
                offset = Offset(0f, 2f),
                blurRadius = 8f
            )
        } else null
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(NovaHeroShape),
        color = if (hasCustomCardBg) Color.Transparent else containerColor,
        contentColor = contentColor,
        shape = NovaHeroShape,
        onClick = onClick,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (hasCustomCardBg) {
                        Modifier
                    } else {
                        Modifier.drawBehind { drawNovaStatusRings(contentColor.copy(alpha = 0.18f)) }
                    }
                )
        ) {
            val customBgUri = ThemeConfig.customBackgroundUri
            if (customBgUri != null) {
                val context = LocalContext.current
                val tick = ThemeConfig.backgroundRefreshTick
                val bgFile = remember(customBgUri, tick) {
                    if (customBgUri.scheme == "file" && customBgUri.path != null) {
                        File(customBgUri.path!!)
                    } else {
                        customBgUri
                    }
                }
                val cacheKey = remember(customBgUri, tick) {
                    if (bgFile is File) {
                        "${bgFile.absolutePath}_${bgFile.lastModified()}_${bgFile.length()}_$tick"
                    } else {
                        "${customBgUri}_$tick"
                    }
                }
                val bgRequest = remember(bgFile, cacheKey) {
                    ImageRequest.Builder(context)
                        .data(bgFile)
                        .size(960, 540)
                        .precision(Precision.INEXACT)
                        .memoryCacheKey("${cacheKey}_960x540")
                        .diskCacheKey(cacheKey)
                        .crossfade(200)
                        .build()
                }
                AsyncImage(
                    model = bgRequest,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
                val dimAlpha = ThemeConfig.backgroundDim.coerceIn(0f, 0.85f)
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = (0.30f + dimAlpha * 0.50f).coerceIn(0f, 0.88f)),
                                    Color.Black.copy(alpha = (0.56f + dimAlpha * 0.40f).coerceIn(0f, 0.92f)),
                                )
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 188.dp)
                    .padding(22.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                if (CustomThemeConfig.showWorkingCardMode) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        NovaStatusTag(
                            label = workingModeText,
                            contentColor = if (hasCustomCardBg) Color.White else MaterialTheme.colorScheme.primary,
                            backgroundColor = if (hasCustomCardBg) Color.Black.copy(alpha = 0.46f) else contentColor,
                            border = if (hasCustomCardBg) BorderStroke(0.8.dp, Color.White.copy(alpha = 0.35f)) else null
                        )
                        if (systemStatus.isKernelPatchActive) {
                            NovaStatusTag(
                                label = "APatch",
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                backgroundColor = MaterialTheme.colorScheme.tertiaryContainer,
                            )
                        }
                        if (isSafeMode) {
                            NovaStatusTag(
                                label = stringResource(R.string.safe_mode),
                                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                backgroundColor = MaterialTheme.colorScheme.errorContainer,
                            )
                        }
                        if (isLateLoadMode) {
                            NovaStatusTag(
                                label = stringResource(R.string.jailbreak_mode),
                                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                backgroundColor = MaterialTheme.colorScheme.errorContainer,
                            )
                        }
                        if (machine != "aarch64") {
                            NovaStatusTag(
                                label = machine,
                                contentColor = contentColor,
                                backgroundColor = contentColor.copy(alpha = 0.16f),
                            )
                        }
                    }
                } else {
                    Spacer(Modifier.height(4.dp))
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (CustomThemeConfig.showWorkingCardText) {
                        Text(
                            text = if (isSafeMode) {
                                stringResource(R.string.safe_mode)
                            } else {
                                stringResource(R.string.home_working)
                            },
                            style = MaterialTheme.typography.displaySmall.copy(shadow = textShadow),
                            fontWeight = FontWeight.Black,
                            color = contentColor,
                        )
                    }
                    if (!isHideVersion) {
                        val versionDisplay = if (systemStatus.isKernelPatchActive) {
                            systemStatus.kernelPatchVersion?.let { "KernelPatch $it" }
                        } else {
                            systemStatus.ksuFullVersion ?: systemStatus.ksuVersion?.toString()
                        }
                        versionDisplay?.let { ver ->
                            Text(
                                text = stringResource(R.string.home_working_version, ver),
                                style = MaterialTheme.typography.bodyMedium.copy(shadow = textShadow),
                                fontFamily = FontFamily.Monospace,
                                color = contentColor.copy(alpha = 0.92f),
                            )
                        }
                    }

                    if (systemStatus.isKernelPatchActive) {
                        Spacer(Modifier.height(4.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                onClick = onClickKpm,
                                shape = CircleShape,
                                color = contentColor.copy(alpha = 0.18f),
                                contentColor = contentColor,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.TwoTone.Extension,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.kpm_title),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                            if (!systemStatus.isApdInstalled) {
                                Surface(
                                    onClick = onClickInstallApd,
                                    shape = CircleShape,
                                    color = contentColor,
                                    contentColor = if (hasCustomCardBg) Color.Black else MaterialTheme.colorScheme.primary,
                                ) {
                                    Text(
                                        text = stringResource(R.string.home_apd_install_button),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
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

/**
 * SukiSU-Nova Immersive Status Pill (enabled when Classic Home UI toggle is ON in Nova theme).
 */
@Composable
private fun NovaImmersiveStatusPill(
    systemStatus: HomeViewModel.SystemStatus,
    isSafeMode: Boolean,
    isLateLoadMode: Boolean,
    isHideVersion: Boolean,
    onClick: () -> Unit,
) {
    val workingMode = when {
        systemStatus.isKernelPatchActive -> "KernelPatch"
        systemStatus.lkmMode == true -> "LKM"
        else -> "Built-in"
    }
    val versionStr = if (isHideVersion) {
        ""
    } else if (systemStatus.isKernelPatchActive) {
        systemStatus.kernelPatchVersion.orEmpty()
    } else {
        systemStatus.ksuFullVersion ?: systemStatus.ksuVersion?.toString().orEmpty()
    }
    val detailText = buildString {
        append(workingMode)
        if (isLateLoadMode) append(" · ${stringResource(R.string.jailbreak_mode)}")
        if (versionStr.isNotBlank()) append(" · $versionStr")
    }
    val cardColor = m3CardContainerColor().copy(alpha = CardConfig.cardAlpha.coerceAtLeast(0.88f))
    val dotColor = if (isSafeMode) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = cardColor,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            ),
            shadowElevation = 2.dp,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Text(
                    text = if (isSafeMode) {
                        stringResource(R.string.safe_mode)
                    } else {
                        stringResource(R.string.home_working)
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(14.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
                Text(
                    text = detailText,
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NovaInactiveStatusCard(
    systemStatus: HomeViewModel.SystemStatus,
    onClickInstall: () -> Unit,
    onClickSuperKey: () -> Unit,
    onClickJailbreak: () -> Unit,
) {
    val outlineColor = MaterialTheme.colorScheme.outline
    val accentColor = MaterialTheme.colorScheme.error
    val isSupported = systemStatus.kernelVersion.isGKI()
    val cardColor = m3CardContainerColor().copy(alpha = CardConfig.cardAlpha.coerceAtLeast(0.88f))

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = cardColor,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = NovaHeroShape,
        onClick = onClickInstall,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind { drawNovaDashedBorder(outlineColor.copy(alpha = 0.72f)) }
                .heightIn(min = 188.dp)
                .padding(22.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = if (isSupported) Icons.TwoTone.Warning else Icons.TwoTone.Block,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (isSupported) {
                        stringResource(R.string.home_click_to_install)
                    } else {
                        stringResource(R.string.home_unsupported_reason)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = accentColor,
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = stringResource(
                    if (isSupported) R.string.home_not_installed else R.string.home_unsupported
                ),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(Modifier.height(14.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThemedActionButton(
                    onClick = onClickInstall,
                ) {
                    Text(
                        text = stringResource(R.string.install),
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                OutlinedButton(
                    onClick = onClickSuperKey,
                    shape = CustomThemeConfig.effectiveButtonShape(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Icon(
                        imageVector = Icons.TwoTone.Key,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.install_folkpatch_superkey_title))
                }

                if (systemStatus.isSELinuxPermissive) {
                    OutlinedButton(
                        onClick = onClickJailbreak,
                        shape = CircleShape,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text(stringResource(R.string.home_jailbreak))
                    }
                }
            }
        }
    }
}

@Composable
private fun NovaStatusTag(
    label: String,
    contentColor: Color,
    backgroundColor: Color,
    border: BorderStroke? = null,
) {
    Surface(
        shape = CircleShape,
        color = backgroundColor,
        contentColor = contentColor,
        border = border,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
        )
    }
}

private fun DrawScope.drawNovaStatusRings(color: Color) {
    val center = Offset(size.width - 36.dp.toPx(), 32.dp.toPx())
    val stroke = 2.dp.toPx()
    drawCircle(color = color, radius = 112.dp.toPx(), center = center, style = Stroke(stroke))
    drawCircle(
        color = color,
        radius = 84.dp.toPx(),
        center = center,
        style = Stroke(
            width = stroke,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 8.dp.toPx()))
        ),
    )
    drawCircle(color = color, radius = 56.dp.toPx(), center = center, style = Stroke(stroke))
    drawCircle(color = color, radius = 18.dp.toPx(), center = center)
}

private fun DrawScope.drawNovaDashedBorder(color: Color) {
    val stroke = 2.dp.toPx()
    val radius = 28.dp.toPx() - stroke / 2
    drawRoundRect(
        color = color,
        topLeft = Offset(stroke / 2, stroke / 2),
        size = size.copy(width = size.width - stroke, height = size.height - stroke),
        cornerRadius = CornerRadius(radius, radius),
        style = Stroke(
            width = stroke,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))
        ),
    )
}

@Composable
internal fun NovaStatsRow(
    systemStatus: HomeViewModel.SystemStatus,
    systemInfo: HomeViewModel.SystemInfo,
    onOpenKpm: () -> Unit,
) {
    val isWorking = systemStatus.ksuVersion != null || systemStatus.isKernelPatchActive
    if (!isWorking) return

    val handlePageChange = LocalHandlePageChange.current
    val pages = remember(systemStatus.isKernelPatchActive) { BottomBarDestination.getPages() }
    val superUserIndex = remember(pages) { pages.indexOf(BottomBarDestination.SuperUser) }
    val moduleIndex = remember(pages) { pages.indexOf(BottomBarDestination.Module) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        NovaStatTile(
            count = systemInfo.superuserCount.toString(),
            label = stringResource(R.string.superuser),
            icon = Icons.TwoTone.Shield,
            onClick = if (superUserIndex >= 0) {
                { handlePageChange(superUserIndex) }
            } else null,
            modifier = Modifier.weight(1f),
        )
        NovaStatTile(
            count = systemInfo.moduleCount.toString(),
            label = stringResource(R.string.module),
            icon = Icons.TwoTone.Extension,
            onClick = if (moduleIndex >= 0) {
                { handlePageChange(moduleIndex) }
            } else null,
            modifier = Modifier.weight(1f),
        )
        if (systemStatus.isKernelPatchActive) {
            NovaStatTile(
                count = "KP",
                label = stringResource(R.string.kpm_title),
                icon = Icons.TwoTone.Key,
                onClick = onOpenKpm,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun NovaStatTile(
    count: String,
    label: String,
    icon: ImageVector,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val cardColor = m3CardContainerColor().copy(alpha = CardConfig.cardAlpha)
    val content: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = count,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.78f),
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = NovaTileShape,
            color = cardColor,
            content = content,
        )
    } else {
        Surface(
            modifier = modifier,
            shape = NovaTileShape,
            color = cardColor,
            content = content,
        )
    }
}

@Composable
internal fun NovaInfoCard(
    systemInfo: HomeViewModel.SystemInfo,
    isSimpleMode: Boolean,
    isHideSusfsStatus: Boolean,
    isHideZygiskImplement: Boolean,
    isHideMetaModuleImplement: Boolean,
) {
    val hookType = remember { if (ksuIsValid()) Natives.getHookType() else "" }

    val systemRows = buildList {
        add(
            stringResource(R.string.home_manager_version) to
                "${systemInfo.managerVersion.first} (${systemInfo.managerVersion.second.toInt()})"
        )
        add(stringResource(R.string.home_kernel) to systemInfo.kernelRelease)
        if (!isSimpleMode) {
            add(stringResource(R.string.home_android_version) to systemInfo.androidVersion)
        }
        add(stringResource(R.string.home_device_model) to systemInfo.deviceModel)
        if (!isSimpleMode && ksuIsValid() && hookType.isNotBlank()) {
            add(stringResource(R.string.home_hook_type) to hookType)
        }
        if (!isSimpleMode && !isHideSusfsStatus && systemInfo.susfsEnabled && systemInfo.susfsVersion.isNotEmpty()) {
            add(stringResource(R.string.home_susfs_version) to systemInfo.susfsVersion)
        }
        if (!isHideZygiskImplement && !isSimpleMode && systemInfo.zygiskImplement.isNotEmpty() && systemInfo.zygiskImplement != "None") {
            add(stringResource(R.string.home_zygisk_implement) to systemInfo.zygiskImplement)
        }
        if (!isHideMetaModuleImplement && !isSimpleMode && systemInfo.metaModuleImplement.isNotEmpty() && systemInfo.metaModuleImplement != "None") {
            add(stringResource(R.string.home_meta_module_implement) to systemInfo.metaModuleImplement)
        }
    }

    val seccompDisplay = when (systemInfo.seccompStatus) {
        -1 -> stringResource(R.string.seccomp_status_not_supported)
        0 -> stringResource(R.string.seccomp_status_disabled)
        1 -> stringResource(R.string.seccomp_status_strict)
        2 -> stringResource(R.string.seccomp_status_filter)
        else -> stringResource(R.string.seccomp_status_unknown)
    }
    val securityRows = listOf(
        stringResource(R.string.home_selinux_status) to systemInfo.selinuxStatus,
        stringResource(R.string.home_seccomp_status) to seccompDisplay,
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NovaSpecSheet(rows = systemRows)
        NovaSpecSheet(rows = securityRows)
    }
}

@Composable
private fun NovaSpecSheet(
    rows: List<Pair<String, String>>,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = NovaTileShape,
        color = m3CardContainerColor().copy(alpha = CardConfig.cardAlpha),
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            rows.forEachIndexed { index, (label, value) ->
                if (index > 0) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = {},
                            onLongClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText(label, value))
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                Toast.makeText(context, "$label: $value", Toast.LENGTH_SHORT).show()
                            }
                        )
                        .heightIn(min = 46.dp)
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = value,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End,
                    )
                }
            }
        }
    }
}

@Composable
internal fun NovaSupportLinks() {
    val showDonate = CustomThemeConfig.showDonateCard
    val showLearnMore = CustomThemeConfig.showLearnMoreCard
    if (!showDonate && !showLearnMore) return

    val uriHandler = LocalUriHandler.current
    val learnMoreUrl = stringResource(R.string.home_learn_kernelsu_url)
    var showDonateQr by remember { mutableStateOf(false) }

    if (showDonateQr) {
        DonateQrDialog(onDismiss = { showDonateQr = false })
    }

    SegmentedColumn {
        if (showDonate) {
            item {
                SettingsBaseWidget(
                    iconPlaceholder = false,
                    title = stringResource(R.string.home_support_title),
                    description = stringResource(R.string.home_support_content),
                    onClick = { showDonateQr = true },
                    foreContent = {
                        NovaIconTile(
                            icon = Icons.TwoTone.VolunteerActivism,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Spacer(Modifier.width(14.dp))
                    },
                ) {
                    Icon(
                        imageVector = Icons.TwoTone.QrCode2,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
        if (showLearnMore) {
            item {
                SettingsBaseWidget(
                    iconPlaceholder = false,
                    title = stringResource(R.string.home_learn_kernelsu),
                    description = stringResource(R.string.home_click_to_learn_kernelsu),
                    onClick = { uriHandler.openUri(learnMoreUrl) },
                    foreContent = {
                        NovaIconTile(
                            icon = Icons.AutoMirrored.TwoTone.MenuBook,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Spacer(Modifier.width(14.dp))
                    },
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.TwoTone.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun NovaIconTile(
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        contentColor = contentColor,
        modifier = Modifier.size(40.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
