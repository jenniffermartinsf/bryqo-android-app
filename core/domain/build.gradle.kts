plugins {
    alias(libs.plugins.bryqo.jvm.library)
}

dependencies {
    api(libs.kotlinx.coroutines.core)
    // Só as anotações (@Inject), sem Android nem Hilt: o domínio continua Kotlin puro.
    api(libs.javax.inject)
}

dependencies {
    testImplementation(projects.core.testing)
}
