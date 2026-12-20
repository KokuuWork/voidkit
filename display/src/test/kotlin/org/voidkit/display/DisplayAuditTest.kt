package org.voidkit.display

import kotlin.test.Test
import kotlin.test.assertEquals

class DisplayAuditTest {
    @Test fun namesOnEitherSideAndAdjacent() {
        val (head, tail) = splitChatTemplate("{name} > {message} by {name}{name}")
        assertEquals(listOf("", " > "), nameSegments(head))
        assertEquals(listOf(" by ", "", ""), nameSegments(tail))
    }

    @Test fun reverseTemplateAndImplicitBody() {
        assertEquals("" to "{name}", splitChatTemplate("{message}{name}"))
        assertEquals("{name}" to "", splitChatTemplate("{name}"))
        assertEquals(listOf("plain"), nameSegments("plain"))
    }
}
