package com.suryasakthi.solar.di

import android.content.Context
import androidx.room.Room
import com.google.ai.client.generativeai.GenerativeModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.suryasakthi.solar.data.local.SolarDao
import com.suryasakthi.solar.data.local.SolarDatabase
import com.suryasakthi.solar.data.remote.WeatherApi
import com.suryasakthi.solar.data.repository.SolarRepositoryImpl
import com.suryasakthi.solar.domain.repository.SolarRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideSolarDatabase(@ApplicationContext context: Context): SolarDatabase {
        return Room.databaseBuilder(
            context,
            SolarDatabase::class.java,
            "solar_db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    fun provideSolarDao(db: SolarDatabase): SolarDao = db.solarDao

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideWeatherApi(): WeatherApi {
        return Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/data/2.5/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApi::class.java)
    }

    @Provides
    @Singleton
    fun provideSolarRepository(
        solarDao: SolarDao,
        firestore: FirebaseFirestore,
        weatherApi: WeatherApi
    ): SolarRepository = SolarRepositoryImpl(solarDao, firestore, weatherApi)

    @Provides
    @Singleton
    fun provideGenerativeModel(): GenerativeModel {
        return GenerativeModel(
            modelName = "gemini-1.5-flash",
            apiKey = "AIzaSyA1tXgYmdCq8GRUYUAN8TtNK12QHQnkum0"
        )
    }
}
