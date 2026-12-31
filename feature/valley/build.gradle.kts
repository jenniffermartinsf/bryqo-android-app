plugins {
    alias(libs.plugins.bryqo.android.feature)
}

android {
    namespace = "com.jenniffermartinsf.bryqo.feature.valley"
}

dependencies {
    implementation(projects.core.scene)
}
