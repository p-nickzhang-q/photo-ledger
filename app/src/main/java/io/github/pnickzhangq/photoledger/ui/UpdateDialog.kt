// 票 47：新版本下载入口——国内加速优先（普通用户免翻墙），GitHub 原站兜底。
package io.github.pnickzhangq.photoledger.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.pnickzhangq.photoledger.update.UpdateChecker

@Composable
fun UpdateAvailableDialog(
    latest: String,
    apkUrl: String?,
    apkSizeBytes: Long,
    githubUrl: String,
    onOpenUrl: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("发现新版本 v$latest") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                val size = formatApkSize(apkSizeBytes)
                Text(
                    buildString {
                        if (size != null) append("安装包 $size。")
                        append(
                            if (apkUrl != null) {
                                "国内加速由第三方公益节点转发公开安装包，安装时系统会校验签名，可防篡改。"
                            } else {
                                "未找到 APK 资产，请前往 GitHub Release 页下载。"
                            },
                        )
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (apkUrl != null) {
                    TextButton(
                        onClick = { onOpenUrl(UpdateChecker.accelerate(apkUrl)) },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("国内加速下载（推荐）") }
                    TextButton(
                        onClick = { onOpenUrl(UpdateChecker.accelerate(apkUrl, UpdateChecker.MIRROR_PREFIX_BACKUP)) },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("国内加速 · 备用线路") }
                }
                TextButton(
                    onClick = { onOpenUrl(githubUrl) },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("GitHub 原站下载") }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        },
    )
}

private fun formatApkSize(bytes: Long): String? {
    if (bytes <= 0) return null
    val tenths = bytes * 10 / (1024 * 1024)
    return "${tenths / 10}.${tenths % 10} MB"
}
