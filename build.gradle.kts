plugins {
    id("com.android.application") version "8.3.0" apply false
    id("org.jetbrains.kotlin.android") version "1.9.22" apply false
    id("org.jetbrains.kotlin.jvm") version "1.9.22" apply false
    id("hilt-android") version "2.48" apply false
    id("com.google.devtools.kotlin.kapt") version "1.9.22" apply false
}

// Top-level build settings
tasks.register("validateSigning") {
    doLast {
        // Validation logic for release signing
    }
}

task clean(type: Delete) {
    delete rootProject.buildDir
}