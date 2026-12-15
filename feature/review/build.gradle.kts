plugins {
    alias(libs.plugins.bryqo.android.feature)
}

android {
    namespace = "com.jenniffermartinsf.bryqo.feature.review"
}

dependencies {
    // A agenda é feita em Views: RecyclerView com ListAdapter, dentro do Compose.
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.core.ktx)
}
