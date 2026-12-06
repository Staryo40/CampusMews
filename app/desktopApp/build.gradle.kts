import org.jetbrains.compose.desktop.application.dsl.TargetFormat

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
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "com.staryo.campusmews"
            packageVersion = "1.0.0"
            // the desktop sign-in waits for the browser on its own small server
            modules("jdk.httpserver")

            linux {
                iconFile.set(project.file("src/main/resources/icon.png"))
            }
            windows {
                iconFile.set(project.file("icons/icon.ico"))
            }
        }
    }
}
