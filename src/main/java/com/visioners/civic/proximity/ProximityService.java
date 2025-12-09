package com.visioners.civic.proximity;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProximityService {

    private final NominatimService nominatim;

    public ProximityResult evaluate(double lat, double lon) {

        List<String> tags = new ArrayList<>();
        double totalScore = 0;

        log.info("Evaluating proximity for location: lat={}, lon={}", lat, lon);

        // Query Nominatim per category
        List<NominatimResult> schools = sort(nominatim.search("school", lat, lon), lat, lon);
        List<NominatimResult> colleges = sort(nominatim.search("college", lat, lon), lat, lon);
        List<NominatimResult> universities = sort(nominatim.search("university", lat, lon), lat, lon);
        List<NominatimResult> hospitals = sort(nominatim.search("hospital", lat, lon), lat, lon);

        log.debug("Found {} schools, {} colleges, {} universities, {} hospitals", 
                schools.size(), colleges.size(), universities.size(), hospitals.size());

        // Score + tagging
        if (!schools.isEmpty()) {
            double dist = nominatim.distance(lat, lon, schools.get(0).lat(), schools.get(0).lon());
            if (dist < 2000) tags.add("NEAR_SCHOOL");
            totalScore += 50.0 / dist;
        }

        if (!colleges.isEmpty()) {
            double dist = nominatim.distance(lat, lon, colleges.get(0).lat(), colleges.get(0).lon());
            if (dist < 2000) tags.add("NEAR_COLLEGE");
            totalScore += 40.0 / dist;
        }

        if (!universities.isEmpty()) {
            double dist = nominatim.distance(lat, lon, universities.get(0).lat(), universities.get(0).lon());
            if (dist < 2000) tags.add("NEAR_UNIVERSITY");
            totalScore += 40.0 / dist;
        }

        if (!hospitals.isEmpty()) {
            double dist = nominatim.distance(lat, lon, hospitals.get(0).lat(), hospitals.get(0).lon());
            if (dist < 2000) tags.add("NEAR_HOSPITAL");
            totalScore += 50.0 / dist;
        }

        if (!tags.isEmpty())
            tags.add("CRITICAL_ZONE");

        log.info("Proximity evaluation result: tags={}, score={}", tags, totalScore);

        return new ProximityResult(tags, totalScore);
    }

    private List<NominatimResult> sort(List<NominatimResult> list, double lat, double lon) {
        return list.stream()
                .sorted(Comparator.comparingDouble(
                        r -> nominatim.distance(lat, lon, r.lat(), r.lon())
                ))
                .toList();
    }
}

