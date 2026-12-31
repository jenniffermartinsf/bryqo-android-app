plugins {
    alias(libs.plugins.bryqo.android.feature)
}

android {
    namespace = "com.jenniffermartinsf.bryqo.feature.paywall"
}

dependencies {
    implementation(projects.core.scene)
}
