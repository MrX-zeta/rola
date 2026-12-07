import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.luis.rola"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.luis.rola"
        minSdk = 30
        targetSdk = 37
        versionCode = 2
        versionName = "1.0.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Llave de release fuera del repositorio (INV-03): sin keystore.properties, release queda sin firmar.
    // -Prola.firma=<ruta> solo para probar este mensaje con un archivo de ejemplo fuera del repositorio.
    val firma = (findProperty("rola.firma") as String?)?.let(::file) ?: rootProject.file("keystore.properties")
    if (firma.exists()) {
        val llave = Properties().apply { firma.inputStream().use { load(it) } }
        // Solo los nombres de lo que falta: ningún valor llega al mensaje.
        val faltan = listOf("storeFile", "storePassword", "keyAlias", "keyPassword").filter { llave.getProperty(it).isNullOrBlank() }
        check(faltan.isEmpty()) { "${firma.name}: falta ${faltan.joinToString(", ")}" }
        signingConfigs.create("release") {
            storeFile = rootProject.file(llave.getProperty("storeFile"))
            storePassword = llave.getProperty("storePassword")
            keyAlias = llave.getProperty("keyAlias")
            keyPassword = llave.getProperty("keyPassword")
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("release")
            proguardFiles("proguard-rules.pro")
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
        // Como release pero con la llave de depuración: para juzgar la fluidez (DEC-28 `fluidez`).
        create("perfil") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += "release"
            isDebuggable = false
            isProfileable = true
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true // la versión de Ajustes sale de aquí (FR-053)
    }
}

// Esquema de Room en git para revisar y migrar (research §2).
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.session)
    implementation(libs.coil.compose)
    implementation(libs.androidx.palette)
    implementation(libs.reorderable)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}