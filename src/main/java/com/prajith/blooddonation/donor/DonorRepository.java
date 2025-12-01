package com.prajith.blooddonation.donor;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository interface for DonorEntity.
 *
 * Spring Data JPA will automatically generate the implementation at runtime.
 */
public interface DonorRepository extends JpaRepository<DonorEntity, Long> {

    /**
     * Find all donors with the given blood type.
     * Example usage: findByBloodType("O+")
     */
    List<DonorEntity> findByBloodType(String bloodType);

    /**
     * Find all donors with the given blood type and city.
     * Example usage: findByBloodTypeAndCity("O+", "Thunder Bay")
     */
    List<DonorEntity> findByBloodTypeAndCity(String bloodType, String city);
}
