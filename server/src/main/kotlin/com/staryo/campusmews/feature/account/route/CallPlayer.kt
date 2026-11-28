package com.staryo.campusmews.feature.account.route

import io.ktor.server.application.ApplicationCall
import io.ktor.server.auth.principal
import kotlin.uuid.Uuid

fun playerIdOf(call: ApplicationCall): Uuid = call.principal<PlayerPrincipal>()!!.userId

fun viewerIdOf(call: ApplicationCall): Uuid? = call.principal<PlayerPrincipal>()?.userId
