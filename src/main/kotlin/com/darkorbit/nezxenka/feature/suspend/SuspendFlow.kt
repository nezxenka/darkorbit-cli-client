package com.darkorbit.nezxenka.feature.suspend

import com.darkorbit.nezxenka.feature.Future

interface SuspendFlow {
    fun <T> getFuture(): Future<T>
    fun <T> schedule(future: Future<T>)
}