package test2;

import java.util.*;
import java.util.stream.Collectors;

public class WeatherAnalysisService {

    public Map<String, List<WeatherReading>> groupByLocation(List<WeatherReading> readings) {
        if (readings == null) return Collections.emptyMap();
        return readings.stream().collect(Collectors.groupingBy(WeatherReading::locationId));
    }

    public double calculateAverageTemperature(List<WeatherReading> readings) {
        if (readings == null || readings.isEmpty()) {
            throw new IllegalArgumentException("Cannot calculate average for empty readings");
        }
        return readings.stream().mapToDouble(WeatherReading::temperature).average().orElse(0.0);
    }

    public Map<String, Double> calculateAverageTemperatureByLocation(List<WeatherReading> readings) {
        if (readings == null) return Collections.emptyMap();
        return readings.stream().collect(
                Collectors.groupingBy(WeatherReading::locationId,
                        Collectors.averagingDouble(WeatherReading::temperature)));
    }

    public Optional<WeatherReading> findWarmestReading(List<WeatherReading> readings) {
        if (readings == null) return Optional.empty();
        return readings.stream().max(Comparator.comparingDouble(WeatherReading::temperature));
    }

    public Optional<WeatherReading> findColdestReading(List<WeatherReading> readings) {
        if (readings == null) return Optional.empty();
        return readings.stream().min(Comparator.comparingDouble(WeatherReading::temperature));
    }

    public List<WeatherReading> filterByTemperatureRange(List<WeatherReading> readings, double minimum, double maximum) {
        if (readings == null) return Collections.emptyList();
        return readings.stream()
                .filter(r -> r.temperature() >= minimum && r.temperature() <= maximum)
                .collect(Collectors.toList());
    }

    public List<WeatherReading> filterByMinimumWindSpeed(List<WeatherReading> readings, double minimumWindSpeed) {
        if (readings == null) return Collections.emptyList();
        return readings.stream()
                .filter(r -> r.windSpeed() > minimumWindSpeed)
                .collect(Collectors.toList());
    }

    public List<WeatherReading> sortByTemperatureDescending(List<WeatherReading> readings) {
        if (readings == null) return Collections.emptyList();
        return readings.stream()
                .sorted(Comparator.comparingDouble(WeatherReading::temperature).reversed())
                .collect(Collectors.toList());
    }

    public Optional<String> findWarmestLocation(List<WeatherReading> readings) {
        Map<String, Double> averages = calculateAverageTemperatureByLocation(readings);
        return averages.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey);
    }
}