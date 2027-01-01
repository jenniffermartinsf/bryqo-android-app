import java.util.Properties

plugins {
    alias(libs.plugins.bryqo.android.application)
    alias(libs.plugins.bryqo.hilt)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
}

// Chave de envio e chave pública da Superwall: ficam só na máquina de quem publica.
val releaseProperties = Properties().apply {
    val file = rootProject.file("release.properties")
    if (file.exists()) file.inputStream().use(::load)
}

fun releaseProperty(name: String): String = releaseProperties.getProperty(name).orEmpty().trim()

android {
    namespace = "com.jenniffermartinsf.bryqo"

    defaultConfig {
        applicationId = "com.jenniffermartinsf.bryqo"
        versionCode = 3
        versionName = "0.1.2"
        buildConfigField("String", "SUPERWALL_PUBLIC_KEY", "\"${releaseProperty("superwallPublicKey")}\"")
    }

    signingConfigs {
        if (releaseProperty("storeFile").isNotEmpty()) {
            create("upload") {
                storeFile = file(releaseProperty("storeFile"))
                storePassword = releaseProperty("storePassword")
                keyAlias = releaseProperty("keyAlias")
                keyPassword = releaseProperty("keyPassword")
            }
        }
    }

    buildFeatures {
        // A splash mostra a versão do app.
        buildConfig = true
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("upload")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}

// O pacote da loja sem assinatura seria recusado, e sem a Superwall não venderia: melhor parar antes.
val checkReleaseSetup = tasks.register("checkReleaseSetup") {
    val missing = listOf("storeFile", "storePassword", "keyAlias", "keyPassword", "superwallPublicKey")
        .filter { releaseProperty(it).isEmpty() }
    doLast {
        check(missing.isEmpty()) { "Falta preencher no release.properties: ${missing.joinToString()}" }
    }
}

tasks.configureEach {
    if (name == "bundleRelease") dependsOn(checkReleaseSetup)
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
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.play.app.update)

    testImplementation(projects.core.testing)
    testImplementation(libs.junit)
}
