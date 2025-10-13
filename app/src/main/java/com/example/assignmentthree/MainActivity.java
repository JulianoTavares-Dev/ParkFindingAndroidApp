package com.example.assignmentthree;

import static androidx.core.content.ContextCompat.startActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.android.volley.BuildConfig;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    private AppCompatButton startButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        setupClickListeners();

        // Test the weather API (remove this later)
        testWeatherAPI();
    }

    private void setupClickListeners() {
        startButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to MapActivity
                Intent intent = new Intent(MainActivity.this, MapActivity.class);
                startActivity(intent);
            }
        });
    }

    private void initializeViews() {
        startButton = findViewById(R.id.startButton);
    }

    String weatherKey = com.example.assignmentthree.BuildConfig.WEATHER_API_KEY;

    private void testWeatherAPI() {
        // NEW code using the auto-generated BuildConfig class
        String url = "https://api.weatherapi.com/v1/" + "current.json?key=" +
                com.example.assignmentthree.BuildConfig.WEATHER_API_KEY + "&q=Auckland";

        Log.d("WEATHER_TEST", "Testing URL: " + url);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("WEATHER_TEST", "SUCCESS! Response: " + response.toString());
                        Toast.makeText(MainActivity.this, "Weather API is working!", Toast.LENGTH_SHORT).show();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("WEATHER_TEST", "ERROR: " + error.toString());
                        Toast.makeText(MainActivity.this, "Weather API failed", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // Add to Volley queue
        Volley.newRequestQueue(this).add(request);
    }
}