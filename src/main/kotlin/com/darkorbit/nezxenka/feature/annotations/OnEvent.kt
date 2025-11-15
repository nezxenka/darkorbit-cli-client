package com.darkorbit.nezxenka.feature.annotations

@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.FUNCTION)
annotation class OnEvent(val event: String)
