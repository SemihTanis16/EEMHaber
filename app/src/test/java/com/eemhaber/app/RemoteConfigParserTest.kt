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
    fun parsesRepositoryRemoteFeedsAndBursaJobsJson() {
        val feedsFile = listOf(File("../remote/feeds.json"), File("remote/feeds.json"))
            .firstOrNull { it.exists() }
        assertNotNull("remote/feeds.json bulunmalı", feedsFile)
        val catalog = RemoteConfigFetcher.parseFeedsJson(feedsFile!!.readText())
        assertEquals(19, catalog.newsSources.size)
        assertEquals(2, catalog.bursaJobSources.size)
        assertTrue(catalog.newsSources.any { it.id == "nvidia_newsroom" && it.defaultCompany == "NVIDIA" })
        assertTrue(catalog.newsSources.any { it.id == "gnews_semi_giants" })

        val jobsFile = listOf(File("../remote/bursa_jobs.json"), File("remote/bursa_jobs.json"))
            .firstOrNull { it.exists() }
        assertNotNull("remote/bursa_jobs.json bulunmalı", jobsFile)
        val jobs = RemoteConfigFetcher.parseBursaJobsJson(jobsFile!!.readText())
        assertTrue(jobs.size >= 3)
        assertTrue(jobs.all { it.sourceType == JobSourceType.REMOTE_CURATED })
    }

    @Test
    fun parsesGitHubReleasePayloadWithApkAsset() {
        val json = """
            {
              "tag_name": "v1.2.0",
              "name": "EEMHaber v1.2.0",
              "body": "Yeni kaynaklar eklendi",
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
