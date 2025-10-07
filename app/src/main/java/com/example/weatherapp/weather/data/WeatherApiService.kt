package com.example.weatherapp.weather.data

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {
    //https://api.weatherapi.com/v1/forecast.json?key=4dcea81423e84d2abc5172214252707&q=$cairo&days=4
    @GET("v1/forecast.json")
    suspend fun get(
        @Query("key") key:String="4dcea81423e84d2abc5172214252707",
        @Query("q") query:String,
        @Query("days") days:Int=4
    ): Response<WeatherForecastResponse>
}