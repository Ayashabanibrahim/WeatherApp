package com.example.weatherapp

import android.content.Context
import android.location.Geocoder
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import java.util.Locale

@Composable
fun MapScreen( onSelectLocation:(Double, Double)-> Unit){

    val cairo = LatLng(30.0444,31.2357)
    val cameraPositionState= rememberCameraPositionState {
        position= CameraPosition.fromLatLngZoom(cairo,10f)
    }
    var selected by remember { mutableStateOf<LatLng?>(null) }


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
        val gradient = Brush.linearGradient(
            listOf(
                Color(0xff2e335a),
                Color(0xff45278b)
            )
        )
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

