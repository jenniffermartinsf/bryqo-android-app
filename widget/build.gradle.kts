plugins {
    alias(libs.plugins.bryqo.android.compose)
    alias(libs.plugins.bryqo.hilt)
}

android {
    namespace = "com.jenniffermartinsf.bryqo.widget"
}

// Widget da tela inicial em Glance: lê o progresso pelo domínio e abre o app por deep link.
dependencies {
    implementation(projects.core.domain)
    // Só pelas imagens do Brix.
    implementation(projects.core.designsystem)

    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.material3)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.core.ktx)

    testImplementation(projects.core.testing)
}
