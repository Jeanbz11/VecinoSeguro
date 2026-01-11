plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "com.example.vecinoseguro"
    compileSdk = 34 // Mantenemos 34 para estabilidad

    defaultConfig {
        applicationId = "com.example.vecinoseguro"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0 Oficial"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)

    // --- CAMBIO CLAVE AQUÍ ---
    // Quitamos 'libs.activity' y ponemos esta versión específica que SÍ funciona con la 34:
    implementation("androidx.activity:activity:1.9.3")
    // -------------------------

    implementation(libs.constraintlayout)
    implementation(libs.firebase.database)
    implementation("com.google.android.gms:play-services-location:21.0.1")
    // Cambia la línea de glide por esta:
    implementation("com.github.bumptech.glide:glide:4.16.0")
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}