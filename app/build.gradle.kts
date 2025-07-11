plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("kotlin-kapt")
}

android {
    namespace = "com.tracking.stepforward"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.tracking.stepforward"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    packaging {
        resources {
            excludes += "META-INF/LICENSE.md"
            excludes += "META-INF/LICENSE-notice.md"
            excludes += "META-INF/DEPENDENCIES"
            excludes += "META-INF/*.kotlin_module"
        }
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        viewBinding = true
    }

    // WICHTIG: Für bessere Test-Performance
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

dependencies {
    // Bestehende AndroidX-Dependencies
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)

    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)

    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation(libs.androidx.room.common.jvm)
    implementation(libs.androidx.room.runtime.android)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.preference.ktx)
    implementation(libs.androidx.espresso.intents)
    androidTestImplementation(libs.junit.jupiter)

    kapt(libs.androidx.room.compiler)

    // --- Networking-Dependencies ---
    implementation(libs.retrofit)
    implementation(libs.converterGson)
    implementation(libs.okhttp)
    implementation(libs.loggingInterceptor)
    implementation(libs.gson)

    // =================================================================
    // UNIT TEST DEPENDENCIES (testImplementation)
    // =================================================================

    // Basic Test Framework
    testImplementation(libs.junit)

    // AndroidX Testing
    testImplementation(libs.androidx.arch.core.testing) // InstantTaskExecutorRule
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.runner)
    testImplementation(libs.androidx.test.rules)

    // Coroutines Testing
    testImplementation(libs.kotlinx.coroutines.test) // StandardTestDispatcher, runTest

    // Room Testing
    testImplementation(libs.androidx.room.testing)

    // Robolectric (für Android Context in Unit Tests)
    testImplementation(libs.robolectric)

    // MockK (Mocking Framework)
    testImplementation(libs.mockk)

    // Truth (Assertion Library - optional, aber empfohlen)
    testImplementation(libs.truth)

    // Mockito (falls du es zusätzlich zu MockK verwenden möchtest)
    testImplementation(libs.mockito.core)
    testImplementation(libs.mockito.inline)
    testImplementation(libs.mockito.kotlin)

    // =================================================================
    // ANDROID TEST DEPENDENCIES (androidTestImplementation)
    // =================================================================

    // AndroidX Test Framework
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.rules)

    // Arch Testing
    androidTestImplementation(libs.androidx.arch.core.testing)

    // Coroutines Testing
    androidTestImplementation(libs.kotlinx.coroutines.test)

    // Room Testing
    androidTestImplementation(libs.androidx.room.testing)

    // MockK für Android Tests
    androidTestImplementation(libs.mockk.android)

    // Mockito für Android Tests
    androidTestImplementation(libs.mockito.android)
    androidTestImplementation(libs.mockito.kotlin)

    // Truth für Android Tests
    androidTestImplementation(libs.truth)
}

kapt {
    arguments {
        arg("room.schemaLocation", "$projectDir/schemas")
    }
}