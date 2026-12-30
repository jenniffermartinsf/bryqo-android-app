package com.jenniffermartinsf.bryqo.core.data.analytics

import com.google.firebase.crashlytics.FirebaseCrashlytics
import javax.inject.Inject

/** Erros que não fecham o app, mas que só dá para corrigir sabendo que aconteceram. */
interface CrashReporter {
    /** Conteúdo que não chegou ou veio inválido por culpa nossa, nunca da internet da pessoa. */
    fun contentIssue(fileName: String, issue: String)
}

class FirebaseCrashReporter @Inject constructor(private val crashlytics: FirebaseCrashlytics) : CrashReporter {
    override fun contentIssue(fileName: String, issue: String) =
        crashlytics.recordException(ContentIssueException("$fileName: $issue"))
}

class ContentIssueException(message: String) : Exception(message)
