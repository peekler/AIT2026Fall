package hu.ait.mapsdeo.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import hu.ait.mapsdeo.R
import kotlinx.coroutines.launch
import java.util.Random

@Composable
fun MyMapScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var cameraState = rememberCameraPositionState {
        CameraPosition.fromLatLngZoom(LatLng(
            47.0, 19.0), 10f)
    }

    var uiSettings by remember { mutableStateOf(
        MapUiSettings(
            zoomControlsEnabled = true,
            zoomGesturesEnabled = true,
            scrollGesturesEnabled = true,
            compassEnabled = true,
            mapToolbarEnabled = true
        )
    ) }
    var properties by remember {
        mutableStateOf(
            MapProperties(
                mapType = MapType.NORMAL,
                isTrafficEnabled = true,
                mapStyleOptions = MapStyleOptions.loadRawResourceStyle(
                    context,
                    R.raw.mymapstyle
                )
            )
        )
    }



    var markerState by remember {
        mutableStateOf(
            MarkerState(position = LatLng(
                47.0, 19.0))
        )
    }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        GoogleMap(
            modifier = modifier.fillMaxSize(),
            cameraPositionState = cameraState,
            uiSettings = uiSettings,
            properties = properties,
            onMapLongClick = {
                it -> markerState.position = it
            },
            onMapClick = {
                val random = Random(System.currentTimeMillis())
                val cameraPostion = CameraPosition.Builder()
                    .target(it)
                    .zoom(1f + random.nextInt(5))
                    .tilt(30f + random.nextInt(15))
                    .bearing(-45f + random.nextInt(90))
                    .build()
                //cameraState.position = cameraPostion
                coroutineScope.launch {
                    cameraState.animate(
                        CameraUpdateFactory.newCameraPosition(cameraPostion), 3000
                    )
                }
            }


        ) {
            Marker(
                state = markerState,

                title = "Marker",
                snippet = "Marker in this postition",
                draggable = true
                )

        }
    }
}