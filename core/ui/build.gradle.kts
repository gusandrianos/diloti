plugins {
    id("diloti.android.library")
    id("diloti.compose")
}

android {
    namespace = "io.github.gusandrianos.diloti.core.ui"
}

dependencies {
    api(project(":core:game:api"))
}
