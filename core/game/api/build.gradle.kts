plugins {
    id("diloti.kotlin.library")
}

dependencies {
    api(libs.coroutines.core)
    testImplementation(project(":core:game:testing"))
}
