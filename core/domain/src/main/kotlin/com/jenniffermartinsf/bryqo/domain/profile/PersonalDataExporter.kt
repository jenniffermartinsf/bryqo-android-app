package com.jenniffermartinsf.bryqo.domain.profile

/**
 * Entrega à pessoa uma cópia de tudo o que o Bryqo guarda sobre ela, como a LGPD garante. Primeiro
 * reúne, depois pergunta onde salvar: sem internet, ninguém escolhe uma pasta à toa.
 */
interface PersonalDataExporter {
    /** O conteúdo da cópia; `null` se faltou ler a nuvem, porque uma cópia incompleta não serve. */
    suspend fun gather(): String?

    /** Grava a cópia no arquivo que a pessoa escolheu ([uri]). `false` se não deu para gravar. */
    suspend fun save(uri: String, content: String): Boolean
}
