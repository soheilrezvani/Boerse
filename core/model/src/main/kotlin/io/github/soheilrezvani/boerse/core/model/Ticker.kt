package io.github.soheilrezvani.boerse.core.model

import java.time.Instant


public data class Ticker(val assetId: AssetId, val price: Price, val sequence: Long, val time: Instant)
