// D:/bisaya_dictionary_migration/app/build.gradle.kts

import java.util.Properties // <-- ADD THIS LINE

// The rest of your file remains the same
val localPropertiesFile = rootProject.file("local.properties")
val properties = Properties()
if (localPropertiesFile.exists()) {
    properties.load(localPropertiesFile.inputStream())
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.example.bisayadictionary"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.bisayadictionary"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    buildTypes {
        getByName("debug") {
            // This is CORRECT
            buildConfigField(
                "String",
                "OPENAI_API_KEY",
                "\"${properties.getProperty("OPENAI_API_KEY", "")}\""
            )
        }
        getByName("release") {
            // ...
            // This is also CORRECT
            buildConfigField(
                "String",
                "OPENAI_API_KEY",
                "\"${properties.getProperty("OPENAI_API_KEY", "")}\""
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // Networking libraries
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // JSON parsing
    implementation("com.google.code.gson:gson:2.10.1")

    // Coroutines for asynchronous programming
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // This was for the old server; it can be removed if you are no longer using NanoHTTPD.
    implementation("org.nanohttpd:nanohttpd:2.3.1")
}
