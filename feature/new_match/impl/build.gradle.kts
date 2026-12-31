plugins {
    id("diloti.feature.impl")
}

android {
    namespace = "io.github.gusandrianos.diloti.feature.new_match.impl"
}

dependencies {
    implementation(project(":feature:match:api"))
    implementation(project(":feature:new_match:api"))
}
