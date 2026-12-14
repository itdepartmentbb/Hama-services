package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.TurquoiseSecondary
import com.example.ui.theme.WheatAccent
import com.example.ui.theme.WheatBorder
import kotlin.math.max

data class DeptChartMetric(
    val departmentId: String,
    val departmentName: String,
    val dailyLeavesCount: Int,
    val hourlyLeavesCount: Int,
    val missionsCount: Int
)

@Composable
fun DepartmentComparisonChart(
    metrics: List<DeptChartMetric>,
    modifier: Modifier = Modifier
) {
    var selectedIndex by remember(metrics) { mutableIntStateOf(0) }
    val safeIndex = selectedIndex.coerceIn(0, (metrics.size - 1).coerceAtLeast(0))
    val maxVal = remember(metrics) {
        max(
            1,
            metrics.maxOfOrNull {
                maxOf(it.dailyLeavesCount, it.hourlyLeavesCount, it.missionsCount)
            } ?: 1
        )
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, WheatBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "مقارنة النشاط بين الأقسام (اضغط على أي عمود للتفاصيل)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ChartLegendItem("إجازات يومية", EmeraldPrimary)
                ChartLegendItem("ساعية", TurquoiseSecondary)
                ChartLegendItem("مهمات", WheatAccent)
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (metrics.isEmpty()) {
                Text(
                    text = "لا توجد بيانات للرسم البياني ضمن الفلتر المحدد.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .pointerInput(metrics) {
                            detectTapGestures { offset ->
                                val groupWidth = size.width.toFloat() / metrics.size.coerceAtLeast(1)
                                val tapped = (offset.x / groupWidth).toInt().coerceIn(0, metrics.lastIndex)
                                selectedIndex = tapped
                            }
                        }
                ) {
                    val chartHeight = size.height - 14f
                    val groupWidth = size.width / metrics.size.coerceAtLeast(1)
                    val barWidth = (groupWidth * 0.22f).coerceIn(6f, 22f)
                    val gap = (barWidth * 0.28f).coerceAtLeast(2f)

                    // Horizontal guide lines
                    val gridColor = WheatBorder.copy(alpha = 0.55f)
                    for (i in 0..3) {
                        val y = chartHeight * (i / 3f)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.5f
                        )
                    }

                    metrics.forEachIndexed { idx, item ->
                        val centerX = idx * groupWidth + groupWidth / 2f
                        if (idx == safeIndex) {
                            drawRoundRect(
                                color = TurquoiseSecondary.copy(alpha = 0.12f),
                                topLeft = Offset(idx * groupWidth + 2f, 0f),
                                size = Size(groupWidth - 4f, chartHeight),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }

                        val values = listOf(
                            item.dailyLeavesCount to EmeraldPrimary,
                            item.hourlyLeavesCount to TurquoiseSecondary,
                            item.missionsCount to WheatAccent
                        )
                        val totalBarsWidth = barWidth * 3 + gap * 2
                        var startX = centerX - totalBarsWidth / 2f

                        values.forEach { (value, color) ->
                            val ratio = value.toFloat() / maxVal.toFloat()
                            val barHeight = (chartHeight - 10f) * ratio
                            if (barHeight > 0f) {
                                drawRoundRect(
                                    color = color,
                                    topLeft = Offset(startX, chartHeight - barHeight),
                                    size = Size(barWidth, barHeight),
                                    cornerRadius = CornerRadius(6f, 6f)
                                )
                            } else {
                                drawRoundRect(
                                    color = color.copy(alpha = 0.2f),
                                    topLeft = Offset(startX, chartHeight - 4f),
                                    size = Size(barWidth, 4f),
                                    cornerRadius = CornerRadius(2f, 2f)
                                )
                            }
                            startX += barWidth + gap
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    metrics.forEachIndexed { idx, item ->
                        Text(
                            text = item.departmentName.split(" ").firstOrNull() ?: "",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (idx == safeIndex) TurquoiseSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (idx == safeIndex) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Selected Department Inspector Tooltip Card
                val selected = metrics[safeIndex]
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selected.departmentName,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "يومية: ${selected.dailyLeavesCount}  •  ساعية: ${selected.hourlyLeavesCount}  •  مهمات: ${selected.missionsCount}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartLegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
