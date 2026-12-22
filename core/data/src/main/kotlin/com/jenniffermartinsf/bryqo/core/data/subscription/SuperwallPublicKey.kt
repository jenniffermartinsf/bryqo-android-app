package com.jenniffermartinsf.bryqo.core.data.subscription

import javax.inject.Qualifier

/**
 * Chave pública do app na Superwall, vazia quando não foi configurada. Vem do `release.properties`,
 * que só o módulo `app` lê; por isso é ele que a fornece.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SuperwallPublicKey
