package anhiutangerinee.kittisu.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.Add
import androidx.compose.material.icons.twotone.Block
import androidx.compose.material.icons.twotone.Check
import androidx.compose.material.icons.twotone.Close
import androidx.compose.material.icons.twotone.Folder
import androidx.compose.material.icons.twotone.FolderOff
import androidx.compose.material.icons.twotone.KeyboardArrowDown
import androidx.compose.material.icons.twotone.KeyboardArrowUp
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import anhiutangerinee.kittisu.R

data class FabMenuItem(
    val icon: ImageVector,
    val labelRes: Int,
    val color: Color = Color.Unspecified,
    val onClick: () -> Unit
)

object FabAnimationConfig {
    const val ANIMATION_DURATION = 300
    const val STAGGER_DELAY = 50
    val BUTTON_SPACING = 72.dp
    val BUTTON_SIZE = 56.dp
    val SMALL_BUTTON_SIZE = 48.dp
}

@Composable
fun VerticalExpandableFab(
    menuItems: List<FabMenuItem>,
    modifier: Modifier = Modifier,
    buttonSize: Dp = FabAnimationConfig.BUTTON_SIZE,
    smallButtonSize: Dp = FabAnimationConfig.SMALL_BUTTON_SIZE,
    buttonSpacing: Dp = FabAnimationConfig.BUTTON_SPACING,
    animationDurationMs: Int = FabAnimationConfig.ANIMATION_DURATION,
    staggerDelayMs: Int = FabAnimationConfig.STAGGER_DELAY,
    mainButtonIcon: ImageVector = Icons.TwoTone.Add,
    mainButtonExpandedIcon: ImageVector = Icons.TwoTone.Close,
    onMainButtonClick: (() -> Unit)? = null,
) {
    var isExpanded by remember { mutableStateOf(false) }

    val rotationAngle by animateFloatAsState(
        targetValue = if (isExpanded) 45f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
        label = "mainButtonRotation"
    )

    val mainButtonScale by animateFloatAsState(
        targetValue = if (isExpanded) 1.04f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
        label = "mainButtonScale"
    )

    Box(
        modifier = modifier.wrapContentSize(),
        contentAlignment = Alignment.BottomEnd
    ) {
        menuItems.forEachIndexed { index, menuItem ->
            val itemStiffness = (450f - index * 35f).coerceAtLeast(260f)
            val animatedOffsetY by animateFloatAsState(
                targetValue = if (isExpanded) -(buttonSpacing.value * (index + 1)) else 0f,
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = itemStiffness
                ),
                label = "fabOffset$index"
            )

            val animatedScale by animateFloatAsState(
                targetValue = if (isExpanded) 1f else 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = itemStiffness
                ),
                label = "fabScale$index"
            )

            val animatedAlpha by animateFloatAsState(
                targetValue = if (isExpanded) 1f else 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "fabAlpha$index"
            )

            Row(
                modifier = Modifier
                    .offset(y = animatedOffsetY.dp)
                    .scale(animatedScale)
                    .alpha(animatedAlpha),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                AnimatedVisibility(
                    visible = isExpanded && animatedScale > 0.5f,
                    enter = slideInHorizontally(
                        initialOffsetX = { it / 2 },
                        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
                    ) + fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMedium)),
                    exit = slideOutHorizontally(
                        targetOffsetX = { it / 2 },
                        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessHigh)
                    ) + fadeOut(animationSpec = spring(stiffness = Spring.StiffnessHigh))
                ) {
                    Surface(
                        modifier = Modifier.padding(end = 16.dp),
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.inverseSurface,
                        tonalElevation = 6.dp
                    ) {
                        Text(
                            text = stringResource(menuItem.labelRes),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.inverseOnSurface
                        )
                    }
                }

                SmallFloatingActionButton(
                    onClick = {
                        menuItem.onClick()
                        isExpanded = false
                    },
                    modifier = Modifier.size(smallButtonSize),
                    containerColor = if (menuItem.color != Color.Unspecified) {
                        menuItem.color
                    } else {
                        MaterialTheme.colorScheme.secondary
                    },
                    contentColor = if (menuItem.color != Color.Unspecified) {
                        if (menuItem.color == Color.Gray) Color.White
                        else MaterialTheme.colorScheme.onSecondary
                    } else {
                        MaterialTheme.colorScheme.onSecondary
                    },
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = 4.dp,
                        pressedElevation = 6.dp
                    )
                ) {
                    Icon(
                        imageVector = menuItem.icon,
                        contentDescription = stringResource(menuItem.labelRes),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        val customBtnArgb = anhiutangerinee.kittisu.ui.theme.CustomThemeConfig.customButtonColorArgb
        val mainFabShape = anhiutangerinee.kittisu.ui.theme.CustomThemeConfig.effectiveFabShape()
        val mainFabContainer = if (customBtnArgb != 0) Color(customBtnArgb) else MaterialTheme.colorScheme.primary
        val mainFabContent = if (customBtnArgb != 0) {
            if ((0.299f * Color(customBtnArgb).red + 0.587f * Color(customBtnArgb).green + 0.114f * Color(customBtnArgb).blue) > 0.55f) Color(0xFF121212) else Color.White
        } else MaterialTheme.colorScheme.onPrimary

        FloatingActionButton(
            onClick = {
                onMainButtonClick?.invoke()
                isExpanded = !isExpanded
            },
            shape = mainFabShape,
            modifier = Modifier
                .size(buttonSize)
                .scale(mainButtonScale),
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 6.dp,
                pressedElevation = 8.dp,
                hoveredElevation = 8.dp
            ),
            contentColor = mainFabContent,
            containerColor = mainFabContainer,
        ) {
            Icon(
                imageVector = if (isExpanded) mainButtonExpandedIcon else mainButtonIcon,
                contentDescription = stringResource(
                    if (isExpanded) R.string.collapse_menu else R.string.expand_menu
                ),
                modifier = Modifier
                    .size(24.dp)
                    .rotate(if (mainButtonIcon == Icons.TwoTone.Add) rotationAngle else 0f)
            )
        }
    }
}

