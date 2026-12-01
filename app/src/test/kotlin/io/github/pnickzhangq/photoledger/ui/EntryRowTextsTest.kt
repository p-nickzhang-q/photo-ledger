// 方案 A：列表 / 汇总下钻行文案（标题内容优先，回退商家→类别）。
package io.github.pnickzhangq.photoledger.ui

import io.github.pnickzhangq.photoledger.data.Entry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EntryRowTextsTest {

    private fun entry(
        merchant: String = "",
        content: String = "",
        category: String = "",
        date: String = "2026-11-29 12:00:00",
    ) = Entry(
        merchant = merchant,
        amountPaid = 0.0,
        datePaid = date,
        dateSource = "PAYMENT_TIME",
        orderStatus = "",
        category = category,
        content = content,
        photoPath = null,
        thumbPath = null,
    )

    @Test
    fun `内容作标题 商家作中行`() {
        val t = entryRowTexts(entry(merchant = "嘻嫂猪脚饭", content = "双拼饭+柠檬茶×1", category = "餐饮"))
        assertEquals("双拼饭+柠檬茶×1", t.title)
        assertEquals("嘻嫂猪脚饭", t.merchant)
        assertEquals("2026-11-29 · 餐饮", t.meta)
    }

    @Test
    fun `内容为空时商家作标题且不重复中行`() {
        val t = entryRowTexts(entry(merchant = "东吴面馆", category = "餐饮"))
        assertEquals("东吴面馆", t.title)
        assertNull(t.merchant)
        assertEquals("2026-11-29 · 餐饮", t.meta)
    }

    @Test
    fun `商家为空时类别作标题且末行不重复类别`() {
        val t = entryRowTexts(entry(category = "交通"))
        assertEquals("交通", t.title)
        assertEquals("2026-11-29", t.meta)
    }

    @Test
    fun `全空时显示未命名`() {
        val t = entryRowTexts(entry())
        assertEquals("（未命名）", t.title)
        assertEquals("2026-11-29", t.meta)
    }

    @Test
    fun `日期为空显示无日期`() {
        val t = entryRowTexts(entry(merchant = "送水", date = ""))
        assertEquals("送水", t.title)
        assertEquals("无日期", t.meta)
    }

    @Test
    fun `内容与商家相同时不重复中行`() {
        val t = entryRowTexts(entry(merchant = "麦当劳", content = "麦当劳", category = "餐饮"))
        assertEquals("麦当劳", t.title)
        assertNull(t.merchant)
    }

    @Test
    fun `内容包含商家名时不重复中行`() {
        val t = entryRowTexts(
            entry(merchant = "苏州市吴中区光福加油站有限公司", content = "苏州市吴中区光福加油站有限公司-消费", category = "交通"),
        )
        assertEquals("苏州市吴中区光福加油站有限公司-消费", t.title)
        assertNull(t.merchant)
    }

    @Test
    fun `内容只是商家一部分时仍显示商家行`() {
        val t = entryRowTexts(
            entry(merchant = "全家便利店(太湖科技园店)", content = "全家 双椒肉丝盖浇饭 盒饭便当", category = "餐饮"),
        )
        assertEquals("全家 双椒肉丝盖浇饭 盒饭便当", t.title)
        assertEquals("全家便利店(太湖科技园店)", t.merchant)
    }
}
