package liacake.carpedivem.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import liacake.carpedivem.data.api.YgoApiService
import liacake.carpedivem.data.db.CardDao
import liacake.carpedivem.data.db.DeckDao
import liacake.carpedivem.data.db.YgoDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ygo_prefs")

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    @Provides @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl("https://db.ygoprodeck.com/api/v7/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    @Provides @Singleton
    fun provideYgoApiService(retrofit: Retrofit): YgoApiService =
        retrofit.create(YgoApiService::class.java)

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): YgoDatabase =
        Room.databaseBuilder(context, YgoDatabase::class.java, "ygo.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides @Singleton
    fun provideCardDao(db: YgoDatabase): CardDao = db.cardDao()

    @Provides @Singleton
    fun provideDeckDao(db: YgoDatabase): DeckDao = db.deckDao()

    @Provides @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        context.dataStore
}
