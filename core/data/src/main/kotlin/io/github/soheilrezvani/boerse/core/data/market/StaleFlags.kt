package io.github.soheilrezvani.boerse.core.data.market

import io.github.soheilrezvani.boerse.core.model.AssetId
import io.github.soheilrezvani.boerse.core.model.MarketPrice
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.transformLatest
import java.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

import kotlin.time.Duration.Companion.seconds
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
internal fun Flow<Map<AssetId, ReceivedTick>>.withStaleFlags(
    clock: Clock,
    staleAfter: Duration = 15.seconds,
): Flow<Map<AssetId, MarketPrice>> = transformLatest { received ->
    while (true) {
        val now = clock.instant()
        emit(received.mapValues { [_, tick] -> MarketPrice(tick.ticker, isStale = tick.ageAt(now) >= staleAfter) })

        val nextStaleIn = received.values
            .map { staleAfter - it.ageAt(now) }
            .filter { it.isPositive() }
            .minOrNull() ?: return@transformLatest
        delay(nextStaleIn)
    }
}

private fun ReceivedTick.ageAt(now: Instant): Duration =
    (now.toEpochMilli() - receivedAt.toEpochMilli()).milliseconds
