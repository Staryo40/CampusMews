plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.ktor)
    alias(libs.plugins.kotlinSerialization)
}

group = "com.staryo.campusmews"
version = "1.0.0"
application {
    mainClass = "com.staryo.campusmews.ApplicationKt"
    applicationDefaultJvmArgs = listOf("-Duser.timezone=UTC")
}

// the server and its tools read the same .env from the repo root; runMock reads .env.mock instead
fun JavaExec.useDotEnv(fileName: String = ".env") {
    workingDir = rootProject.projectDir
    val envFile = rootProject.file(fileName)
    if (envFile.exists()) {
        envFile
            .readLines()
            .filter { it.isNotBlank() && !it.startsWith("#") && "=" in it }
            .forEach { line ->
                val (key, value) = line.split("=", limit = 2)

                environment(key.trim(), value.trim())
            }
    }
}

tasks.named<JavaExec>("run") {
    useDotEnv()
}

tasks.register<JavaExec>("runMock") {
    group = "application"
    description = "Runs the server with the mock setup in .env.mock: no accounts, keys or models needed."
    mainClass = application.mainClass
    classpath = sourceSets["main"].runtimeClasspath
    jvmArgs(application.applicationDefaultJvmArgs)
    useDotEnv(".env.mock")
}

tasks.register<JavaExec>("seedCatalog") {
    group = "application"
    description = "Loads the profiled cats from a seed.json export."
    mainClass = "com.staryo.campusmews.SeedCatalogKt"
    classpath = sourceSets["main"].runtimeClasspath
    jvmArgs("-Duser.timezone=UTC")
    useDotEnv()
}

tasks.register<JavaExec>("backfillThumbs") {
    group = "application"
    description = "Makes the missing thumbnails of stored photos."
    mainClass = "com.staryo.campusmews.BackfillThumbsKt"
    classpath = sourceSets["main"].runtimeClasspath
    useDotEnv()
}

dependencies {
    api(project(":core"))
    implementation(libs.logback)
    implementation(libs.ktor.serverCore)
    implementation(libs.ktor.serverNetty)
    implementation(libs.ktor.serverAuth)
    implementation(libs.ktor.serverAuthJwt)
    implementation(libs.ktor.serverContentNegotiation)
    implementation(libs.ktor.serializationKotlinxJson)
    implementation(libs.ktor.serverStatusPages)
    implementation(libs.ktor.serverCors)
    implementation(libs.exposed.core)
    implementation(libs.exposed.jdbc)
    implementation(libs.exposed.kotlinDatetime)
    implementation(libs.exposed.json)
    implementation(libs.flyway.core)
    implementation(libs.flyway.postgresql)
    implementation(libs.postgresql)
    implementation(libs.hikari)
    implementation(libs.onnxruntime)
    implementation(libs.metadata.extractor)
    implementation(libs.koin.ktor)
    implementation(libs.koin.loggerSlf4j)
    implementation(libs.google.apiClient)
    implementation(libs.aws.s3) {
        exclude(group = "software.amazon.awssdk", module = "netty-nio-client")
        exclude(group = "software.amazon.awssdk", module = "apache-client")
    }
    implementation(libs.aws.urlConnectionClient)
    testImplementation(libs.ktor.serverTestHost)
    testImplementation(libs.kotlin.testJunit)
    testImplementation(libs.testcontainers.postgresql)
}
