plugins {
    id("diloti.feature.impl")
}

android {
    namespace = "io.github.gusandrianos.diloti.feature.game_details.impl"
}

dependencies {
    implementation(project(":feature:game_details:api"))
    implementation(project(":feature:round_entry:api"))
}
