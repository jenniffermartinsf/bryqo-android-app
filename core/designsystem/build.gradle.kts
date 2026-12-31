plugins {
    alias(libs.plugins.bryqo.android.compose)
}

android {
    namespace = "com.jenniffermartinsf.bryqo.core.designsystem"
}

dependencies {
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.material.icons.extended)

    testImplementation(libs.junit)
}
