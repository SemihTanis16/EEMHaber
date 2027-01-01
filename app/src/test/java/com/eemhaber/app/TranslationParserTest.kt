package com.eemhaber.app

import com.eemhaber.app.data.remote.TranslationParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TranslationParserTest {
    @Test
    fun parsesMultiSegmentGoogleTranslateResponseWithTurkishChars() {
        val json = """
            [
              [
                ["TSMC, 2nm GAAFET üretimini hızlandırıyor. ", "TSMC accelerates 2nm GAAFET production. ", null, null, 3],
                ["Çip verimliliği arttı ve güç tüketimi düştü.", "Chip efficiency rose and power dropped.", null, null, 3]
              ],
              null,
              "en"
            ]
        """.trimIndent()
        val parsed = TranslationParser.parseGoogleTranslateJson(json)
        assertEquals(
            "TSMC, 2nm GAAFET üretimini hızlandırıyor. Çip verimliliği arttı ve güç tüketimi düştü.",
            parsed
        )
    }

    @Test
    fun returnsNullOnMalformedOrEmptyResponse() {
        assertNull(TranslationParser.parseGoogleTranslateJson(""))
        assertNull(TranslationParser.parseGoogleTranslateJson("{invalid}"))
        assertNull(TranslationParser.parseGoogleTranslateJson("[]"))
    }

    @Test
    fun chunksLongTextAlongParagraphBoundaries() {
        val p1 = "A".repeat(500)
        val p2 = "B".repeat(500)
        val p3 = "C".repeat(500)
        val text = "$p1\n\n$p2\n\n$p3"
        val chunks = TranslationParser.chunkText(text, maxChunkSize = 1100)
        assertEquals(2, chunks.size)
        assertTrue(chunks.all { it.length <= 1100 })
        assertTrue(chunks[0].contains(p1) && chunks[0].contains(p2))
        assertEquals(p3, chunks[1])
    }
}
