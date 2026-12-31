/** Compose for a module that already applies an Android plugin. */
plugins {
    id("org.jetbrains.kotlin.plugin.compose")
}

extensions.configure<org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension> {
    compilerOptions {
        optIn.addAll(
            "androidx.compose.material3.ExperimentalMaterial3Api",
            "androidx.compose.material3.ExperimentalMaterial3ExpressiveApi",
        )
    }
}

dependencies {
    "implementation"(platform(lib("androidx-compose-bom")))
    "implementation"(lib("androidx-ui"))
    "implementation"(lib("androidx-ui-tooling-preview"))
    "implementation"(lib("androidx-material3"))
    "debugImplementation"(lib("androidx-ui-tooling"))
}
