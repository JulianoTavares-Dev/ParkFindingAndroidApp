package com.example.assignmentthree;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.AutocompleteSupportFragment;
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Displays a Google Map, handles user location
 * provides a search bar for destinations and shows nearby parks
 */
public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final String TAG = "MapActivity";
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;

    // custom icons for markers
    private BitmapDescriptor blueLocationIcon;
    private BitmapDescriptor redDestinationIcon;
    private BitmapDescriptor greenParkIcon;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);
        Log.d(TAG, "onCreate: Activity created.");

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Initialize Google Places SDK
        if (!Places.isInitialized()) {
            Places.initialize(getApplicationContext(), BuildConfig.GOOGLE_MAPS_API_KEY);
        }

        // Set up the autocomplete search bar
        setupAutocompleteFragment();

        // Get map fragment and load the map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        } else {
            // If the map fragment is missing show an error
            Log.e(TAG, "onCreate: Error! MapFragment not found!");
            Toast.makeText(this, "Map Error: Fragment missing.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        // map is now ready to be used
        mMap = googleMap;
        Log.d(TAG, "onMapReady: Map is ready. Checking permissions.");


        // lsoad marker icons
        blueLocationIcon = BitmapDescriptorFactory.fromResource(R.drawable.img_marker_location_current);
        redDestinationIcon = BitmapDescriptorFactory.fromResource(R.drawable.img_marker_location_searched);
        greenParkIcon = BitmapDescriptorFactory.fromResource(R.drawable.img_marker_location_park);

        // req location permission if needed
        checkLocationPermission();

        // Set up custom marker click behaviour
        setupMarkerClickListener();
    }


    private void checkLocationPermission() {
        // Check if fine location permission is already granted
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            enableMyLocation();
        } else {
            // Ask user for location permission
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        }
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // User granted permission
                enableMyLocation();
            } else {
                // Permission denied then move camera to default location.
                Toast.makeText(this, "Location permission denied. Using default map location.", Toast.LENGTH_LONG).show();
                LatLng defaultLocation = new LatLng(-37.7870, 175.2793); // Hamilton, NZ
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 12f));
            }
        }

    }

    private void enableMyLocation() throws SecurityException {
        if (mMap == null) return;

        // Enable the blue my location dot
        mMap.setMyLocationEnabled(true);

        // gets last known location of device
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        LatLng currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                        // Move camera to current location and add blue marker
                        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f));
                        mMap.addMarker(new MarkerOptions()
                                .position(currentLatLng)
                                .title("Your Current Location")
                                .icon(blueLocationIcon));
                    } else {
                        Toast.makeText(this, "Could not find current location.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Log.e(TAG, "Failed to get location: " + e.getMessage()));
    }




    private void setupAutocompleteFragment() {
        // Find the autocomplete fragment in layout
        AutocompleteSupportFragment autocompleteFragment = (AutocompleteSupportFragment)
                getSupportFragmentManager().findFragmentById(R.id.autocomplete_fragment);

        if (autocompleteFragment == null) {
            Log.e(TAG, "Autocomplete fragment not found!");
            return;
        }

        // Define what fields we want to get for each place
        autocompleteFragment.setPlaceFields(Arrays.asList(
                Place.Field.ID,
                Place.Field.NAME,
                Place.Field.LAT_LNG,
                Place.Field.ADDRESS));


        // Set search hint and country bias  -nz onyl
        autocompleteFragment.setHint("Search a place");
        autocompleteFragment.setCountry("NZ");

        // Handle when a user selects a place
        autocompleteFragment.setOnPlaceSelectedListener(new PlaceSelectionListener() {
            @Override
            public void onPlaceSelected(@NonNull Place place) {
                Log.d(TAG, "Place selected: " + place.getName());
                onDestinationSelected(place);
            }

            @Override
            public void onError(@NonNull Status status) {
                Log.e(TAG, "An error occurred during place selection: " + status);
                Toast.makeText(MapActivity.this, "Search error: " + status.getStatusMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void onDestinationSelected(Place place) {
        // Get coordinates of selected destination.
        LatLng destinationLatLng = place.getLatLng();
        if (destinationLatLng == null) return;

        // Clear map to reset markers
        mMap.clear();

        // Add red marker at destination
        mMap.addMarker(new MarkerOptions()
                .position(destinationLatLng)
                .title("Destination: " + place.getName())
                .icon(redDestinationIcon));

        // Zoom camera to destination.
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(destinationLatLng, 15f));

        // Search for nearby parks
        findNearbyParks(destinationLatLng);
    }



    private void findNearbyParks(LatLng center) {
        Log.d(TAG, "Starting search for nearby parks near: " + center.toString());

        // Build URL for Google Places Nearby Search API
        String locationString = center.latitude + "," + center.longitude;
        int radius = 5000; // Search radius = 5km
        String url = "https://maps.googleapis.com/maps/api/place/nearbysearch/json?" +
                "location=" + locationString +
                "&radius=" + radius +
                "&type=park" +
                "&key=" + BuildConfig.GOOGLE_MAPS_API_KEY;

        Log.d(TAG, "Places Search URL: " + url);

        // Send HTTP request using Volley
        JsonObjectRequest parksRequest = new JsonObjectRequest(
                Request.Method.GET, url, null,
                this::parseAndDisplayParks,
                error -> {
                    Log.e(TAG, "Nearby Search Error: " + error.toString());
                    Toast.makeText(this, "Failed to load parks: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }
        );


        // Add request to queue
        Volley.newRequestQueue(this).add(parksRequest);
    }


    private void parseAndDisplayParks(JSONObject response) {
        try {
            // Check if response was successful
            if (Objects.equals(response.getString("status"), "OK")) {
                JSONArray results = response.getJSONArray("results");
                int parksCount = 0;


                // Loop through each park result
                for (int i = 0; i < results.length() && parksCount < 10; i++) {
                    JSONObject park = results.getJSONObject(i);
                    String name = park.getString("name");
                    JSONObject location = park.getJSONObject("geometry").getJSONObject("location");
                    double lat = location.getDouble("lat");
                    double lng = location.getDouble("lng");
                    String placeId = park.getString("place_id");
                    LatLng parkLatLng = new LatLng(lat, lng);

                    // Add green marker for each park
                    Marker parkMarker = mMap.addMarker(new MarkerOptions()
                            .position(parkLatLng)
                            .title(name)
                            .icon(greenParkIcon));


                    // Store place ID with the marker
                    if (parkMarker != null) {
                        parkMarker.setTag(placeId);
                    }


                    Log.d(TAG, "Park found: " + name);
                    parksCount++;
                }
                Toast.makeText(this, "Found and displayed " + parksCount + " nearby parks.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Google Places API returned status: " + response.getString("status"), Toast.LENGTH_LONG).show();
            }
        } catch (JSONException e) {

            Log.e(TAG, "JSON Parsing Error: " + e.getMessage());
            Toast.makeText(this, "Error parsing park data.", Toast.LENGTH_LONG).show();
        }

    }




    private void setupMarkerClickListener() {
        // Handle clicks on any marker on the map
        mMap.setOnMarkerClickListener(marker -> {
            // If the marker has a Place ID
            if (marker.getTag() != null) {
                String placeId = (String) marker.getTag();
                String parkName = marker.getTitle();


                // Open park details page
                if (placeId != null && parkName != null) {
                    startDetailActivity(placeId, parkName);
                }
                // Return true so default info window doesn’t appear
                return true;
            }


            // Default behavior for non-park markers
            return false;


        });

    }



    private void startDetailActivity(String placeId, String parkName) {

        // Start new activity showing park details.
        Intent intent = new Intent(MapActivity.this, ParkDetailActivity.class);
        intent.putExtra("PLACE_ID", placeId);
        intent.putExtra("PARK_NAME", parkName);
        startActivity(intent);

    }
}
