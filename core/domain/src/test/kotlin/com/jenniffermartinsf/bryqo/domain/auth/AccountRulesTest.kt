package com.jenniffermartinsf.bryqo.domain.auth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountRulesTest {
    @Test
    fun `accepts a common email, ignoring spaces around it`() {
        assertTrue(AccountRules.isValidEmail("jenni@bryqo.app"))
        assertTrue(AccountRules.isValidEmail("  jenni.martins+vale@mail.com.br "))
    }

    @Test
    fun `rejects emails without user, domain or dot`() {
        listOf("", "jenni", "jenni@", "@bryqo.app", "jenni@bryqo", "jen ni@bryqo.app").forEach {
            assertFalse(it, AccountRules.isValidEmail(it))
        }
    }

    @Test
    fun `password needs at least eight characters`() {
        assertFalse(AccountRules.isValidPassword("1234567"))
        assertTrue(AccountRules.isValidPassword("12345678"))
    }
}
