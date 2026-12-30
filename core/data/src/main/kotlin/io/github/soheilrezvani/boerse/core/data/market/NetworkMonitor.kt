package io.github.soheilrezvani.boerse.core.data.market

import kotlinx.coroutines.flow.Flow

internal interface NetworkMonitor {
    val isOnline: Flow<Boolean>
}
