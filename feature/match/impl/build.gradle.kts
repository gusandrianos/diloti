plugins {
    id("diloti.feature.impl")
}

android {
    namespace = "io.github.gusandrianos.diloti.feature.match.impl"
}

dependencies {
    implementation(project(":feature:game_details:api"))
    implementation(project(":feature:match:api"))
    implementation(project(":feature:round_entry:api"))
}
