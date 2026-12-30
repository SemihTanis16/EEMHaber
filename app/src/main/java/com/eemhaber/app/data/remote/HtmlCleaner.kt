package com.eemhaber.app.data.remote

object HtmlCleaner {
    private val scriptStyleRegex = Regex(
        pattern = "<(script|style)[^>]*>.*?</\\1>",
        options = setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val commentRegex = Regex("<!--.*?-->", setOf(RegexOption.DOT_MATCHES_ALL))
    private val breakTagRegex = Regex(
        pattern = "<\\s*(br|/p|/div|/li|/h[1-6]|tr)[^>]*>",
        option = RegexOption.IGNORE_CASE
    )
    private val listItemRegex = Regex("<\\s*li[^>]*>", RegexOption.IGNORE_CASE)
    private val anyTagRegex = Regex("<[^>]+>")
    private val numericEntityRegex = Regex("&#(x?[0-9a-fA-F]+);")
    private val imgSrcRegex = Regex(
        pattern = "<img[^>]+src\\s*=\\s*[\"']([^\"']+)[\"'][^>]*>",
        option = RegexOption.IGNORE_CASE
    )
    private val multiSpaceRegex = Regex("[ \\t\\x0B\\f\\r]+")
    private val multiNewlineRegex = Regex("\\n{3,}")

    private val namedEntities: Map<String, String> = mapOf(
        "amp" to "&",
        "lt" to "<",
        "gt" to ">",
        "quot" to "\"",
        "apos" to "'",
        "nbsp" to " ",
        "ndash" to "–",
        "mdash" to "—",
        "lsquo" to "‘",
        "rsquo" to "’",
        "ldquo" to "“",
        "rdquo" to "”",
        "hellip" to "…",
        "bull" to "•",
        "copy" to "©",
        "reg" to "®",
        "trade" to "™",
        "deg" to "°",
        "plusmn" to "±",
        "times" to "×",
        "divide" to "÷",
        "micro" to "µ",
        "Omega" to "Ω",
        "omega" to "ω",
        "ccedil" to "ç",
        "Ccedil" to "Ç",
        "uuml" to "ü",
        "Uuml" to "Ü",
        "ouml" to "ö",
        "Ouml" to "Ö",
        "scedil" to "ş",
        "Scedil" to "Ş",
        "gbreve" to "ğ",
        "Gbreve" to "Ğ",
        "imath" to "ı",
        "Idot" to "İ",
        "aacute" to "á",
        "eacute" to "é",
        "iacute" to "í",
        "oacute" to "ó",
        "uacute" to "ú",
        "euro" to "€"
    )

    fun stripHtml(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val firstPass = if (raw.contains("&lt;") && raw.contains("&gt;")) {
            decodeEntities(raw)
        } else {
            raw
        }

        var text = scriptStyleRegex.replace(firstPass, " ")
        text = commentRegex.replace(text, " ")
        text = breakTagRegex.replace(text, "\n")
        text = listItemRegex.replace(text, "\n• ")
        text = anyTagRegex.replace(text, " ")
        text = decodeEntities(text)

        return text
            .lines()
            .map { line -> multiSpaceRegex.replace(line, " ").trim() }
            .joinToString("\n")
            .let { multiNewlineRegex.replace(it, "\n\n") }
            .trim()
    }

    fun decodeEntities(input: String): String {
        if (!input.contains('&')) return input
        var result = input
        namedEntities.forEach { (entity, value) ->
            result = result.replace("&$entity;", value)
        }
        result = numericEntityRegex.replace(result) { match ->
            val token = match.groupValues[1]
            val codePoint = if (token.startsWith("x", ignoreCase = true)) {
                token.substring(1).toIntOrNull(16)
            } else {
                token.toIntOrNull(10)
            }
            if (codePoint != null && codePoint in 1..0x10FFFF) {
                String(Character.toChars(codePoint))
            } else {
                match.value
            }
        }
        return result
    }

    fun extractFirstImageUrl(html: String?): String? {
        if (html.isNullOrBlank()) return null
        val decoded = if (html.contains("&lt;") && html.contains("img")) {
            decodeEntities(html)
        } else {
            html
        }
        for (match in imgSrcRegex.findAll(decoded)) {
            val tag = match.value.lowercase()
            if (tag.contains("width=\"1\"") || tag.contains("height=\"1\"") ||
                tag.contains("width='1'") || tag.contains("height='1'") ||
                tag.contains("pixel") || tag.contains("tracker")
            ) {
                continue
            }
            val url = decodeEntities(match.groupValues[1].trim())
            if (url.startsWith("http://") || url.startsWith("https://")) {
                return url
            }
        }
        return null
    }
}
