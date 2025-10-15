package com.example.assignmentthree;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit test for the WeatherData class
 */
public class WeatherDataTest {

    /**
     * Verifies that the getFormattedWeather() method correctly combines
     * temperature and condition into the expected string format
     */
    @Test
    public void getFormattedWeather_formatsCorrectly() {
        WeatherData weather = new WeatherData(15.7, "Sunny", "icon_url");

        String formattedString = weather.getFormattedWeather();

        assertEquals("Temperature: 15.7°C, Sunny", formattedString);
    }

}


