package org.voidkit.essentials

import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.test.*

class TpaRequestTest {
    private val from = UUID.randomUUID()
    private val to = UUID.randomUUID()
    private val pending = ConcurrentHashMap<UUID, TpaRequest>()

    @Test fun staleButtonCannotConsumeOppositeDirection() {
        val old = TpaRequest(from, to, false, 10)
        val current = TpaRequest(from, to, true, 20)
        pending[to] = old
        assertNull(pending.takeRequest(to, old.token, 10))
        pending[to] = current
        assertNull(pending.takeRequest(to, old.token, 11))
        assertNull(pending.takeRequest(from, current.token, 11))
        val accepted = assertNotNull(pending.takeRequest(to, current.token, 12))
        assertEquals(TpaPlan(to, from), TpaPlans.afterAccept(accepted.from, accepted.to, accepted.here))
        assertNull(pending.takeRequest(to, current.token, 13))
    }

    @Test fun manualCommandStillConsumesCurrentRequest() {
        val request = TpaRequest(from, to, false, 20)
        pending[to] = request
        assertEquals(request, pending.takeRequest(to, null, 10))
        assertNull(pending.takeRequest(to, null, 11))
    }
}
