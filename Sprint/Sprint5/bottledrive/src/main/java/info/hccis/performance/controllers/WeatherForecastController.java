package info.hccis.performance.controllers;

import info.hccis.performance.bo.WeatherForecastService;
import info.hccis.performance.bo.WeatherForecastService.City;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;

/** Handles city search and forecast display for bottle drive planning. */
@Controller
public class WeatherForecastController {

    private final WeatherForecastService weatherForecastService;

    /**
     * Creates a controller for the forecast page.
     *
     * @param weatherForecastService the city and forecast lookup service
     */
    public WeatherForecastController(WeatherForecastService weatherForecastService) {
        this.weatherForecastService = weatherForecastService;
    }

    /**
     * Shows matching cities and the forecast for the selected location.
     *
     * @param city the requested city name
     * @param location the selected location ID, when available
     * @param model the view model
     * @return the forecast page
     */
    @GetMapping("/weather")
    public String weather(
            @RequestParam(name = "city", required = false) String city,
            @RequestParam(name = "location", required = false) Long location,
            Model model) {

        String view = "weather/forecast";

        if (city == null) {
            return view;
        }

        String query = city.trim();
        model.addAttribute("city", query);

        if (query.length() < 2 || query.length() > 100) {
            model.addAttribute("message", "Enter a city name between 2 and 100 characters.");
            return view;
        }

        try {
            List<City> cities = weatherForecastService.findCities(query);

            if (cities.isEmpty()) {
                model.addAttribute("message", "No matching cities. Try a different city name.");
                return view;
            }

            model.addAttribute("cities", cities);

            City selected = null;
            if (location != null) {
                selected = cities.stream()
                        .filter(match -> match.getId() == location.longValue())
                        .findFirst()
                        .orElse(null);

                if (selected == null) {
                    model.addAttribute("message", "Choose a city from the results below.");
                }
            } else if (cities.size() == 1) {
                selected = cities.get(0);
            }

            if (selected != null) {
                model.addAttribute("forecast", weatherForecastService.getForecast(selected));
                model.addAttribute("selectedCity", selected.getLabel());
            }
        } catch (RestClientException ex) {
            model.addAttribute("message", "Weather data is unavailable right now. Please try again.");
        }

        return view;
    }
}
