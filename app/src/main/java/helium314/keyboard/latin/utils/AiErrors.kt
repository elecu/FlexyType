// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.latin.utils

/** Kinds of failure of a cloud AI request. Only [SERVICE_UNAVAILABLE] is worth retrying. */
enum class AiError {
    INVALID_API_KEY, RATE_LIMIT, MODEL_NOT_FOUND, SERVICE_UNAVAILABLE, TIMEOUT, NO_NETWORK, OTHER
}

private const val MAX_MESSAGE_LENGTH = 140

// checked in this order, so that permanent errors are never mistaken for transient ones
private val ERROR_PATTERNS = listOf(
    AiError.INVALID_API_KEY to Regex(
        """(?i:API key not valid|API_KEY_INVALID|InvalidAPIKey)|UNAUTHENTICATED|PERMISSION_DENIED|"code"\s*:\s*40[13]\b"""
    ),
    AiError.RATE_LIMIT to Regex(
        """"code"\s*:\s*429\b|RESOURCE_EXHAUSTED|(?i:QuotaExceeded|exceeded your (current )?quota|rate limit)"""
    ),
    AiError.MODEL_NOT_FOUND to Regex(""""code"\s*:\s*404\b|NOT_FOUND|(?i:is not found for API version)"""),
    // bare numbers are not matched on purpose ("500 words" is not a server error)
    AiError.SERVICE_UNAVAILABLE to Regex(
        """"code"\s*:\s*50[03]\b|\bUNAVAILABLE\b|"status"\s*:\s*"INTERNAL"|(?i:\boverloaded\b|high demand)"""
    ),
    AiError.TIMEOUT to Regex("""(?i:timeout|timed out)"""),
    AiError.NO_NETWORK to Regex(
        """UnknownHostException|ConnectException|NoRouteToHostException|SocketException|""" +
            """(?i:unable to resolve host|network is unreachable|failed to connect|no address associated|connection refused)"""
    ),
)

private fun Throwable.causeChain() = generateSequence(this) { it.cause }.take(10)

fun classifyAiError(error: Throwable): AiError {
    // includes the class names, as some exceptions carry no useful message
    val description = error.causeChain().joinToString("\n") { "${it.javaClass.name}: ${it.message.orEmpty()}" }
    return ERROR_PATTERNS.firstOrNull { it.second.containsMatchIn(description) }?.first ?: AiError.OTHER
}

/** One short line for errors without a specific message, without JSON or stack trace. */
fun shortAiErrorMessage(error: Throwable): String {
    val line = error.causeChain()
        .mapNotNull { it.message }
        .map { it.substringBefore('{').substringBefore('\n').trim().trimEnd(':').trim() }
        .lastOrNull { it.isNotEmpty() }
        ?: return "Unknown error"
    return if (line.length <= MAX_MESSAGE_LENGTH) line else line.take(MAX_MESSAGE_LENGTH - 3) + "..."
}
