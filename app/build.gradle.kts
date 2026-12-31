import java.util.Properties

plugins {
    id("com.android.application")
    id("diloti.checks")
    id("diloti.compose")
}

// Holds the location and passwords of the release key. Without it the release APK is left unsigned.
val keystoreProperties = providers.fileContents(rootProject.layout.projectDirectory.file("keystore.properties"))
    .asText.orNull?.let { text -> Properties().apply { load(text.reader()) } }

android {
    namespace = "io.github.gusandrianos.diloti"
    configureAndroid()

    defaultConfig {
        applicationId = "io.github.gusandrianos.diloti"
        targetSdk = TARGET_SDK
        versionCode = 3
        versionName = "1.2"
    }

    signingConfigs {
        if (keystoreProperties != null) {
            create("release") {
                storeFile = file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    androidResources {
        // Offers English and Greek under the app's language setting on Android 13 and later.
        generateLocaleConfig = true
    }
    lint {
        checkDependencies = true
    }
}

dependencies {
    implementation(project(":core:game:impl"))
    implementation(project(":core:navigation"))
    implementation(project(":core:ui"))
    implementation(project(":feature:home:api"))
    implementation(project(":feature:game_details:impl"))
    implementation(project(":feature:home:impl"))
    implementation(project(":feature:match:impl"))
    implementation(project(":feature:new_match:impl"))
    implementation(project(":feature:round_entry:impl"))
    implementation(project(":feature:transfer:impl"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.navigation3.ui)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
    implementation(libs.koin.compose)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.test.manifest)
}
