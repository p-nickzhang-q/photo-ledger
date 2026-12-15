// 票 07：导入队列屏。逐项显示截图名与状态（排队/提取中/成功/失败/重复），
// 实时刷新（StateFlow）。Done 项点击进确认流；Failed 项展示原因（重试 = 重新导入同图）。
// 导航重构：顶栏与返回由外层 AppScaffold 统一供给；空态给导入 CTA（可直接进入本页）。
// 手工记账已删（UI 收敛为「导入即入口」），Failed 项不再提供手工录入按钮。
package io.github.pnickzhangq.photoledger.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.TextButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import io.github.pnickzhangq.photoledger.data.ImportItem
import io.github.pnickzhangq.photoledger.data.ImportState
import kotlinx.coroutines.delay

@Composable
fun ImportQueueScreen(
    items: List<ImportItem>,
    onImportFromGallery: () -> Unit,
    onConfirmDraft: (ImportItem, Int) -> Unit,
    onConfirmAll: (ImportItem) -> Unit,
    onReviewDraft: (ImportItem, Int) -> Unit = { _, _ -> },
    onRemove: (ImportItem) -> Unit = {},
) {
    var previewItem by remember { mutableStateOf<ImportItem?>(null) }
    var pendingDelete by remember { mutableStateOf<ImportItem?>(null) }
    if (items.isEmpty()) {
        // 空态 = 行动邀请：直达本页（顶栏队列图标）时也能一步开始
        Column(
            Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        ) {
            Text("队列还空着", style = MaterialTheme.typography.titleMedium)
            Text(
                "从相册多选订单截图，或在相册/微信里「分享」到拾账，\n逐张识别后在这里确认入账。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = onImportFromGallery) { Text("从相册导入截图") }
        }
    } else {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                PageHeading("导入队列。", "截图到这里，账目由你确认。")
                Spacer(Modifier.height(8.dp))
                Text("提取不等于入账 · 一张截图支持多条结果", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items(items) { item ->
                ImportItemCard(
                    item,
                    onConfirmDraft,
                    onConfirmAll,
                    onReviewDraft,
                    onImageClick = { previewItem = item },
                    onDelete = { pendingDelete = item },
                )
            }
            item {
                OutlinedButton(
                    onClick = onImportFromGallery,
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                ) { Text("继续导入") }
            }
        }
    }

    previewItem?.let { item ->
        FullscreenPhotoPreview(item = item, onDismiss = { previewItem = null })
    }

    pendingDelete?.let { item ->
        val confirmedSome = (item.state as? ImportState.Done)?.confirmed?.isNotEmpty() == true
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("从队列移除这张截图？") },
            text = {
                Text(
                    if (confirmedSome) "已入账的账目不受影响，剩下的识别结果将丢弃。"
                    else "这张截图的识别结果将丢弃，不会写入账本。",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onRemove(item)
                    pendingDelete = null
                }) { Text("移除") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("取消") }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ImportItemCard(
    item: ImportItem,
    onConfirmDraft: (ImportItem, Int) -> Unit,
    onConfirmAll: (ImportItem) -> Unit,
    onReviewDraft: (ImportItem, Int) -> Unit,
    onImageClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val doneState = item.state as? ImportState.Done
    val confirmedState = item.state as? ImportState.Confirmed
    Card(
        Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = when (item.state) {
            is ImportState.Failed -> CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            is ImportState.Duplicate -> CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            else -> CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
        },
    ) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // 头行：缩略图 + 状态图标 + 文件名（Done 之外的状态带状态说明）
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // 缩略图：让用户能对上是哪张截图（截断 128px 解码，避免整图内存占用）；点击全屏放大
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(item.bytes)
                        .size(128)
                        .build(),
                    contentDescription = "查看大图",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onImageClick),
                    contentScale = ContentScale.Crop,
                )
                val icon: androidx.compose.ui.graphics.vector.ImageVector
                val tint: Color
                when (item.state) {
                    is ImportState.Pending -> { icon = Icons.Filled.Schedule; tint = MaterialTheme.colorScheme.onSurfaceVariant }
                    is ImportState.Processing -> { icon = Icons.Filled.Schedule; tint = MaterialTheme.colorScheme.primary }
                    is ImportState.Done -> { icon = Icons.Filled.CheckCircle; tint = MaterialTheme.colorScheme.primary }
                    is ImportState.Confirmed -> { icon = Icons.Filled.CheckCircle; tint = MaterialTheme.colorScheme.primary }
                    is ImportState.Failed -> { icon = Icons.Filled.Error; tint = MaterialTheme.colorScheme.error }
                    is ImportState.Duplicate -> { icon = Icons.Filled.ContentCopy; tint = MaterialTheme.colorScheme.onSurfaceVariant }
                }
                Icon(icon, contentDescription = null, tint = tint)
                Column(Modifier.weight(1f)) {
                    Text(item.displayName, style = MaterialTheme.typography.bodyMedium)
                    if (doneState == null && confirmedState == null) {
                        Text(
                            text = when (val s = item.state) {
                                is ImportState.Pending -> "排队中"
                                is ImportState.Processing -> "提取中…${elapsedSeconds(item)}s"
                                is ImportState.Failed -> "失败（${item.durationMs ?: 0}ms）：${s.reason}"
                                is ImportState.Duplicate -> "这张已导入过"
                                else -> ""
                            },
                            style = MaterialTheme.typography.bodySmall,
                        )
                    } else if (confirmedState != null) {
                        Text(
                            "已全部入账，可在账目列表点开编辑（提取 ${((item.durationMs ?: 0) / 100f).toInt() / 10f}s）",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    } else if (doneState != null) {
                        val left = doneState.drafts.size - doneState.confirmed.size
                        Text(
                            (if (left == doneState.drafts.size) "识别到 ${left} 单，逐单确认入账" else "还剩 $left 单未入账") +
                                "（提取 ${((item.durationMs ?: 0) / 100f).toInt() / 10f}s）",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        // 票 43：云端失败回退端侧时明确告知，避免用户疑惑商家/内容为何为空
                        doneState.note?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                    }
                    // 票 45：云端 token 用量（端侧/回退为空，不占位）
                    item.usage?.takeIf { !it.isEmpty }?.let {
                        Text(
                            "云端用量：${it.display()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (item.state !is ImportState.Processing && item.state !is ImportState.Confirmed) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Outlined.Delete,
                            contentDescription = "从队列移除",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // Done：逐单行——每单自己的入账按钮；Confirmed：全部带已入账标记
            val drafts = doneState?.drafts ?: confirmedState?.drafts.orEmpty()
            val confirmedSet = doneState?.confirmed ?: drafts.indices.toSet()
            if (doneState != null || confirmedState != null) {
                drafts.forEachIndexed { i, d ->
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AmountText(d.amountPaid, style = MaterialTheme.typography.titleLarge)
                        Text(
                            listOf(d.content.ifBlank { d.merchant.ifBlank { d.category } }, d.datePaid.take(10).ifBlank { item.fallbackDate ?: "无日期（入账时填今天）" }).joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (d.needsReview && i !in confirmedSet) Text("请重点核对金额与付款时间", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        if (i in confirmedSet) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Outlined.Check, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                StatusLabel("已入账")
                            }
                        } else {
                            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { onReviewDraft(item, i) }) {
                                    Icon(Icons.Outlined.Edit, null, Modifier.size(16.dp))
                                    Text("核对 / 编辑", Modifier.padding(start = 8.dp))
                                }
                                Button(onClick = { onConfirmDraft(item, i) }) {
                                    Icon(Icons.Outlined.Check, null, Modifier.size(16.dp))
                                    Text("入账", Modifier.padding(start = 8.dp))
                                }
                            }
                        }
                    }
                }
                if (doneState != null && doneState.drafts.size - doneState.confirmed.size > 1) {
                    OutlinedButton(
                        onClick = { onConfirmAll(item) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Outlined.DoneAll, null, Modifier.size(18.dp))
                        Text("全部入账", Modifier.padding(start = 8.dp))
                    }
                }
            }
        }
    }
}

