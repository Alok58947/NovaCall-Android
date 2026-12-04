plugins {
    id("com.android.application") version "8.3.0" apply true
    id("org.jetbrains.kotlin.android") version "1.9.22" apply true
    id("org.jetbrains.kotlin.jvm") version "1.9.22" apply true
    id("hilt-android") version "2.48" apply true
    id("com.google.devtools.kotlin.kapt") version "1.9.22" apply true
}

android {
    namespace = "com.novacall.app"
    compileSdk = 34
    targetSdk = 34

    defaultConfig {
        applicationId = "com.novacall.app"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"

        // Enable Jetpack Compose preview
        vectorDrawables.useSupportPath = true

        // MultiDex for WebRTC
        multiDexEnabled = true
    }

    compileOptions {
        sourceCompatibility JavaVersion.VERSION_17
        targetCompatibility JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "1.8"
        freeCompilerOptions {
            // Enable incremental annotation processing
            incrementalAnnotationProcessing = true
        }
    }

    buildFeatures {
        compose true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.2"
        kotlinCompilerVersion = "1.9.22"
    }

    // Enable Resource naming order: snake_case for drawables, PascalCase for layouts
    // e.g., ic_contact.xml -> ic_contact.xml
    defaultConfig {
        // Required for call permission handling
        resValue "string" "app_name" "Nova Call"
    }

    // Accessibility configurations
    ndk {
        abiFilters "armeabi-v7a", "arm64-v8a", "x86", "x86_64"
    }
}

dependencies {
    // AndroidX core
    implementation("androidx.core:core-ktx:1.13.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.0")
    implementation("androidx.activity:activity-ktx:1.8.2")

    // Material Design 3
    implementation("com.google.android.material:material:1.12.0")

    // Compose UI
    implementation("androidx.compose.ui:ui:1.3.0")
    implementation("androidx.compose.material3:material3:1.3.0")
    implementation("androidx.compose.ui:ui-graphics:1.3.0")
    implementation("androidx.compose.ui:ui-tooling:1.3.0")
    implementation("androidx.compose.material:material:1.3.0")
    implementation("androidx.compose.animation:animation:1.3.0")
    implementation("androidx.compose.ui:ui-unit:1.3.0")
    implementation("androidx.compose.ui:ui-framework:1.3.0")

    // Lifecycle and ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.0")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.8.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.0")

    // Room database
    implementation("androidx.room:room-ktx:2.5.0")
    implementation("androidx.room:room-rxjava2:2.5.0")
    kapt("androidx.room:room-compiler:2.5.0")

    // DataStore
    implementation("androidx.datastore:datastore-preferences:1.1.0")
    implementation("androidx.datastore:datastore:1.1.0")

    // Hilt dependency injection
    implementation("com.google.dagger:hilt-android:2.48")
    kapt("com.google.dagger:hilt-android-compiler:2.48")
    implementation("androidx.hilt:hilt-lifecycle-viewmodel:2.48")

    // Android Telecom
    implementation("androidx.telecom:telecom:1.2.0")

    // Firebase
    implementation("com.google.firebase:firebase-messaging:23.1.0")

    // Retrofit and OkHttp
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-moshi:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Coroutines and Flow
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.5.0")

    // Call log permissions (runtime)
    implementation("androidx.cursoradapter:cursoradapter:1.0.0")

    // JSON parsing
    implementation("com.squareup.moshi:moshi:1.14.0")
    implementation("com.squareup.moshi:moshi-kotlin:1.14.0")
    implementation("com.squareup.moshi:moshi-adapters:1.14.0")

    // Glide for image loading
    implementation("com.github.bumptech.glide:glide:4.16.0")
    kapt("com.github.bumptech.glide:compiler:4.16.0")

    // Activity and Nav
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // JUnit testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.0")

    // Androidx test
    androidTestImplementation("androidx.test:runner:1.6.0")
    androidTestImplementation("androidx.test:rules:1.6.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.0")

    // Permission handling
    implementation("androidx.legacy:legacy-support-permissions:1.0.0")
}