import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByType

const val TARGET_SDK = 37
private const val COMPILE_SDK_MINOR = 2
private const val MIN_SDK = 27

fun CommonExtension.configureAndroid() {
    compileSdk {
        version = release(TARGET_SDK) {
            minorApiLevel = COMPILE_SDK_MINOR
        }
    }
    defaultConfig.minSdk = MIN_SDK
    defaultConfig.testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    compileOptions.sourceCompatibility = JavaVersion.VERSION_17
    compileOptions.targetCompatibility = JavaVersion.VERSION_17
}

/** Looks up a library in gradle/libs.versions.toml. */
fun Project.lib(name: String): Provider<MinimalExternalModuleDependency> =
    extensions.getByType<VersionCatalogsExtension>().named("libs").findLibrary(name).get()
