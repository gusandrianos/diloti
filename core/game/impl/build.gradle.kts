plugins {
    id("diloti.android.library")
    id("com.google.devtools.ksp")
    id("androidx.room3")
}

android {
    namespace = "io.github.gusandrianos.diloti.core.game.impl"
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(project(":core:game:api"))
    implementation(libs.coroutines.android)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
    implementation(libs.room.runtime)
    implementation(libs.sqlite.framework)
    ksp(libs.room.compiler)
    androidTestImplementation(libs.coroutines.test)
    androidTestImplementation(project(":core:game:testing"))
}
