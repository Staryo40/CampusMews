package com.staryo.campusmews.feature.common.route

import io.ktor.server.application.ApplicationCall
import io.ktor.server.plugins.NotFoundException
import kotlin.uuid.Uuid

fun idOf(
    call: ApplicationCall,
    name: String,
): Uuid = Uuid.parseOrNull(call.parameters[name].orEmpty()) ?: throw NotFoundException()
