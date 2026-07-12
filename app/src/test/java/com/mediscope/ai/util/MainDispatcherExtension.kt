package com.mediscope.ai.util

import com.mediscope.ai.core.common.DispatcherProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.extension.AfterEachCallback
import org.junit.jupiter.api.extension.BeforeEachCallback
import org.junit.jupiter.api.extension.ExtensionContext

/**
 * JUnit5 extension that swaps `Dispatchers.Main` for a [StandardTestDispatcher]
 * around each test, so ViewModels using `viewModelScope` are testable.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherExtension(
    val dispatcher: CoroutineDispatcher = UnconfinedTestDispatcher(),
) : BeforeEachCallback, AfterEachCallback {

    override fun beforeEach(context: ExtensionContext?) = Dispatchers.setMain(dispatcher)

    override fun afterEach(context: ExtensionContext?) = Dispatchers.resetMain()
}

/** A [DispatcherProvider] backed by a single test dispatcher. */
@OptIn(ExperimentalCoroutinesApi::class)
class TestDispatcherProvider(private val dispatcher: CoroutineDispatcher) : DispatcherProvider {
    override val main = dispatcher
    override val io = dispatcher
    override val default = dispatcher
}
