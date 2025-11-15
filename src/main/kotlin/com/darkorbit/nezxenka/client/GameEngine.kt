package com.darkorbit.nezxenka.client

import com.darkorbit.ProtocolPacket
import com.darkorbit.nezxenka.Scheduler
import com.darkorbit.nezxenka.client.auth.AuthenticationProvider
import com.darkorbit.nezxenka.client.network.NetworkLayer
import com.darkorbit.nezxenka.context
import com.darkorbit.nezxenka.feature.annotations.SystemEvents
import com.darkorbit.nezxenka.feature.waitMs
import com.darkorbit.nezxenka.metaplugins.proxy.ProxyModule
import com.darkorbit.nezxenka.optionalContext
import com.darkorbit.nezxenka.protocol.Factory

class GameEngine() {
    private val authentication: AuthenticationProvider by context
    private val scheduler: Scheduler by context
    private val proxy: ProxyModule? by optionalContext
    val userIdAndSid get() = authentication.run { "$userID|$sessionID" }
    var network: NetworkLayer = NetworkLayer(); private set
    var state: State = State.NOT_CONNECTED

    enum class State {
        NOT_CONNECTED, NO_LOGIN, DESTROYED, NORMAL, REPAIRING, TRAVELING, ESCAPING, STOPED
    }

    fun connect() {
        try {
            state = State.NOT_CONNECTED
            network.onDisconnect = {}
            network.close()
            network = NetworkLayer(authentication.address, proxy)
            network.onPackageHandler = scheduler::handleEvent
            network.onDisconnect = { handleEvent(SystemEvents.ON_DISCONNECT) }
            handleEvent(SystemEvents.ON_CONNECT)
        } catch (e: Exception) {
            e.printStackTrace()
            handleEvent(SystemEvents.ON_DISCONNECT)
        }
    }

    fun disconnect() {
        proxy?.releaseProxy()
        network.close()
        state = State.STOPED
    }

    suspend fun reconnect(reconnectInMs: Long = 0, keepProxy: Boolean = false) {
        network.close()
        if (reconnectInMs > 0) {
            if (!keepProxy) proxy?.releaseProxy()
            network.close()
            state = State.STOPED
            waitMs(reconnectInMs)
        }
        state = State.NOT_CONNECTED
    }

    fun handleEvent(event: String, body: String = "") = scheduler.handleEvent(event, body)

    fun cancelWaitMs(interruptKey: String, body: (()->Exception)?=null) = scheduler.cancelWaitMs(interruptKey, body)

    inline fun <reified T : ProtocolPacket> send(noinline changes: T.() -> Unit) {
        val data = Factory.build(T::class).also { changes.invoke(it) }
        network.send(data)
    }
}
