package com.example.weatherapp.weather.presentation

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.weatherapp.R
import com.example.weatherapp.weather.data.CurrentWeather
import com.example.weatherapp.weather.data.ForecastDay
import com.example.weatherapp.weather.data.HourInfo
import com.example.weatherapp.weather.data.NetworkResponse
import com.example.weatherapp.weather.data.WeatherForecastResponse
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import java.text.SimpleDateFormat
import java.util.Locale

@ExperimentalMaterial3Api


fun isLocationEnabled(context: Context): Boolean {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
}

@OptIn(ExperimentalMaterial3Api::class)
fun handleLocationRequest(
    context: Context,
    fusedLocationClient: FusedLocationProviderClient,
    viewModel: WeatherViewModel
) {
    if (ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
       ) != PackageManager.PERMISSION_GRANTED||!isLocationEnabled(context)) {

        return
    }
    fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY,null).addOnSuccessListener { location ->
        if (location != null) {
            val cityName = _root_ide_package_.com.example.weatherapp.getAddressFromLatLng(
                context,
                location.latitude,
                location.longitude
            )
            cityName?.let { viewModel.getWeather(it) }
        }else{
            Toast.makeText(context, "Unaple to get location", Toast.LENGTH_SHORT).show()
        }
    }
}
@SuppressLint("SuspiciousIndentation")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(viewModel: WeatherViewModel, onOpenMap: () -> Unit) {


    val keyController= LocalSoftwareKeyboardController.current
    var city by remember {
        mutableStateOf("")
    }

    val context = LocalContext.current
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)


    val hasPermission = remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }
    val prefs = context.getSharedPreferences("weather_prefs", Context.MODE_PRIVATE)
    var askedBefore by remember { mutableStateOf(prefs.getBoolean("asked_before", false)) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission.value = isGranted
        prefs.edit().putBoolean("asked_before",true).apply()
        if (!isGranted) {
            Toast.makeText(context, "Permission Denied", Toast.LENGTH_SHORT).show()
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {

                if(!isLocationEnabled(context)&&hasPermission.value){
                    Toast.makeText(context, "Please enable GPS", Toast.LENGTH_LONG).show()
                    context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                }
                if(isLocationEnabled(context)&&hasPermission.value&&viewModel.isHandelLocation){
                    handleLocationRequest(context, fusedLocationClient, viewModel)
                    Log.d( "test", "WeatherScreen:${viewModel.isHandelLocation} ")
                    viewModel.isHandelLocation=false

                }

                }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }



    LaunchedEffect(hasPermission.value,isLocationEnabled(context) ) {

        val showRationale = ActivityCompat.shouldShowRequestPermissionRationale(
            context as Activity,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
        if(isLocationEnabled(context)&&hasPermission.value&&viewModel.isHandelLocation){
            handleLocationRequest(context, fusedLocationClient, viewModel)
            Log.d( "test", "WeatherScreen:${viewModel.isHandelLocation} ")
            viewModel.isHandelLocation=false

        }
        else if (!askedBefore) {
            launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        } else if (!showRationale) {
            launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
         else {
             if(!viewModel.isMassgeToasted) {
                 Toast.makeText(context, "Location access denied", Toast.LENGTH_SHORT).show()
                 viewModel.isMassgeToasted=true
             }
        }

    }


    Box(
        modifier = Modifier.fillMaxSize()
    ) {


        Image(
            painter = painterResource(R.drawable.background),
            contentDescription = "background image",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds

        )

//
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 25.dp)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                OutlinedTextField(
                    modifier = Modifier.weight(1f) ,
                    value = city,
                    onValueChange = {
                        city =  it
                    },
                    label = {
                        Text(text = "Search for any location")
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                viewModel.getWeather(city)
                                keyController?.hide()
                            }
                        ) {
                            Icon(Icons.Filled.Search, "")
                        }
                    },
                    leadingIcon = {
                        IconButton(
                            onClick = {
                                onOpenMap()
                            }
                        ) {
                            Icon(imageVector = Icons.Filled.LocationOn,
                                contentDescription = "",
//                                modifier =  Modifier.size(45.dp),
//                                tint = Color.Gray
                            )
                        }
                    },
                    singleLine = true
                )


            }



            val result = viewModel.weatherResponse.value
            result?.let {result->
                when (result) {
                    is NetworkResponse.Failed -> {
                        Column(
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Text(
                                text = result.message,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    is NetworkResponse.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .width(100.dp)
                                    .height(100.dp)
                            )
                        }
                    }

                    is NetworkResponse.Success -> {
                        WeatherDetails(result.data)
                    }

                    is NetworkResponse.Idle ->{}
                    else -> null
                }
            }
        }
    }

}




