// Configuración del módulo :app
// Aquí se listan todas las librerías que usa la aplicación
plugins {
    alias(libs.plugins.android.aplicacion)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.hilt)          // Inyección de dependencias
    alias(libs.plugins.ksp)           // Procesador de anotaciones (Room, Hilt)
}

android {
    namespace = "com.pokedex"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.pokedex"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables { useSupportLibrary = true }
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    kotlinOptions { jvmTarget = "1.8" }

    buildFeatures { compose = true }

    composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }

    packaging {
        resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
    }
}

dependencies {
    // --- Jetpack base ---
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)


    // --- Jetpack Compose (UI declarativa) ---
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.navegacion.compose)

    // --- Hilt (inyección de dependencias) ---
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navegacion.compose)

    // --- Retrofit (consumo de API REST) ---
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)      // Convierte JSON → objetos Kotlin
    implementation(libs.okhttp.logging)     // Muestra las peticiones en Logcat
    implementation(libs.gson)

    // --- Room (base de datos local SQLite) ---
    implementation(libs.room.runtime)
    ksp(libs.room.compiler)
    implementation(libs.room.ktx)           // Soporte para coroutines en Room

    // --- Coil (carga de imágenes desde URL) ---
    implementation(libs.coil.compose)

    // --- Coroutines (programación asíncrona) ---
    implementation(libs.coroutines.android)
}
