plugins {
    alias(libs.plugins.bryqo.android.feature)
}

android {
    namespace = "com.jenniffermartinsf.bryqo.feature.onboarding"
}

dependencies {
    implementation(projects.core.scene)
}
