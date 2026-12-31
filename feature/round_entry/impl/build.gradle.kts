plugins {
    id("diloti.feature.impl")
}

android {
    namespace = "io.github.gusandrianos.diloti.feature.round_entry.impl"
}

dependencies {
    implementation(project(":feature:round_entry:api"))
    testImplementation(libs.coroutines.test)
    testImplementation(project(":core:game:testing"))
}
