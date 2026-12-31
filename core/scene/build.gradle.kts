plugins {
    alias(libs.plugins.bryqo.android.compose)
}

android {
    namespace = "com.jenniffermartinsf.bryqo.core.scene"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.designsystem)

    testImplementation(projects.core.testing)
    testImplementation(libs.junit)
}
