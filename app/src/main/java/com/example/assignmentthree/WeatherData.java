package com.example.assignmentthree;

public class WeatherData {
    private double temperature;
    private String condition;
    private String iconUrl;

    public WeatherData(double temperature, String condition, String iconUrl) {
        this.temperature = temperature;
        this.condition = condition;
        this.iconUrl = iconUrl;
    }

    // Getters
    public double getTemperature() { return temperature; }
    public String getCondition() { return condition; }
    public String getIconUrl() { return iconUrl; }

    // Format for display
    public String getFormattedWeather() {
        return String.format("Temperature: %.1f°C, %s", temperature, condition);
    }
}
