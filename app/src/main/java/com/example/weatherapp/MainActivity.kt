package com.example.weatherapp

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.weatherapp.ui.theme.WeatherAppTheme
import java.util.Locale

class MainActivity : ComponentActivity() {

    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeatherAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) {  innerPadding ->
                      AppNavHost()
                }
            }
        }
    }

}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavHost(){
    val viewModel: com.example.weatherapp.weather.presentation.WeatherViewModel = viewModel()
    val navController= rememberNavController()
    val context=LocalContext.current
    var city by remember {
        mutableStateOf("")
    }
    NavHost(
        navController = navController,
        startDestination = "splash_screen"
    ){
        composable("splash_screen"){
            _root_ide_package_.com.example.weatherapp.weather.presentation.SplashScreen(
                navController
            )
        }
        composable("weather_screen"){
            _root_ide_package_.com.example.weatherapp.weather.presentation.WeatherScreen(
                viewModel,
                onOpenMap = {
                    navController.navigate("map_screen")
                })
        }
        composable("map_screen"){
            _root_ide_package_.com.example.weatherapp.weather.presentation.MapScreen(
                onSelectLocation = { lat, lng ->
                    val placeName = getAddressFromLatLng(
                        context = context,
                        lat = lat,
                        lng = lng
                    )
                    if (placeName != null) {
                        city = placeName
                        viewModel.getWeather(city)
                    }
                    navController.popBackStack("weather_screen", inclusive = true)
                    navController.navigate("weather_screen")
                })
        }
    }
}
fun getAddressFromLatLng(context: Context,lat: Double,lng: Double): String?{
    return try {
        val geocoder= Geocoder(context, Locale.getDefault())
        val address=geocoder.getFromLocation(lat,lng,1)
        if(!address.isNullOrEmpty()){
            val address=address[0]
            val city=address.locality
            val subAdmin=address.subAdminArea
            val admin=address.adminArea
            val country=address.countryName
             city?:subAdmin?:admin?:country
        }else{
            null
        }
    }catch (e: Exception){
        e.printStackTrace()
        null
    }
}