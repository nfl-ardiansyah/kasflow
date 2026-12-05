package com.nopalarip.kasflow.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nopalarip.kasflow.domain.util.CategorySpendSummary
import com.nopalarip.kasflow.domain.util.RupiahFormatter
import com.nopalarip.kasflow.ui.theme.FinanceShapes
import com.nopalarip.kasflow.ui.theme.FinanceSpacing
import com.nopalarip.kasflow.ui.theme.FinanceTheme
import com.nopalarip.kasflow.ui.theme.parseHexColor
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot

private const val COMPACT_LEGEND_LIMIT = 5

@Composable
fun CategoryDonutChartCard(
    title: String,
    summaries: List<CategorySpendSummary>,
    modifier: Modifier = Modifier,
) {
    val totalAmount = remember(summaries) { summaries.sumOf { it.totalAmount } }
    val sweepFraction = remember(summaries) { Animatable(0f) }
    var selectedCategoryId by remember(summaries) { mutableStateOf<String?>(null) }
    var showAllLegend by remember(summaries) { mutableStateOf(false) }

    LaunchedEffect(summaries) {
        sweepFraction.snapTo(0f)
        sweepFraction.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        )
    }

    val selectedSlice = summaries.firstOrNull { it.categoryId == selectedCategoryId }
    val visibleLegend = if (showAllLegend || summaries.size <= COMPACT_LEGEND_LIMIT) {
        summaries
    } else {
        summaries.take(COMPACT_LEGEND_LIMIT)
    }
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    FinanceCard(
        modifier = modifier.fillMaxWidth(),
        shape = FinanceShapes.lg,
        contentPadding = PaddingValues(FinanceSpacing.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = if (selectedSlice != null) "Tap lagi untuk reset" else "Tap pie untuk detail",
                style = MaterialTheme.typography.labelMedium,
                color = FinanceTheme.colors.onSurfaceMuted,
            )
        }

        Spacer(modifier = Modifier.height(FinanceSpacing.md))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.md),
        ) {
            Box(
                modifier = Modifier.size(172.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(
                    modifier = Modifier
                        .size(172.dp)
                        .pointerInput(summaries, totalAmount) {
                            detectTapGestures { offset ->
                                if (totalAmount <= 0L || summaries.isEmpty()) return@detectTapGestures
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val dx = offset.x - cx
                                val dy = offset.y - cy
                                val dist = hypot(dx, dy)
                                val outerRadius = minOf(size.width, size.height) / 2f
                                val innerHoleThreshold = outerRadius - 36.dp.toPx()

                                if (dist < innerHoleThreshold) {
                                    selectedCategoryId = null
                                    return@detectTapGestures
                                }

                                val angleFromTop =
                                    ((atan2(dy, dx) * 180.0 / PI).toFloat() + 90f + 360f) % 360f
                                var accAngle = 0f
                                val tapped = summaries.firstOrNull { slice ->
                                    val sweep = (slice.totalAmount.toFloat() / totalAmount.toFloat()) * 360f
                                    val hit = angleFromTop >= accAngle && angleFromTop < accAngle + sweep
                                    accAngle += sweep
                                    hit
                                }
                                if (tapped != null) {
                                    selectedCategoryId = if (selectedCategoryId == tapped.categoryId) {
                                        null
                                    } else {
                                        tapped.categoryId
                                    }
                                }
                            }
                        },
                ) {
                    val baseStroke = 22.dp.toPx()
                    val selectedStroke = 26.dp.toPx()
                    val diameter = size.minDimension - selectedStroke
                    val topLeft = Offset(selectedStroke / 2f, selectedStroke / 2f)
                    val arcSize = Size(diameter, diameter)

                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke),
                    )

                    if (totalAmount > 0L) {
                        var currentStartAngle = -90f
                        val gapAngle = if (summaries.size > 1) 2.5f else 0f
                        val progress = sweepFraction.value

                        summaries.forEach { slice ->
                            val rawSweep = (slice.totalAmount.toFloat() / totalAmount.toFloat()) * 360f
                            val effectiveSweep = ((rawSweep - gapAngle).coerceAtLeast(1f)) * progress
                            val isSelected = selectedCategoryId == slice.categoryId
                            val baseColor = parseHexColor(slice.colorHex)
                            val drawColor = if (selectedCategoryId == null || isSelected) {
                                baseColor
                            } else {
                                baseColor.copy(alpha = 0.30f)
                            }
                            drawArc(
                                color = drawColor,
                                startAngle = currentStartAngle,
                                sweepAngle = effectiveSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(
                                    width = if (isSelected) selectedStroke else baseStroke,
                                    cap = StrokeCap.Butt,
                                ),
                            )
                            currentStartAngle += rawSweep
                        }
                    }
                }

                Column(
                    modifier = Modifier.width(106.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = selectedSlice?.categoryName ?: "Total",
                        style = MaterialTheme.typography.labelMedium,
                        color = FinanceTheme.colors.onSurfaceMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = RupiahFormatter.formatRupiah(
                            selectedSlice?.totalAmount ?: totalAmount,
                        ),
                        style = FinanceTheme.numbers.percentage.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                    if (selectedSlice != null) {
                        Text(
                            text = "${selectedSlice.percentage}%",
                            style = FinanceTheme.numbers.percentage,
                            color = parseHexColor(selectedSlice.colorHex),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                visibleLegend.forEach { item ->
                    val sliceColor = parseHexColor(item.colorHex)
                    val isSelected = selectedCategoryId == item.categoryId
                    val isDimmed = selectedCategoryId != null && !isSelected

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(FinanceShapes.sm)
                            .background(
                                if (isSelected) {
                                    sliceColor.copy(alpha = 0.12f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                            )
                            .clickable {
                                selectedCategoryId = if (isSelected) null else item.categoryId
                            }
                            .padding(horizontal = FinanceSpacing.xxs, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isDimmed) sliceColor.copy(alpha = 0.35f) else sliceColor,
                                    ),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = item.categoryName,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isDimmed) {
                                    FinanceTheme.colors.onSurfaceMuted
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Spacer(modifier = Modifier.width(FinanceSpacing.xxs))

                        Text(
                            text = "${item.percentage}%",
                            style = FinanceTheme.numbers.percentage,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                FinanceTheme.colors.onSurfaceMuted
                            },
                        )
                    }
                }

                if (summaries.size > COMPACT_LEGEND_LIMIT) {
                    Text(
                        text = if (showAllLegend) {
                            "Ringkas"
                        } else {
                            "Lihat semua (${summaries.size})"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(FinanceShapes.sm)
                            .clickable { showAllLegend = !showAllLegend }
                            .padding(horizontal = FinanceSpacing.xxs, vertical = 2.dp),
                    )
                }
            }
        }
    }
}
