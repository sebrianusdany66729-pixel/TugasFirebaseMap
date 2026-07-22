package com.example.tugasfirebasemap

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.database.FirebaseDatabase

class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var googleMap: GoogleMap
    private lateinit var etLatitude: EditText
    private lateinit var etLongitude: EditText
    private lateinit var btnSave: Button

    private val locationsRef = FirebaseDatabase.getInstance().getReference("locations")

    private var currentKey: String? = null
    private var isFirstMarkerCreated = false

    private val markerHues = listOf(
        BitmapDescriptorFactory.HUE_AZURE,
        BitmapDescriptorFactory.HUE_CYAN,
        BitmapDescriptorFactory.HUE_GREEN,
        BitmapDescriptorFactory.HUE_VIOLET,
        BitmapDescriptorFactory.HUE_ORANGE,
        BitmapDescriptorFactory.HUE_YELLOW
    )
    private var hueIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etLatitude = findViewById(R.id.etLatitude)
        etLongitude = findViewById(R.id.etLongitude)
        btnSave = findViewById(R.id.btnSave)

        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        btnSave.setOnClickListener {
            saveFromEditText()
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        googleMap.setOnMapClickListener { latLng ->
            if (!isFirstMarkerCreated) {
                addMarkerToMap(latLng)

                etLatitude.setText(latLng.latitude.toString())
                etLongitude.setText(latLng.longitude.toString())

                val newRef = locationsRef.push()
                currentKey = newRef.key
                newRef.setValue(LocationData(latLng.latitude, latLng.longitude))

                isFirstMarkerCreated = true
                googleMap.setOnMapClickListener(null)

                Toast.makeText(this, "Marker pertama dibuat & disimpan ke Firebase", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveFromEditText() {
        val latStr = etLatitude.text.toString().trim()
        val lngStr = etLongitude.text.toString().trim()

        if (latStr.isEmpty() || lngStr.isEmpty()) {
            Toast.makeText(this, "Latitude / Longitude tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        val lat = latStr.toDoubleOrNull()
        val lng = lngStr.toDoubleOrNull()

        if (lat == null || lng == null) {
            Toast.makeText(this, "Format koordinat tidak valid", Toast.LENGTH_SHORT).show()
            return
        }

        val latLng = LatLng(lat, lng)
        addMarkerToMap(latLng)

        val key = currentKey
        if (key == null) {
            val newRef = locationsRef.push()
            currentKey = newRef.key
            newRef.setValue(LocationData(lat, lng))
        } else {
            locationsRef.child(key).setValue(LocationData(lat, lng))
        }

        Toast.makeText(this, "Data koordinat diperbarui di Firebase", Toast.LENGTH_SHORT).show()
    }

    private fun addMarkerToMap(latLng: LatLng) {
        val hue = markerHues[hueIndex % markerHues.size]
        hueIndex++

        googleMap.addMarker(
            MarkerOptions()
                .position(latLng)
                .icon(BitmapDescriptorFactory.defaultMarker(hue))
        )
        googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 5f))
    }
}

data class LocationData(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
)