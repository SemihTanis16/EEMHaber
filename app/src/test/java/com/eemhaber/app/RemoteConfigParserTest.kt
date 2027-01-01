package com.eemhaber.app

import com.eemhaber.app.data.model.JobSourceType
import com.eemhaber.app.data.remote.AppUpdateChecker
import com.eemhaber.app.data.remote.RemoteConfigFetcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class RemoteConfigParserTest {
    @Test
    fun parsesRepositoryRemoteFeedsAndBursaBalikesirJobsJson() {
        val feedsFile = listOf(File("../remote/feeds.json"), File("remote/feeds.json"))
            .firstOrNull { it.exists() }
        assertNotNull("remote/feeds.json bulunmalı", feedsFile)
        val catalog = RemoteConfigFetcher.parseFeedsJson(feedsFile!!.readText())
        assertEquals(2, catalog.configVersion)
        assertEquals(19, catalog.newsSources.size)
        assertEquals(4, catalog.bursaJobSources.size)
        assertTrue(catalog.newsSources.any { it.id == "nvidia_newsroom" && it.defaultCompany == "NVIDIA" })
        assertTrue(catalog.bursaJobSources.any { it.id == "balikesir_jobs_eem" && it.defaultCity == "Balıkesir" })
        assertTrue(catalog.bursaJobSources.any { it.id == "balikesir_jobs_osb" && it.defaultCity == "Balıkesir" })

        val jobsFile = listOf(File("../remote/bursa_jobs.json"), File("remote/bursa_jobs.json"))
            .firstOrNull { it.exists() }
        assertNotNull("remote/bursa_jobs.json bulunmalı", jobsFile)
        val jobs = RemoteConfigFetcher.parseBursaJobsJson(jobsFile!!.readText())
        assertTrue(jobs.size >= 6)
        assertTrue(jobs.all { it.sourceType == JobSourceType.REMOTE_CURATED })
        assertTrue(jobs.any { it.city == "Bursa" })
        assertTrue(jobs.any { it.city == "Balıkesir" })
    }

    @Test
    fun parsesGitHubReleasePayloadWithApkAsset() {
        val json = """
            {
              "tag_name": "v1.2.0",
              "name": "EEMHaber v1.2.0",
              "body": "Otomatik Türkçe çeviri ve Balıkesir iş ilanları eklendi",
              "html_url": "https://github.com/SemihTanis16/EEMHaber/releases/tag/v1.2.0",
              "assets": [
                {
                  "name": "EEMHaber-v1.2.0.apk",
                  "size": 12345678,
                  "browser_download_url": "https://github.com/SemihTanis16/EEMHaber/releases/download/v1.2.0/EEMHaber-v1.2.0.apk"
                }
              ]
            }
        """.trimIndent()

        val release = AppUpdateChecker.parseReleaseJson(json)
        assertNotNull(release)
        assertEquals("1.2.0", release!!.versionName)
        assertEquals(12345678L, release.apkSizeBytes)
        assertTrue(release.apkDownloadUrl!!.endsWith(".apk"))
    }
}
