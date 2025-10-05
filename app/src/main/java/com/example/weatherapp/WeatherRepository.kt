package com.example.weatherapp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import kotlin.text.get

class WeatherRepository {
    val weatherApiService= Retrofit
        .Builder()
        .baseUrl("https://api.weatherapi.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
      .create(WeatherApiService::class.java)


      suspend fun getWeatherFromApi(query:String)  = withContext(Dispatchers.IO){
        weatherApiService.get(query = query)
    }
}