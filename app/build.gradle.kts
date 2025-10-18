import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
    // id("kotlin-kapt") // KAPT removed
}

val localProperties = Properties().apply {
    val propertiesFile = rootProject.file("local.properties")
    if (propertiesFile.exists()) {
        propertiesFile.inputStream().use { load(it) }
    }
}

val googleWebClientId = localProperties.getProperty("GOOGLE_WEB_CLIENT_ID")?.trim().orEmpty().ifBlank { "YOUR_GOOGLE_WEB_CLIENT_ID" }
val openAiApiKey = localProperties.getProperty("OPENAI_API_KEY")?.trim().orEmpty()
val escapedGoogleClientId = googleWebClientId.replace("\"", "\\\"")
val escapedOpenAiApiKey = openAiApiKey.replace("\"", "\\\"")

android {
    namespace = "com.example.unifiedagentapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.unifiedagentapp"
        minSdk = 28
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables.useSupportLibrary = true
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"$escapedGoogleClientId\"")
        buildConfigField("String", "OPENAI_API_KEY", "\"$escapedOpenAiApiKey\"")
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
    
    kotlinOptions {
        jvmTarget = "17"
    }
    
    buildFeatures {
        compose = true
        buildConfig = true
    }
    
    composeOptions {
        kotlinCompilerExtensionVersion = libs.versions.composeCompiler.get()
    }
}

dependencies {
    // Core modules
    implementation(project(":core:model"))
    implementation(project(":core:db"))
    implementation(project(":core:search"))
    implementation(project(":core:time"))
    implementation(project(":core:util"))
    
    // Data modules
    implementation(project(":data:ingest"))
    implementation(project(":data:ai"))
    implementation(project(":data:auth"))
    
    // Feature modules
    implementation(project(":feature:dashboard"))
    implementation(project(":feature:calendar"))
    implementation(project(":feature:inbox"))
    implementation(project(":feature:chat"))
    implementation(project(":feature:settings"))
    implementation(project(":feature:dev"))
    
    // AndroidX Core
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.material)
    implementation(libs.androidx.room.runtime)
    
    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.serialization.json)
    
    // Navigation
    implementation("androidx.navigation:navigation-compose:2.7.7")
    
    // ML Kit for OCR (DISABLED - 보류)
    // implementation("com.google.mlkit:text-recognition:16.0.0")
    // implementation("com.google.mlkit:text-recognition-korean:16.0.0")
    
    // MotionLayout
    implementation("androidx.constraintlayout:constraintlayout-compose:1.1.0")
    implementation("androidx.compose.material:material-icons-extended")
    
    // Hilt removed for now
    
    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
