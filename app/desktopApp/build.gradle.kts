import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import java.util.Properties

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(project(":app:shared"))

    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutinesSwing)

    implementation(libs.compose.uiToolingPreview)
}

val localProperties =
    Properties().apply {
        rootProject
            .file("local.properties")
            .takeIf { it.exists() }
            ?.inputStream()
            ?.use { load(it) }
    }

tasks.withType<JavaExec>().configureEach {
    systemProperty("campusmews.serverUrl", localProperties.getProperty("campusmews.serverUrl", "http://localhost:8080"))
}

tasks.register<JavaExec>("runGallery") {
    group = "application"
    description = "Opens the component gallery"
    mainClass = "com.staryo.campusmews.gallery.GalleryMainKt"
    classpath = sourceSets.main.get().runtimeClasspath
}

compose.desktop {
    application {
        mainClass = "com.staryo.campusmews.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb, TargetFormat.Rpm)
            packageName = "CampusMews"
            packageVersion = "1.0.0"
            // the desktop sign-in waits for the browser on its own small server
            modules("java.instrument", "java.management", "java.net.http", "java.prefs", "jdk.httpserver", "jdk.unsupported")

            linux {
                iconFile.set(project.file("src/main/resources/icon.png"))
                shortcut = true
            }
            macOS {
                iconFile.set(project.file("icons/icon.icns"))
                bundleID = "com.staryo.campusmews"
            }
            windows {
                iconFile.set(project.file("icons/icon.ico"))
                menu = true
                shortcut = true
                upgradeUuid = "8b1f3c52-6e0a-4d7b-9a35-2c4e1f7d9b60"
            }
        }
    }
}
