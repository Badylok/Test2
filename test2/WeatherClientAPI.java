package test2;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Client responsible for communicating with the Open-Meteo Weather API.
 * Handles URL construction, sending HTTP requests, and parsing JSON responses.
 */
public class WeatherClientAPI {
    private final HttpClient httpClient = HttpClient.newHttpClient();

    /**
     * Builds the URL for fetching current weather data based on coordinates.
     *
     * @param latitude  the latitude of the location (between -90 and 90)
     * @param longitude the longitude of the location (between -180 and 180)
     * @return the formatted URL string
     * @throws IllegalArgumentException if coordinates are out of bounds
     */
    public String buildWeatherUrl(double latitude, double longitude) {
        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Invalid coordinates");
        }
        return String.format(Locale.US,
                "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m,relative_humidity_2m,wind_speed_10m&timezone=auto",
                latitude, longitude);
    }

    /**
     * Fetches the JSON response from the given URL.
     *
     * @param url the URL to send the GET request to
     * @return the JSON response as a String
     * @throws RuntimeException if the HTTP request fails or returns a non-200 status code
     */
    public String fetchJson(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new RuntimeException("HTTP Error: " + response.statusCode());
            }
            return response.body();
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch JSON: " + e.getMessage(), e);
        }
    }

    /**
     * Parses the current weather data from the JSON response.
     *
     * @param locationId the identifier of the location
     * @param json       the JSON string returned by the API
     * @return a WeatherReading object containing the parsed data
     * @throws IllegalArgumentException if required fields are missing or malformed
     */
    public WeatherReading parseCurrentWeather(String locationId, String json) {
        String timeStr = extractValue(json, "\"time\":\"(\\d{4}-\\d{2}-\\d{2}T[\\d:]+)\"");
        double temp = Double.parseDouble(extractValue(json, "\"temperature_2m\":([\\d.-]+)"));
        double humidity = Double.parseDouble(extractValue(json, "\"relative_humidity_2m\":([\\d.-]+)"));
        double wind = Double.parseDouble(extractValue(json, "\"wind_speed_10m\":([\\d.-]+)"));

        return new WeatherReading(locationId, LocalDateTime.parse(timeStr), temp, humidity, wind);
    }

    private String extractValue(String json, String regex) {
        Matcher matcher = Pattern.compile(regex).matcher(json);
        if (matcher.find()) {
            return matcher.group(1);
        }
        throw new IllegalArgumentException("Missing or malformed data in JSON");
    }
}