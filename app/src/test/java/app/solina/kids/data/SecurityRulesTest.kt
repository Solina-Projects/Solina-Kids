package app.solina.kids.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SecurityRulesTest {

    // ---------- PIN lock-out ----------

    @Test
    fun pinLockout_noneForFirstFreeAttempts() {
        for (failures in 0 until PIN_FREE_ATTEMPTS) {
            assertEquals(0L, pinLockoutMillis(failures))
        }
    }

    @Test
    fun pinLockout_growsThenIsCapped() {
        assertEquals(30_000L, pinLockoutMillis(PIN_FREE_ATTEMPTS))
        assertEquals(60_000L, pinLockoutMillis(PIN_FREE_ATTEMPTS + 1))
        assertEquals(120_000L, pinLockoutMillis(PIN_FREE_ATTEMPTS + 2))
        assertEquals(15 * 60_000L, pinLockoutMillis(PIN_FREE_ATTEMPTS + 50))
    }

    // ---------- Parent gate ----------

    @Test
    fun gateLockout_startsOnThirdMissAndIsCapped() {
        assertEquals(0L, gateLockoutMillis(1))
        assertEquals(0L, gateLockoutMillis(2))
        assertEquals(30_000L, gateLockoutMillis(3))
        assertEquals(60_000L, gateLockoutMillis(4))
        assertTrue(gateLockoutMillis(1000) <= 10 * 60_000L)
    }

    @Test
    fun gateOptions_haveFourDistinctPositiveChoicesIncludingTheAnswer() {
        val random = Random(1234)
        repeat(500) {
            val q = newGateQuestion(random)
            assertEquals(q.a * q.b + q.c, q.answer)
            val options = gateOptions(q.answer, random)
            assertEquals(4, options.size)
            assertEquals(4, options.toSet().size)
            assertTrue(q.answer in options)
            assertTrue(options.all { it > 0 })
        }
    }

    @Test
    fun gateQuestion_needsMultiplication() {
        val random = Random(99)
        repeat(500) {
            val q = newGateQuestion(random)
            assertTrue(q.a in 6..9 && q.b in 6..9 && q.c in 11..29)
        }
    }

    // ---------- Anti-tamper rules ----------

    @Test
    fun signatureMatches_ignoresCaseAndColons() {
        assertTrue(signatureMatches("abcdef01", setOf("ABCDEF01")))
        assertTrue(signatureMatches("abcdef01", setOf("AB:CD:EF:01")))
        assertTrue(signatureMatches("abcdef01", setOf("0000", "abcdef01")))
    }

    @Test
    fun signatureMatches_rejectsOthersAndEmptySet() {
        assertFalse(signatureMatches("abcdef01", setOf("abcdef02")))
        assertFalse(signatureMatches("abcdef01", emptySet()))
    }

    @Test
    fun trustedInstallers_areStoresOnly() {
        assertTrue(isTrustedInstaller("com.android.vending"))
        assertTrue(isTrustedInstaller("com.farsitel.bazaar"))
        assertTrue(isTrustedInstaller("ir.mservices.market"))
        assertFalse(isTrustedInstaller(null))
        assertFalse(isTrustedInstaller("com.example.sideloader"))
    }
}
