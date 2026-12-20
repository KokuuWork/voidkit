package org.voidkit.core.api

import kotlin.test.*

class RepairTest {
    @Test fun matchingClearsPreviousParameters() {
        val router = ApiRouter()
        router.post("/players/{user}/group") { it.param("user") }
        val req = ApiRouter.Request().apply { method = "POST"; path = "/players/TestB/group" }
        assertEquals("TestB",router.match(req)?.handle(req))
        req.method = "GET"
        assertNull(router.match(req))
        assertNull(req.param("user"))
    }
    @Test fun invalidInputIsNeverTreatedAsAnEmptyObject() {
        for (raw in listOf("[1]","{","false","null")) {
            assertFails { ApiRouter.Request().apply { body = raw }.bodyJson() }
        }
    }
}
