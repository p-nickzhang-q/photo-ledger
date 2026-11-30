// 票 31 / 票 47：应用内版本更新检查。主目标 = GitHub releases API（只读、
// 不带用户数据，隐私口径见工单/ADR-0003 注记）；直连失败时经国内公益节点
// gh-proxy.com 转发同一请求兜底。下载走浏览器（GitHub 原站 + 国内加速节点
// 仅转发公开安装包，不做应用内安装，避开 REQUEST_INSTALL_PACKAGES 复杂度）。
package io.github.pnickzhangq.photoledger.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

@Serializable
internal data class GhAsset(
    val name: String,
    @SerialName("browser_download_url") val downloadUrl: String,
    val size: Long = 0,
)

@Serializable
private data class GhRelease(
    @SerialName("tag_name") val tagName: String,
    @SerialName("html_url") val htmlUrl: String,
    val assets: List<GhAsset> = emptyList(),
)

object UpdateChecker {

    /** Release 页（更新跳转用）。 */
    const val RELEASES_URL = "https://github.com/p-nickzhang-q/photo-ledger/releases/latest"

    /** 国内公益加速节点（免费、无需账号）；主线路同时可代理 GitHub API。 */
    const val MIRROR_PREFIX = "https://gh-proxy.com/"

    /** 备用加速节点（仅转发下载，不能代理 API）。 */
    const val MIRROR_PREFIX_BACKUP = "https://ghfast.top/"

    private const val API_URL =
        "https://api.github.com/repos/p-nickzhang-q/photo-ledger/releases/latest"

    private val json = Json { ignoreUnknownKeys = true }

    /** 检查结果态。Failed 不区分原因（网络/接口），UI 一律静默或 Toast。 */
    sealed class State {
        data object Idle : State()
        data object Checking : State()
        data class UpToDate(val current: String) : State()
        data class Available(
            val latest: String,
            /** GitHub Release 页。 */
            val url: String,
            /** 最新 APK 资产直链（GitHub 原始地址）；无资产时为 null。 */
            val apkUrl: String? = null,
            val apkSizeBytes: Long = 0,
        ) : State()
        data class Failed(val reason: String) : State()
    }

    /**
     * 查询最新 Release 并与当前 versionName 比较。
     * currentVersion 形如 "0.4.9"（来自 packageManager，无需 BuildConfig）。
     */
    suspend fun check(currentVersion: String): State = withContext(Dispatchers.IO) {
        val body = fetch(API_URL) ?: fetch(MIRROR_PREFIX + API_URL)
            ?: return@withContext State.Failed("网络不可用")
        try {
            val release = json.decodeFromString<GhRelease>(body)
            val latest = release.tagName.removePrefix("v").removePrefix("V")
            if (!isNewer(latest, currentVersion)) return@withContext State.UpToDate(currentVersion)
            val apk = pickApkAsset(release.assets)
            State.Available(
                latest = latest,
                url = release.htmlUrl.ifBlank { RELEASES_URL },
                apkUrl = apk?.downloadUrl,
                apkSizeBytes = apk?.size ?: 0,
            )
        } catch (t: Throwable) {
            State.Failed(t.message ?: t.javaClass.simpleName)
        }
    }

    /** 请求地址，200 时返回响应体；网络失败/非 200 一律 null。 */
    private fun fetch(url: String): String? = try {
        val conn = URL(url).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 8_000
            conn.readTimeout = 10_000
            conn.setRequestProperty("User-Agent", "photo-ledger-app")
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            if (conn.responseCode == 200) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } finally {
            conn.disconnect()
        }
    } catch (t: Throwable) {
        null
    }

    /** 取第一个 .apk 资产（名序首个）；无 APK 资产返回 null。 */
    internal fun pickApkAsset(assets: List<GhAsset>): GhAsset? =
        assets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }

    /** 拼国内加速直链：节点前缀 + 原始 GitHub 地址。 */
    fun accelerate(url: String, prefix: String = MIRROR_PREFIX): String = prefix + url

    /**
     * 数字段逐位比较（0.10.0 > 0.4.9，非字符串比较）；缺位补 0；
     * 非数字段当 0（容错 tag 尾缀）。latest > current 才算有更新。
     */
    fun isNewer(latest: String, current: String): Boolean {
        fun parse(v: String) = v.split('.').map { part ->
            part.takeWhile { it.isDigit() }.toIntOrNull() ?: 0
        }
        val a = parse(latest)
        val b = parse(current)
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }
}
