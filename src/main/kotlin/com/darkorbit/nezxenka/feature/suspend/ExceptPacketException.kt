package com.darkorbit.nezxenka.feature.suspend

class ExceptPacketException(val packet: Any) : RuntimeException("Received except packet") {
}