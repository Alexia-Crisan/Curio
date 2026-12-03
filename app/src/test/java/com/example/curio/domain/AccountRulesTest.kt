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
}
