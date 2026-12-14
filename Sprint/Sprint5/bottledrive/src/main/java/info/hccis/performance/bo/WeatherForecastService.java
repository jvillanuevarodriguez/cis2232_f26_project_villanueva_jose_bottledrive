package info.hccis.performance.bo;

import com.fasterxml.jackson.databind.JsonNode;
import java.net.URI;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class WeatherForecastService {

    private static final String LOCATIONS_URL = "https://geocoding-api.open-meteo.com/v1/search";
    private static final String FORECAST_URL = "https://api.open-meteo.com/v1/forecast";
    private static final String DAILY_FIELDS = "weather_code,temperature_2m_min,temperature_2m_max,"
            + "precipitation_probability_max,wind_speed_10m_max";

    private final RestTemplate restTemplate;

    public WeatherForecastService(RestTemplateBuilder builder) {
        restTemplate = builder.setConnectTimeout(Duration.ofSeconds(4))
                .setReadTimeout(Duration.ofSeconds(6))
                .build();
    }

    public List<City> findCities(String query) {
        URI uri = UriComponentsBuilder.fromHttpUrl(LOCATIONS_URL)
                .queryParam("name", "{city}")
                .queryParam("count", 5)
                .queryParam("language", "en")
                .encode()
                .buildAndExpand(query)
                .toUri();

        JsonNode results = getResponse(uri).path("results");
        List<City> cities = new ArrayList<>();

        for (JsonNode result : results) {
            String feature = result.path("feature_code").asText("");
            if ((!feature.isEmpty() && !feature.startsWith("PPL"))
                    || !result.path("id").isIntegralNumber()
                    || !result.path("name").isTextual()
                    || !result.path("latitude").isNumber()
                    || !result.path("longitude").isNumber()) {
                continue;
            }

            String label = result.path("name").asText();
            for (String field : new String[]{"admin1", "country"}) {
                String qualifier = result.path(field).asText("");
                if (!qualifier.isEmpty()) {
                    label += ", " + qualifier;
                }
            }

            cities.add(new City(result.path("id").asLong(), label,
                    result.path("latitude").asDouble(),
                    result.path("longitude").asDouble()));
        }

        return cities;
    }

    public List<ForecastDay> getForecast(City city) {
        URI uri = UriComponentsBuilder.fromHttpUrl(FORECAST_URL)
                .queryParam("latitude", city.latitude)
                .queryParam("longitude", city.longitude)
                .queryParam("daily", DAILY_FIELDS)
                .queryParam("forecast_days", 7)
                .queryParam("timezone", "auto")
                .build()
                .toUri();

        JsonNode daily = getResponse(uri).path("daily");
        JsonNode dates = daily.path("time");
        int days = dates.size();

        if (!dates.isArray() || days == 0) {
            throw new RestClientException("Open-Meteo returned no forecast dates.");
        }

        for (String field : DAILY_FIELDS.split(",")) {
            JsonNode values = daily.path(field);
            if (!values.isArray() || values.size() != days) {
                throw new RestClientException("Open-Meteo returned an incomplete forecast.");
            }
        }

        // Each array uses the same index for a given forecast date.
        List<ForecastDay> forecast = new ArrayList<>();

        for (int i = 0; i < days; i++) {
            LocalDate date;
            try {
                date = LocalDate.parse(dates.get(i).asText());
            } catch (DateTimeParseException ex) {
                throw new RestClientException("Open-Meteo returned an invalid forecast date.", ex);
            }

            forecast.add(new ForecastDay(
                    date,
                    describeWeather(daily.path("weather_code").get(i).asInt(-1)),
                    measurement(daily, "temperature_2m_min", i),
                    measurement(daily, "temperature_2m_max", i),
                    measurement(daily, "precipitation_probability_max", i),
                    measurement(daily, "wind_speed_10m_max", i)));
        }

        return forecast;
    }

    private JsonNode getResponse(URI uri) {
        JsonNode response = restTemplate.getForObject(uri, JsonNode.class);
        if (response == null || !response.isObject() || response.path("error").asBoolean()) {
            throw new RestClientException("Open-Meteo returned an invalid response.");
        }
        return response;
    }

    private static Double measurement(JsonNode daily, String field, int index) {
        JsonNode value = daily.path(field).get(index);
        return value.isNumber() ? value.asDouble() : null;
    }

    private static String describeWeather(int code) {
        switch (code) {
            case 0: return "Clear sky";
            case 1: return "Mainly clear";
            case 2: return "Partly cloudy";
            case 3: return "Overcast";
            case 45: case 48: return "Fog";
            case 51: case 53: case 55: return "Drizzle";
            case 56: case 57: return "Freezing drizzle";
            case 61: case 63: case 65: return "Rain";
            case 66: case 67: return "Freezing rain";
            case 71: case 73: case 75: return "Snowfall";
            case 77: return "Snow grains";
            case 80: case 81: case 82: return "Rain showers";
            case 85: case 86: return "Snow showers";
            case 95: return "Thunderstorm";
            case 96: case 99: return "Thunderstorm with hail";
            default: return "Unavailable";
        }
    }

    public static final class City {
        private final long id;
        private final String label;
        private final double latitude;
        private final double longitude;

        private City(long id, String label, double latitude, double longitude) {
            this.id = id;
            this.label = label;
            this.latitude = latitude;
            this.longitude = longitude;
        }

        public long getId() {
            return id;
        }

        public String getLabel() {
            return label;
        }
    }

    public static final class ForecastDay {
        private final LocalDate date;
        private final String condition;
        private final Double minimumTemperature;
        private final Double maximumTemperature;
        private final Double precipitationProbability;
        private final Double maximumWindSpeed;

        private ForecastDay(LocalDate date, String condition, Double minimumTemperature,
                            Double maximumTemperature, Double precipitationProbability, Double maximumWindSpeed) {
            this.date = date;
            this.condition = condition;
            this.minimumTemperature = minimumTemperature;
            this.maximumTemperature = maximumTemperature;
            this.precipitationProbability = precipitationProbability;
            this.maximumWindSpeed = maximumWindSpeed;
        }

        public LocalDate getDate() {
            return date;
        }

        public String getCondition() {
            return condition;
        }

        public Double getMinimumTemperature() {
            return minimumTemperature;
        }

        public Double getMaximumTemperature() {
            return maximumTemperature;
        }

        public Double getPrecipitationProbability() {
            return precipitationProbability;
        }

        public Double getMaximumWindSpeed() {
            return maximumWindSpeed;
        }
    }
}