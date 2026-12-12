import com.android.build.api.dsl.LibraryExtension
import com.jenniffermartinsf.bryqo.BryqoAndroid
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.library")

        extensions.configure<LibraryExtension> {
            compileSdk {
                version = release(BryqoAndroid.COMPILE_SDK) { minorApiLevel = BryqoAndroid.COMPILE_SDK_MINOR }
            }
            defaultConfig {
                minSdk = BryqoAndroid.MIN_SDK
                testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                consumerProguardFiles("consumer-rules.pro")
            }
            compileOptions {
                sourceCompatibility = BryqoAndroid.JAVA_VERSION
                targetCompatibility = BryqoAndroid.JAVA_VERSION
            }
            testOptions {
                unitTests.isReturnDefaultValues = true
            }
        }
    }
}
