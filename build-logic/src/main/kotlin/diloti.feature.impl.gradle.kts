/** The implementation of a feature: its screens, view models and Koin module. */
plugins {
    id("diloti.android.library")
    id("diloti.compose")
}

dependencies {
    implementation(project(":core:game:api"))
    implementation(project(":core:navigation"))
    implementation(project(":core:ui"))
    implementation(lib("androidx-activity-compose"))
    implementation(lib("androidx-lifecycle-runtime-compose"))
    implementation(platform(lib("koin-bom")))
    implementation(lib("koin-android"))
    implementation(lib("koin-compose"))
}
