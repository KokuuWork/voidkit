package org.voidkit.utility

import kotlin.test.*

class RepairTest {
    @Test fun neverInventOrOverflowItems() {
        assertEquals(3L, TrashBin.acceptedCount(0,3,512))
        assertEquals(1L, TrashBin.acceptedCount(511,64,512))
        assertEquals(0L, TrashBin.acceptedCount(512,64,512))
        assertEquals(0L, TrashBin.acceptedCount(0,-1,512))
        assertEquals(1L, TrashBin.acceptedCount(Long.MAX_VALUE-1,Long.MAX_VALUE,Long.MAX_VALUE))
    }
}
