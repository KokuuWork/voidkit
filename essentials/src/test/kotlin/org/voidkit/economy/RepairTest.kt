package org.voidkit.economy

import kotlin.test.*

class RepairTest {
    @Test fun transferIsAllOrNothing() {
        val cfg = EconomyConfig().apply { maxBalance = 100.0; taxPercent = 10.0 }
        assertNull(Money.transfer(10.0,90.0,10.0,cfg))
        assertNull(Money.transfer(20.0,90.01,10.0,cfg))
        assertEquals(9.0 to 100.0,Money.transfer(20.0,90.0,10.0,cfg))
    }
    @Test fun moneyBounds() {
        assertEquals(1.01,Money.round(1.005))
        for (amount in listOf(-1.0,0.0,0.004,Double.NaN,Double.POSITIVE_INFINITY)) {
            assertNull(Money.credit(5.0,amount,10.0))
            assertNull(Money.debit(5.0,amount))
        }
    }
}
