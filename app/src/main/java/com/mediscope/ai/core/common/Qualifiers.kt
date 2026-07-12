package com.mediscope.ai.core.common

import javax.inject.Qualifier

/** Marks the provider Hilt should bind as the active [HealthContentProvider]. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ActiveProvider

/** Marks the offline fallback provider used when the active one has no data. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class FallbackProvider

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DefaultDispatcher
