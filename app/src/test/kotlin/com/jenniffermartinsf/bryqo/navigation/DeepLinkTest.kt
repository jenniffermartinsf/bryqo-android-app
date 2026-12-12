package com.jenniffermartinsf.bryqo.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeepLinkTest {
    @Test
    fun `known links open learn and review`() {
        assertEquals(DeepLink.LEARN, DeepLink.parse("bryqo://learn"))
        assertEquals(DeepLink.REVIEW, DeepLink.parse("bryqo://review"))
        assertEquals(DeepLink.REVIEW, DeepLink.parse("BRYQO://Review/"))
    }

    @Test
    fun `anything else is ignored`() {
        assertNull(DeepLink.parse(null))
        assertNull(DeepLink.parse(""))
        assertNull(DeepLink.parse("bryqo://settings"))
        assertNull(DeepLink.parse("https://review"))
        assertNull(DeepLink.parse("bryqo://review/extra"))
        assertNull(DeepLink.parse("not a url"))
    }
}
