package com.foodrescue.donors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/donors")
public class DonorController {
    private final DonorRepository donorRepo;

    public DonorController(DonorRepository donorRepo) {
        this.donorRepo = donorRepo;
    }

    @GetMapping
    public ResponseEntity<List<DonorProfile>> listDonors() {
        return ResponseEntity.ok(donorRepo.findAll());
    }
}
