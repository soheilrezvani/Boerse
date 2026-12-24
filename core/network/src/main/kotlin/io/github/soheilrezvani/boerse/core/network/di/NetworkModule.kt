package io.github.soheilrezvani.boerse.core.network.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.soheilrezvani.boerse.core.domain.market.MarketDataSource
import io.github.soheilrezvani.boerse.core.network.coinbase.CoinbaseSource
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {

    private const val PING_SECONDS = 20L

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .pingInterval(PING_SECONDS, TimeUnit.SECONDS)
            .build()

    @Provides
    @Singleton
    fun provideMarketDataSource(client: OkHttpClient): MarketDataSource = CoinbaseSource(client)
}
