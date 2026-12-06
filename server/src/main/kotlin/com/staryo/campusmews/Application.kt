package com.staryo.campusmews

import com.staryo.campusmews.config.AppVersionConfig
import com.staryo.campusmews.config.AuthConfig
import com.staryo.campusmews.di.serverModule
import com.staryo.campusmews.feature.sample.rule.sampleJournalOf
import com.staryo.campusmews.feature.sample.service.SampleJournalService
import com.staryo.campusmews.feature.zone.service.MapService
import com.staryo.campusmews.plugin.configureAppVersionCheck
import com.staryo.campusmews.plugin.configureCors
import com.staryo.campusmews.plugin.configureErrorResponses
import com.staryo.campusmews.plugin.configureRouting
import com.staryo.campusmews.plugin.configureSecurity
import com.staryo.campusmews.plugin.configureSerialization
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import org.koin.core.module.Module
import org.koin.ktor.ext.get
import org.koin.ktor.ext.inject
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

fun main() {
    embeddedServer(
        Netty,
        port = System.getenv("PORT")?.toInt() ?: 8080,
        host = "0.0.0.0",
        module = { module(loadZones = true, seedSample = true, minAppVersion = AppVersionConfig.fromEnvironment().minimum) },
    ).start(wait = true)
}

private const val ZONES_RESOURCE = "zones.geojson"
private const val SAMPLE_FOLDER = "sample"

fun Application.module(
    koinModules: List<Module> = listOf(serverModule),
    loadZones: Boolean = false,
    seedSample: Boolean = false,
    minAppVersion: Int = 1,
) {
    install(Koin) {
        slf4jLogger()
        modules(koinModules)
    }
    configureCors()
    configureSerialization()
    configureErrorResponses()
    configureAppVersionCheck(minAppVersion)
    configureSecurity()
    configureRouting()
    if (loadZones) loadBundledZones()
    if (seedSample && get<AuthConfig>().mockAuth) seedSampleJournal()
}

private fun Application.loadBundledZones() {
    val mapService by inject<MapService>()
    mapService.loadZones(
        Thread
            .currentThread()
            .contextClassLoader
            .getResource(ZONES_RESOURCE)!!
            .readText(),
    )
}

private fun Application.seedSampleJournal() {
    val sampleJournalService by inject<SampleJournalService>()
    val journal = sampleJournalOf(resourceText("$SAMPLE_FOLDER/journal.json"))

    sampleJournalService.seedIfMissing(journal, { file -> resourceBytes("$SAMPLE_FOLDER/$file") })
}

private fun resourceText(path: String): String = resourceBytes(path).decodeToString()

private fun resourceBytes(path: String): ByteArray =
    Thread
        .currentThread()
        .contextClassLoader
        .getResource(path)!!
        .readBytes()
