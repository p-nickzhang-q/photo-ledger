package io.github.pnickzhangq.photoledger.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun BackupScreen(
    entryCount: Int,
    categoryCount: Int,
    message: String?,
    showRestoreConfirm: Boolean,
    onDismissRestoreConfirm: () -> Unit,
    onConfirmRestore: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onExportCsv: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        PageHeading("把记录，妥善留存。", "认真记录的日常，值得安心保存。")
        Text("当前 $entryCount 条账目 / $categoryCount 个类别", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LedgerPanel(Modifier.fillMaxWidth()) {
            Icon(Icons.Outlined.Shield, null, tint = MaterialTheme.colorScheme.primary)
            Text("完整备份", style = MaterialTheme.typography.titleMedium)
            Text(
                "ZIP 包含全部账目、类别与照片，可随时导入恢复。也兼容旧版 JSON 备份（不含照片）。恢复会替换当前全部数据。",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = onExportBackup, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.Download, null)
                Text("导出备份到文件", Modifier.padding(start = 8.dp))
            }
            OutlinedButton(onClick = onImportBackup, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.Restore, null)
                Text("从备份恢复（ZIP / JSON）", Modifier.padding(start = 8.dp))
            }
        }
        LedgerPanel(Modifier.fillMaxWidth()) {
            Icon(Icons.Outlined.Download, null, tint = MaterialTheme.colorScheme.primary)
            Text("导出 CSV", style = MaterialTheme.typography.titleMedium)
            Text(
                "UTF-8（带 BOM），Excel 打开中文不乱码，包含账目与云端 Token 用量，供阅读与分析。只出不进，不能用于恢复。",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(onClick = onExportCsv, modifier = Modifier.fillMaxWidth()) { Text("导出 CSV（Excel 用）") }
        }
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium) }
    }
    if (showRestoreConfirm) AlertDialog(
        onDismissRequest = onDismissRestoreConfirm,
        title = { Text("确认恢复备份？") },
        text = { Text("导入备份将清空当前全部账目与类别，并替换为备份文件的内容。\n\n此操作不可撤销，建议先导出备份留存现状。") },
        confirmButton = { TextButton(onClick = onConfirmRestore) { Text("替换并恢复", color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton(onClick = onDismissRestoreConfirm) { Text("取消") } },
    )
}
