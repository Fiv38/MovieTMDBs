import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.hilt.android)
    kotlin("kapt")
}

android {
    namespace = "com.masterpiece.mind"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.masterpiece.mind"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        viewBinding = true   // XML + ViewBinding
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kapt {
    correctErrorTypes = true
}

kotlin {
    jvmToolchain(17)
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    // AndroidX base
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.activity.ktx)
    implementation(libs.recyclerview)
    implementation(libs.constraintlayout)

    // MVVM + Coroutines
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.runtime)
    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    // Navigation (View)
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)

    // Paging (endless scroll)
    implementation(libs.paging.runtime)

    // Networking
    implementation(libs.retrofit)
    implementation(libs.okhttp.logging)
    implementation(libs.moshi)
    implementation(libs.moshi.kotlin)                  // ← penting utk data class Kotlin
    implementation(libs.moshi.converter)
    implementation(libs.androidx.browser)
    kapt("com.squareup.moshi:moshi-kotlin-codegen:${libs.versions.moshi.get()}")

    // Hilt
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)

    // Timber
    implementation(libs.timber)

    // Shimmer (View) + Lottie (View)
    implementation(libs.fb.shimmer)
    implementation(libs.lottie)

    // Glide (image loader)
    implementation(libs.glide)
    kapt(libs.glide.compiler)

    // Tests
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
