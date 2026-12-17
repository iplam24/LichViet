package vn.lichviet.shared

/**
 * Pure semantic-version comparator used to check whether a GitHub Release tag
 * (e.g. "v1.1.0") is strictly newer than the installed app version ("1.0.0").
 */
object AppVersionComparator {

    fun normalize(raw: String): String {
        return raw.trim().removePrefix("v").removePrefix("V")
    }

    fun isNewer(remoteVersion: String, currentVersion: String): Boolean {
        val remoteParts = parseNumericParts(remoteVersion)
        val currentParts = parseNumericParts(currentVersion)
        if (remoteParts.isEmpty() || currentParts.isEmpty()) return false

        val maxCount = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxCount) {
            val remote = remoteParts.getOrElse(i) { 0 }
            val current = currentParts.getOrElse(i) { 0 }
            if (remote != current) {
                return remote > current
            }
        }
        return false
    }

    private fun parseNumericParts(raw: String): List<Int> {
        val core = normalize(raw)
            .substringBefore('-')
            .substringBefore('+')
            .trim()
        if (core.isEmpty()) return emptyList()
        return core.split('.').map { segment ->
            segment.takeWhile { it.isDigit() }.toIntOrNull() ?: 0
        }
    }
}
