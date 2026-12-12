import com.jenniffermartinsf.bryqo.BryqoAndroid
import com.jenniffermartinsf.bryqo.libs
import com.jenniffermartinsf.bryqo.library
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/** Módulo Kotlin puro: compila e testa na JVM, sem Android nem emulador. */
class JvmLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.jvm")

        extensions.configure<JavaPluginExtension> {
            sourceCompatibility = BryqoAndroid.JAVA_VERSION
            targetCompatibility = BryqoAndroid.JAVA_VERSION
        }

        dependencies {
            add("testImplementation", libs.library("junit"))
            add("testImplementation", libs.library("kotlinx-coroutines-test"))
        }
    }
}
