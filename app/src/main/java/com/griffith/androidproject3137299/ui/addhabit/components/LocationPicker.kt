package com.griffith.androidproject3137299.ui.addhabit.components

import android.Manifest
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.griffith.androidproject3137299.sensors.rememberLocation

// Lets the user choose the place for a Location habit:
// search an address with Geocoder, or use the current GPS position.
// Only the chosen location goes back to the screen, everything else stays here.
@Composable
fun LocationPicker(
    savedLocation: Location?,
    onLocationChange: (Location?) -> Unit
) {
    val context = LocalContext.current

    var placeQuery by remember { mutableStateOf("") }
    var placeName by remember { mutableStateOf<String?>(null) }   // readable name of the saved place

    // Location permission, asked as soon as the picker appears
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasLocationPermission = results[Manifest.permission.ACCESS_FINE_LOCATION] == true
    }
    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Live GPS position, stops automatically when the picker leaves the screen
    val currentLocation = rememberLocation(enabled = hasLocationPermission)

    // Searches the typed address and sends the result back to the screen
    fun searchPlace() {
        if (!Geocoder.isPresent()) {
            placeName = "Place search isn't available on this device"
            return
        }
        placeName = "Searching…"
        Geocoder(context).getFromLocationName(
            placeQuery,
            1,
            object : Geocoder.GeocodeListener {
                // Called when the search finishes
                override fun onGeocode(addresses: MutableList<Address>) {
                    val address = addresses.firstOrNull()
                    if (address != null) {
                        onLocationChange(Location("search").apply {
                            latitude = address.latitude
                            longitude = address.longitude
                        })
                        placeName = address.getAddressLine(0)
                    } else {
                        onLocationChange(null)
                        placeName = "No place found, try another search"
                    }
                }

                // Called when the search couldn't run (no service, no internet...)
                override fun onError(errorMessage: String?) {
                    onLocationChange(null)
                    placeName = "Couldn't search right now. Check your connection or use your current location."
                }
            }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FieldLabel("Place")
        OutlinedTextField(
            value = placeQuery,
            onValueChange = { placeQuery = it },
            placeholder = { Text("Search a place or address") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                IconButton(
                    enabled = placeQuery.isNotBlank(),
                    onClick = { searchPlace() }
                ) {
                    Icon(Icons.Outlined.Search, contentDescription = "Search place")
                }
            }
        )
        OutlinedButton(
            onClick = {
                onLocationChange(currentLocation)
                placeName = "Current location"
            },
            enabled = currentLocation != null,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (currentLocation == null) "Finding your location…" else "Use my current location")
        }
        Text(
            text = placeName
                ?: savedLocation?.let { "Saved: %.4f, %.4f".format(it.latitude, it.longitude) }
                ?: "Search for a place, or use your current location.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}