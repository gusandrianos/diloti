plugins {
    id("diloti.feature.impl")
}

android {
    namespace = "io.github.gusandrianos.diloti.feature.round_entry.impl"
}

dependencies {
    implementation(project(":feature:round_entry:api"))
    androidTestImplementation(libs.coroutines.test)
    androidTestImplementation(project(":core:game:testing"))
}
