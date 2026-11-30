package hu.ait.mapsdeo.ui.screen

import android.Manifest
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import java.util.Locale

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MyMapScreen(
    modifier: Modifier = Modifier,
    viewModel: MyMapViewModel = viewModel()
) {
    val context = LocalContext.current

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
                mapType = MapType.SATELLITE,
                isTrafficEnabled = true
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
        val fineLocationPermissionState = rememberPermissionState(
            Manifest.permission.ACCESS_FINE_LOCATION
        )
        if (fineLocationPermissionState.status.isGranted) {
            Column {

                Button(onClick = {
                    viewModel.startLocationMonitoring()
                }) {
                    Text(text = "Start location monitoring")
                }
                Text(
                    text = "Location: " +
                            "${getLocationText(viewModel.locationState.value)}"
                )
            }
        } else {
            Column() {
                val permissionText = if (fineLocationPermissionState.status.shouldShowRationale) {
                    "Please consider giving permission"
                } else {
                    "Give permission for location"
                }
                Text(text = permissionText)
                Button(onClick = {
                    fineLocationPermissionState.launchPermissionRequest()
                }) {
                    Text(text = "Request permission")
                }
            }
        }

        var geoText by remember { mutableStateOf("") }
        Text("Addres: $geoText",
            fontSize = 28.sp)

        GoogleMap(
            modifier = modifier.fillMaxSize(),
            cameraPositionState = cameraState,
            uiSettings = uiSettings,
            properties = properties
        ) {
            Marker(
                state = markerState,
                title = "Marker",
                snippet = "Marker in this postition",
                draggable = true,
                onClick = {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        geocoder.getFromLocation(
                            it.position.latitude,
                            it.position.longitude,
                            3,
                            object : Geocoder.GeocodeListener {
                                override fun onGeocode(addrs: MutableList<Address>) {
                                    val addr =
                                        "${addrs[0].getAddressLine(0)}, ${
                                            addrs[0].getAddressLine(1)
                                        }, ${addrs[0].getAddressLine(2)}"
                                    geoText = addr
                                }

                                override fun onError(errorMessage: String?) {
                                    geoText = errorMessage!!
                                    super.onError(errorMessage)
                                }
                            })
                    }
                    true

                }

            )

        }
    }
}

fun getLocationText(location: Location?): String {
    return """
       Lat: ${location?.latitude}
       Lng: ${location?.longitude}
       Alt: ${location?.altitude}
       Speed: ${location?.speed}
       Accuracy: ${location?.accuracy}
    """.trimIndent()
}