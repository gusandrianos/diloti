plugins {
    id("diloti.feature.impl")
}

android {
    namespace = "io.github.gusandrianos.diloti.feature.transfer.impl"
}

dependencies {
    implementation(project(":feature:transfer:api"))
    implementation(libs.androidx.core.ktx)
}
