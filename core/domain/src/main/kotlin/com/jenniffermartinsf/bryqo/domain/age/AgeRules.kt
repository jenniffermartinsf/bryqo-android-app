package com.jenniffermartinsf.bryqo.domain.age

import java.time.DateTimeException
import java.time.LocalDate

/** O resultado da pergunta de idade. A data de nascimento em si nunca é guardada. */
enum class AgeCheck { PENDING, ADULT, UNDERAGE }

/** O Bryqo é só para maiores de idade. */
object AgeRules {
    const val MIN_AGE = 18
    const val DATE_DIGITS = 8
    private const val MAX_AGE = 120L

    fun isAdult(birthDate: LocalDate, today: LocalDate): Boolean = !birthDate.plusYears(MIN_AGE.toLong()).isAfter(today)

    /** Lê "03052001" como 3 de maio de 2001. `null` se a data não existe ou não pode ser um nascimento. */
    fun parseBirthDate(digits: String, today: LocalDate): LocalDate? {
        if (digits.length != DATE_DIGITS || !digits.all { it in '0'..'9' }) return null
        val date = try {
            LocalDate.of(digits.substring(4).toInt(), digits.substring(2, 4).toInt(), digits.substring(0, 2).toInt())
        } catch (_: DateTimeException) {
            return null
        }
        return date.takeIf { !it.isAfter(today) && it.isAfter(today.minusYears(MAX_AGE)) }
    }
}
