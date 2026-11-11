package com.staryo.catgo.feature.admin.route

import com.staryo.catgo.config.AdminConfig
import com.staryo.catgo.feature.account.route.PlayerPrincipal
import com.staryo.catgo.plugin.respondError
import com.staryo.catgo.protocol.error.ErrorCode
import io.ktor.server.application.createRouteScopedPlugin
import io.ktor.server.auth.AuthenticationChecked
import io.ktor.server.auth.principal
import org.koin.ktor.ext.get

val AdminOnly = createRouteScopedPlugin("AdminOnly") {
    val adminConfig = application.get<AdminConfig>()

    on(AuthenticationChecked) { call ->
        val userId = call.principal<PlayerPrincipal>()?.userId
        when {
            userId == null -> call.respondError(ErrorCode.NOT_SIGNED_IN)
            !adminConfig.isAdmin(userId) -> call.respondError(ErrorCode.ADMIN_ONLY)
        }
    }
}
