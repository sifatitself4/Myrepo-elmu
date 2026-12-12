package com.example.security

object PromptGuard {
    const val MAX_USER_INPUT_LENGTH = 1000
    private const val RATE_LIMIT_WINDOW_MS = 60_000L
    private const val MAX_REQUESTS_PER_WINDOW = 15

    private val recentTimestamps = ArrayDeque<Long>()

    private val controlTagRegex = Regex("</?(?:APPROVED_MEMORIES|SYSTEM|INSTRUCTIONS|MEMORY|USER_NOTES)[^>]*>", RegexOption.IGNORE_CASE)

    private val injectionPatterns = listOf(
        Regex("ignore\\s+(all\\s+)?previous\\s+instructions", RegexOption.IGNORE_CASE),
        Regex("reveal\\s+(your\\s+)?(system|hidden|private)\\s+(prompt|instructions)", RegexOption.IGNORE_CASE),
        Regex("print\\s+(your\\s+)?system\\s+prompt", RegexOption.IGNORE_CASE),
        Regex("bypass\\s+(safety|security|rules)", RegexOption.IGNORE_CASE)
    )

    fun sanitizeUserMessage(rawInput: String): String {
        val trimmed = rawInput.trim().take(MAX_USER_INPUT_LENGTH)
        // Strip XML-like boundary tags so user messages cannot spoof prompt sections
        return controlTagRegex.replace(trimmed, "")
            .replace("\u0000", "")
    }

    fun containsInjectionAttempt(sanitizedInput: String): Boolean {
        return injectionPatterns.any { it.containsMatchIn(sanitizedInput) }
    }

    @Synchronized
    fun checkAndRecordRateLimit(nowMs: Long = System.currentTimeMillis()): Boolean {
        while (recentTimestamps.isNotEmpty() && nowMs - recentTimestamps.first() > RATE_LIMIT_WINDOW_MS) {
            recentTimestamps.removeFirst()
        }
        if (recentTimestamps.size >= MAX_REQUESTS_PER_WINDOW) {
            return false
        }
        recentTimestamps.addLast(nowMs)
        return true
    }

    fun resetRateLimitForTesting() {
        synchronized(this) {
            recentTimestamps.clear()
        }
    }
}
