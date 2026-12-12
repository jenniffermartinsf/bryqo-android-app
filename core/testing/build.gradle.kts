plugins {
    alias(libs.plugins.bryqo.jvm.library)
}

// Fakes e utilitários de teste compartilhados por todos os módulos. Kotlin puro.
dependencies {
    api(projects.core.domain)
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
    api(libs.turbine)
}
