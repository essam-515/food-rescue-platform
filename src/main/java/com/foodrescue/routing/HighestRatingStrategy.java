package com.foodrescue.routing;

import org.springframework.stereotype.Component;
import java.util.Comparator;
import java.util.List;

@Component
public class HighestRatingStrategy implements VolunteerMatchingStrategy {
    @Override
    public String getStrategyName() { return "HIGHEST_RATING"; }

    @Override
    public List<VolunteerProfile> rank(List<VolunteerProfile> candidates, double donorLat, double donorLon) {
        return candidates.stream()
                .sorted(Comparator.comparingDouble(VolunteerProfile::getRating).reversed())
                .limit(5)
                .toList();
    }
}
