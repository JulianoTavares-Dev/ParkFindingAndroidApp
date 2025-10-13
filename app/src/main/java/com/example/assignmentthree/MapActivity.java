package com.example.assignmentthree;

import android.os.Bundle;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final String TAG = "MapActivity";
    private GoogleMap mMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);
        Log.d(TAG, "onCreate: Activity created.");

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);

        if (mapFragment != null) {
            Log.d(TAG, "onCreate: MapFragment found, requesting map...");
            mapFragment.getMapAsync(this);
        } else {
            Log.e(TAG, "onCreate: Error! MapFragment not found!");
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        Log.d(TAG, "onMapReady: Map is ready!");
        mMap = googleMap;

        LatLng hamilton = new LatLng(-37.7870, 175.2793);
        mMap.addMarker(new MarkerOptions().position(hamilton).title("Marker in Hamilton"));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(hamilton, 12f));
        Log.d(TAG, "onMapReady: Camera moved to Hamilton.");
    }
}

