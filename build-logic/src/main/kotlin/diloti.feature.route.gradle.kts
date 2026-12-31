/** The api of a feature that is a screen: only its route. */
plugins {
    id("diloti.kotlin.library")
    id("org.jetbrains.kotlin.plugin.serialization")
}

dependencies {
    api(lib("navigation3-runtime"))
    implementation(lib("kotlin-serialization"))
}
