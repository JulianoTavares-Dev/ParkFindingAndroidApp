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
 * The main screen of the application. Displays a Google Map, handles user location,
 * provides a search bar for destinations, and shows nearby parks.
 */
public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final String TAG = "MapActivity";
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;

    // Custom icons for the map markers.
    private BitmapDescriptor blueLocationIcon;
    private BitmapDescriptor redDestinationIcon;
    private BitmapDescriptor greenParkIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);
        Log.d(TAG, "onCreate: Activity created.");

        // Initialize the location client for retrieving the device's location.
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Initialize the Google Places SDK if it hasn't been already.
        if (!Places.isInitialized()) {
            Places.initialize(getApplicationContext(), BuildConfig.GOOGLE_MAPS_API_KEY);
        }

        // Set up the integrated search bar fragment.
        setupAutocompleteFragment();

        // Obtain the SupportMapFragment and request notification when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        } else {
            Log.e(TAG, "onCreate: Error! MapFragment not found!");
            Toast.makeText(this, "Map Error: Fragment missing.", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * This callback is triggered when the map is ready to be used.
     * This is the main entry point for all map-related logic.
     * @param googleMap The GoogleMap instance.
     */
    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        Log.d(TAG, "onMapReady: Map is ready. Checking permissions.");

        // Load custom marker icons from drawable resources.
        blueLocationIcon = BitmapDescriptorFactory.fromResource(R.drawable.img_marker_location_current);
        redDestinationIcon = BitmapDescriptorFactory.fromResource(R.drawable.img_marker_location_searched);
        greenParkIcon = BitmapDescriptorFactory.fromResource(R.drawable.img_marker_location_park);

        // Begin the process of checking for location permissions.
        checkLocationPermission();

        // Set up the listener for when a user clicks on a marker.
        setupMarkerClickListener();
    }

    // --- LOCATION PERMISSION AND RETRIEVAL LOGIC ---

    /**
     * Checks if the app has been granted ACCESS_FINE_LOCATION permission.
     * If permission is granted, it proceeds to get the user's location.
     * If not, it requests the permission from the user.
     */
    private void checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            enableMyLocation();
        } else {
            // Request the permission. The result will be handled in onRequestPermissionsResult.
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    /**
     * Callback for the result from requesting permissions.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission was granted.
                enableMyLocation();
            } else {
                // Permission was denied. Show a message and default to a fallback location.
                Toast.makeText(this, "Location permission denied. Using default map location.", Toast.LENGTH_LONG).show();
                LatLng defaultLocation = new LatLng(-37.7870, 175.2793); // Hamilton, NZ
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 12f));
            }
        }
    }

    /**
     * Called when location permission has been granted. Gets the last known location
     * of the device and moves the camera to that position.
     */
    private void enableMyLocation() throws SecurityException {
        if (mMap == null) return;

        // Show the blue dot on the user's location.
        mMap.setMyLocationEnabled(true);

        // Fetch the last known location.
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        LatLng currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                        // Move camera to the user's location and add a custom marker.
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


    // --- PLACES AUTOCOMPLETE SEARCH LOGIC ---

    /**
     * Initializes the AutocompleteSupportFragment, sets its properties,
     * and sets up a listener to handle when a place is selected.
     */
    private void setupAutocompleteFragment() {
        AutocompleteSupportFragment autocompleteFragment = (AutocompleteSupportFragment)
                getSupportFragmentManager().findFragmentById(R.id.autocomplete_fragment);

        if (autocompleteFragment == null) {
            Log.e(TAG, "Autocomplete fragment not found!");
            return;
        }

        // Specify the types of place data to return.
        autocompleteFragment.setPlaceFields(Arrays.asList(
                Place.Field.ID,
                Place.Field.NAME,
                Place.Field.LAT_LNG,
                Place.Field.ADDRESS));

        // Set custom text and country bias.
        autocompleteFragment.setHint("Search a place");
        autocompleteFragment.setCountry("NZ");

        // Set up a listener to be notified when a place is selected.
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

    /**
     * Handles the event of a destination being selected from the search bar.
     * It clears the map, places a red marker at the destination, and initiates a search for nearby parks.
     * @param place The Place object selected by the user.
     */
    private void onDestinationSelected(Place place) {
        LatLng destinationLatLng = place.getLatLng();
        if (destinationLatLng == null) return;

        mMap.clear();

        // Add a red marker for the selected destination.
        mMap.addMarker(new MarkerOptions()
                .position(destinationLatLng)
                .title("Destination: " + place.getName())
                .icon(redDestinationIcon));

        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(destinationLatLng, 15f));

        // Trigger the search for nearby parks.
        findNearbyParks(destinationLatLng);
    }

    // --- NEARBY PARK SEARCH LOGIC ---

    /**
     * Performs a Nearby Search request to the Google Places API to find parks
     * within a 5km radius of the given center point.
     * @param center The LatLng coordinates of the search center.
     */
    private void findNearbyParks(LatLng center) {
        Log.d(TAG, "Starting search for nearby parks near: " + center.toString());

        String locationString = center.latitude + "," + center.longitude;
        int radius = 5000; // 5km radius
        String url = "https://maps.googleapis.com/maps/api/place/nearbysearch/json?" +
                "location=" + locationString +
                "&radius=" + radius +
                "&type=park" +
                "&key=" + BuildConfig.GOOGLE_MAPS_API_KEY;

        Log.d(TAG, "Places Search URL: " + url);

        // Create a Volley request to fetch the park data.
        JsonObjectRequest parksRequest = new JsonObjectRequest(
                Request.Method.GET, url, null,
                this::parseAndDisplayParks, // On success, parse the response.
                error -> { // On error, log and show a message.
                    Log.e(TAG, "Nearby Search Error: " + error.toString());
                    Toast.makeText(this, "Failed to load parks: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }
        );

        Volley.newRequestQueue(this).add(parksRequest);
    }

    /**
     * Parses the JSON response from the Nearby Search API and adds markers for each park to the map.
     * @param response The JSON response from the API.
     */
    private void parseAndDisplayParks(JSONObject response) {
        try {
            if (Objects.equals(response.getString("status"), "OK")) {
                JSONArray results = response.getJSONArray("results");
                int parksCount = 0;

                // Loop through the results and add up to 10 park markers.
                for (int i = 0; i < results.length() && parksCount < 10; i++) {
                    JSONObject park = results.getJSONObject(i);
                    String name = park.getString("name");
                    JSONObject location = park.getJSONObject("geometry").getJSONObject("location");
                    double lat = location.getDouble("lat");
                    double lng = location.getDouble("lng");
                    String placeId = park.getString("place_id");
                    LatLng parkLatLng = new LatLng(lat, lng);

                    Marker parkMarker = mMap.addMarker(new MarkerOptions()
                            .position(parkLatLng)
                            .title(name)
                            .icon(greenParkIcon));

                    // Attach the unique Place ID to the marker. This is used to fetch details later.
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

    // --- MARKER CLICK HANDLING ---

    /**
     * Sets up a universal click listener for all markers on the map.
     */
    private void setupMarkerClickListener() {
        mMap.setOnMarkerClickListener(marker -> {
            // Check if the marker has a Place ID attached (meaning it's a park).
            if (marker.getTag() != null) {
                String placeId = (String) marker.getTag();
                String parkName = marker.getTitle();

                // If it's a park marker, open the detail activity.
                if (placeId != null && parkName != null) {
                    startDetailActivity(placeId, parkName);
                }
                // Return true to indicate we have handled the event and prevent the default info window.
                return true;
            }

            // For other markers (like the red destination), allow the default info window to show.
            return false;
        });
    }

    /**
     * Creates and starts an intent to open the ParkDetailActivity.
     * @param placeId The unique Google Place ID for the park.
     * @param parkName The name of the park.
     */
    private void startDetailActivity(String placeId, String parkName) {
        Intent intent = new Intent(MapActivity.this, ParkDetailActivity.class);
        intent.putExtra("PLACE_ID", placeId);
        intent.putExtra("PARK_NAME", parkName);
        startActivity(intent);
    }
}

