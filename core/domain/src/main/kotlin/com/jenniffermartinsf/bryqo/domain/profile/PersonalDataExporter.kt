package com.jenniffermartinsf.bryqo.domain.profile

/** Entrega à pessoa uma cópia de tudo o que o Bryqo guarda sobre ela, como a LGPD garante. */
interface PersonalDataExporter {
    /** Grava a cópia no arquivo que a pessoa escolheu ([uri]). */
    suspend fun export(uri: String): ExportResult
}

/** [NETWORK]: faltou ler a nuvem, e uma cópia incompleta não serve. */
enum class ExportResult { SAVED, NETWORK, FAILED }
