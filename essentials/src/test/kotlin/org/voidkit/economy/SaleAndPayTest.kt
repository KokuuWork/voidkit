package org.voidkit.economy

import java.util.UUID
import kotlin.test.*

class SaleAndPayTest {
    @Test fun onlyPlainValidStacksPass() {
        assertTrue(SaleGuard.eligible(true, 1, 64, false, false))
        assertFalse(SaleGuard.eligible(false, 1, 64, false, false))
        assertFalse(SaleGuard.eligible(true, 1, 1, false, false))
        assertFalse(SaleGuard.eligible(true, 1, 64, true, false))
        assertFalse(SaleGuard.eligible(true, 1, 64, false, true))
        assertFalse(SaleGuard.eligible(true, 65, 64, false, false))
        assertFalse(SaleGuard.eligible(true, 0, 64, false, false))
    }

    @Test fun reconnectUsesTheOriginalDeadline() {
        val times = PayCooldowns()
        val id = UUID.randomUUID()
        times.record(id, 2, 1000)
        val reconnect = UUID.fromString(id.toString())
        assertEquals(2L, times.remainingSeconds(reconnect, 1000))
        assertEquals(0L, times.remainingSeconds(UUID.randomUUID(), 1000))
        assertFalse(times.expire(2999))
        assertEquals(1L, times.remainingSeconds(reconnect, 2999))
        assertEquals(0L, times.remainingSeconds(reconnect, 3000))
        assertTrue(times.expire(3000))
        times.record(id, 0, 4000)
        assertEquals(0L, times.remainingSeconds(id, 4000))
    }

    @Test fun longestPrefixWinsIncludingZero() {
        val prices = mapOf("mod:ore_*" to 0.0, "mod:*" to 5.0, "*" to 9.0)
        assertEquals(0.0, Values.prefixPrice(prices, "mod:ore_gold"))
        assertEquals(5.0, Values.prefixPrice(prices, "mod:block"))
        assertNull(Values.prefixPrice(prices, "other:block"))
        assertNull(Values.prefixPrice(prices, "#mod:block"))
    }
}
