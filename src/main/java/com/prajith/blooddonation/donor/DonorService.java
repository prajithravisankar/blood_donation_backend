package com.prajith.blooddonation.donor;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service layer for donor-related business logic.
 *
 * This sits between the Controller (HTTP) and the Repository (DB).
 */
@Service
@RequiredArgsConstructor // Lombok: generates constructor with required fields (final)
public class DonorService {

    private final DonorRepository donorRepository;

    /**
     * Register a new donor in the system.
     */
    public DonorEntity registerDonor(DonorEntity donor) {
        // Example place to normalize data:
        if (donor.getBloodType() != null) {
            donor.setBloodType(donor.getBloodType().toUpperCase().trim());
        }
        if (donor.getCity() != null) {
            donor.setCity(donor.getCity().trim());
        }

        return donorRepository.save(donor);
    }

    /**
     * Retrieve donors, optionally filtered by blood type and city.
     *
     * If both bloodType and city are provided:
     *   -> filter by both.
     * If only bloodType is provided:
     *   -> filter by bloodType.
     * If neither is provided:
     *   -> return all donors.
     */
    public List<DonorEntity> getDonors(String bloodType, String city) {
        boolean hasBloodType = bloodType != null && !bloodType.isBlank();
        boolean hasCity = city != null && !city.isBlank();

        if (hasBloodType && hasCity) {
            return donorRepository.findByBloodTypeAndCity(
                    bloodType.toUpperCase().trim(),
                    city.trim()
            );
        } else if (hasBloodType) {
            return donorRepository.findByBloodType(bloodType.toUpperCase().trim());
        } else {
            return donorRepository.findAll();
        }
    }
}
