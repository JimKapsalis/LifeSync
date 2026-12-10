package com.lifesync.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

data class LiquidNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

/**
 * Floating liquid-glass bottom navigation dock featuring an elastic dual-spring
 * morphing droplet indicator, glass rim highlights, and bouncy icon micro-animations.
 */
@Composable
fun FloatingLiquidNavBar(
    items: List<LiquidNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val safeIndex = selectedIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))
    val shape = RoundedCornerShape(34.dp)
    val colorScheme = MaterialTheme.colorScheme

    // Dual-spring edges create an authentic liquid stretching & settling droplet effect
    val leadingSpring = remember { Animatable(safeIndex.toFloat()) }
    val trailingSpring = remember { Animatable(safeIndex.toFloat()) }

    LaunchedEffect(safeIndex) {
        val target = safeIndex.toFloat()
        val movingRight = target >= leadingSpring.value
        if (movingRight) {
            launch {
                leadingSpring.animateTo(
                    targetValue = target,
                    animationSpec = spring(
                        dampingRatio = 0.68f,
                        stiffness = 420f
                    )
                )
            }
            launch {
                trailingSpring.animateTo(
                    targetValue = target,
                    animationSpec = spring(
                        dampingRatio = 0.72f,
                        stiffness = 210f
                    )
                )
            }
        } else {
            launch {
                trailingSpring.animateTo(
                    targetValue = target,
                    animationSpec = spring(
                        dampingRatio = 0.68f,
                        stiffness = 420f
                    )
                )
            }
            launch {
                leadingSpring.animateTo(
                    targetValue = target,
                    animationSpec = spring(
                        dampingRatio = 0.72f,
                        stiffness = 210f
                    )
                )
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        val dockBgBrush = Brush.verticalGradient(
            colors = listOf(
                colorScheme.surface.copy(alpha = 0.94f),
                colorScheme.surfaceContainerHigh.copy(alpha = 0.88f)
            )
        )
        val glassRimBrush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.65f),
                colorScheme.outline.copy(alpha = 0.25f),
                colorScheme.primary.copy(alpha = 0.22f)
            )
        )

        BoxWithConstraints(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .height(72.dp)
                .shadow(
                    elevation = 20.dp,
                    shape = shape,
                    ambientColor = colorScheme.primary.copy(alpha = 0.28f),
                    spotColor = colorScheme.primary.copy(alpha = 0.34f)
                )
                .clip(shape)
                .background(dockBgBrush)
                .border(width = 1.25.dp, brush = glassRimBrush, shape = shape)
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            val primaryColor = colorScheme.primary
            val secondaryColor = colorScheme.secondary
            val containerHighlight = colorScheme.primaryContainer
            val itemCount = items.size.coerceAtLeast(1)

            // Liquid droplet background canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val slotWidth = size.width / itemCount
                val leftIdx = minOf(leadingSpring.value, trailingSpring.value)
                val rightIdx = maxOf(leadingSpring.value, trailingSpring.value)
                val stretchAmount = (rightIdx - leftIdx).coerceIn(0f, 1.8f)

                val leftPx = leftIdx * slotWidth + 2.dp.toPx()
                val rightPx = (rightIdx + 1f) * slotWidth - 2.dp.toPx()
                val dropletWidth = (rightPx - leftPx).coerceAtLeast(slotWidth - 4.dp.toPx())
                // Slight vertical pinch while stretching horizontally (volume conservation!)
                val verticalPinch = (stretchAmount * 3.dp.toPx()).coerceAtMost(6.dp.toPx())
                val dropletHeight = (size.height - verticalPinch * 2f).coerceAtLeast(36.dp.toPx())
                val corner = dropletHeight / 2f

                // Soft outer ambient liquid glow
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = 0.16f),
                            secondaryColor.copy(alpha = 0.14f),
                            primaryColor.copy(alpha = 0.16f)
                        ),
                        startX = leftPx,
                        endX = leftPx + dropletWidth
                    ),
                    topLeft = Offset(leftPx - 2.dp.toPx(), verticalPinch - 1.dp.toPx()),
                    size = Size(dropletWidth + 4.dp.toPx(), dropletHeight + 2.dp.toPx()),
                    cornerRadius = CornerRadius(corner + 2.dp.toPx(), corner + 2.dp.toPx())
                )

                // Main liquid glass pill fill
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = 0.24f),
                            containerHighlight.copy(alpha = 0.85f)
                        ),
                        startY = verticalPinch,
                        endY = verticalPinch + dropletHeight
                    ),
                    topLeft = Offset(leftPx, verticalPinch),
                    size = Size(dropletWidth, dropletHeight),
                    cornerRadius = CornerRadius(corner, corner)
                )

                // Top specular glass sheen arc inside the droplet
                val sheenInsetX = 12.dp.toPx()
                val sheenWidth = (dropletWidth - sheenInsetX * 2f).coerceAtLeast(8.dp.toPx())
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.42f),
                            Color.White.copy(alpha = 0.0f)
                        ),
                        startY = verticalPinch + 2.dp.toPx(),
                        endY = verticalPinch + dropletHeight * 0.48f
                    ),
                    topLeft = Offset(leftPx + sheenInsetX, verticalPinch + 2.dp.toPx()),
                    size = Size(sheenWidth, dropletHeight * 0.36f),
                    cornerRadius = CornerRadius(corner, corner)
                )
            }

            // Interactive icon + label buttons
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, item ->
                    val selected = index == safeIndex
                    LiquidNavTabButton(
                        item = item,
                        selected = selected,
                        onClick = { onSelect(index) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun LiquidNavTabButton(
    item: LiquidNavItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }

    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.18f else 0.96f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "nav_icon_scale"
    )
    val iconLiftDp by animateDpAsState(
        targetValue = if (selected) (-2).dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "nav_icon_lift"
    )
    val iconTint by animateColorAsState(
        targetValue = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nav_icon_tint"
    )
    val labelAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0.72f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nav_label_alpha"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag("nav_${item.route}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
            contentDescription = item.label,
            tint = iconTint,
            modifier = Modifier
                .size(23.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                    translationY = iconLiftDp.toPx()
                }
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = iconTint.copy(alpha = labelAlpha),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
