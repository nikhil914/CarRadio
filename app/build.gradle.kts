plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.nik.carradio"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.nik.carradio"
        // Head units in the field run Android 6 – 13; 21 keeps even very old units installable.
        minSdk = 21
        // Google Play has required API 36 for new apps and updates since 31 August 2026.
        targetSdk = 36
        versionCode = 24
        versionName = "1.7.1"
    }

    // github: sideload build from GitHub Releases, with the in-app updater and the developer tools.
    // play: Google Play build. Play updates it, so no self-updater, no install or all-packages
    // permission, and no firmware upload or Radio-key proxy (a separate system-app replacement).
    flavorDimensions += "store"
    productFlavors {
        create("github") {
            dimension = "store"
            isDefault = true
            buildConfigField("boolean", "SIDELOAD", "true")
        }
        create("play") {
            dimension = "store"
            // Play package, fixed for ever after the first upload. The github build keeps
            // com.nik.carradio so installed copies, the updater and the Radio-key proxy still work.
            applicationId = "com.redbrickdev.carradio"
            // Play's automatic protection needs API 24+. The github build keeps 21 for old units.
            minSdk = 24
            buildConfigField("boolean", "SIDELOAD", "false")
        }
    }

    signingConfigs {
        create("sideload") {
            // Shared debug key committed to the repo so local and CI debug builds install over
            // each other. Public, so published releases are signed with the key from secrets.
            storeFile = rootProject.file("keystore/sideload.jks")
            storePassword = "carradio"
            keyAlias = "carradio"
            keyPassword = "carradio"
        }
        // Release key from CI secrets (also the Play upload key). Without it, github releases
        // fall back to the sideload key and the play release is built unsigned.
        val releaseKeystore = System.getenv("CARRADIO_KEYSTORE_FILE")?.let { file(it) }?.takeIf { it.exists() }
        if (releaseKeystore != null) {
            create("release") {
                storeFile = releaseKeystore
                storePassword = System.getenv("CARRADIO_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("CARRADIO_KEY_ALIAS")
                keyPassword = System.getenv("CARRADIO_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        getByName("debug") {
            signingConfig = signingConfigs.getByName("sideload")
        }
        getByName("release") {
            // R8 on: smaller dex, faster class loading on slow head units. JNI classes
            // (com.android.fmradio.*) are kept by name in proguard-rules.pro.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Signed per flavor below: a build type's key would win over the flavor's.
        }
    }
    productFlavors.getByName("github").signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("sideload")
    // The Play build must never carry the committed sideload key.
    productFlavors.getByName("play").signingConfig = signingConfigs.findByName("release")

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                it.systemProperty("screenshots", project.findProperty("screenshots") ?: "")
                // Robolectric renders are slow and download a 100 MB Android jar: only on request.
                if (project.findProperty("screenshots") == null) it.exclude("**/*ScreenshotTest*")
                it.systemProperty("roborazzi.test.record", "true")
                it.systemProperty("robolectric.pixelCopyRenderMode", "hardware")
                // Maven Central answers HTTP 429 for the large android-all jar; fetch it from Google's Maven Central mirror.
                it.systemProperty("robolectric.dependency.repo.url", "https://maven-central.storage-download.googleapis.com/maven2")
                it.systemProperty("robolectric.dependency.repo.id", "google-maven-central")
                // Full assertion messages in the CI log.
                it.testLogging { exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL; events("failed") }
            }
        }
    }
    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    // Installs the baseline profiles shipped inside Compose on first run (Android 7–8.1 path).
    implementation("androidx.profileinstaller:profileinstaller:1.4.1")
    // QR codes for sending the report without USB. Pure Java, R8 trims it.
    implementation("com.google.zxing:core:3.5.3")
    // MediaSessionCompat: steering-wheel keys + launcher metadata. Lighter than Media3 (no player).
    implementation("androidx.media:media:1.7.0")
    // Folder picker for importing a logo pack (SAF tree URIs).
    implementation("androidx.documentfile:documentfile:1.0.1")
    testImplementation("junit:junit:4.13.2")
    // Real org.json for JVM unit tests (android.jar only has stubs).
    testImplementation("org.json:json:20240303")
    // Screenshot renders of the UI on the JVM (opt-in: -Pscreenshots, see ScreenshotTest).
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("io.github.takahirom.roborazzi:roborazzi:1.39.0")
    testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.39.0")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
