package com.example.qalmy

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

interface MyQuranApi {
    @GET("v2/sholat/kota/semua")
    suspend fun getAllCities(): CityResponse

    @GET("v2/sholat/jadwal/{cityId}/{year}/{month}/{day}")
    suspend fun getPrayerSchedule(
        @Path("cityId") cityId: String,
        @Path("year") year: Int,
        @Path("month") month: Int,
        @Path("day") day: Int
    ): PrayerResponse
}

data class CityResponse(val status: Boolean, val data: List<City>)
data class City(val id: String, val lokasi: String)

data class PrayerResponse(val status: Boolean, val data: PrayerData)
data class PrayerData(val id: String, val lokasi: String, val daerah: String, val jadwal: Jadwal)
data class Jadwal(
    val subuh: String,
    val dzuhur: String,
    val ashar: String,
    val maghrib: String,
    val isya: String,
    val date: String
)

object RetrofitClient {
    private const val BASE_URL = "https://api.myquran.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    val instance: MyQuranApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MyQuranApi::class.java)
    }
}