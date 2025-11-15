package com.darkorbit.nezxenka.metaplugins

import com.darkorbit.KeepAlive
import com.darkorbit.StayinAlive
import com.darkorbit.nezxenka.client.GameEngine
import com.darkorbit.nezxenka.context
import com.darkorbit.nezxenka.feature.annotations.Repeat
import com.darkorbit.nezxenka.feature.timePrefix
import com.darkorbit.nezxenka.feature.waitOnPackage

class PingModule {
    private val gameEngine: GameEngine by context
    private var sentKeepAliveTime = System.currentTimeMillis()
    private val pingList = ArrayList<Long>()
    var ping: Double = -1.0; private set

    @Repeat(10_000, true)
    private suspend fun sendKeepAlive() {
        if (gameEngine.state.ordinal < 3 || gameEngine.state == GameEngine.State.STOPED) return
        waitOnPackage<StayinAlive> (timeout = 15000) {
            sentKeepAliveTime = System.currentTimeMillis()
            gameEngine.send<KeepAlive> { MouseClick = Math.random() < 0.7 }
        }
        pingList.add(System.currentTimeMillis() - sentKeepAliveTime)
    }

    @Repeat(60_000)
    private fun watchdog() {
        ping = if (pingList.isEmpty()) -1.0 else pingList.average().apply { pingList.clear() }
        if (gameEngine.state == GameEngine.State.STOPED) return
        if (ping != -1.0) return
        println("[$timePrefix] Watchdog restart - connection stuck")
        gameEngine.connect()
    }

    override fun toString(): String = String.format("%.3f", ping)
}
