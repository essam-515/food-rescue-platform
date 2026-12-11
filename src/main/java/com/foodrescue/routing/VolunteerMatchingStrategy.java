package com.foodrescue.routing;

import java.util.List;

public interface VolunteerMatchingStrategy {
    String getStrategyName();
    List<VolunteerProfile> rank(List<VolunteerProfile> candidates, double donorLat, double donorLon);
}
