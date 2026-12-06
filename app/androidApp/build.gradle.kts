import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}
dependencies {
    implementation(project(":app:shared"))

    implementation(libs.androidx.activity.compose)

    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)
}

// developer-only switches, read from the untracked local.properties
val localProperties =
    Properties().apply {
        rootProject
            .file("local.properties")
            .takeIf { it.exists() }
            ?.inputStream()
            ?.use { load(it) }
    }

android {
    namespace = "com.staryo.campusmews"
    compileSdk =
        libs.versions.android.compileSdk
            .get()
            .toInt()

    defaultConfig {
        applicationId = "com.staryo.campusmews"
        minSdk =
            libs.versions.android.minSdk
                .get()
                .toInt()
        targetSdk =
            libs.versions.android.targetSdk
                .get()
                .toInt()
        versionCode = 1
        versionName = "1.0"
    }
    localProperties.getProperty("campusmews.release.storeFile")?.let { path ->
        signingConfigs.create("release") {
            storeFile = file(path)
            storePassword = localProperties.getProperty("campusmews.release.storePassword")
            keyAlias = localProperties.getProperty("campusmews.release.keyAlias")
            keyPassword = localProperties.getProperty("campusmews.release.keyPassword")
        }
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        debug {
            // campusmews.serverUrl=http://<laptop ip>:8080 reaches a laptop on the same hotspot; the emulator's default otherwise
            buildConfigField("String", "SERVER_URL", "\"${localProperties.getProperty("campusmews.serverUrl", "http://10.0.2.2:8080")}\"")
            // campusmews.fixedLocation=true: stand beside Labtek V wherever you are
            buildConfigField("boolean", "FIXED_LOCATION", localProperties.getProperty("campusmews.fixedLocation", "false"))
        }
        release {
            buildConfigField("String", "SERVER_URL", "\"https://campusmews.aryowisanggeni.com\"")
            buildConfigField("boolean", "FIXED_LOCATION", "false")
            signingConfig = signingConfigs.findByName("release")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}
