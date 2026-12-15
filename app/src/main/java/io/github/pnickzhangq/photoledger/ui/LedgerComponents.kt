package io.github.pnickzhangq.photoledger.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.pnickzhangq.photoledger.R
import io.github.pnickzhangq.photoledger.data.MonthTotal
import io.github.pnickzhangq.photoledger.data.monthOverMonth
import kotlin.math.abs

@Composable
fun LedgerBrand(modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Image(
            painterResource(R.mipmap.ic_launcher_foreground), contentDescription = "拾账 App 图标",
            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)),
        )
        Text("拾账", style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
fun PageHeading(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(title, style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
fun LedgerPanel(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier, shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) { Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { content() } }
}

@Composable
fun MonthlyOverview(
    months: List<MonthTotal>,
    selectedMonth: String,
    onSelectMonth: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val current = months.firstOrNull { it.month == selectedMonth }
    val previous = runCatching { java.time.YearMonth.parse(selectedMonth).minusMonths(1).toString() }.getOrNull()
    val comparison = monthOverMonth(current?.total ?: 0.0, months.firstOrNull { it.month == previous }?.total)
    val background = MaterialTheme.colorScheme.primary
    val foreground = MaterialTheme.colorScheme.onPrimary
    var expanded by remember { mutableStateOf(false) }
    Box(modifier.clip(RoundedCornerShape(20.dp)).background(background)) {
        Canvas(Modifier.matchParentSize()) {
            for (radius in listOf(80.dp, 112.dp, 144.dp, 176.dp)) {
                drawCircle(foreground.copy(alpha = .045f), radius.toPx(), Offset(size.width, 0f), style = Stroke(24.dp.toPx()))
            }
        }
        Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("本月支出", style = MaterialTheme.typography.bodyMedium, color = foreground)
                Box {
                    TextButton(
                        onClick = { expanded = true },
                        modifier = Modifier.heightIn(min = 44.dp).border(1.dp, foreground.copy(alpha = .3f), RoundedCornerShape(12.dp)),
                    ) {
                        Text(formatMonth(selectedMonth), color = foreground, style = MaterialTheme.typography.labelMedium)
                        Icon(Icons.Outlined.ExpandMore, null, tint = foreground, modifier = Modifier.size(18.dp))
                    }
                    DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
                        (listOf(selectedMonth) + months.map { it.month }).distinct().filter { it.isNotBlank() }.sortedDescending().forEach { month ->
                            DropdownMenuItem(text = { Text(formatMonth(month)) }, onClick = { expanded = false; onSelectMonth(month) })
                        }
                    }
                }
            }
            AmountText(
                current?.total ?: 0.0, style = MaterialTheme.typography.displaySmall,
                color = foreground, fractionColor = foreground,
            )
            HorizontalDivider(color = foreground.copy(alpha = .2f))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("共 ${current?.count ?: 0} 笔账目", style = MaterialTheme.typography.labelMedium, color = foreground, modifier = Modifier.weight(1f))
                comparison.pctChange?.let { pct ->
                    Icon(
                        if (pct <= 0) Icons.AutoMirrored.Outlined.TrendingDown else Icons.AutoMirrored.Outlined.TrendingUp,
                        null, tint = foreground, modifier = Modifier.size(16.dp),
                    )
                    Text(
                        "较上月${if (pct <= 0) "减少" else "增加"} ${String.format(java.util.Locale.ROOT, "%.1f", abs(pct))}%",
                        color = foreground, style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }
    }
}

@Composable
fun StatusLabel(text: String, modifier: Modifier = Modifier, error: Boolean = false) {
    Surface(
        modifier, shape = RoundedCornerShape(999.dp),
        color = if (error) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
        contentColor = if (error) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
    ) { Text(text, Modifier.padding(horizontal = 12.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall) }
}


/** 记录当前聚焦的输入框 key（用于编辑态下收键盘 / 拦截图片点击）。 */
internal fun Modifier.trackFocus(
    key: String,
    focusedKey: () -> String?,
    onKeyChange: (String?) -> Unit,
): Modifier = onFocusChanged { state ->
    if (state.isFocused) {
        onKeyChange(key)
    } else if (focusedKey() == key) {
        onKeyChange(null)
    }
}
