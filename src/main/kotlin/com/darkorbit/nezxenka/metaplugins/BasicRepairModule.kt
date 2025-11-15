package com.darkorbit.nezxenka.metaplugins

import com.darkorbit.KillScreenPostCommand
import com.darkorbit.KillScreenRepairRequest
import com.darkorbit.nezxenka.client.GameEngine
import com.darkorbit.nezxenka.client.auth.AuthenticationProvider
import com.darkorbit.nezxenka.context
import com.darkorbit.nezxenka.feature.annotations.OnPackage
import com.darkorbit.nezxenka.feature.waitMs

class BasicRepairModule {
    private val gameEngine: GameEngine by context
    private val authentication: AuthenticationProvider by context

    @OnPackage
    private suspend fun mapUpdate(screen: KillScreenPostCommand) {
        waitMs(1000)
        // if(gameEngine.state != GameEngine.State.DESTROYED) return
        gameEngine.send<KillScreenRepairRequest> {
            selection = screen.options[0].repairType
            requestModule = requestModule.apply {
                userID = authentication.userID
                sessionID = authentication.sessionID
                instanceId = authentication.instanceId
                isMiniClient = false
            }
        }
    }
}
