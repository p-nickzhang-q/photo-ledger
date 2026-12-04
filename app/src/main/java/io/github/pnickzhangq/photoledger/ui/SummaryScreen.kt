// 票 49：汇总统一由月度卡片切月，保留单笔概况与类别下钻，不再重复列出历史月份。
// 口径 = Entry.amountPaid（实付款），数据全部来自账目库只读查询，本页无写路径。
package io.github.pnickzhangq.photoledger.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.pnickzhangq.photoledger.data.CategoryTotal
import io.github.pnickzhangq.photoledger.data.Entry
import io.github.pnickzhangq.photoledger.data.MonthTotal
import io.github.pnickzhangq.photoledger.data.entriesByCategory
import io.github.pnickzhangq.photoledger.data.monthStats

@Composable
fun SummaryScreen(
    monthTotals: List<MonthTotal>,
    categoryTotals: List<CategoryTotal>,
    currentMonth: String,
    onMonthChange: (String) -> Unit = {},
    entries: List<Entry> = emptyList(), // 票 22：单笔画像数据源（当月过滤在页内做）
    onEntryClick: (Entry) -> Unit = {}, // 票 35：下钻明细点单笔进详情
    // 票 35：展开状态与滚动位置由外层持有——点明细进详情返回后保持原视图
    listState: LazyListState = rememberLazyListState(),
    expandedCategory: String? = null,
    onExpandedCategoryChange: (String?) -> Unit = {},
) {
    if (monthTotals.isEmpty()) {
        Column(
            Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        ) {
            Text("还没有账目", style = MaterialTheme.typography.titleMedium)
            Text(
                "导入截图并确认入账后，\n这里会给出月度与类别汇总。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        return
    }

    val current = monthTotals.firstOrNull { it.month == currentMonth }
    val currentTotal = current?.total ?: 0.0
    val stats = remember(entries, currentMonth) {
        monthStats(entries.filter { it.datePaid.take(7) == currentMonth })
    }
    // 类别下钻只展示卡片所选月份。
    val categoryEntries = remember(entries, currentMonth) { entriesByCategory(entries, currentMonth) }
    val categoryColors = summaryCategoryColors()

    LazyColumn(
        Modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { PageHeading("支出汇总。", "看见支出，也看见生活。") }
        item { MonthlyOverview(monthTotals, currentMonth, onMonthChange) }
        stats?.let { stats ->
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LedgerPanel(Modifier.weight(1f)) {
                        Text("平均每笔", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        AmountText(stats.avgAmount, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    LedgerPanel(Modifier.weight(1f)) {
                        Text("最高单笔", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        AmountText(stats.maxAmount, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                        Text(stats.maxLabel, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        if (categoryTotals.isNotEmpty()) {
            item {
                LedgerPanel(Modifier.fillMaxWidth()) {
                    Text("钱花在哪里", style = MaterialTheme.typography.titleMedium)
                    CategoryDonut(categoryTotals, currentTotal, categoryColors)
                    categoryTotals.forEachIndexed { index, category ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CategoryColorDot(categoryColors[index % categoryColors.size])
                            Text(category.category, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Text(
                                "¥${formatAmountTotal(category.total)} · ${String.format(java.util.Locale.ROOT, "%.1f", if (currentTotal > 0) category.total / currentTotal * 100 else 0.0)}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // ---- 类别汇总（当月，含「其他」）----
        item {
            Text("类别汇总 · ${formatMonth(currentMonth)}", style = MaterialTheme.typography.titleMedium)
        }
        if (categoryTotals.isEmpty()) {
            item {
                Text(
                    "当月没有账目。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            itemsIndexed(categoryTotals, key = { _, category -> category.category }) { index, ct ->
                val categoryColor = categoryColors[index % categoryColors.size]
                val fraction =
                    if (currentTotal > 0) (ct.total / currentTotal).toFloat().coerceIn(0f, 1f) else 0f
                val pct = if (currentTotal > 0) ct.total / currentTotal * 100 else 0.0
                val expanded = expandedCategory == ct.category
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth().heightIn(min = 48.dp)
                            .clickable { onExpandedCategoryChange(if (expanded) null else ct.category) },
                    ) {
                        CategoryColorDot(categoryColor)
                        Spacer(Modifier.size(8.dp))
                        Text(ct.category, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Text(
                            "¥${formatAmountTotal(ct.total)} · ${"%.1f".format(pct)}%",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        ExpandChevron(expanded)
                    }
                    // 票 35：展开该类当月逐笔（点单笔进详情）
                    if (expanded) {
                        categoryEntries[ct.category].orEmpty().forEach { entry ->
                            DrilldownRow(entry, onClick = { onEntryClick(entry) })
                        }
                    }
                    // 占比条：宽度即占当月合计的比例
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(fraction)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(3.dp))
                                .background(categoryColor),
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

/** 票 35：可展开行的指示箭头（无动画，纯状态反馈）。 */
@Composable
private fun ExpandChevron(expanded: Boolean) {
    Icon(
        if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
        contentDescription = if (expanded) "收起" else "展开",
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
    )
}

/** 票 35：下钻明细行——标题/中行/末行与流水列表同一套文案（方案 A），紧凑可点。 */
@Composable
private fun DrilldownRow(entry: Entry, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 12.dp, top = 2.dp, bottom = 2.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            val texts = entryRowTexts(entry)
            Text(
                texts.title,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            texts.merchant?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                texts.meta,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        AmountText(entry.amountPaid, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun summaryCategoryColors(): List<Color> = listOf(
    MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary,
    Color(0xFFD9C6A0), Color(0xFFAE775B), Color(0xFF9BABA0), Color(0xFF7297A0),
    Color(0xFFAA8B9E), Color(0xFFC4D7B2), Color(0xFFC58F47), Color(0xFF747C51),
    Color(0xFF8292AF), Color(0xFFB67772),
)

@Composable
private fun CategoryColorDot(color: Color) {
    Box(Modifier.size(10.dp).background(color, CircleShape))
}

@Composable
private fun CategoryDonut(categories: List<CategoryTotal>, total: Double, colors: List<Color>) {
    Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(172.dp)) {
            var start = -90f
            categories.forEachIndexed { index, category ->
                val sweep = if (total > 0) (category.total / total * 360).toFloat() else 0f
                drawArc(colors[index % colors.size], start, sweep, useCenter = false, style = Stroke(16.dp.toPx(), cap = StrokeCap.Butt))
                start += sweep
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(categories.size.toString(), style = MaterialTheme.typography.headlineLarge)
            Text("个支出类别", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
