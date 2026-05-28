package com.example.ledger.voice

import java.math.BigDecimal

data class VoiceParseResult(
    val amount: BigDecimal?,
    val description: String?,
    val categoryKeyword: String?
)

object VoiceInputParser {

    private val chineseDigits = mapOf(
        "零" to 0, "一" to 1, "二" to 2, "两" to 2, "三" to 3, "四" to 4,
        "五" to 5, "六" to 6, "七" to 7, "八" to 8, "九" to 9, "十" to 10
    )

    private val categoryKeywords = mapOf(
        "饭|餐|外卖|餐厅|面|粉|火锅|烧烤|奶茶|咖啡|吃|早饭|午饭|晚饭|早餐|午餐|晚餐|食品" to "餐饮",
        "打车|滴滴|地铁|公交|高铁|机票|加油|车费|出行" to "交通",
        "超市|淘宝|京东|拼多多|买|购|商城" to "购物",
        "电影|KTV|游戏|旅游|景点|唱" to "娱乐",
        "房租|水电|物业|网费|交费" to "住房"
    )

    fun parse(text: String): VoiceParseResult {
        val arabicAmount = Regex("""([\d]+\.?[\d]*)\s*[元块]""").find(text)
        if (arabicAmount != null) {
            val amount = try { BigDecimal(arabicAmount.groupValues[1]) } catch (_: Exception) { null }
            val keyword = categoryKeywords.entries.firstOrNull { (pattern, _) ->
                Regex(pattern).containsMatchIn(text)
            }?.value
            val desc = text.replace(Regex("""[\d]+\.?[\d]*\s*[元块]"""), "").trim().ifBlank { text }
            return VoiceParseResult(amount = amount, description = desc, categoryKeyword = keyword)
        }

        val chineseAmount = parseChineseAmount(text)
        if (chineseAmount != null) {
            val keyword = categoryKeywords.entries.firstOrNull { (pattern, _) ->
                Regex(pattern).containsMatchIn(text)
            }?.value
            return VoiceParseResult(amount = chineseAmount, description = text, categoryKeyword = keyword)
        }

        return VoiceParseResult(amount = null, description = text, categoryKeyword = null)
    }

    private fun parseChineseAmount(text: String): BigDecimal? {
        val match = Regex("""((?:[一二两三四五六七八九十百千万亿]+)[块元]?)""").find(text) ?: return null
        val numStr = match.groupValues[1].replace("块", "").replace("元", "")

        var result = 0.0
        var current = 0
        for (ch in numStr) {
            when {
                ch == '十' -> { result += if (current == 0) 10.0 else current * 10.0; current = 0 }
                ch == '百' -> { result += if (current == 0) 100.0 else current * 100.0; current = 0 }
                ch.toString() in chineseDigits -> current = chineseDigits[ch.toString()]!!
            }
        }
        result += current

        return if (result > 0) BigDecimal.valueOf(result) else null
    }
}
