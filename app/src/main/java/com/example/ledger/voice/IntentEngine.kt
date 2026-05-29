package com.example.ledger.voice

import java.math.BigDecimal

object IntentEngine {

    private val chineseDigits = mapOf(
        "零" to 0, "一" to 1, "二" to 2, "两" to 2, "三" to 3, "四" to 4,
        "五" to 5, "六" to 6, "七" to 7, "八" to 8, "九" to 9, "十" to 10
    )

    private val categoryKeywords = mapOf(
        "饭|餐|外卖|餐厅|面|粉|火锅|烧烤|奶茶|咖啡|吃|早饭|午饭|晚饭|早餐|午餐|晚餐|食品|菜" to "餐饮",
        "打车|滴滴|地铁|公交|高铁|机票|加油|车费|出行|交通|开车|停车|过路费" to "交通",
        "超市|淘宝|京东|拼多多|买|购|商城|购物|衣服|鞋|裤子|电器|日用品" to "购物",
        "电影|KTV|游戏|旅游|景点|唱|娱乐|玩|门票|酒店|民宿" to "娱乐",
        "房租|水电|物业|网费|交费|住房|煤气|暖气" to "住房",
        "工资|奖金|兼职|报销|理财|分红|红包|收入|赚|发钱" to "收入"
    )

    fun parse(text: String): IntentResult {
        val clean = text.trim()
        if (clean.isEmpty()) return IntentResult.Unknown

        // 优先级: 预算 > 查账 > 记账

        // 1. 预算意图
        parseBudget(clean)?.let { return it }

        // 2. 查账意图
        parseQuery(clean)?.let { return it }

        // 3. 记账意图
        parseAddTransaction(clean)?.let { return it }

        return IntentResult.Unknown
    }

    private fun parseBudget(text: String): IntentResult? {
        val budgetPattern = Regex("""(?:设置|修改|定|调整)\s*(\S{1,4})\s*预算\s*(\d+\.?\d*)\s*[块元]?""")
        val match = budgetPattern.find(text) ?: run {
            val alt = Regex("""(\S{1,4})\s*预算\s*(?:设为|改成|设置|定为)\s*(\d+\.?\d*)\s*[块元]?""").find(text)
            alt
        } ?: return null
        val cat = match.groupValues[1]
        val amount = match.groupValues[2].toBigDecimalOrNull() ?: return null
        val mappedCategory = mapCategory(cat) ?: cat
        return IntentResult.SetBudget(mappedCategory, amount)
    }

    private fun parseQuery(text: String): IntentResult? {
        val queryKeywords = Regex("""(?:花了多少|用了多少|支出多少|消费多少|汇[总總]|统[计計]|还剩|查|看看|[多几]少[钱費]?)""")
        if (!queryKeywords.containsMatchIn(text)) return null

        val timeRange = when {
            Regex("""今[天日]""").containsMatchIn(text) -> QueryTimeRange.TODAY
            Regex("""[这這]周|本周""").containsMatchIn(text) -> QueryTimeRange.THIS_WEEK
            else -> QueryTimeRange.THIS_MONTH
        }

        val category = categoryKeywords.entries.firstOrNull { (pattern, _) ->
            Regex(pattern).containsMatchIn(text)
        }?.value

        return IntentResult.Query(timeRange, category)
    }

    private fun parseAddTransaction(text: String): IntentResult? {
        val recordKeywords = Regex("""(?:花了|买[了]?|花掉|用了|付了|消费|记[一]?[笔筆]?)""")
        val hasAmount = extractAmount(text) != null

        if (!recordKeywords.containsMatchIn(text) && !hasAmount) return null

        val amount = extractAmount(text)
        val category = categoryKeywords.entries.firstOrNull { (pattern, _) ->
            Regex(pattern).containsMatchIn(text)
        }?.value
        val desc = text.let { t ->
            var d = t
            Regex("""[\d.]+\s*[块元]?""").find(d)?.let { d = d.replace(it.value, "") }
            Regex("""[一二两三四五六七八九十百千万亿]+[块元]?""").find(d)?.let { d = d.replace(it.value, "") }
            d.replace(Regex("""花了|买了|花掉|用了|付了|消费|记一笔|记"""), "").trim().ifBlank { null }
        }

        if (amount == null && category == null && desc == null) return null
        return IntentResult.AddTransaction(amount, category, desc)
    }

    private fun extractAmount(text: String): BigDecimal? {
        val arabic = Regex("""(\d+\.?\d*)\s*[块元]""").find(text)
        if (arabic != null) {
            return arabic.groupValues[1].toBigDecimalOrNull()
        }
        return parseChineseAmount(text)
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
                ch == '千' -> { result += if (current == 0) 1000.0 else current * 1000.0; current = 0 }
                ch == '万' -> { result = (result + current) * 10000.0; current = 0 }
                ch.toString() in chineseDigits -> current = chineseDigits[ch.toString()]!!
            }
        }
        result += current
        return if (result > 0) BigDecimal.valueOf(result) else null
    }

    private fun mapCategory(keyword: String): String? {
        return categoryKeywords.entries.firstOrNull { (pattern, _) ->
            Regex(pattern).containsMatchIn(keyword)
        }?.value
    }
}
