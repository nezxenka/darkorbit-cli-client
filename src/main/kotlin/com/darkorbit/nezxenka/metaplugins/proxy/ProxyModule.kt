package com.darkorbit.nezxenka.metaplugins.proxy

import com.darkorbit.nezxenka.feature.Classifier
import java.io.Closeable
import java.net.InetSocketAddress
import java.nio.channels.AsynchronousSocketChannel

interface ProxyModule : Classifier<ProxyModule> {
    fun performConnect(channel: AsynchronousSocketChannel, address: InetSocketAddress)
    fun degradationReport()
    fun releaseProxy()
    fun ipRestricted()
}