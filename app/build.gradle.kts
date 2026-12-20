plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}

configurations.all {
    resolutionStrategy {
        force("org.jetbrains.kotlin:kotlin-stdlib:2.2.0")
        force("org.jetbrains.kotlin:kotlin-stdlib-jdk8:2.2.0")
        force("org.jetbrains.kotlin:kotlin-stdlib-jdk7:2.2.0")
        force("org.jetbrains.kotlin:kotlin-reflect:2.2.0")
        force("org.jetbrains.kotlin:kotlin-parcelize-runtime:2.2.0")
    }
}

android {
    namespace = "com.miravolabs.mycompose"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.miravolabs.mycompose"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    
    // for material icon
    implementation("androidx.compose.material:material-icons-extended:1.6.8")

    // for nevigation

    implementation("androidx.navigation:navigation-compose:2.8.0")

    // for serialization

    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

    // for view model

    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")

    // Modern Splash Screen API
    implementation("androidx.core:core-splashscreen:1.0.1")

    // Jetpack DataStore Preferences
    implementation("androidx.datastore:datastore-preferences:1.1.1")


    // room database

    val roomVersion = "2.8.5"

    implementation("androidx.room:room-runtime:$roomVersion")
    ksp("androidx.room:room-compiler:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")

    // Hilt Dependency Injection
    implementation("com.google.dagger:hilt-android:2.60.1")
    ksp("com.google.dagger:hilt-android-compiler:2.60.1")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    // ১. Coil 3 Compose (মূল লাইব্রেরি)
    implementation("io.coil-kt.coil3:coil-compose:3.6.3")

    // ২. ইন্টারনেট থেকে ছবি লোড করার জন্য (Coil 3-তে এটি বাধ্যতামূলক!)
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.6.3")

    // ৩. (ঐচ্ছিক) যদি GIF বা SVG ছবি লোড করতে চাও:
    implementation("io.coil-kt.coil3:coil-gif:3.6.3")
    implementation("io.coil-kt.coil3:coil-svg:3.6.3")

    // Ktor Client Dependencies
    val ktorVersion = "3.0.1"
    implementation("io.ktor:ktor-client-core:$ktorVersion")
    implementation("io.ktor:ktor-client-cio:$ktorVersion")
    implementation("io.ktor:ktor-client-content-negotiation:$ktorVersion")
    implementation("io.ktor:ktor-serialization-kotlinx-json:$ktorVersion")

    // Media3 Dependencies
    val media3Version = "1.11.1"

    // Main Engine
    implementation("androidx.media3:media3-exoplayer:$media3Version")

    // ২. Jetpack Compose UI-এর জন্য (Material 3 রেডিমেড প্লেয়ার ও বাটনসহ)
    implementation("androidx.media3:media3-ui-compose-material3:$media3Version")
}