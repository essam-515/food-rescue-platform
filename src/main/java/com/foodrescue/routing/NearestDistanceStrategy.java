package com.foodrescue.routing;

import org.springframework.stereotype.Component;
import java.util.Comparator;
import java.util.List;

@Component
public class NearestDistanceStrategy implements VolunteerMatchingStrategy {
    @Override
    public String getStrategyName() { return "NEAREST"; }

    @Override
    public List<VolunteerProfile> rank(List<VolunteerProfile> candidates, double donorLat, double donorLon) {
        return candidates.stream()
                .sorted(Comparator.comparingDouble(v ->
                        GeoUtils.haversineKm(donorLat, donorLon, v.getLatitude(), v.getLongitude())))
                .limit(5)
                .toList();
    }
}
