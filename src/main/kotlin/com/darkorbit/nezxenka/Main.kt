package com.darkorbit.nezxenka

import com.darkorbit.nezxenka.client.GameEngine
import com.darkorbit.nezxenka.client.auth.AuthenticationProvider
import com.darkorbit.nezxenka.metaplugins.*
import com.darkorbit.nezxenka.metaplugins.PathTracerModule
import com.darkorbit.nezxenka.metaplugins.proxy.HttpProxyModule
import com.darkorbit.nezxenka.util.ProcessIdentifier

fun main() {
    ProcessIdentifier.check()
    EntitiesDebugUiModule { auth, cont ->
        Scheduler(GameEngine(),
            auth,
            cont,
            LoginModule(LoginModule.Type.UNITY),
            //HttpProxyModule(),
            BasicRepairModule(),
            PingModule(),
            EntitiesModule(),
            MapModule(),
            PathTracerModule(),
            MoveModule(),
        ).start()
    }
}
