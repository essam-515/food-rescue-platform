package com.foodrescue.routing;

import org.springframework.stereotype.Component;
import java.util.Comparator;
import java.util.List;

@Component
public class LeastOrdersTodayStrategy implements VolunteerMatchingStrategy {
    @Override
    public String getStrategyName() { return "LEAST_ORDERS"; }

    @Override
    public List<VolunteerProfile> rank(List<VolunteerProfile> candidates, double donorLat, double donorLon) {
        return candidates.stream()
                .sorted(Comparator.comparingInt(VolunteerProfile::getOrdersToday))
                .limit(5)
                .toList();
    }
}