/** 提取中的实时计时（秒）：500ms 步进刷新，终态不调用。 */
@Composable
private fun elapsedSeconds(item: ImportItem): Int {
    val startedAt = item.startedAtMs
    var elapsed by remember(item.hash) {
        mutableStateOf(((System.currentTimeMillis() - (startedAt ?: System.currentTimeMillis())) / 1000).toInt())
    }
    LaunchedEffect(item.hash) {
        while (true) {
            delay(500)
            elapsed = ((System.currentTimeMillis() - (startedAt ?: return@LaunchedEffect)) / 1000).toInt()
        }
    }
    return elapsed
}

/** 全屏原图预览：双指缩放（1-5x）+ 拖动，右上角关闭，点黑底也可关闭。 */
@Composable
private fun FullscreenPhotoPreview(item: ImportItem, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            var scale by remember(item) { mutableStateOf(1f) }
            var offsetX by remember(item) { mutableStateOf(0f) }
            var offsetY by remember(item) { mutableStateOf(0f) }

            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(item.bytes).build(),
                contentDescription = "原图预览",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale, scaleY = scale,
                        translationX = offsetX, translationY = offsetY,
                    )
                    .pointerInput(item) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 5f)
                            if (scale > 1f) {
                                offsetX += pan.x
                                offsetY += pan.y
                            } else {
                                offsetX = 0f
                                offsetY = 0f
                            }
                        }
                    },
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
            ) {
                Icon(Icons.Filled.Close, contentDescription = "关闭", tint = Color.White)
            }
        }
    }
}
