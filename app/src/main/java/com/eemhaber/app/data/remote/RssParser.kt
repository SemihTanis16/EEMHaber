package com.eemhaber.app.data.remote

import com.eemhaber.app.data.model.NewsArticle
import com.eemhaber.app.data.model.RssSource
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

data class RawFeedItem(
    val title: String,
    val link: String,
    val description: String,
    val content: String,
    val imageUrl: String?,
    val publishedAt: Long,
    val categories: List<String>,
    val author: String?
)

object RssParser {
    private val rfc822Patterns = listOf(
        "EEE, dd MMM yyyy HH:mm:ss Z",
        "EEE, dd MMM yyyy HH:mm:ss zzz",
        "EEE, dd MMM yyyy HH:mm:ss",
        "dd MMM yyyy HH:mm:ss Z",
        "dd MMM yyyy HH:mm:ss zzz",
        "EEE, d MMM yyyy HH:mm:ss Z",
        "EEE, d MMM yyyy HH:mm:ss zzz"
    )

    private val isoPatterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ssZ",
        "yyyy-MM-dd HH:mm:ss",
        "yyyy-MM-dd"
    )

    fun parseRaw(xml: String, fallbackNow: Long = System.currentTimeMillis()): List<RawFeedItem> {
        val cleanedXml = sanitizeXml(xml)
        if (cleanedXml.isBlank()) return emptyList()

        val factory = XmlPullParserFactory.newInstance()
        factory.isNamespaceAware = false
        val parser = factory.newPullParser()
        parser.setInput(StringReader(cleanedXml))

        val items = mutableListOf<RawFeedItem>()
        var insideItem = false
        var currentTag = ""

        var title = ""
        var link = ""
        var guid = ""
        var description = ""
        var contentEncoded = ""
        var pubDateRaw = ""
        var imageUrl: String? = null
        var author: String? = null
        val categories = mutableListOf<String>()

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val name = parser.name.lowercase(Locale.ROOT)
                    currentTag = name
                    if (name == "item" || name == "entry") {
                        insideItem = true
                        title = ""
                        link = ""
                        guid = ""
                        description = ""
                        contentEncoded = ""
                        pubDateRaw = ""
                        imageUrl = null
                        author = null
                        categories.clear()
                    } else if (insideItem) {
                        when (name) {
                            "link" -> {
                                val rel = parser.getAttributeValue(null, "rel")?.lowercase(Locale.ROOT)
                                val href = parser.getAttributeValue(null, "href")
                                if (!href.isNullOrBlank() && (rel == null || rel == "alternate" || link.isBlank())) {
                                    link = href.trim()
                                }
                            }
                            "media:content", "media:thumbnail" -> {
                                if (imageUrl == null) {
                                    val candidate = parser.getAttributeValue(null, "url")?.trim()
                                    val medium = parser.getAttributeValue(null, "medium")?.lowercase(Locale.ROOT)
                                    val type = parser.getAttributeValue(null, "type")?.lowercase(Locale.ROOT)
                                    if (!candidate.isNullOrBlank() &&
                                        (medium == null || medium == "image" || type?.startsWith("image") == true)
                                    ) {
                                        imageUrl = candidate
                                    }
                                }
                            }
                            "enclosure" -> {
                                if (imageUrl == null) {
                                    val url = parser.getAttributeValue(null, "url")?.trim()
                                    val type = parser.getAttributeValue(null, "type")?.lowercase(Locale.ROOT)
                                    if (!url.isNullOrBlank() && (type == null || type.startsWith("image"))) {
                                        imageUrl = url
                                    }
                                }
                            }
                            "category" -> {
                                val term = parser.getAttributeValue(null, "term")?.trim()
                                if (!term.isNullOrBlank()) {
                                    categories.add(term)
                                }
                            }
                        }
                    }
                }

                XmlPullParser.TEXT, XmlPullParser.CDSECT -> {
                    if (insideItem) {
                        val text = parser.text ?: ""
                        when (currentTag) {
                            "title" -> title += text
                            "link" -> if (text.isNotBlank() && link.isBlank()) link += text
                            "guid", "id" -> guid += text
                            "description", "summary" -> description += text
                            "content:encoded", "content" -> contentEncoded += text
                            "pubdate", "published", "updated", "dc:date" -> pubDateRaw += text
                            "dc:creator", "author", "name" -> if (author.isNullOrBlank() && text.isNotBlank()) {
                                author = text.trim()
                            }
                            "category" -> if (text.isNotBlank()) categories.add(text.trim())
                        }
                    }
                }

                XmlPullParser.END_TAG -> {
                    val name = parser.name.lowercase(Locale.ROOT)
                    if (name == "item" || name == "entry") {
                        insideItem = false
                        val cleanTitle = HtmlCleaner.stripHtml(title).replace("\n", " ").trim()
                        val resolvedLink = link.trim().ifBlank { guid.trim() }
                        if (cleanTitle.isNotBlank() && resolvedLink.isNotBlank()) {
                            val rawBodyForImage = "$contentEncoded\n$description"
                            val resolvedImage = imageUrl?.takeIf {
                                it.startsWith("http://") || it.startsWith("https://")
                            } ?: HtmlCleaner.extractFirstImageUrl(rawBodyForImage)

                            val cleanDescription = HtmlCleaner.stripHtml(description)
                            val cleanContent = HtmlCleaner.stripHtml(contentEncoded.ifBlank { description })
                            val finalSummary = when {
                                cleanDescription.length >= 40 -> cleanDescription.take(280)
                                cleanContent.isNotBlank() -> cleanContent.take(280)
                                else -> cleanTitle
                            }
                            val parsedDate = parseDate(pubDateRaw.trim(), fallbackNow)

                            items.add(
                                RawFeedItem(
                                    title = cleanTitle,
                                    link = resolvedLink,
                                    description = finalSummary,
                                    content = cleanContent.ifBlank { finalSummary },
                                    imageUrl = resolvedImage,
                                    publishedAt = parsedDate,
                                    categories = categories.distinct(),
                                    author = author?.trim()?.takeIf { it.isNotBlank() }
                                )
                            )
                        }
                    }
                    if (currentTag == name) currentTag = ""
                }
            }
            eventType = parser.next()
        }
        return items
    }

    fun parseNews(
        xml: String,
        source: RssSource,
        fetchedAt: Long = System.currentTimeMillis(),
        maxItems: Int = 20
    ): List<NewsArticle> {
        val rawItems = parseRaw(xml, fallbackNow = fetchedAt)
        val filtered = if (source.requiresKeywordFilter) {
            rawItems.filter { CategoryClassifier.isEeRelevant(it.title, it.description) }
        } else {
            rawItems
        }

        return filtered.take(maxItems).map { raw ->
            val category = CategoryClassifier.classify(
                title = raw.title,
                summary = raw.description,
                tags = raw.categories,
                fallback = source.defaultCategory
            )
            val companyTag = CategoryClassifier.detectSemiconductorCompany(
                title = raw.title,
                summary = raw.description,
                tags = raw.categories,
                defaultCompany = source.defaultCompany
            )
            val id = deterministicId("${source.id}|${raw.link.ifBlank { raw.title }}")
            NewsArticle(
                id = id,
                title = raw.title,
                summary = raw.description,
                content = raw.content,
                link = raw.link,
                imageUrl = raw.imageUrl,
                sourceName = source.name,
                sourceId = source.id,
                language = source.language,
                category = category.name,
                companyTag = companyTag,
                publishedAt = raw.publishedAt,
                fetchedAt = fetchedAt,
                isBookmarked = false,
                isSeed = false
            )
        }
    }

    fun parseDate(raw: String, fallback: Long): Long {
        if (raw.isBlank()) return fallback
        val normalized = raw
            .replace(Regex("\\s+Z$"), " +0000")
            .replace(Regex("\\s+UT$"), " +0000")
            .trim()

        for (pattern in rfc822Patterns) {
            try {
                val fmt = SimpleDateFormat(pattern, Locale.US)
                fmt.timeZone = TimeZone.getTimeZone("UTC")
                val date = fmt.parse(normalized)
                if (date != null) return date.time
            } catch (_: Exception) {
            }
        }
        for (pattern in isoPatterns) {
            try {
                val fmt = SimpleDateFormat(pattern, Locale.US)
                fmt.timeZone = TimeZone.getTimeZone("UTC")
                val date = fmt.parse(raw.trim())
                if (date != null) return date.time
            } catch (_: Exception) {
            }
        }
        return fallback
    }

    fun deterministicId(key: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(key.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(24)
    }

    private fun sanitizeXml(raw: String): String {
        val withoutBom = raw.trimStart('\uFEFF', ' ', '\t', '\r', '\n')
        return withoutBom.filter { ch ->
            ch == '\t' || ch == '\n' || ch == '\r' ||
                (ch.code in 0x20..0xD7FF) || (ch.code in 0xE000..0xFFFD)
        }
    }
}
