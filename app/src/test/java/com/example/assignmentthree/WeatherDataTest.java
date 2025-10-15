package com.example.assignmentthree;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit test for the WeatherData class.
 * This test verifies the logic of the class's methods without needing the full Android app.
 */
public class WeatherDataTest {

    /**
     * Verifies that the getFormattedWeather() method correctly combines
     * temperature and condition into the expected string format.
     */
    @Test
    public void getFormattedWeather_formatsCorrectly() {
        WeatherData weather = new WeatherData(15.7, "Sunny", "icon_url");

        String formattedString = weather.getFormattedWeather();

        assertEquals("Temperature: 15.7°C, Sunny", formattedString);
    }
}


