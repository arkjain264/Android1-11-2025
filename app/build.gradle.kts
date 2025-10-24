import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("kotlin-kapt") // Or "com.google.devtools.ksp" for KSP
    id("com.google.dagger.hilt.android")
}


// 🔐 Load local.properties
val localProps = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) load(FileInputStream(file))
}



        android {
    namespace = "com.example.byosync_merchant"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.byosync_merchant"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // --- Custom Build Config (sensitive values) ---
        buildConfigField("String", "API_BASE_URL", "\"${localProps["API_BASE_URL"] ?: ""}\"")
        buildConfigField("String", "CLOUDINARY_API_KEY", "\"${localProps["CLOUDINARY_API_KEY"] ?: ""}\"")
        buildConfigField("String", "CLOUDINARY_API_SECRET", "\"${localProps["CLOUDINARY_API_SECRET"] ?: ""}\"")
        buildConfigField("String", "HMAC_SECRET_KEY", "\"${localProps["HMAC_SECRET_KEY"] ?: ""}\"")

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
        compose = true
        buildConfig = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.4"
    }


}

dependencies {
    implementation(libs.androidx.appcompat)

    implementation(libs.androidx.datastore.preferences)

    implementation(libs.androidx.security.crypto)

    implementation(libs.accompanist.swiperefresh)

    implementation(libs.cloudinary.android)
// ✅ use latest version

    implementation(libs.coil.compose) // Use the latest version


    implementation(libs.androidx.compose.material.icons.extended)


    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.androidx.camera.video)


    implementation(libs.accompanist.permissions)


    implementation(libs.androidx.navigation.compose)


    implementation(libs.timber)


    // Retrofit
    implementation(libs.retrofit)

    // Gson Converter
    implementation(libs.converter.gson)

    // OkHttp Logging Interceptor
    implementation(libs.logging.interceptor)


    // Hilt Core
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler) // Use ksp for KSP

    // Hilt for Jetpack Compose Navigation
    implementation(libs.androidx.hilt.navigation.compose)


    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}