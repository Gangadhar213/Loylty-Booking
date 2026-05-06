package com.loylty.booking.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.loylty.booking.dto.HotelCardResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ExternalHotelProvider {

    private static final String OVERPASS_URL = "https://overpass-api.de/api/interpreter";

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    @Value("${app.external.hotels.enabled:true}")
    private boolean enabled;

    public ExternalHotelProvider(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    public List<HotelCardResponse> searchByBounds(double minLon, double minLat, double maxLon, double maxLat) {
        if (!enabled) {
            return List.of();
        }

        if (tooLarge(minLon, minLat, maxLon, maxLat)) {
            return filterFallbackByBounds(minLon, minLat, maxLon, maxLat);
        }

        String query = "[out:json][timeout:8];"
                + "("
                + "node[\"tourism\"=\"hotel\"](" + minLat + "," + minLon + "," + maxLat + "," + maxLon + ");"
                + "node[\"tourism\"=\"guest_house\"](" + minLat + "," + minLon + "," + maxLat + "," + maxLon + ");"
                + "node[\"tourism\"=\"hostel\"](" + minLat + "," + minLon + "," + maxLat + "," + maxLon + ");"
                + "way[\"tourism\"=\"hotel\"](" + minLat + "," + minLon + "," + maxLat + "," + maxLon + ");"
                + "way[\"tourism\"=\"guest_house\"](" + minLat + "," + minLon + "," + maxLat + "," + maxLon + ");"
                + "way[\"tourism\"=\"hostel\"](" + minLat + "," + minLon + "," + maxLat + "," + maxLon + ");"
                + "relation[\"tourism\"=\"hotel\"](" + minLat + "," + minLon + "," + maxLat + "," + maxLon + ");"
                + "relation[\"tourism\"=\"guest_house\"](" + minLat + "," + minLon + "," + maxLat + "," + maxLon + ");"
                + "relation[\"tourism\"=\"hostel\"](" + minLat + "," + minLon + "," + maxLat + "," + maxLon + ");"
                + ");out center 120;";

        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(OVERPASS_URL))
                    .header("Content-Type", "text/plain")
                    .header("User-Agent", "loylty-booking-demo/1.0")
                    .timeout(Duration.ofSeconds(10))
                    .POST(HttpRequest.BodyPublishers.ofString(query))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                return filterFallbackByBounds(minLon, minLat, maxLon, maxLat);
            }

            OverpassResponse parsed = objectMapper.readValue(response.body(), OverpassResponse.class);
            List<HotelCardResponse> hotels = new ArrayList<>();
            if (parsed.elements == null) {
                return filterFallbackByBounds(minLon, minLat, maxLon, maxLat);
            }

            for (OverpassElement element : parsed.elements) {
                Double lat = element.lat != null ? element.lat : (element.center != null ? element.center.lat : null);
                Double lon = element.lon != null ? element.lon : (element.center != null ? element.center.lon : null);
                if (lat == null || lon == null) {
                    continue;
                }

                String name = element.tags != null && element.tags.name != null && !element.tags.name.isBlank()
                        ? element.tags.name
                        : "OSM Hotel";
                String city = element.tags != null && element.tags.city != null && !element.tags.city.isBlank()
                        ? element.tags.city
                        : "Map listing";
                String address = buildAddress(element.tags);

                hotels.add(new HotelCardResponse(
                        syntheticId(element),
                        name,
                        city,
                        address,
                        lat,
                        lon,
                        0.0,
                    estimateStartingPrice(city),
                        false,
                        "OSM"
                ));
            }
            if (hotels.isEmpty()) {
                return filterFallbackByBounds(minLon, minLat, maxLon, maxLat);
            }
            return hotels;
        } catch (Exception ignored) {
            return filterFallbackByBounds(minLon, minLat, maxLon, maxLat);
        }
    }

    public List<HotelCardResponse> searchByCity(String city) {
        if (!enabled || city == null || city.isBlank()) {
            return List.of();
        }

        String normalized = city.trim().toLowerCase();
        return fallbackHotels().stream()
                .filter(hotel -> hotel.getCity().toLowerCase().contains(normalized))
                .collect(Collectors.toList());
    }

    private boolean tooLarge(double minLon, double minLat, double maxLon, double maxLat) {
        double latSpan = Math.abs(maxLat - minLat);
        double lonSpan = Math.abs(maxLon - minLon);
        return latSpan > 14 || lonSpan > 14;
    }

    private long syntheticId(OverpassElement element) {
        long offset;
        if ("way".equals(element.type)) {
            offset = 2_000_000_000L;
        } else if ("relation".equals(element.type)) {
            offset = 4_000_000_000L;
        } else {
            offset = 0L;
        }
        return -1L * (offset + element.id + 1);
    }

    private String buildAddress(Tags tags) {
        if (tags == null) {
            return "External map listing";
        }
        if (tags.street != null && tags.housenumber != null) {
            return tags.housenumber + " " + tags.street;
        }
        if (tags.street != null) {
            return tags.street;
        }
        return "External map listing";
    }

    private List<HotelCardResponse> filterFallbackByBounds(double minLon, double minLat, double maxLon, double maxLat) {
        return fallbackHotels().stream()
                .filter(h -> h.getLatitude() >= minLat
                        && h.getLatitude() <= maxLat
                        && h.getLongitude() >= minLon
                        && h.getLongitude() <= maxLon)
                .collect(Collectors.toList());
    }

    private List<HotelCardResponse> fallbackHotels() {
        return List.of(
                external(-900001, "Mapview Residency", "Goa", "Calangute", 15.5532, 73.7590, 2800),
                external(-900002, "Sealine Guest House", "Goa", "Anjuna", 15.5758, 73.7393, 3100),
                external(-900003, "Metro Point Hostel", "Bengaluru", "Koramangala", 12.9352, 77.6245, 2600),
                external(-900004, "Indie Stay Hub", "Bengaluru", "Whitefield", 12.9698, 77.7499, 3400),
                external(-900005, "Central Park Rooms", "Delhi", "Connaught Place", 28.6327, 77.2197, 3900),
                external(-900006, "Blue Metro Inn", "Delhi", "Rajouri Garden", 28.6426, 77.1227, 3300),
                external(-900007, "Gateway Bay Lodge", "Mumbai", "Colaba", 18.9228, 72.8341, 4200),
                external(-900008, "Harborline Hostel", "Mumbai", "Andheri", 19.1197, 72.8468, 3000),
                external(-900009, "Riverfront Rooms", "Pune", "Shivajinagar", 18.5314, 73.8446, 2900),
                external(-900010, "Crescent Inn", "Hyderabad", "Madhapur", 17.4484, 78.3915, 3100),
                external(-900011, "Bay Breeze Hotel", "Chennai", "Mylapore", 13.0344, 80.2610, 3200),
                external(-900012, "Howrah View Stay", "Kolkata", "Howrah", 22.5958, 88.2636, 2800),
                external(-900013, "Fortside Retreat", "Jaipur", "Civil Lines", 26.9106, 75.7860, 3000),
                external(-900014, "Backwater Bridge Lodge", "Kochi", "Ernakulam", 9.9828, 76.2804, 3500),
                external(-900015, "Lakewalk Hotel", "Udaipur", "Ambamata", 24.5798, 73.6910, 4100)
        );
    }

    private HotelCardResponse external(long id, String name, String city, String address, double lat, double lon, int startingPrice) {
        return new HotelCardResponse(id, name, city, address, lat, lon, 0.0, startingPrice, false, "OSM");
    }

    private int estimateStartingPrice(String city) {
        if (city == null) {
            return 3200;
        }
        return switch (city.trim().toLowerCase()) {
            case "mumbai" -> 4200;
            case "delhi" -> 3800;
            case "goa", "udaipur" -> 3600;
            case "bengaluru", "hyderabad", "chennai" -> 3200;
            default -> 3000;
        };
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    static class OverpassResponse {
        public List<OverpassElement> elements;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    static class OverpassElement {
        public String type;
        public long id;
        public Double lat;
        public Double lon;
        public Center center;
        public Tags tags;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    static class Center {
        public Double lat;
        public Double lon;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    static class Tags {
        public String name;
        @JsonProperty("addr:city")
        public String city;
        @JsonProperty("addr:street")
        public String street;
        @JsonProperty("addr:housenumber")
        public String housenumber;
    }
}
