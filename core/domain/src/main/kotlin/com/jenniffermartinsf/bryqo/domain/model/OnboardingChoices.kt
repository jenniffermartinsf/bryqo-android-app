package com.jenniffermartinsf.bryqo.domain.model

/**
 * Nível de experiência escolhido no onboarding. A [key] é o que fica salvo no perfil: estável,
 * não muda se o texto da tela mudar.
 */
enum class Experience(val key: String) {
    NEVER_CODED("never_coded"),
    LEARNING("learning"),
    KNOWS_BASICS("knows_basics"),
    WORKS_IN_TECH("works_in_tech"),
    ;

    /** Quem já conhece a base escolhe por onde começar, em vez de abrir a trilha em ordem. */
    val opensAllUnits: Boolean get() = this == KNOWS_BASICS || this == WORKS_IN_TECH

    companion object {
        fun fromKey(key: String?): Experience? = entries.firstOrNull { it.key == key }
    }
}

/** Objetivo escolhido no onboarding. Como em [Experience], a [key] é o valor salvo. */
enum class LearningGoal(val key: String) {
    SOLID_FOUNDATION("solid_foundation"),
    INTERVIEWS("interviews"),
    FILL_GAPS("fill_gaps"),
    REVIEW_FUNDAMENTALS("review_fundamentals"),
    ;

    companion object {
        fun fromKey(key: String?): LearningGoal? = entries.firstOrNull { it.key == key }
    }
}

/** O que travou a pessoa até agora. Fica só no aparelho e escolhe o que o app diz primeiro. */
enum class LearningObstacle(val key: String) {
    CANT_DO_ALONE("cant_do_alone"),
    KEEPS_STOPPING("keeps_stopping"),
    FORGETS("forgets"),
    NOT_STARTED("not_started"),
    ;

    companion object {
        fun fromKey(key: String?): LearningObstacle? = entries.firstOrNull { it.key == key }
    }
}
