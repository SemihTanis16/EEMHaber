package com.eemhaber.app

import com.eemhaber.app.data.model.EemCategory
import com.eemhaber.app.data.model.RssSources
import com.eemhaber.app.data.remote.RssParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RssParserTest {
    @Test
    fun parsesSemiconductorAndTurkishRssItemsWithCompanyTags() {
        val xml = """
            <?xml version="1.0" encoding="utf-8"?>
            <rss version="2.0" xmlns:media="http://search.yahoo.com/mrss/">
              <channel>
                <title>Semi</title>
                <item>
                  <title>TSMC Accelerates CoWoS Packaging for AI Chips</title>
                  <link>https://semiengineering.com/tsmc-cowos-ai/</link>
                  <media:content url="https://semiengineering.com/img/cowos.jpg" medium="image" />
                  <description>Foundry wafer demand drives HBM4 integration.</description>
                  <pubDate>Wed, 30 Dec 2026 11:03:30 +0000</pubDate>
                </item>
                <item>
                  <title><![CDATA[Enerji Doktoru ile ISO 50001]]></title>
                  <link>https://www.elektrikport.com/iso-50001</link>
                  <description><![CDATA[<p>Güç kalitesi ve enerji yönetimi.</p>]]></description>
                  <pubDate>Wed, 30 Dec 2026 16:19:03 Z</pubDate>
                </item>
              </channel>
            </rss>
        """.trimIndent()

        val source = RssSources.newsSources.first { it.id == "semiengineering" }
        val articles = RssParser.parseNews(xml, source, fetchedAt = 1_700_000_000_000L)
        assertEquals(2, articles.size)
        assertEquals("TSMC", articles[0].companyTag)
        assertEquals(EemCategory.SEMICONDUCTOR.name, articles[0].category)
        assertEquals("https://semiengineering.com/img/cowos.jpg", articles[0].imageUrl)
        assertEquals(EemCategory.POWER_ENERGY.name, articles[1].category)
        assertTrue(articles[1].publishedAt > 1_700_000_000_000L)
    }

    @Test
    fun parsesAtomFeedAndDeterministicIds() {
        val atom = """
            <?xml version="1.0" encoding="utf-8"?>
            <feed xmlns="http://www.w3.org/2005/Atom">
              <entry>
                <title>Arm Releases Next-Gen Cortex Core</title>
                <link rel="alternate" href="https://newsroom.arm.com/cortex-next" />
                <updated>2026-12-30T10:15:30Z</updated>
                <summary>New Arm architecture targets automotive EVs.</summary>
              </entry>
            </feed>
        """.trimIndent()

        val armSource = RssSources.newsSources.first { it.id == "arm_newsroom" }
        val articles = RssParser.parseNews(atom, armSource)
        assertEquals(1, articles.size)
        assertEquals("Arm", articles[0].companyTag)
        assertEquals(24, RssParser.deterministicId("test").length)
        assertEquals(RssParser.deterministicId("k"), RssParser.deterministicId("k"))
    }
}
