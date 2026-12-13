plugins {
    alias(libs.plugins.bryqo.android.feature)
}

android {
    namespace = "com.jenniffermartinsf.bryqo.feature.profile"
}

dependencies {
    // Photo Picker e pedido de permissão de notificação
    implementation(libs.androidx.activity.compose)
}
