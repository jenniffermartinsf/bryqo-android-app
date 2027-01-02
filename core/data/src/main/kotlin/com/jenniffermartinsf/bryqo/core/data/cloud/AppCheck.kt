package com.jenniffermartinsf.bryqo.core.data.cloud

import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory

/**
 * Cada pedido ao Firebase passa a levar a prova, dada pelo Google Play, de que vem do Bryqo de verdade.
 * Precisa vir antes de qualquer outro uso do Firebase.
 *
 * Só a versão de loja tem essa prova: no app instalado pelo Android Studio, o Google Play não a daria.
 */
fun installAppCheck() {
    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(PlayIntegrityAppCheckProviderFactory.getInstance())
}
