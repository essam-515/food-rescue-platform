package com.foodrescue.routing;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class VolunteerMatchingStrategyTest {

    @Test
    void shouldRankByNearestDistanceHighestRatingAndLeastOrders() {
        VolunteerProfile v1 = new VolunteerProfile();
        v1.setLatitude(21.4225); v1.setLongitude(39.8262); v1.setRating(4.2); v1.setOrdersToday(5);

        VolunteerProfile v2 = new VolunteerProfile();
        v2.setLatitude(21.4300); v2.setLongitude(39.8300); v2.setRating(4.9); v2.setOrdersToday(1);

        List<VolunteerProfile> candidates = List.of(v1, v2);

        var nearest = new NearestDistanceStrategy().rank(candidates, 21.4225, 39.8262);
        assertSame(v1, nearest.get(0));

        var highestRated = new HighestRatingStrategy().rank(candidates, 21.4225, 39.8262);
        assertSame(v2, highestRated.get(0));

        var leastOrders = new LeastOrdersTodayStrategy().rank(candidates, 21.4225, 39.8262);
        assertSame(v2, leastOrders.get(0));
    }
}
