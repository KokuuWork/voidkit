package org.voidkit.essentials

import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals

class TpaPlanTest {
    private val requester = UUID.fromString("00000000-0000-0000-0000-000000000001")
    private val target = UUID.fromString("00000000-0000-0000-0000-000000000002")

    @Test
    fun `tpa moves requester to target`() {
        assertEquals(TpaPlan(mover = requester, anchor = target), TpaPlans.afterAccept(requester, target, here = false))
    }

    @Test
    fun `tpahere moves target to requester`() {
        assertEquals(TpaPlan(mover = target, anchor = requester), TpaPlans.afterAccept(requester, target, here = true))
    }
}
