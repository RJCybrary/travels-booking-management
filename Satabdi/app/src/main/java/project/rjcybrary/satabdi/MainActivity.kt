package project.rjcybrary.satabdi

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.IOException
import java.lang.String
import java.util.Locale
import kotlin.Double
import kotlin.Exception
import kotlin.arrayOf
import kotlin.toString

class MainActivity : AppCompatActivity() {


    val TAG: kotlin.String = "MAIN_ACTIVITY"
    var LATTITUDE: kotlin.String? = null
    var LONGITUDE: kotlin.String? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_enrty)


        initView();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    @SuppressLint("HardwareIds")
    private fun initView() {
        try {

            // Find the TextView by its ID
            val lat: TextView = findViewById(R.id.latitude)
            val longi: TextView = findViewById(R.id.longitude)
            val add: TextView = findViewById(R.id.address)
            val device: TextView = findViewById(R.id.device)
            getRuntimePermissions();

            val tracker: GPSTracker =
                GPSTracker(this)
            var address = "";
            if (tracker.checkLocationPermission()) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                    1
                )
                var response = 0
                response = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                } else {
                    checkCallingOrSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                }
                if (response == PackageManager.PERMISSION_GRANTED) {
                    LATTITUDE = String.valueOf(tracker.getLatitude())
                    LONGITUDE = String.valueOf(tracker.getLongitude())
                    address = getAddressFromLocation(
                        applicationContext,
                        tracker.getLatitude(),
                        tracker.getLongitude()
                    ).toString()
                }
                Log.d(TAG, "Latitude : " + LATTITUDE + " Longitude : " + LONGITUDE)
                Log.d(TAG, "Adrewss : " + address)

                lat.setText("Latitude:-" + LATTITUDE)
                longi.setText("Longitude:-" + LONGITUDE)
                add.setText("Address:-" + address)

                // Get a unique device ID (ANDROID_ID)
                val deviceId = Settings.Secure.getString(
                    contentResolver,
                    Settings.Secure.ANDROID_ID
                )

                device.setText("Device ID: $deviceId")

                //                else
//                    permission.getAllRuntimePermissions();
            }
        } catch (ex: Exception) {
            Log.d(TAG, "Error getting LatLong : " + ex.message)
        }

    }

    private fun getRuntimePermissions(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if ((ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED) ||
                (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED)
            ) {
                requestPermissions(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ),
                    0
                )
                return false
            }
        }
        return true
    }
    private fun getAddressFromLocation(
        context: Context,
        latitude: Double,
        longitude: Double
    ): kotlin.String? {
        val geocoder = Geocoder(context, Locale.getDefault())
        var finalAddress: kotlin.String? = null
        try {
            val addresses = geocoder.getFromLocation(latitude, longitude, 1)
            if (addresses != null && !addresses.isEmpty()) {
                val address = addresses[0]
                val state = address.adminArea // State
                val district = address.subAdminArea // District
                val block = address.subLocality // Block

                // Print the address information
                Log.d("LOCATION_ADDRESS", "State: $state")
                Log.d("LOCATION_ADDRESS", "District: $district")
                Log.d("LOCATION_ADDRESS", "Block: $block")
                finalAddress = "$state, $district, $block"
            } else {
                Log.d("LOCATION_ADDRESS", "No address found")
            }
        } catch (e: IOException) {
            Log.e("LOCATION_ADDRESS", "Error getting address", e)
        }
        return finalAddress
    }
}