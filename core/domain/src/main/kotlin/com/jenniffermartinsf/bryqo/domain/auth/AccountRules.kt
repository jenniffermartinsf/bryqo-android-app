package com.jenniffermartinsf.bryqo.domain.auth

/** Regras locais dos formulários de conta: avisar antes de ir à nuvem e voltar com erro. */
object AccountRules {
    const val MIN_PASSWORD_LENGTH = 8

    /** Algo antes e depois do @ e um ponto no domínio. A verificação de verdade é o e-mail chegar. */
    private val emailPattern = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

    fun isValidEmail(email: String): Boolean = emailPattern.matches(email.trim())

    fun isValidPassword(password: String): Boolean = password.length >= MIN_PASSWORD_LENGTH
}
