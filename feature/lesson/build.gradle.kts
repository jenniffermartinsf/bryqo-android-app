plugins {
    alias(libs.plugins.bryqo.android.feature)
}

android {
    namespace = "com.jenniffermartinsf.bryqo.feature.lesson"
}

dependencies {
    implementation(projects.core.scene)

    // BackHandler: confirma antes de sair no meio da lição
    implementation(libs.androidx.activity.compose)
}
