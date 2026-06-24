package test2;

import java.time.LocalDateTime;

public record WeatherReading(
        String locationId,
        LocalDateTime time,
        double temperature,
        double relativeHumidity,
        double windSpeed
)

{}