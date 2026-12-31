plugins {
    id("diloti.feature.impl")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "io.github.gusandrianos.diloti.feature.transfer.impl"
}

dependencies {
    implementation(project(":feature:transfer:api"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlin.serialization)
    testImplementation(project(":core:game:testing"))
}
