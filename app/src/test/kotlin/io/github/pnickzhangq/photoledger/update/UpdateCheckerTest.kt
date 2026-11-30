// 票 31：版本比较纯逻辑单测（网络调用不测，真机走查）。
package io.github.pnickzhangq.photoledger.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckerTest {

    @Test
    fun `同版本不算新`() {
        assertFalse(UpdateChecker.isNewer("0.4.9", "0.4.9"))
    }

    @Test
    fun `补丁位升级`() {
        assertTrue(UpdateChecker.isNewer("0.4.10", "0.4.9"))
        assertFalse(UpdateChecker.isNewer("0.4.9", "0.4.10"))
    }

    @Test
    fun `次版本与主版本升级`() {
        assertTrue(UpdateChecker.isNewer("0.5.0", "0.4.9"))
        assertTrue(UpdateChecker.isNewer("1.0.0", "0.9.9"))
    }

    @Test
    fun `数字逐位比较非字符串比较`() {
        // 字符串比较会误判 "0.10.0" < "0.4.9"
        assertTrue(UpdateChecker.isNewer("0.10.0", "0.4.9"))
    }

    @Test
    fun `缺位补零`() {
        assertTrue(UpdateChecker.isNewer("0.5", "0.4.9"))
        assertFalse(UpdateChecker.isNewer("0.4", "0.4.9"))
    }

    @Test
    fun `tag 尾缀容错`() {
        assertEquals(true, UpdateChecker.isNewer("0.5.0-beta.1", "0.4.9"))
    }

    // ---- 票 47：国内下载入口 ----

    @Test
    fun `选择 apk 资产忽略其他文件`() {
        val assets = listOf(
            GhAsset("checksums.txt", "https://github.com/x/checksums.txt", 10),
            GhAsset("photo-ledger-v0.5.5.apk", "https://github.com/x/photo-ledger-v0.5.5.apk", 97_767_374),
            GhAsset("photo-ledger.apk.sha256", "https://github.com/x/apk.sha256", 1),
        )
        assertEquals(
            "https://github.com/x/photo-ledger-v0.5.5.apk",
            UpdateChecker.pickApkAsset(assets)?.downloadUrl,
        )
        assertEquals(97_767_374L, UpdateChecker.pickApkAsset(assets)?.size)
    }

    @Test
    fun `无 apk 资产返回 null`() {
        assertEquals(null, UpdateChecker.pickApkAsset(emptyList()))
        assertEquals(null, UpdateChecker.pickApkAsset(listOf(GhAsset("notes.md", "u", 0))))
    }

    @Test
    fun `apk 后缀大小写不敏感`() {
        assertEquals(
            "https://github.com/x/Photo-Ledger.APK",
            UpdateChecker.pickApkAsset(listOf(GhAsset("Photo-Ledger.APK", "https://github.com/x/Photo-Ledger.APK")))?.downloadUrl,
        )
    }

    @Test
    fun `国内加速链接拼接`() {
        val asset = "https://github.com/p-nickzhang-q/photo-ledger/releases/download/v0.5.5/photo-ledger-v0.5.5.apk"
        assertEquals("https://gh-proxy.com/$asset", UpdateChecker.accelerate(asset))
        assertEquals(
            "https://ghfast.top/$asset",
            UpdateChecker.accelerate(asset, UpdateChecker.MIRROR_PREFIX_BACKUP),
        )
    }
}
