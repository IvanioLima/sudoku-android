package com.ivaniolima.sudoku.domain

enum class Difficulty(
    val displayName: String,
    val description: String,
    val cluesTarget: Int
) {
    EASY(
        displayName = "Fácil",
        description = "Ideal para aquecer e relaxar",
        cluesTarget = 42
    ),
    MEDIUM(
        displayName = "Médio",
        description = "Equilíbrio clássico de lógica",
        cluesTarget = 35
    ),
    HARD(
        displayName = "Difícil",
        description = "Exige notas de lápis e estratégia",
        cluesTarget = 29
    ),
    EXPERT(
        displayName = "Especialista",
        description = "Desafio máximo para mestres",
        cluesTarget = 24
    );

    companion object {
        fun fromName(name: String?): Difficulty =
            entries.firstOrNull { it.name == name } ?: EASY
    }
}
