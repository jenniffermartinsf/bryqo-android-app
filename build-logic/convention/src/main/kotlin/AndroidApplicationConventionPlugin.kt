import com.android.build.api.dsl.ApplicationExtension
import com.jenniffermartinsf.bryqo.BryqoAndroid
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.application")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

        extensions.configure<ApplicationExtension> {
            compileSdk = BryqoAndroid.COMPILE_SDK
            defaultConfig {
                minSdk = BryqoAndroid.MIN_SDK
                targetSdk = BryqoAndroid.TARGET_SDK
                testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            }
            compileOptions {
                sourceCompatibility = BryqoAndroid.JAVA_VERSION
                targetCompatibility = BryqoAndroid.JAVA_VERSION
            }
            buildFeatures {
                compose = true
            }
            testOptions {
                unitTests.isReturnDefaultValues = true
            }
        }
        addComposeDependencies()
    }
}
