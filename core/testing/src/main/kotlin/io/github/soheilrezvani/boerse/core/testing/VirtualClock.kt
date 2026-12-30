package io.github.soheilrezvani.boerse.core.testing

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineScheduler
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class VirtualClock(private val scheduler: TestCoroutineScheduler) : Clock() {

    override fun getZone(): ZoneId? = ZoneOffset.UTC

    override fun withZone(p0: ZoneId?): Clock = this

    override fun instant(): Instant? = Instant.ofEpochMilli(scheduler.currentTime)
}
