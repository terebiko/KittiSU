package anhiutangerinee.kittisu.ui.activity.component

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FlexibleBottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailColors
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import anhiutangerinee.kittisu.ui.MainActivity
import anhiutangerinee.kittisu.ui.screen.BottomBarDestination
import anhiutangerinee.kittisu.ui.theme.CardConfig
import anhiutangerinee.kittisu.ui.theme.ThemeConfig
import anhiutangerinee.kittisu.ui.theme.blurEffect
import anhiutangerinee.kittisu.ui.util.LocalHandlePageChange
import anhiutangerinee.kittisu.ui.util.LocalSelectedPage
import anhiutangerinee.kittisu.ui.util.getModuleCount
import anhiutangerinee.kittisu.ui.util.getSuperuserCount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@SuppressLint("ContextCastToActivity")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NavigationBar(
    destinations: List<BottomBarDestination>,
) {
    val activity = LocalContext.current as MainActivity

    // 是否隐藏 badge
    val isHideOtherInfo by remember(activity.settingsStateFlow) {
        activity.settingsStateFlow.map { it.isHideOtherInfo }
    }.collectAsState(initial = false)

    // 翻页处理
    val page = LocalSelectedPage.current
    val handlePageChange = LocalHandlePageChange.current

    // 收集计数数据
    var superuserCountSaved by rememberSaveable { mutableIntStateOf(0) }
    var moduleCountSaved by rememberSaveable { mutableIntStateOf(0) }

    val superuserCount by produceState(initialValue = superuserCountSaved) {
        withContext(Dispatchers.IO) {
            value = getSuperuserCount()
            superuserCountSaved = value
        }
    }
    val moduleCount by produceState(initialValue = moduleCountSaved) {
        withContext(Dispatchers.IO) {
            value = getModuleCount()
            moduleCountSaved = value
        }
    }
    WideNavigationRail(
        modifier = Modifier
            .windowInsetsPadding(
                WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal)
            )
            .blurEffect(),
        colors = WideNavigationRailColors(
            containerColor =
                if (ThemeConfig.isEnableBlur)
                    Color.Transparent
                else
                    MaterialTheme.colorScheme.surfaceContainer.copy(
                        alpha = if (ThemeConfig.isFullScreenBackgroundEnabled) {
                            CardConfig.cardAlpha.coerceAtLeast(0.78f)
                        } else {
                            CardConfig.cardAlpha
                        }
                    ),
            contentColor = MaterialTheme.colorScheme.onSurface,
            modalContainerColor = WideNavigationRailDefaults.colors().modalContainerColor,
            modalScrimColor = WideNavigationRailDefaults.colors().modalScrimColor,
            modalContentColor = WideNavigationRailDefaults.colors().modalContentColor,
        ),
    ) {
        destinations.forEachIndexed { index, destination ->
            NavigationRailItem(
                isSelected = index == page,
                destination = destination,
                onClick = {
                    handlePageChange(index)
                },
                superuserCount = superuserCount,
                moduleCount = moduleCount,
                isHideOtherInfo = isHideOtherInfo,
            )
        }
    }
}

@SuppressLint("ContextCastToActivity")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BakaSuBottomNavigationBar(
    destinations: List<BottomBarDestination>,
    selectedPage: Int,
    onPageChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activity = LocalContext.current as MainActivity

    val isHideOtherInfo by remember(activity.settingsStateFlow) {
        activity.settingsStateFlow.map { it.isHideOtherInfo }
    }.collectAsState(initial = false)

    var superuserCountSaved by rememberSaveable { mutableIntStateOf(0) }
    var moduleCountSaved by rememberSaveable { mutableIntStateOf(0) }

    val superuserCount by produceState(initialValue = superuserCountSaved) {
        withContext(Dispatchers.IO) {
            value = getSuperuserCount()
            superuserCountSaved = value
        }
    }
    val moduleCount by produceState(initialValue = moduleCountSaved) {
        withContext(Dispatchers.IO) {
            value = getModuleCount()
            moduleCountSaved = value
        }
    }

    FlexibleBottomAppBar(
        modifier = modifier
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
            )
            .blurEffect(),
        containerColor =
            if (ThemeConfig.isEnableBlur || ThemeConfig.isFullScreenBackgroundEnabled)
                Color.Transparent
            else
                MaterialTheme.colorScheme.surfaceContainer.copy(CardConfig.cardAlpha),
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        destinations.forEachIndexed { index, destination ->
            BakaSuBottomBarItem(
                isSelected = index == selectedPage,
                destination = destination,
                onClick = { onPageChange(index) },
                superuserCount = superuserCount,
                moduleCount = moduleCount,
                isHideOtherInfo = isHideOtherInfo,
            )
        }
    }
}

@Composable
private fun RowScope.BakaSuBottomBarItem(
    isSelected: Boolean,
    destination: BottomBarDestination,
    onClick: () -> Unit,
    superuserCount: Int,
    moduleCount: Int,
    isHideOtherInfo: Boolean,
) {
    NavigationBarItem(
        selected = isSelected,
        onClick = onClick,
        icon = {
            BadgedBox(
                badge = {
                    DestinationBadge(
                        dest = destination,
                        superUser = superuserCount,
                        module = moduleCount,
                        isHideOtherInfo = isHideOtherInfo,
                    )
                }
            ) {
                Icon(
                    imageVector = destination.bakaSuIcon,
                    contentDescription = stringResource(destination.label)
                )
            }
        },
        label = {
            Text(
                text = stringResource(destination.label),
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Visible,
            )
        },
        alwaysShowLabel = false,
    )
}

@Composable
private fun NavigationRailItem(
    isSelected: Boolean,
    destination: BottomBarDestination,
    onClick: () -> Unit,
    superuserCount: Int,
    moduleCount: Int,
    isHideOtherInfo: Boolean
) {
    val isBakaSu = ThemeConfig.isBakaSuTheme
    WideNavigationRailItem(
        railExpanded = false,
        selected = isSelected,
        onClick = onClick,
        icon = {
            BadgedBox(
                badge = {
                    DestinationBadge(
                        dest = destination,
                        superUser = superuserCount,
                        module = moduleCount,
                        isHideOtherInfo = isHideOtherInfo,
                    )
                }
            ) {
                val icon = if (isBakaSu) {
                    destination.bakaSuIcon
                } else if (isSelected) {
                    destination.iconSelected
                } else {
                    destination.iconNotSelected
                }
                Icon(icon, stringResource(destination.label))
            }
        },
        label = {
            if (isBakaSu) {
                Text(
                    stringResource(destination.label),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Visible,
                )
            }
        }
    )
}

@Composable
private fun DestinationBadge(
    dest: BottomBarDestination,
    superUser: Int,
    module: Int,
    isHideOtherInfo: Boolean,
) {
    val count = when (dest) {
        BottomBarDestination.SuperUser -> superUser
        BottomBarDestination.Module -> module
        else -> 0
    }

    AnimatedVisibility(
        visible = count > 0 && !isHideOtherInfo,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Badge(
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Text(count.toString())
        }
    }
}
