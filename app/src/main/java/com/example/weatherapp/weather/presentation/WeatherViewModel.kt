package com.example.weatherapp.weather.presentation

import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.weather.data.NetworkResponse
import com.example.weatherapp.weather.data.WeatherForecastResponse
import com.example.weatherapp.weather.data.WeatherRepository
import kotlinx.coroutines.launch

class WeatherViewModel: ViewModel() {


     private var _weatherResponse by mutableStateOf<NetworkResponse<WeatherForecastResponse>>(
         NetworkResponse.Idle
     )

    val weatherResponse: State<NetworkResponse<WeatherForecastResponse>>
          = derivedStateOf { _weatherResponse }

    var isHandelLocation by mutableStateOf(true)
    var isMassgeToasted  by mutableStateOf(false)



    val repo= WeatherRepository()

      fun getWeather(query:String) {
          _weatherResponse= NetworkResponse.Loading
         viewModelScope.launch {
             try{
                 val response=repo.getWeatherFromApi(query)
                 if(response.isSuccessful){
                     response.body()?.let {
                         _weatherResponse= NetworkResponse.Success(data =  it)
                     }
                 }else{
                     _weatherResponse= NetworkResponse.Failed("failed to load data")
                 }

             }catch (e: Exception){
                 _weatherResponse= NetworkResponse.Failed("failed to load data")
             }
         }
    }


}