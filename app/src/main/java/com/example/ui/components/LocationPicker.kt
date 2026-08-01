package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices

@Composable
fun LocationPicker(
    locationLabel: String,
    latitude: Double?,
    longitude: Double?,
    onLocationCaptured: (label: String, lat: Double?, lon: Double?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isFetching by remember { mutableStateOf(false) }

    fun fetchCurrentLocation() {
        isFetching = true
        runCatching {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            var bestLoc: Location? = null

            // Concurrently query GPS and Network providers
            listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER).forEach { provider ->
                runCatching {
                    if (lm.isProviderEnabled(provider)) {
                        val loc = lm.getLastKnownLocation(provider)
                        if (loc != null) {
                            if (bestLoc == null || loc.accuracy < bestLoc!!.accuracy) {
                                bestLoc = loc
                            }
                        }
                    }
                }
            }

            if (bestLoc != null) {
                val lat = bestLoc!!.latitude
                val lon = bestLoc!!.longitude
                val label = if (locationLabel.isNotBlank()) locationLabel else "GPS: %.4f, %.4f".format(lat, lon)
                onLocationCaptured(label, lat, lon)
                isFetching = false
            } else {
                // Try FusedLocationProviderClient fallback
                val fusedClient = LocationServices.getFusedLocationProviderClient(context)
                fusedClient.lastLocation.addOnSuccessListener { loc ->
                    if (loc != null) {
                        val label = if (locationLabel.isNotBlank()) locationLabel else "GPS: %.4f, %.4f".format(loc.latitude, loc.longitude)
                        onLocationCaptured(label, loc.latitude, loc.longitude)
                    } else if (locationLabel.isBlank()) {
                        onLocationCaptured("Location Unavailable", null, null)
                    }
                    isFetching = false
                }.addOnFailureListener {
                    isFetching = false
                }
            }
        }.onFailure {
            isFetching = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchCurrentLocation()
        }
    }

    fun requestLocation() {
        val fineGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {
            fetchCurrentLocation()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = locationLabel,
            onValueChange = { onLocationCaptured(it, latitude, longitude) },
            label = { Text("Audit Location / Area Label") },
            trailingIcon = {
                IconButton(onClick = { requestLocation() }, enabled = !isFetching) {
                    if (isFetching) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.MyLocation, contentDescription = "Get GPS Location")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        if (latitude != null && longitude != null) {
            Text(
                text = "GPS Coordinates: Lat %.5f, Lon %.5f".format(latitude, longitude),
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp)
            )
        }
    }
}
