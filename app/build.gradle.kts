plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.parcelize")
}

// The project key. Every APK handed to a person must carry it: a different certificate
// makes Android refuse the update over the installed version.
//
// The keystore and its passwords are never in the repository. CI writes the keystore from the
// PHOTOBEAT_KEYSTORE_BASE64 secret into a file and passes its path as PHOTOBEAT_KEYSTORE_FILE,
// with PHOTOBEAT_STORE_PASSWORD and PHOTOBEAT_KEY_PASSWORD alongside. A local machine can put
// photobeat-release.jks in the root (or keystore/) and set the two passwords in
// ~/.gradle/gradle.properties instead.
val projectKeystore: File? = System.getenv("PHOTOBEAT_KEYSTORE_FILE")
    ?.let { File(it) }?.takeIf { it.exists() }
    ?: rootProject.file("photobeat-release.jks").takeIf { it.exists() }
    ?: rootProject.file("keystore/photobeat-release.jks").takeIf { it.exists() }

val projectStorePassword: String? = System.getenv("PHOTOBEAT_STORE_PASSWORD")
    ?: providers.gradleProperty("photobeat.storePassword").orNull
val projectKeyPassword: String? = System.getenv("PHOTOBEAT_KEY_PASSWORD")
    ?: providers.gradleProperty("photobeat.keyPassword").orNull

android {
    testOptions {
        unitTests.all {
            it.testLogging { showStandardStreams = true }
        }
    }

    namespace = "com.photobeat.app"
    compileSdk = 37
    buildToolsVersion = "37.0.0"
    compileSdkMinor = 1

    defaultConfig {
        applicationId = "com.photobeat.app"
        minSdk = 24
        targetSdk = 36
        versionCode = 7
        versionName = "0.2.5"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        // One stable key for every build handed to a person: a new key would refuse to
        // install over the previous version. Where the key and its passwords come from is
        // described at the top of this file.
        create("photobeat") {
            val keystore = projectKeystore
            if (keystore != null) {
                storeFile = keystore
                storePassword = projectStorePassword ?: ""
                keyAlias = providers.gradleProperty("photobeat.keyAlias").orNull ?: "photobeat"
                keyPassword = projectKeyPassword ?: ""
            }
        }
    }

    buildTypes {
        release {
            // A release build never falls back to the debug key: an APK signed with a
            // different certificate is not an update, it is a package conflict.
            signingConfig = if (projectKeystore != null) signingConfigs.getByName("photobeat") else null
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        debug {
            // The debug build is what the doctor installs, so it is signed with the same key.
            signingConfig = if (projectKeystore != null) {
                signingConfigs.getByName("photobeat")
            } else {
                signingConfigs.getByName("debug")
            }
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources.excludes += setOf("/META-INF/{AL2.0,LGPL2.1}")
    }
}


// Fail loudly instead of producing an unsigned or wrongly signed release APK.
tasks.matching { it.name.startsWith("packageRelease") }.configureEach {
    doFirst {
        if (projectKeystore == null || projectStorePassword.isNullOrEmpty() || projectKeyPassword.isNullOrEmpty()) {
            throw GradleException(
                "Release builds need the project keystore and its two passwords. In CI they come " +
                    "from the PHOTOBEAT_KEYSTORE_BASE64, PHOTOBEAT_STORE_PASSWORD and " +
                    "PHOTOBEAT_KEY_PASSWORD secrets; on a local machine put photobeat-release.jks " +
                    "in the repository root (or keystore/) and set photobeat.storePassword and " +
                    "photobeat.keyPassword in ~/.gradle/gradle.properties. A release signed with " +
                    "any other key will not install over an existing PhotoBeat."
            )
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.12.00")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.activity:activity-compose:1.13.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.1")
    implementation("androidx.core:core-ktx:1.20.0")
    implementation("androidx.datastore:datastore-preferences:1.3.0")
    implementation("androidx.exifinterface:exifinterface:1.4.0")
    implementation("androidx.media3:media3-transformer:1.11.1")
    implementation("androidx.media3:media3-effect:1.11.1")
    implementation("androidx.media3:media3-common:1.11.1")
    implementation("androidx.media3:media3-exoplayer:1.11.1")
    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test:core:1.6.1")
    androidTestImplementation(composeBom)
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
