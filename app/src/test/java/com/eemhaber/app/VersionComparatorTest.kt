package com.eemhaber.app

import com.eemhaber.app.data.remote.VersionComparator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionComparatorTest {
    @Test
    fun detectsNewerSemanticVersionsCorrectly() {
        assertTrue(VersionComparator.isNewer("v1.2.0", "1.1.0"))
        assertTrue(VersionComparator.isNewer("1.1.1", "1.1.0"))
        assertTrue(VersionComparator.isNewer("v2.0.0", "1.9.9"))
        assertTrue(VersionComparator.isNewer("1.10.0", "1.2.0"))
        assertFalse(VersionComparator.isNewer("v1.1.0", "1.1.0"))
        assertFalse(VersionComparator.isNewer("1.0.9", "1.1.0"))
        assertFalse(VersionComparator.isNewer("invalid-tag", "1.1.0"))
    }
}
