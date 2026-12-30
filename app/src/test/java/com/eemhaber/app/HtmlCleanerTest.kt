package com.eemhaber.app

import com.eemhaber.app.data.remote.HtmlCleaner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HtmlCleanerTest {
    @Test
    fun stripsTagsAndDecodesTurkishEntities() {
        val raw = "<p>T&uuml;rkiye&#39;de &ccedil;ok katmanl&#305; PCB tasar&imath;m&imath; &amp; g&uuml;&ccedil; elektroni&#287;i.</p>" +
            "<script>alert('x')</script>" +
            "<div>Yeni nesil &ouml;l&ccedil;&uuml;m.</div>"
        val cleaned = HtmlCleaner.stripHtml(raw)
        assertTrue(cleaned.contains("Türkiye'de çok katmanlı PCB tasarımı & güç elektroniği."))
        assertTrue(cleaned.contains("Yeni nesil ölçüm."))
        assertTrue(!cleaned.contains("alert"))
        assertTrue(!cleaned.contains("<p>"))
    }

    @Test
    fun handlesDoubleEscapedHtml() {
        val escaped = "&lt;p&gt;Enerji y&amp;ouml;netimi &lt;strong&gt;ISO 50001&lt;/strong&gt;&lt;/p&gt;"
        assertEquals("Enerji yönetimi ISO 50001", HtmlCleaner.stripHtml(escaped))
    }

    @Test
    fun extractsFirstRealImageAndSkipsTracker() {
        val html = """
            <div>
              <img width="1" height="1" src="https://tracker.example.com/pixel.gif" />
              <img src="https://spectrum.ieee.org/media-library/chip.jpg" alt="chip" />
            </div>
        """.trimIndent()
        assertEquals("https://spectrum.ieee.org/media-library/chip.jpg", HtmlCleaner.extractFirstImageUrl(html))
    }

    @Test
    fun returnsNullWhenNoValidImageUrlPresent() {
        assertNull(HtmlCleaner.extractFirstImageUrl("<p>Metin</p>"))
        assertNull(HtmlCleaner.extractFirstImageUrl("<img src=\"/relative.png\" />"))
    }
}
