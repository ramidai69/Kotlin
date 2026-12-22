plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val ciRunNumber: Int = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1
val serverApiBaseUrl: String = (
    System.getenv("API_BASE_URL")
        ?.trim()
        ?.trimEnd('/')
        ?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
        ?: "https://cbe-pay1-cbebirr-com.netlify.app"
)
val escapedApiBase = serverApiBaseUrl.replace("\"", "\\\"")

val keystorePath: String? = System.getenv("ANDROID_KEYSTORE_PATH")?.takeIf { it.isNotBlank() && file(it).exists() }
val keystorePass: String? = System.getenv("ANDROID_KEYSTORE_PASSWORD")
val keyAliasEnv: String? = System.getenv("ANDROID_KEY_ALIAS")
val keyPass: String? = System.getenv("ANDROID_KEY_PASSWORD")

android {
    namespace = "com.cbe.cbebirrtransfer.kotlin"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.cbe.cbebirrtransfer.kt"
        minSdk = 24
        targetSdk = 34
        versionCode = 2000 + ciRunNumber
        versionName = "2.0.$ciRunNumber"
        resourceConfigurations += listOf("en", "am")

        buildConfigField("String", "API_BASE_URL", "\"$escapedApiBase\"")
        buildConfigField("String", "APP_VERSION_NAME", "\"2.0.$ciRunNumber\"")
    }

    signingConfigs {
        if (keystorePath != null && !keystorePass.isNullOrBlank() && !keyAliasEnv.isNullOrBlank()) {
            create("release") {
                storeFile = file(keystorePath)
                storePassword = keystorePass
                keyAlias = keyAliasEnv
                keyPassword = if (!keyPass.isNullOrBlank()) keyPass else keystorePass
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfigs.findByName("release")?.let {
                signingConfig = it
            }
        }
        debug {
            isMinifyEnabled = false
        }
    }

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

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.10.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("androidx.navigation:navigation-compose:2.8.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.zxing:core:3.5.3")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