object FabMenuPresets {
    fun getScrollMenuItems(
        onScrollToTop: () -> Unit,
        onScrollToBottom: () -> Unit
    ) = listOf(
        FabMenuItem(
            icon = Icons.TwoTone.KeyboardArrowDown,
            labelRes = R.string.scroll_to_bottom,
            onClick = onScrollToBottom
        ),
        FabMenuItem(
            icon = Icons.TwoTone.KeyboardArrowUp,
            labelRes = R.string.scroll_to_top,
            onClick = onScrollToTop
        )
    )

    @Composable
    fun getBatchActionMenuItems(
        onCancel: () -> Unit,
        onDeny: () -> Unit,
        onAllow: () -> Unit,
        onUnmountModules: () -> Unit,
        onDisableUnmount: () -> Unit
    ) = listOf(
        FabMenuItem(
            icon = Icons.TwoTone.Close,
            labelRes = R.string.cancel,
            color = Color.Gray,
            onClick = onCancel
        ),
        FabMenuItem(
            icon = Icons.TwoTone.Block,
            labelRes = R.string.deny_authorization,
            color = MaterialTheme.colorScheme.error,
            onClick = onDeny
        ),
        FabMenuItem(
            icon = Icons.TwoTone.Check,
            labelRes = R.string.grant_authorization,
            color = MaterialTheme.colorScheme.primary,
            onClick = onAllow
        ),
        FabMenuItem(
            icon = Icons.TwoTone.FolderOff,
            labelRes = R.string.unmount_modules,
            onClick = onUnmountModules
        ),
        FabMenuItem(
            icon = Icons.TwoTone.Folder,
            labelRes = R.string.disable_unmount,
            onClick = onDisableUnmount
        )
    )
}