package com.jenniffermartinsf.bryqo.core.data.cloud

import javax.inject.Qualifier

/**
 * Id do cliente web do projeto Firebase, que o Google exige para emitir o token aceito pelo
 * Firebase Auth. Vem do `google-services.json`, que só o módulo `app` lê; por isso é ele que o fornece.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class GoogleWebClientId
