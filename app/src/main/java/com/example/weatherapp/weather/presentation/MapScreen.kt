package com.example.weatherapp.weather.presentation

import android.location.Geocoder
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.launch
import java.util.Locale


@Composable
fun MapScreen( onSelectLocation:(Double, Double)-> Unit){

    val context= LocalContext.current
    val cairo = LatLng(30.0444,31.2357)
    val cameraPositionState= rememberCameraPositionState {
        position= CameraPosition.fromLatLngZoom(cairo,10f)
    }
    var selected by remember { mutableStateOf<LatLng?>(null) }
    var showSearch by remember { mutableStateOf (false) }
    val focusManger= LocalFocusManager.current
    val coroutineScope= rememberCoroutineScope()
    var city by remember {
        mutableStateOf("")
    }

   suspend fun searchLocation(query:String ){
        if(query.isBlank()) return
        val geocoder= Geocoder(context,  Locale.getDefault())
        val address=geocoder.getFromLocationName(query,1)
        if(!address.isNullOrEmpty()){
            val address=address[0]
            val target= LatLng(address.latitude,address.longitude)
            selected=target
            cameraPositionState.position= CameraPosition.fromLatLngZoom(target,15f)
        }
    }


    Box(
        modifier = Modifier.fillMaxSize().background(Color.Transparent)
    ){

        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            onMapClick = {latLng->
                selected=latLng
            }
        ){
            selected?.let {latLng->
                Marker(
                    state = MarkerState(latLng),
                    title = "Selected"
                )
            }
        }

        Box(
            modifier = Modifier.fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(16.dp)
                .padding(top = 25.dp)
        ) {
            AnimatedVisibility(
                visible = !showSearch,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                IconButton(
                    modifier = Modifier.fillMaxWidth()
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .size(80.dp),
                    onClick = {
                        showSearch = true
                    }
                ) {
                    Icon(
                        modifier = Modifier.size(60.dp).align(Alignment.TopEnd),
                        imageVector = Icons.Default.Search,
                        contentDescription = "",
                        tint = Color.Black
                    )
                }
            }
            AnimatedVisibility(
                visible = showSearch,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(0.9f)
                        .background(Color.White),
                    value = city,
                    onValueChange = {
                        city = it
                    },
                    label = {
                        Text(text = "Search location..")
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                showSearch=false
                                city= ""
                            }
                        ) {
                            Icon(Icons.Filled.Close, "close")
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions= KeyboardActions(
                        onSearch = {
                            coroutineScope.launch {
                                searchLocation(city)
                            }
                            focusManger.clearFocus()
                        }
                    )
                )

            }
        }

        if(selected!=null){

            Button(
                onClick = {
                    onSelectLocation(selected!!.latitude,selected!!.longitude)
                },
                modifier = Modifier.align(Alignment.BottomCenter)
                    .padding(bottom = 53.dp)
            ) {
                Text(text="Get Weather Here",
                    color=Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 28.sp)
            }
        }
    }

}


