package test2;

import java.util.ArrayList;
import java.util.List;

public class WeatherApplication {
    public static void main(String[] args) {
        Repository<String, Location> repository = new Repository<>();
        WeatherClientAPI client = new WeatherClientAPI();
        WeatherAnalysisService analysisService = new WeatherAnalysisService();
        List<WeatherReading> allReadings = new ArrayList<>();

        repository.add(new Location("WROCLAW-PL", "Wrocław", "PL", 51.1079, 17.0385, "Europe/Warsaw"));
        repository.add(new Location("WARSZAWA-PL", "Warszawa", "PL", 52.2297, 21.0122, "Europe/Warsaw"));
        repository.add(new Location("BERLIN-DE", "Berlin", "DE", 52.5200, 13.4050, "Europe/Berlin"));

        System.out.println("\nDOWNLOADED WEATHER DATA: ");
        for (Location loc : repository.findAll()) {
            try {
                String url = client.buildWeatherUrl(loc.latitude(), loc.longitude());
                String json = client.fetchJson(url);
                WeatherReading reading = client.parseCurrentWeather(loc.getId(), json);

                allReadings.add(reading);

                System.out.printf("Location: %s | Time: %s | Temp: %.1f°C | Humidity: %.1f%% | Wind: %.1f km/h%n",
                        loc.name(), reading.time().toString(), reading.temperature(), reading.relativeHumidity(), reading.windSpeed());
            } catch (Exception e) {
                System.err.println("Error fetching weather for " + loc.name() + ": " + e.getMessage());
            }
        }





        System.out.println("\nWEATHER ANALYSIS: ");

        analysisService.findWarmestLocation(allReadings).ifPresent(locId ->
                System.out.println("Warmest Location ID: " + locId));

        analysisService.findColdestReading(allReadings).ifPresent(reading ->
                System.out.println("Coldest Reading: " + reading.temperature() + "°C at " + reading.locationId()));

        System.out.println("\nAverage temperatures by location:");
        analysisService.calculateAverageTemperatureByLocation(allReadings).forEach((id, avg) ->
                System.out.printf("%s: %.1f°C%n", id, avg));

        double windThreshold = 10.0;
        System.out.println("\nWindy readings (wind > " + windThreshold + " km/h):");
        analysisService.filterByMinimumWindSpeed(allReadings, windThreshold).forEach(reading ->
                System.out.println(reading.locationId() + " -> Wind: " + reading.windSpeed() + " km/h"));
    }
}