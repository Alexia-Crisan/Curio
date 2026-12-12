package com.example.curio.domain

import com.example.curio.domain.AccountRules.Problem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AccountRulesTest {
    @Test fun aValidSignInHasNoProblem() = assertNull(AccountRules.checkSignIn("ana@upt.ro", "parola123"))
    @Test fun aBadEmailIsReported() = assertEquals(Problem.EMAIL, AccountRules.checkSignIn("ana.upt.ro", "parola123"))
    @Test fun aShortPasswordIsReported() = assertEquals(Problem.PASSWORD_SHORT, AccountRules.checkSignIn("ana@upt.ro", "1234567"))
    @Test fun registerNeedsANameAndATheme() {
        assertEquals(Problem.NAME_EMPTY, AccountRules.checkRegister(" ", "ana@upt.ro", "parola123", listOf("space")))
        assertEquals(Problem.NO_THEME, AccountRules.checkRegister("Ana", "ana@upt.ro", "parola123", emptyList()))
        assertNull(AccountRules.checkRegister("Ana", "ana@upt.ro", "parola123", listOf("space")))
    }

    @Test fun checkProfileRules() {
        assertEquals(Problem.NAME_EMPTY, AccountRules.checkProfile("", listOf("space")))
        assertEquals(Problem.NAME_LONG, AccountRules.checkProfile("a".repeat(31), listOf("space")))
        assertEquals(Problem.NO_THEME, AccountRules.checkProfile("Ana", emptyList()))
        assertNull(AccountRules.checkProfile("Ana", listOf("space")))
        assertNull(AccountRules.checkProfile("a".repeat(30), listOf("space")))
    }

    @Test fun checkNewPasswordRules() {
        assertEquals(Problem.PASSWORD_SHORT, AccountRules.checkNewPassword("oldpass1", "short", "short"))
        assertEquals(Problem.PASSWORD_MISMATCH, AccountRules.checkNewPassword("oldpass1", "newpass123", "different"))
        assertEquals(Problem.PASSWORD_SAME, AccountRules.checkNewPassword("oldpass1", "oldpass1", "oldpass1"))
        assertNull(AccountRules.checkNewPassword("oldpass1", "newpass123", "newpass123"))
        assertNull(AccountRules.checkNewPassword("oldpass1", "12345678", "12345678"))
    }

    @Test fun checkEmailRules() {
        assertEquals(Problem.EMAIL, AccountRules.checkEmail("invalid-email"))
        assertNull(AccountRules.checkEmail("test@example.com"))
    }
}
