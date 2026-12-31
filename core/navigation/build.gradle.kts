plugins {
    id("diloti.android.library")
}

android {
    namespace = "io.github.gusandrianos.diloti.core.navigation"
}

dependencies {
    api(libs.navigation3.runtime)
}
