package vn.lichviet.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppVersionComparatorTest {

    @Test
    fun normalizeStripsWhitespaceAndPrefix() {
        assertEquals("1.2.3", AppVersionComparator.normalize("  v1.2.3 "))
        assertEquals("2.0.0", AppVersionComparator.normalize("V2.0.0"))
        assertEquals("1.0.0", AppVersionComparator.normalize("1.0.0"))
    }

    @Test
    fun detectsNewerVersionsAcrossSegments() {
        assertTrue(AppVersionComparator.isNewer("v1.1.0", "1.0.0"))
        assertTrue(AppVersionComparator.isNewer("1.0.1", "1.0.0"))
        assertTrue(AppVersionComparator.isNewer("v2.0.0", "1.9.9"))
        assertTrue(AppVersionComparator.isNewer("v1.10.0", "1.2.0"))
        assertTrue(AppVersionComparator.isNewer("1.0.0.1", "1.0.0"))
    }

    @Test
    fun rejectsEqualOrOlderVersions() {
        assertFalse(AppVersionComparator.isNewer("v1.0.0", "1.0.0"))
        assertFalse(AppVersionComparator.isNewer("1.0", "1.0.0"))
        assertFalse(AppVersionComparator.isNewer("v1.0.0", "1.1.0"))
        assertFalse(AppVersionComparator.isNewer("1.2.9", "1.10.0"))
    }

    @Test
    fun handlesPrereleaseAndBuildSuffixesSafely() {
        assertTrue(AppVersionComparator.isNewer("v1.1.0-beta.1", "1.0.0"))
        assertFalse(AppVersionComparator.isNewer("v1.0.0+build12", "1.0.0"))
    }
}
