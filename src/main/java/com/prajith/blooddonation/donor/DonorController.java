package com.prajith.blooddonation.donor;

import com.prajith.blooddonation.donor.dto.DonorCreateRequest;
import com.prajith.blooddonation.donor.dto.DonorResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing donor-related endpoints.
 *
 * URL base: /api/donors
 */
@RestController // Marks this class as a REST controller, handling HTTP requests, Every method returns data (JSON), not HTML.
@RequestMapping("/api/donors") // Base path for all methods in this controller.
@RequiredArgsConstructor
public class DonorController {

    private final DonorService donorService;

    /**
     * POST /api/donors
     *
     * Registers a new donor.
     * Body: JSON matching DonorCreateRequest
     */
    @PostMapping
    public ResponseEntity<DonorResponse> registerDonor(
            @Valid @RequestBody DonorCreateRequest request // @RequestBody: map JSON body to this DTO, @Valid: enforce validation annotations
    ) {
        // Convert DTO -> Entity
        DonorEntity entity = DonorEntity.builder()
                .name(request.getName())
                .bloodType(request.getBloodType())
                .email(request.getEmail())
                .phone(request.getPhone())
                .city(request.getCity())
                .build();

        DonorEntity saved = donorService.registerDonor(entity);

        // Convert Entity -> Response DTO
        DonorResponse response = DonorResponse.builder()
                .id(saved.getId())
                .name(saved.getName())
                .bloodType(saved.getBloodType())
                .email(saved.getEmail())
                .phone(saved.getPhone())
                .city(saved.getCity())
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/donors
     *
     * Optional query params:
     *  - bloodType (e.g. "O+")
     *  - city (e.g. "Thunder Bay")
     *
     * Examples:
     *  GET /api/donors
     *  GET /api/donors?bloodType=O+
     *  GET /api/donors?bloodType=O+&city=Thunder%20Bay
     */
    @GetMapping
    public List<DonorResponse> listDonors(
            @RequestParam(required = false) String bloodType,
            @RequestParam(required = false) String city
    ) {
        // We map each DonorEntity to its corresponding DonorResponse.
        return donorService.getDonors(bloodType, city)
                .stream()
                .map(d -> DonorResponse.builder()
                        .id(d.getId())
                        .name(d.getName())
                        .bloodType(d.getBloodType())
                        .email(d.getEmail())
                        .phone(d.getPhone())
                        .city(d.getCity())
                        .build())
                .toList();
        // .map(...) transforms each DonorEntity into a DonorResponse
    }
}
