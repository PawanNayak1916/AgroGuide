package com.pawan.agroGuide.controller;

import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Value;
import com.pawan.agroGuide.model.CropResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import java.util.Map;
import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class CropController {

    @Value("${weather.api.key}")
    private String apiKey;

    @GetMapping("/suggest")
    public CropResponse suggestCrop(
            @RequestParam String location,
            @RequestParam String soil,
            @RequestParam String weather) {

        Double temp = null;

        try {
            String url = "https://api.openweathermap.org/data/2.5/weather?q="
                    + location + ",IN&appid=" + apiKey + "&units=metric";
            RestTemplate restTemplate = new RestTemplate();

            Map<String, Object> response = restTemplate.getForObject(url, Map.class);

            if (response != null && response.containsKey("main")) {
                Map<String, Object> main = (Map<String, Object>) response.get("main");

                Object tempObj = main.get("temp");

                if (tempObj != null) {
                    temp = Double.parseDouble(tempObj.toString());
                }
            }

            System.out.println("Temperature: " + temp);

        } catch (Exception e) {
            System.out.println("Weather API failed");
            e.printStackTrace();
        }

        // Normalize user input
        soil = soil.trim().toLowerCase();
        weather = weather.trim().toLowerCase();

// Calculate crop scores
        List<CropRule> cropRules = List.of(

                new CropRule(
                        "Rice",
                        "clay",
                        "rainy",
                        25,
                        35,
                        "Suitable soil and weather conditions for Rice"
                ),

                new CropRule(
                        "Wheat",
                        "loamy",
                        "cold",
                        Double.NEGATIVE_INFINITY,
                        25,
                        "Suitable soil and cool temperature for Wheat"
                ),

                new CropRule(
                        "Maize",
                        "sandy",
                        "hot",
                        30,
                        Double.POSITIVE_INFINITY,
                        "Suitable soil and warm temperature for Maize"
                )
        );

        String bestCrop = "No strong match";
        String bestTip = "Available conditions do not match crop rules.";

        int bestScore = 0;

        List<String> bestReasons = new ArrayList<>();

        for (CropRule rule : cropRules) {

            int score = 0;
            List<String> reasons = new ArrayList<>();

            // Soil score: 40
            if (rule.soil.equals(soil)) {
                score += 40;
                reasons.add("Soil conditions match");
            }

            // Weather score: 30
            if (rule.weather.equals(weather)) {
                score += 30;
                reasons.add("Weather conditions match");
            }

            // Temperature score: 30
            if (temp != null) {

                if (temp >= rule.minTemp && temp <= rule.maxTemp) {
                    score += 30;
                    reasons.add("Temperature is suitable according to current rules");
                } else {
                    reasons.add("Temperature is outside the preferred rule range");
                }

            } else {
                reasons.add("Temperature data unavailable");
            }

            // Find highest scoring crop
            if (score > bestScore) {

                bestScore = score;
                bestCrop = rule.crop;
                bestTip = rule.tip;
                bestReasons = reasons;
            }
        }

        if (bestScore == 0) {
            bestReasons.add("No crop matched the available conditions");
        }

        return new CropResponse(
                bestCrop,
                bestTip,
                temp,
                bestScore,
                bestReasons
        );
    }
    @GetMapping("/location")
    public String getCity(@RequestParam double lat, @RequestParam double lon) {

        try {
            String url = "https://api.openweathermap.org/geo/1.0/reverse?lat="
                    + lat + "&lon=" + lon + "&limit=1&appid=" + apiKey;

            RestTemplate restTemplate = new RestTemplate();

            List<Map<String, Object>> response =
                    restTemplate.getForObject(url, List.class);

            if (response != null && !response.isEmpty()) {

                Map<String, Object> locationData = response.get(0);

                // 🔥 correct field
                return locationData.get("name").toString();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return "Unknown";
    }

    private static class CropRule {

        String crop;
        String soil;
        String weather;
        double minTemp;
        double maxTemp;
        String tip;

        public CropRule(
                String crop,
                String soil,
                String weather,
                double minTemp,
                double maxTemp,
                String tip) {

            this.crop = crop;
            this.soil = soil;
            this.weather = weather;
            this.minTemp = minTemp;
            this.maxTemp = maxTemp;
            this.tip = tip;
        }
    }
}