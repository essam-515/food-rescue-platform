package com.foodrescue.routing;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class VolunteerMatchingContext {

    private final Map<String, VolunteerMatchingStrategy> strategies;
    private final VolunteerRepository volunteerRepo;

    public VolunteerMatchingContext(List<VolunteerMatchingStrategy> strategyList, VolunteerRepository volunteerRepo) {
        this.strategies = strategyList.stream()
                .collect(Collectors.toMap(VolunteerMatchingStrategy::getStrategyName, Function.identity()));
        this.volunteerRepo = volunteerRepo;
    }

    public List<VolunteerProfile> matchVolunteers(String strategyKey, double donorLat, double donorLon) {
        List<VolunteerProfile> available = volunteerRepo.findByAvailableTrueAndUserActiveTrue();
        VolunteerMatchingStrategy strategy = strategies.getOrDefault(
                strategyKey != null ? strategyKey.toUpperCase() : "NEAREST",
                strategies.get("NEAREST")
        );
        return strategy.rank(available, donorLat, donorLon);
    }
}
