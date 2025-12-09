package com.visioners.civic.proximity;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
public class NominatimService {

    private final RestTemplate rest = new RestTemplate();
    private long lastNominatimCall = 0;
    private static final long NOMINATIM_RATE_LIMIT_MS = 1000; // 1 second between calls
    
    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("User-Agent", "CivicComplaintSystem/1.0");
        return headers;
    }
    
    private void respectRateLimit() {
        long now = System.currentTimeMillis();
        long timeSinceLastCall = now - lastNominatimCall;
        if (timeSinceLastCall < NOMINATIM_RATE_LIMIT_MS) {
            try {
                Thread.sleep(NOMINATIM_RATE_LIMIT_MS - timeSinceLastCall);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        lastNominatimCall = System.currentTimeMillis();
    }

    public List<NominatimResult> search(String keyword, double lat, double lon) {
        try {
            // Map common keywords to OSM amenity tags
            String osmTag = mapKeywordToOsmTag(keyword);
            
            // Use Overpass API for better proximity search with radius
            // Search within 2km radius for better coverage
            String overpassQuery = "[out:json];(" +
                    "node[\"amenity\"=\"" + osmTag + "\"](around:2000," + lat + "," + lon + ");" +
                    "way[\"amenity\"=\"" + osmTag + "\"](around:2000," + lat + "," + lon + ");" +
                    ");out center;";
            
            String overpassUrl = "https://overpass-api.de/api/interpreter?data=" + 
                    URLEncoder.encode(overpassQuery, StandardCharsets.UTF_8);

            log.debug("Searching for {} (OSM tag: {}) using Overpass API near {},{}", keyword, osmTag, lat, lon);
            
            OverpassResponse response = rest.getForObject(overpassUrl, OverpassResponse.class);
            if (response == null || response.elements() == null || response.elements().isEmpty()) {
                log.debug("No Overpass results for {}, trying Nominatim fallback", keyword);
                return searchWithNominatim(keyword, lat, lon);
            }

            List<NominatimResult> results = response.elements().stream()
                    .filter(elem -> elem.lat() != null || elem.center() != null)
                    .map(elem -> new NominatimResult(
                            elem.tags() != null ? elem.tags().getOrDefault("name", keyword) : keyword,
                            elem.lat() != null ? elem.lat() : elem.center().lat(),
                            elem.lon() != null ? elem.lon() : elem.center().lon(),
                            elem.type(),
                            "amenity"
                    ))
                    .toList();
            
            log.debug("Found {} results for {} via Overpass", results.size(), keyword);
            return results;

        } catch (Exception e) {
            log.warn("Overpass API failed for {}: {}, trying Nominatim fallback", keyword, e.getMessage());
            return searchWithNominatim(keyword, lat, lon);
        }
    }
    
    private String mapKeywordToOsmTag(String keyword) {
        return switch (keyword.toLowerCase()) {
            case "college" -> "university";  // OSM doesn't distinguish college/university
            case "school" -> "school";
            case "hospital" -> "hospital";
            case "university" -> "university";
            default -> keyword.toLowerCase();
        };
    }

    private List<NominatimResult> searchWithNominatim(String keyword, double lat, double lon) {
        try {
            respectRateLimit(); // Respect Nominatim's rate limit
            
            // Use structured query with larger viewbox for better results
            // Expand search area from 2.2km to ~5km radius
            double deltaLat = 0.045;  // ~5km at equator
            double deltaLon = 0.045;  // ~5km at equator
            
            String url = "https://nominatim.openstreetmap.org/search?q=" +
                    URLEncoder.encode(keyword, StandardCharsets.UTF_8) +
                    "&format=jsonv2" +
                    "&viewbox=" + (lon - deltaLon) + "," + (lat + deltaLat) + "," + (lon + deltaLon) + "," + (lat - deltaLat) +
                    "&bounded=1" +
                    "&limit=20";

            log.debug("Searching Nominatim for {} near {},{} with expanded viewbox", keyword, lat, lon);
            
            HttpEntity<String> entity = new HttpEntity<>(createHeaders());
            ResponseEntity<NominatimResult[]> response = rest.exchange(
                    url, HttpMethod.GET, entity, NominatimResult[].class);
            
            NominatimResult[] results = response.getBody();
            if (results == null || results.length == 0) {
                // Try without bounded constraint if no results found
                log.debug("No results with bounded search for {}, trying unbounded", keyword);
                return searchNominatimUnbounded(keyword, lat, lon);
            }

            log.debug("Found {} results for {} via Nominatim", results.length, keyword);
            return Arrays.asList(results);

        } catch (Exception e) {
            log.error("Nominatim search failed for {}: {}", keyword, e.getMessage());
            return List.of();
        }
    }
    
    private List<NominatimResult> searchNominatimUnbounded(String keyword, double lat, double lon) {
        try {
            respectRateLimit();
            
            String url = "https://nominatim.openstreetmap.org/search?q=" +
                    URLEncoder.encode(keyword + " " + lat + " " + lon, StandardCharsets.UTF_8) +
                    "&format=jsonv2" +
                    "&limit=20";

            log.debug("Unbounded search for {} near {},{}", keyword, lat, lon);
            
            HttpEntity<String> entity = new HttpEntity<>(createHeaders());
            ResponseEntity<NominatimResult[]> response = rest.exchange(
                    url, HttpMethod.GET, entity, NominatimResult[].class);
            
            NominatimResult[] results = response.getBody();
            if (results == null) {
                return List.of();
            }

            log.debug("Found {} results for {} via unbounded Nominatim", results.length, keyword);
            return Arrays.asList(results);

        } catch (Exception e) {
            log.error("Unbounded Nominatim search failed for {}: {}", keyword, e.getMessage());
            return List.of();
        }
    }

    // Distance logic (Haversine)
    public double distance(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371000;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat/2)*Math.sin(dLat/2) +
                Math.cos(Math.toRadians(lat1))*Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon/2)*Math.sin(dLon/2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
        return R * c;
    }
}