@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherDetails(data: WeatherForecastResponse) {
    val state = rememberBottomSheetScaffoldState()
    var selectedIndex by remember { mutableStateOf(0) }
    val gradient = Brush.linearGradient(
        listOf(
            Color(0xff2e335a),
            Color(0xff45278b)
        )
    )

    BottomSheetScaffold(
        sheetContent = {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(gradient),

                ) {
                Column {
                    Row {
                        AnimatedVisibility(
                            visible = (selectedIndex == 0),
                            enter = slideInHorizontally(
                                initialOffsetX = { -300 },
                                animationSpec = tween(
                                    durationMillis = 400,
                                    easing = LinearEasing
                                )
                            ),
                            exit = slideOutVertically(
                                targetOffsetY = { -300 },
                                animationSpec = tween(
                                    durationMillis = 50,
                                    easing = LinearEasing
                                )
                            )
                        ) {
                            LazyRow(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val hours=data.forecast.forecastDayList.firstOrNull()?.hours
                                hours?.let {
                                    items(hours) {hour->
                                        HourlyForecastItem(hour)
                                    }
                                }

                            }
                        }
                        AnimatedVisibility(
                            visible = (selectedIndex == 1),
                            enter = slideInHorizontally(
                                initialOffsetX = { -300 },
                                animationSpec = tween(
                                    durationMillis = 400,
                                    easing = LinearEasing
                                )
                            ),
                            exit = slideOutVertically(
                                targetOffsetY = { -300 },
                                animationSpec = tween(
                                    durationMillis = 50,
                                    easing = LinearEasing
                                )
                            )
                        ) {
                            LazyRow(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                items(data.forecast.forecastDayList) {forecastDay->
                                    WeeklyForecastItem(
                                        date=forecastDay.date,
                                        min=forecastDay.day.minTempC,
                                        icon =forecastDay.day.condition.icon
                                    )
                                }
                            }
                        }
                    }
                    BottomScreen(current =data.current, forecast =data.forecast.forecastDayList.first())
                }


            }

        },
        modifier = Modifier.padding(horizontal = 16.dp),
        scaffoldState = state,
        sheetPeekHeight = 400.dp,
        sheetDragHandle = {
            TabRow(
                selectedTabIndex = selectedIndex,
                modifier = Modifier,
                contentColor = Color(0xff45278b),//0xff45278b
                containerColor = Color(0xFF2E3062),
                indicator = { tabPosition ->
                    TabRowDefaults.Indicator(
                        Modifier.tabIndicatorOffset(
                            currentTabPosition = tabPosition[selectedIndex]
                        ),
                        color = Color(0xFFD50000)
                    )
                }
            ) {
                Tab(
                    modifier = Modifier,
                    selected = (selectedIndex == 0),
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = {
                        selectedIndex = 0
                    }
                ) {
                    Text(
                        text = "Hourly Forecast",
                        color = Color.White,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(vertical = 16.dp),
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Tab(
                    modifier = Modifier,
                    selected = (selectedIndex == 0),
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = {
                        selectedIndex = 1
                    }
                ) {
                    Text(
                        text = "Weekly Forecast",
                        color = Color.White,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(vertical = 16.dp),
                        fontWeight = FontWeight.SemiBold
                    )
                }

            }
        }

    ) {

        Box(
            modifier = Modifier.fillMaxSize()
        ) {

            Image(
                painter = painterResource(R.drawable.background),
                contentDescription = "background image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds

            )
//            Image(
//                painter = painterResource(R.drawable.house),
//                contentDescription = "house image",
//                modifier = Modifier.fillMaxSize(),
//            )

            Column(
                modifier = Modifier.background(Color.Transparent)
            )  {
                Spacer(modifier = Modifier.padding(top = 16.dp))
                Text(
                    text = data.location.name,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.padding(top = 12.dp))
                Text(
                    text = "${data.current.temperatureC} C",
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.padding(top = 10.dp))
                Text(
                    text = data.current.condition.text,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.padding(top = 8.dp))
                data.forecast.forecastDayList.first().day?.let {
                    Text(
                        text = "H: ${it.maxTempC} L: ${it.minTempC}",
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                }

            }
        }
    }

}

private fun formateTo12Hour(time: String): String{
    val inputFormat= SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    val date= inputFormat.parse(time)
    val outputFormat= SimpleDateFormat("h:aa", Locale.getDefault())
    return outputFormat.format(date?: return "").replace(" "," ")
}
@Composable
fun HourlyForecastItem(hour: HourInfo) {
    Column(
        modifier = Modifier
            .height(180.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(Color(0x3248319d))
            .border(width = 2.dp, color = Color(0x961f1d47), shape = RoundedCornerShape(60.dp))
            .padding(20.dp)
    ) {

        val time=formateTo12Hour(hour.time)
        Text(
            text = time,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            color=Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            textAlign = TextAlign.Center
        )
        AsyncImage(
            model =  "https:${hour.condition.icon}",
            contentDescription = "night rain",
            modifier = Modifier
                .size(50.dp)
                .padding(bottom = 10.dp)
                .align(Alignment.CenterHorizontally)
        )
        Text(
            text = " ${hour.tempC} C",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color=Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp
        )
    }
}
private fun getDayName(dateString: String): String{
    val inputFormat= SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val date= inputFormat.parse(dateString)
    val outputFormat= SimpleDateFormat("EEE", Locale.getDefault())
    return outputFormat.format(date?: return "")
}

@Composable
fun WeeklyForecastItem(min: Double, date: String, icon: String) {
    val dayName=getDayName(date)
    Column(
        modifier = Modifier
            .height(180.dp)
            .width(100.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(Color(0x3248319d))
            .border(width = 2.dp, color = Color(0x961f1d47), shape = RoundedCornerShape(60.dp))
            .padding(20.dp)
    ) {

        Text(
            text = dayName,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            color=Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            textAlign = TextAlign.Center
        )
        AsyncImage(
            model =  "https:$icon",
            contentDescription = "night rain",
            modifier = Modifier
                .size(50.dp)
                .padding(bottom = 10.dp)
                .align(Alignment.CenterHorizontally)
        )
        Text(
            text = " ${min} C",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color=Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp
        )
    }
}



@Composable
fun BottomScreen(current: CurrentWeather, forecast: ForecastDay) {

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            UVScreen(current)
        }
        item {
            SunRise(forecast)
        }
        item {
            WindScreen(current)
        }
        item {
            TemperatureWidget(current)
        }
        item {
            Humidity(current)
        }
        item {
            Visibility(current)
        }
    }
}


@Composable
fun TemperatureWidget(current: CurrentWeather) {
    val gradient= Brush.linearGradient(
        listOf(
            Color(0xff2e335a),
            Color(0xff1c1b33)
        )
    )

    Column(
        modifier = Modifier
            .size(150.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(gradient)
            .padding(top = 20.dp)
            .padding(end = 8.dp, start = 8.dp)
    ) {
        Row(
            modifier = Modifier ,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.tempreture),
                contentDescription = "temperature",
                modifier = Modifier.size(20.dp)
            )
            Text(
                text="FEELS LIKE",
                color=Color(0xff6b6b78),
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
        Text(
            modifier = Modifier.padding(bottom = 10.dp),
            text = " ${current.feelslikeC} C",
            fontWeight = FontWeight.SemiBold,
            fontSize = 28.sp,
            color=Color.White
        )
        Text(
            text = "Actual: ${current.temperatureC} C",
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color=Color.White
        )

    }
}

@Composable
fun  Humidity(current: CurrentWeather) {
    val gradient= Brush.linearGradient(
        listOf(
            Color(0xff2e335a),
            Color(0xff1c1b33)
        )
    )

    Column(
        modifier = Modifier
            .size(150.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(gradient)
            .padding(top = 20.dp)
            .padding(end = 8.dp, start = 8.dp)
    ) {
        Row(
            modifier = Modifier ,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.humidity),
                contentDescription = "",
                modifier = Modifier.size(20.dp)
            )
            Text(
                text="HUMIDITY",
                color=Color(0xff6b6b78),
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
        Text(
            modifier = Modifier.padding(bottom = 10.dp),
            text = "${current.humidity}%",
            fontWeight = FontWeight.SemiBold,
            fontSize = 28.sp,
            color=Color.White
        )
        Text(
            text = " The dew point is: ${current.dewpointC} right now",
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color=Color.White
        )

    }
}

@Composable
fun  Visibility(current: CurrentWeather) {
    val gradient= Brush.linearGradient(
        listOf(
            Color(0xff2e335a),
            Color(0xff1c1b33)
        )
    )
    
    Column(
        modifier = Modifier
            .size(150.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(gradient)
            .padding(top = 20.dp)
            .padding(end = 8.dp, start = 8.dp)
    ) {
        Row(
            modifier = Modifier ,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.visibility),
                contentDescription = "",
                modifier = Modifier.size(20.dp)
            )
            Text(
                text="VISIBILITY",
                color=Color(0xff6b6b78),
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
        Text(
            modifier = Modifier.padding(bottom = 10.dp),
            text = "${current.visKm}Km",
            fontWeight = FontWeight.SemiBold,
            fontSize = 28.sp,
            color=Color.White
        )
        Text(
            text = "Similar to Actual temperature",
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color=Color.White
        )
        
    }
}

@Composable
fun  UVScreen(current: CurrentWeather) {
    val gradient= Brush.linearGradient(
        listOf(
            Color(0xff2e335a),
            Color(0xff1c1b33)
        )
    )
    val progressGradient= Brush.linearGradient(
        listOf(
            Color(0xff8a2be2),
            Color(0xffff69b4)
        )
    )

    Column(
        modifier = Modifier
            .size(160.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(gradient)
            .padding(top = 20.dp)
            .padding(end = 8.dp, start = 8.dp)
    ) {
        Row(
            modifier = Modifier ,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.uv_index),
                contentDescription = "",
                modifier = Modifier.size(20.dp)
            )
            Text(
                text="UV INDEX",
                color=Color(0xff6b6b78),
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
        Text(
            modifier = Modifier.padding(bottom = 10.dp),
            text = "${current.uv}",
            fontWeight = FontWeight.SemiBold,
            fontSize = 28.sp,
            color=Color.White
        )
        Text(
            modifier = Modifier.padding(bottom = 18.dp),
            text = if(current.uv <3) "Low" else if(current.uv<6) "Moderate" else "High",
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color=Color.White
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .background(progressGradient, RoundedCornerShape(20.dp))
                .padding(5.dp)
        ){
            
        }

    }
}

@Composable
fun   SunRise(forecast: ForecastDay) {
    val gradient = Brush.linearGradient(
        listOf(
            Color(0xff2e335a),
            Color(0xff1c1b33)
        )
    )

    Column(
        modifier = Modifier
            .size(150.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(gradient)
            .padding(top = 20.dp)
            .padding(end = 8.dp, start = 8.dp)
    ) {
        Row(
            modifier = Modifier,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.sunrise),
                contentDescription = "",
                modifier = Modifier.size(20.dp)
            )
            Text(
                modifier = Modifier.padding(bottom = 4.dp),
                text = "SUNRISE",
                color = Color(0xff6b6b78),
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
        val hour=forecast.hours.firstOrNull()
        hour?.time?.let {
            Text(
                modifier = Modifier.padding(bottom = 5.dp),
                text = formateTo12Hour(it),
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = Color.White
            )
        }
        Image(
            painter = painterResource(R.drawable.yellowsun),
            contentDescription = "",
            modifier = Modifier
                .size(30.dp)
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally),
            contentScale = ContentScale.FillBounds
        )

        Text(
            modifier = Modifier.padding(top=1.dp),
            text = "${forecast.hours.first().tempC} C",
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = Color.White
        )

    }
}

@Composable
fun   WindScreen(current: CurrentWeather) {
    val gradient = Brush.linearGradient(
        listOf(
            Color(0xff2e335a),
            Color(0xff1c1b33)
        )
    )

    Column(
        modifier = Modifier
            .size(150.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(gradient)
            .padding(top = 20.dp)
            .padding(end = 8.dp, start = 8.dp)
    ) {
        Row(
            modifier = Modifier,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.wind),
                contentDescription = "",
                modifier = Modifier.size(20.dp)
            )
            Text(
                modifier = Modifier.padding(bottom = 5.dp),
                text = "WIND",
                color = Color(0xff6b6b78),
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
        Box(
            modifier = Modifier,
            contentAlignment = Alignment.Center
        ){


                Text(
                    modifier = Modifier.padding(bottom = 5.dp, top = 15.dp),
                    text = "${current.windKph} K/ph",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 24.sp
                )


        }
    }
}

