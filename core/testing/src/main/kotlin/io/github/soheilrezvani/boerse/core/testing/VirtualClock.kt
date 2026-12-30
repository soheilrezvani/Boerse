package io.github.soheilrezvani.boerse.core.testing

import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineScheduler

@OptIn(ExperimentalCoroutinesApi::class)
class VirtualClock(private val scheduler: TestCoroutineScheduler) : Clock() {

    override fun getZone(): ZoneId? = ZoneOffset.UTC

    override fun withZone(p0: ZoneId?): Clock = this

    override fun instant(): Instant? = Instant.ofEpochMilli(scheduler.currentTime)
}
