package anhiutangerinee.kittisu.ui.activity.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import anhiutangerinee.kittisu.ui.screen.BottomBarDestination
import anhiutangerinee.kittisu.ui.theme.CardConfig
import anhiutangerinee.kittisu.ui.theme.CustomThemeConfig
import anhiutangerinee.kittisu.ui.theme.m3CardContainerColor
import kotlin.math.roundToInt

/**
 * Vertical space the floating bottom bar occupies: 64.dp capsule + 10.dp vertical padding
 * on each side. Pages add this to their scaffold insets so FABs and list content
 * clear the bar instead of sliding underneath it.
 */
val BottomBarHeight = 80.dp

/**
 * Exposes whether the floating [BottomBar] is currently visible so screen FABs
 * can smoothly hide/show or translate in sync with the bar instead of freezing mid-air.
 */
val LocalBottomBarVisible = compositionLocalOf { true }

@Composable
fun BottomBar(
    destinations: List<BottomBarDestination>,
    selectedPage: Int,
    onPageChange: (Int) -> Unit,
    visible: Boolean = true,
) {
    if (destinations.isEmpty()) return

    val density = LocalDensity.current
    val itemSpacing = 4.dp
    val containerPadding = 6.dp
    val pillHeight = 52.dp

    val itemSpacingPx = with(density) { itemSpacing.toPx() }
    val containerPaddingPx = with(density) { containerPadding.toPx() }
    val extraTouchAreaPx = with(density) { 18.dp.toPx() }

    var lastValidSelection by remember { mutableIntStateOf(selectedPage.coerceIn(0, destinations.lastIndex)) }

    val effectiveSelectedIndex = if (selectedPage in destinations.indices) {
        lastValidSelection = selectedPage
        selectedPage
    } else {
        lastValidSelection
    }

    var isDraggingPill by remember { mutableStateOf(false) }
    var dragTargetIndex by remember { mutableIntStateOf(effectiveSelectedIndex) }
    var dragPointerX by remember { mutableFloatStateOf(-1f) }

    val animatedSelectedIndex by animateFloatAsState(
        targetValue = (if (isDraggingPill) dragTargetIndex else effectiveSelectedIndex).toFloat(),
        animationSpec = spring(
            dampingRatio = 0.82f,
            stiffness = 460f
        ),
        label = "bottom_bar_selected_index"
    )

    val pillScale by animateFloatAsState(
        targetValue = if (isDraggingPill) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bottom_bar_pill_scale"
    )

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMedium)
        ) + fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMedium)),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
        ) + fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMedium))
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(androidx.compose.foundation.layout.WindowInsets.navigationBars)
        ) {
            val isUltraCompact = maxWidth < 310.dp
            val horizontalScreenPadding = when {
                maxWidth > 600.dp -> 32.dp
                maxWidth > 400.dp -> 20.dp
                isUltraCompact -> 8.dp
                else -> 12.dp
            }

            val minItemWidth = if (isUltraCompact) 44.dp else 54.dp
            val maxAvailableForItems =
                (maxWidth - horizontalScreenPadding * 2 - containerPadding * 2 - itemSpacing * (destinations.size - 1))
                    .coerceAtLeast(minItemWidth * destinations.size)
            val preferredItemWidth = if (destinations.size <= 2) 96.dp else if (destinations.size == 3) 84.dp else 74.dp
            val itemWidth = minOf(preferredItemWidth, maxAvailableForItems / destinations.size)
            val showLabels = CustomThemeConfig.showBottomBarLabels && !isUltraCompact
            val itemWidthPx = with(density) { itemWidth.toPx() }
            val navBarWidth = (itemWidth * destinations.size) +
                (itemSpacing * (destinations.size - 1)) +
                (containerPadding * 2)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalScreenPadding, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                val hasCustomBg = CardConfig.isCustomBackgroundEnabled || CardConfig.isFullScreenBackgroundEnabled
                Surface(
                    modifier = Modifier.wrapContentWidth(),
                    shape = CircleShape,
                    tonalElevation = 3.dp,
                    shadowElevation = if (hasCustomBg) 2.dp else 3.dp,
                    border = if (hasCustomBg) {
                        BorderStroke(
                            width = 0.7.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )
                    } else null,
                    color = m3CardContainerColor().copy(
                        alpha = CardConfig.cardAlpha.coerceAtLeast(0.94f)
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .width(navBarWidth)
                            .height(64.dp)
                            .pointerInput(destinations, itemWidthPx) {
                                detectTapGestures(
                                    onTap = { offset ->
                                        if (!isDraggingPill) {
                                            val index = ((offset.x - containerPaddingPx) /
                                                    (itemWidthPx + itemSpacingPx))
                                                .toInt()
                                                .coerceIn(0, destinations.lastIndex)
                                            onPageChange(index)
                                        }
                                    }
                                )
                            }
                            .pointerInput(destinations, effectiveSelectedIndex, itemWidthPx) {
                                detectDragGestures(
                                    onDragStart = { offset: Offset ->
                                        val pillLeft = containerPaddingPx +
                                                effectiveSelectedIndex * (itemWidthPx + itemSpacingPx) -
                                                extraTouchAreaPx
                                        val pillRight = pillLeft + itemWidthPx + (extraTouchAreaPx * 2)

                                        if (offset.x in pillLeft..pillRight) {
                                            isDraggingPill = true
                                            dragTargetIndex = effectiveSelectedIndex
                                            dragPointerX = offset.x
                                        }
                                    },
                                    onDragEnd = {
                                        if (isDraggingPill) {
                                            onPageChange(dragTargetIndex)
                                            isDraggingPill = false
                                            dragPointerX = -1f
                                        }
                                    },
                                    onDragCancel = {
                                        isDraggingPill = false
                                        dragPointerX = -1f
                                    },
                                    onDrag = { change, _ ->
                                        if (isDraggingPill) {
                                            change.consume()
                                            dragPointerX = change.position.x
                                            val index = ((change.position.x - containerPaddingPx) /
                                                    (itemWidthPx + itemSpacingPx))
                                                .roundToInt()
                                                .coerceIn(0, destinations.lastIndex)
                                            dragTargetIndex = index
                                        }
                                    }
                                )
                            }
                    ) {
                        var totalWidth by remember { mutableIntStateOf(0) }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = containerPadding)
                                .onSizeChanged { totalWidth = it.width }
                        ) {
                            if (totalWidth > 0 && destinations.isNotEmpty()) {
                                val indicatorOffset = if (isDraggingPill && dragPointerX >= 0f) {
                                    (dragPointerX - containerPaddingPx - itemWidthPx / 2f)
                                        .coerceIn(
                                            0f,
                                            (itemWidthPx + itemSpacingPx) * destinations.lastIndex
                                        )
                                } else {
                                    (itemWidthPx + itemSpacingPx) * animatedSelectedIndex
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .width(itemWidth)
                                        .graphicsLayer {
                                            translationX = indicatorOffset
                                            scaleX = pillScale
                                            scaleY = pillScale
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(itemWidth)
                                            .height(pillHeight)
                                            .background(
                                                color = MaterialTheme.colorScheme.secondaryContainer,
                                                shape = CircleShape
                                            )
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.spacedBy(itemSpacing),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                destinations.forEachIndexed { index, destination ->
                                    val isSelected = index == if (isDraggingPill) dragTargetIndex else effectiveSelectedIndex
                                    val labelText = stringResource(destination.label)
                                    val contentTint by animateColorAsState(
                                        targetValue = if (isSelected) {
                                            MaterialTheme.colorScheme.onSecondaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        label = "bottom_bar_item_tint"
                                    )

                                    Column(
                                        modifier = Modifier
                                            .width(itemWidth)
                                            .height(pillHeight)
                                            .clip(CircleShape)
                                            .semantics(mergeDescendants = true) {
                                                role = Role.Tab
                                                selected = isSelected
                                                contentDescription = labelText
                                            },
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isSelected) destination.iconSelected else destination.iconNotSelected,
                                            contentDescription = null,
                                            tint = contentTint,
                                            modifier = Modifier.size(if (showLabels) 22.dp else 24.dp)
                                        )
                                        if (showLabels) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = labelText,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 11.sp,
                                                    lineHeight = 13.sp,
                                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                                ),
                                                color = contentTint,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(horizontal = 4.dp)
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
    }
}

/**
 * SukiSU-Nova Material Expressive floating bottom navigation bar:
 * A centered circular pill bar where the selected tab smoothly expands horizontally
 * into a primary-colored capsule showing both icon and bold label, while unselected
 * tabs stay compact icon-only touch targets.
 */
@Composable
fun NovaBottomBar(
    destinations: List<BottomBarDestination>,
    selectedPage: Int,
    onPageChange: (Int) -> Unit,
    visible: Boolean = true,
) {
    if (destinations.isEmpty()) return

    var lastValidSelection by remember { mutableIntStateOf(selectedPage.coerceIn(0, destinations.lastIndex)) }
    val effectiveSelectedIndex = if (selectedPage in destinations.indices) {
        lastValidSelection = selectedPage
        selectedPage
    } else {
        lastValidSelection
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMedium)
        ) + fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMedium)),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
        ) + fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMedium))
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(androidx.compose.foundation.layout.WindowInsets.navigationBars)
        ) {
            val isUltraCompact = maxWidth < 310.dp
            val horizontalOuterPadding = when {
                maxWidth > 600.dp -> 32.dp
                isUltraCompact -> 10.dp
                else -> 20.dp
            }
            val showExpandingLabel = CustomThemeConfig.showBottomBarLabels && maxWidth >= 290.dp
            val hasCustomBg = CardConfig.isCustomBackgroundEnabled || CardConfig.isFullScreenBackgroundEnabled
            val pillSurfaceColor = if (hasCustomBg) {
                m3CardContainerColor().copy(alpha = CardConfig.cardAlpha.coerceAtLeast(0.94f))
            } else {
                MaterialTheme.colorScheme.surfaceContainerHighest
            }
            val customBtnArgb = CustomThemeConfig.customButtonColorArgb
            val activePillBg = if (customBtnArgb != 0) {
                Color(customBtnArgb)
            } else {
                MaterialTheme.colorScheme.primary
            }
            val activePillContent = if (customBtnArgb != 0) {
                if (activePillBg.luminance() > 0.45f) Color(0xFF121212) else Color.White
            } else {
                MaterialTheme.colorScheme.onPrimary
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalOuterPadding, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 480.dp)
                        .then(if (destinations.size >= 3) Modifier.fillMaxWidth() else Modifier.wrapContentWidth()),
                    shape = CircleShape,
                    color = pillSurfaceColor,
                    shadowElevation = if (hasCustomBg) 4.dp else 6.dp,
                    border = if (hasCustomBg) {
                        BorderStroke(
                            width = 0.75.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )
                    } else null,
                ) {
                    Row(
                        modifier = Modifier
                            .height(64.dp)
                            .padding(horizontal = if (isUltraCompact) 6.dp else 8.dp)
                            .selectableGroup(),
                        horizontalArrangement = if (destinations.size >= 3) {
                            Arrangement.SpaceBetween
                        } else {
                            Arrangement.spacedBy(8.dp)
                        },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        destinations.forEachIndexed { index, destination ->
                            val isSelected = index == effectiveSelectedIndex
                            val labelText = stringResource(destination.label)
                            val itemContainer by animateColorAsState(
                                targetValue = if (isSelected) activePillBg else androidx.compose.ui.graphics.Color.Transparent,
                                label = "nova_nav_container"
                            )
                            val itemContent by animateColorAsState(
                                targetValue = if (isSelected) activePillContent else MaterialTheme.colorScheme.onSurfaceVariant,
                                label = "nova_nav_content"
                            )

                            CompositionLocalProvider(LocalContentColor provides itemContent) {
                                Row(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(CircleShape)
                                        .background(itemContainer)
                                        .selectable(
                                            selected = isSelected,
                                            onClick = { onPageChange(index) },
                                            role = Role.Tab
                                        )
                                        .animateContentSize(
                                            animationSpec = spring(
                                                dampingRatio = 0.85f,
                                                stiffness = 460f
                                            )
                                        )
                                        .padding(
                                            horizontal = when {
                                                isSelected && showExpandingLabel -> if (isUltraCompact) 12.dp else 16.dp
                                                isUltraCompact -> 10.dp
                                                else -> 12.dp
                                            }
                                        ),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = if (isSelected) destination.iconSelected else destination.iconNotSelected,
                                        contentDescription = if (isSelected && showExpandingLabel) null else labelText,
                                        tint = itemContent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    if (showExpandingLabel) {
                                        AnimatedVisibility(
                                            visible = isSelected,
                                            enter = fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMedium)) +
                                                expandHorizontally(
                                                    animationSpec = spring(
                                                        dampingRatio = 0.86f,
                                                        stiffness = 460f
                                                    )
                                                ),
                                            exit = fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMedium)) +
                                                shrinkHorizontally(
                                                    animationSpec = spring(
                                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                                        stiffness = 500f
                                                    )
                                                ),
                                        ) {
                                            Text(
                                                text = labelText,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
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
    }
}
