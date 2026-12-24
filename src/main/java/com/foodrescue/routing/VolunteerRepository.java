package com.foodrescue.routing;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface VolunteerRepository extends JpaRepository<VolunteerProfile, Long> {
    List<VolunteerProfile> findByAvailableTrueAndUserActiveTrue();
    Optional<VolunteerProfile> findByUserEmail(String email);
}
