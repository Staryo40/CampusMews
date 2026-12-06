package com.staryo.campusmews

import com.staryo.campusmews.di.serverModule
import com.staryo.campusmews.feature.account.service.AccountService
import com.staryo.campusmews.feature.seed.rule.seedCatalogOf
import com.staryo.campusmews.feature.seed.service.SeedCatalogService
import com.staryo.campusmews.feature.seed.service.SeedResult
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import java.nio.file.Path
import kotlin.io.path.readBytes
import kotlin.io.path.readText
import kotlin.system.exitProcess

// ./gradlew :server:seedCatalog --args="<seed.json> <Data folder> [avatar image]", with the server's .env
fun main(args: Array<String>) {
    if (args.size !in 2..3) {
        System.err.println("Usage: seedCatalog <seed.json> <Data folder> [avatar image]")
        exitProcess(2)
    }
    val paths = args.map { Path.of(it) }
    val (catalogFile, dataDir) = paths
    val avatar = paths.getOrNull(2)?.readBytes()
    val koin = startKoin { modules(serverModule) }.koin
    val result = koin.get<SeedCatalogService>().seed(seedCatalogOf(catalogFile.readText()), { dataDir.resolve(it).readBytes() }, ::println)
    if (result is SeedResult.Seeded && avatar != null) {
        koin.get<AccountService>().setAvatar(result.userId, avatar)
    }
    stopKoin()

    when (result) {
        SeedResult.NeedsModel -> {
            System.err.println("The seed needs the real model: add an artifact/ folder or set ARTIFACT_DIR")
            exitProcess(1)
        }

        SeedResult.AlreadySeeded -> {
            System.err.println("Already seeded: the campusmews account exists. Reset the database to seed again.")
            exitProcess(1)
        }

        is SeedResult.Seeded -> {
            for (skip in result.skipped) {
                println("skipped ${skip.path}: ${skip.reason}")
            }
            println("Seeded ${result.cats} cats from ${result.photos} photos; skipped ${result.skipped.size}")
        }
    }
}
