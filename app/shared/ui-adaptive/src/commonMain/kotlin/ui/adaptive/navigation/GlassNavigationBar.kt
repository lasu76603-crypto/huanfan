/*
 * Copyright (C) 2024-2025 OpenAni and contributors.
 *
 * 此源代码的使用受 GNU AFFERO GENERAL PUBLIC LICENSE version 3 许可证的约束, 可以在以下链接找到该许可证.
 * Use of this source code is governed by the GNU AGPLv3 license, which can be found at the following link.
 *
 * https://github.com/open-ani/ani/blob/main/LICENSE
 */

/*
From Uiverse.io by Pradeepsaranbishnoi - https://uiverse.io/Pradeepsaranbishnoi/itchy-seahorse-91
MIT License, Copyright (c) Pradeepsaranbishnoi (Pradeep Saran)
 */

package me.him188.ani.app.ui.adaptive.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun GlassNavigationBar(
    items: List<NavigationSuiteItem>,
    onItemClick: (NavigationSuiteItem) -> Unit,
    containerColor: Color,
    contentColor: Color,
    windowInsets: WindowInsets,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return

    val currentOnItemClick by rememberUpdatedState(onItemClick)
    val selectedIndex = items.indexOfFirst { it.selected }

    // 拖拽松手后的乐观落点: 选中状态更新前胶囊先停在目标格, 不跳回旧格
    var settlingIndex by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(selectedIndex, settlingIndex) {
        val settling = settlingIndex ?: return@LaunchedEffect
        if (settling == selectedIndex) {
            settlingIndex = null
        } else {
            // 导航未生效时回落到真实选中格
            delay(600)
            if (settlingIndex == settling && selectedIndex != settling) {
                settlingIndex = null
            }
        }
    }

    // 胶囊在格子间滑动
    val animatedIndex by animateFloatAsState(
        targetValue = (settlingIndex ?: selectedIndex).coerceAtLeast(0).toFloat(),
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "pillIndex",
    )

    // 选中变化时从头重播高光扫过
    val highlightProgress = remember { mutableFloatStateOf(0f) }
    if (selectedIndex >= 0) {
        key(selectedIndex) {
            var target by remember { mutableStateOf(0f) }
            val progress by animateFloatAsState(
                targetValue = target,
                animationSpec = tween(500, easing = FastOutSlowInEasing),
                label = "highlight",
            )
            LaunchedEffect(Unit) { target = 1f }
            SideEffect { highlightProgress.floatValue = progress }
        }
    } else {
        SideEffect { highlightProgress.floatValue = 0f }
    }

    var isDragging by remember { mutableStateOf(false) }
    var dragStartIndex by remember { mutableIntStateOf(-1) }
    var dragOffsetPx by remember { mutableFloatStateOf(0f) }

    val isDark = containerColor.luminance() < 0.5f
    // 杂志风: 群青浅底胶囊 + 细线描边, 无辉光.
    val pillFill = if (isDark) Color(0xFF2456C8).copy(alpha = 0.30f) else Color(0xFFE4EBFF)
    val borderColor = if (isDark) Color(0xFF2456C8).copy(alpha = 0.78f) else Color(0xFF2456C8).copy(alpha = 0.42f)
    val glowColor = Color.Transparent

    Box(
        modifier
            .fillMaxWidth()
            .background(containerColor)
            .drawBehind {
                drawLine(
                    color = if (isDark) Color.White.copy(alpha = 0.16f) else Color(0xFFB8B1A6).copy(alpha = 0.72f),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .windowInsetsPadding(windowInsets),
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth().height(64.dp)) {
            val cellWidth = constraints.maxWidth.toFloat() / items.size

            Box(
                Modifier
                    .fillMaxSize()
                    .pointerInput(items, selectedIndex, cellWidth) {
                        if (cellWidth <= 0f) return@pointerInput
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val startIndex = (down.position.x / cellWidth)
                                .toInt().coerceIn(0, items.lastIndex)
                            val startItem = items[startIndex]
                            val canDrag = startItem.enabled && startIndex == selectedIndex
                            val startBase = startIndex * cellWidth
                            val maxBase = items.lastIndex * cellWidth
                            val slop = viewConfiguration.touchSlop

                            var dragging = false
                            var currentOffset = 0f
                            var released = false

                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    released = true
                                    break
                                }
                                if (canDrag) {
                                    val dx = change.position.x - down.position.x
                                    if (!dragging && abs(dx) > slop) {
                                        dragging = true
                                        isDragging = true
                                        dragStartIndex = startIndex
                                        dragOffsetPx = 0f
                                    }
                                    if (dragging) {
                                        // 阻尼 + 两端橡皮筋
                                        val rawLeft = startBase + dx * 0.85f
                                        val desiredLeft = when {
                                            rawLeft < 0f -> rawLeft * 0.3f
                                            rawLeft > maxBase -> maxBase + (rawLeft - maxBase) * 0.3f
                                            else -> rawLeft
                                        }
                                        currentOffset = desiredLeft - startBase
                                        dragOffsetPx = currentOffset
                                        change.consume()
                                    }
                                }
                            }

                            if (dragging) {
                                val target = ((startBase + currentOffset) / cellWidth)
                                    .roundToInt().coerceIn(0, items.lastIndex)
                                // 先定落点再清拖拽偏移, 胶囊不跳回旧格
                                settlingIndex = if (items[target].enabled) target else startIndex
                                isDragging = false
                                dragStartIndex = -1
                                dragOffsetPx = 0f
                                // 拖回原位不误切
                                if (target != startIndex && items[target].enabled) {
                                    currentOnItemClick(items[target])
                                }
                            } else if (released) {
                                if (startItem.enabled) currentOnItemClick(startItem)
                            }
                        }
                    },
            ) {
                // 胶囊、辉光、高光都在内容下层
                Box(
                    Modifier
                        .fillMaxSize()
                        .drawBehind {
                            val n = items.size
                            val inset = 10.dp.toPx()
                            val radius = 22.dp.toPx()
                            val pillW = cellWidth - inset * 2
                            val pillH = 48.dp.toPx()
                            val pillTop = (size.height - pillH) / 2f
                            val pillBottom = pillTop + pillH
                            val hasPill = selectedIndex >= 0 || isDragging
                            val pillLeft = (
                                if (isDragging && dragStartIndex >= 0) {
                                    dragStartIndex * cellWidth + dragOffsetPx
                                } else {
                                    animatedIndex * cellWidth
                                }
                                ) + inset

                            // 上下贴边渐变光晕: 贴胶囊边缘最亮, 向外衰减到透明
                            if (hasPill) {
                                val glowW = pillW * 0.8f
                                val glowLeft = pillLeft + pillW / 2f - glowW / 2f
                                val glowCorner = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                                val topGlowTop = pillTop - 4.dp.toPx()
                                val topGlowBottom = pillTop + 2.dp.toPx()
                                drawRoundRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            glowColor.copy(alpha = 0f),
                                            glowColor.copy(alpha = 0.18f),
                                        ),
                                        startY = topGlowTop,
                                        endY = topGlowBottom,
                                    ),
                                    topLeft = Offset(glowLeft, topGlowTop),
                                    size = Size(glowW, topGlowBottom - topGlowTop),
                                    cornerRadius = glowCorner,
                                )
                                val bottomGlowTop = pillBottom - 2.dp.toPx()
                                val bottomGlowBottom = pillBottom + 4.dp.toPx()
                                drawRoundRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            glowColor.copy(alpha = 0.18f),
                                            glowColor.copy(alpha = 0f),
                                        ),
                                        startY = bottomGlowTop,
                                        endY = bottomGlowBottom,
                                    ),
                                    topLeft = Offset(glowLeft, bottomGlowTop),
                                    size = Size(glowW, bottomGlowBottom - bottomGlowTop),
                                    cornerRadius = glowCorner,
                                )
                            }

                            if (hasPill) {
                                // 玻璃胶囊
                                drawRoundRect(
                                    color = pillFill,
                                    topLeft = Offset(pillLeft, pillTop),
                                    size = Size(pillW, pillH),
                                    cornerRadius = CornerRadius(radius, radius),
                                )

                                // 上下 1dp 半透明边框线
                                val lineInset = 18.dp.toPx()
                                val stroke = 1.dp.toPx()
                                drawLine(
                                    borderColor,
                                    Offset(pillLeft + lineInset, pillTop),
                                    Offset(pillLeft + pillW - lineInset, pillTop),
                                    stroke,
                                )
                                drawLine(
                                    borderColor,
                                    Offset(pillLeft + lineInset, pillBottom),
                                    Offset(pillLeft + pillW - lineInset, pillBottom),
                                    stroke,
                                )

                                // 斜切高光扫过
                                val hp = highlightProgress.floatValue
                                if (selectedIndex >= 0 && hp < 1f) {
                                    val clip = Path().apply {
                                        addRoundRect(
                                            RoundRect(
                                                Rect(pillLeft, pillTop, pillLeft + pillW, pillBottom),
                                                CornerRadius(radius, radius),
                                            )
                                        )
                                    }
                                    clipPath(clip) {
                                        val bandW = pillW * 0.35f
                                        val skew = pillH // 45 度
                                        val x = pillLeft - bandW + (pillW + bandW + skew) * hp
                                        val band = Path().apply {
                                            moveTo(x, pillTop)
                                            lineTo(x + bandW, pillTop)
                                            lineTo(x + bandW - skew, pillBottom)
                                            lineTo(x - skew, pillBottom)
                                            close()
                                        }
                                        drawPath(band, Color.White.copy(alpha = 0.10f))
                                    }
                                }
                            }
                        }
                )

                Row(Modifier.fillMaxSize()) {
                    items.forEachIndexed { index, item ->
                        val alpha = if (item.enabled) 1f else 0.38f
                        val selectedProgress = if (selectedIndex >= 0) {
                            (1f - abs(animatedIndex - index)).coerceIn(0f, 1f)
                        } else {
                            0f
                        }

                        val barColors = item.colors?.navigationBarItemColors
                        val iconColor = if (barColors != null) {
                            lerp(barColors.unselectedIconColor, barColors.selectedIconColor, selectedProgress)
                        } else {
                            contentColor
                        }
                        val textColor = if (barColors != null) {
                            lerp(barColors.unselectedTextColor, barColors.selectedTextColor, selectedProgress)
                        } else {
                            contentColor
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(vertical = 4.dp)
                                .then(item.modifier)
                                // 语义层提供读屏/辅助操作入口, 指针仍由父级手势处理, 不双触发
                                .semantics(mergeDescendants = true) {
                                    role = Role.Tab
                                    selected = item.selected
                                    if (item.enabled) {
                                        onClick {
                                            currentOnItemClick(item)
                                            true
                                        }
                                    } else {
                                        disabled()
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            CompositionLocalProvider(
                                LocalContentColor provides iconColor.copy(alpha = alpha),
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    val badge = item.badge
                                    if (badge != null) {
                                        BadgedBox(badge = { badge() }) {
                                            item.icon()
                                        }
                                    } else {
                                        item.icon()
                                    }

                                    val label = item.label
                                    if (label != null && (item.alwaysShowLabel || selectedProgress > 0.01f)) {
                                        Spacer(Modifier.height(2.dp))
                                        // 字距近似：收缩 padding + scaleX
                                        val labelPad = 8.dp * (1f - 0.5f * selectedProgress)
                                        Box(
                                            Modifier
                                                .padding(horizontal = labelPad)
                                                .graphicsLayer {
                                                    scaleX = 1f + 0.08f * selectedProgress
                                                    scaleY = 1f
                                                }
                                        ) {
                                            CompositionLocalProvider(
                                                LocalContentColor provides textColor.copy(alpha = alpha),
                                            ) {
                                                ProvideTextStyle(
                                                    MaterialTheme.typography.labelMedium.copy(
                                                        fontFamily = FontFamily.Serif,
                                                        fontWeight = if (item.selected) FontWeight.Bold else FontWeight.Normal,
                                                    ),
                                                ) {
                                                    label()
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
    }
}
