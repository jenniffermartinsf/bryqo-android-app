plugins {
    alias(libs.plugins.bryqo.android.application)
    alias(libs.plugins.bryqo.hilt)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.jenniffermartinsf.bryqo"

    defaultConfig {
        applicationId = "com.jenniffermartinsf.bryqo"
        versionCode = 1
        versionName = "0.1.0"
    }

    buildFeatures {
        // A splash mostra a versão do app.
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.data)
    implementation(projects.core.designsystem)

    implementation(projects.feature.onboarding)
    implementation(projects.feature.paywall)
    implementation(projects.feature.auth)
    implementation(projects.feature.valley)
    implementation(projects.feature.learn)
    implementation(projects.feature.lesson)
    implementation(projects.feature.practice)
    implementation(projects.feature.review)
    implementation(projects.feature.backpack)
    implementation(projects.feature.achievements)
    implementation(projects.feature.profile)
    implementation(projects.widget)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.compose.material3.navigation.suite)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(projects.core.testing)
    testImplementation(libs.junit)
}
