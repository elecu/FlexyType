// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.latin

import helium314.keyboard.latin.utils.AiError
import helium314.keyboard.latin.utils.classifyAiError
import helium314.keyboard.latin.utils.shortAiErrorMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiErrorsTest {
    private val unavailable = """Unexpected Response: {
  "error": {
    "code": 503,
    "message": "This model is currently experiencing high demand. Please try again later.",
    "status": "UNAVAILABLE"
  }
}
 kotlinx.serialization.MissingFieldException: Field 'details' is required"""

    private fun classify(message: String) = classifyAiError(Exception(message))

    @Test fun serverOverload() {
        assertEquals(AiError.SERVICE_UNAVAILABLE, classify(unavailable))
        val wrapped = Exception("Something unexpected happened.", Exception(unavailable))
        assertEquals(AiError.SERVICE_UNAVAILABLE, classifyAiError(wrapped))
    }

    @Test fun rateLimit() {
        assertEquals(AiError.RATE_LIMIT, classify("""{"error": {"code": 429, "status": "RESOURCE_EXHAUSTED"}}"""))
    }

    @Test fun invalidKey() {
        assertEquals(AiError.INVALID_API_KEY, classify("API key not valid. Please pass a valid API key."))
    }

    @Test fun digitsAreNotTransient() {
        assertEquals(AiError.OTHER, classify("Text is limited to 500 words, 503 given"))
    }

    @Test fun shortMessageHasNoJson() {
        assertEquals("Unexpected Response", shortAiErrorMessage(Exception(unavailable)))
        assertTrue(shortAiErrorMessage(Exception("x".repeat(500))).length <= 140)
    }
}
