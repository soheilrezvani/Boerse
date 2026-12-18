package io.github.soheilrezvani.boerse.core.testing

import io.github.soheilrezvani.boerse.core.domain.dispatcher.DispatcherProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher

class TestDispatcherProvider(
    val testDispatcher: TestDispatcher = StandardTestDispatcher(),
) : DispatcherProvider {
    override val default = testDispatcher
    override val io = testDispatcher
    override val main = testDispatcher
}
