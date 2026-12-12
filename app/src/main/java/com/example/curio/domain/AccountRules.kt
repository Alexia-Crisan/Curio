package com.example.curio.domain

object AccountRules {
    const val MIN_PASSWORD = 8
    const val MAX_NAME = 30
    private val EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    enum class Problem { EMAIL, PASSWORD_SHORT, PASSWORD_MISMATCH, PASSWORD_SAME, NAME_EMPTY, NAME_LONG, NO_THEME }

    fun checkSignIn(email: String, password: String): Problem? = when {
        !EMAIL.matches(email.trim()) -> Problem.EMAIL
        password.length < MIN_PASSWORD -> Problem.PASSWORD_SHORT
        else -> null
    }

    fun checkRegister(name: String, email: String, password: String, themes: List<String>): Problem? = when {
        name.isBlank() -> Problem.NAME_EMPTY
        name.trim().length > MAX_NAME -> Problem.NAME_LONG
        themes.isEmpty() -> Problem.NO_THEME
        else -> checkSignIn(email, password)
    }

    fun checkProfile(name: String, themes: List<String>): Problem? = when {
        name.isBlank() -> Problem.NAME_EMPTY
        name.trim().length > MAX_NAME -> Problem.NAME_LONG
        themes.isEmpty() -> Problem.NO_THEME
        else -> null
    }

    fun checkNewPassword(current: String, new: String, confirm: String): Problem? = when {
        new.length < MIN_PASSWORD -> Problem.PASSWORD_SHORT
        new != confirm -> Problem.PASSWORD_MISMATCH
        new == current -> Problem.PASSWORD_SAME
        else -> null
    }

    fun checkEmail(email: String): Problem? = when {
        !EMAIL.matches(email.trim()) -> Problem.EMAIL
        else -> null
    }
}
