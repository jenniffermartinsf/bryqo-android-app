plugins {
    alias(libs.plugins.bryqo.android.feature)
}

android {
    namespace = "com.jenniffermartinsf.bryqo.feature.lesson"
}

dependencies {
    // BackHandler: confirma antes de sair no meio da lição
    implementation(libs.androidx.activity.compose)
}
