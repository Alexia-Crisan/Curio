package com.example.curio.domain

object AccountRules {
    const val MIN_PASSWORD = 8
    const val MAX_NAME = 30
    private val EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    enum class Problem { EMAIL, PASSWORD_SHORT, NAME_EMPTY, NAME_LONG, NO_THEME }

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
}
