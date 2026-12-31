plugins {
    id("diloti.feature.impl")
}

android {
    namespace = "io.github.gusandrianos.diloti.feature.home.impl"
}

dependencies {
    implementation(project(":feature:home:api"))
    implementation(project(":feature:match:api"))
    implementation(project(":feature:new_match:api"))
    implementation(project(":feature:transfer:api"))
}
