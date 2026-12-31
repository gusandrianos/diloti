plugins {
    id("com.android.library")
    id("diloti.checks")
}

android {
    configureAndroid()
}

dependencies {
    testImplementation(lib("junit"))
    androidTestImplementation(lib("androidx-junit"))
    androidTestImplementation(lib("androidx-test-runner"))
}
