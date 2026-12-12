package com.jenniffermartinsf.bryqo

import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

/** O mesmo `libs.versions.toml` que os módulos usam, lido de dentro dos convention plugins. */
val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

fun VersionCatalog.library(alias: String) = findLibrary(alias).get()

/** Valores compartilhados por todos os módulos Android. */
object BryqoAndroid {
    const val COMPILE_SDK = 37

    /** Android 17 QPR2 (API 37.2): o Compose 1.13 exige. */
    const val COMPILE_SDK_MINOR = 2
    const val MIN_SDK = 26
    const val TARGET_SDK = 36
    val JAVA_VERSION = JavaVersion.VERSION_17
}
