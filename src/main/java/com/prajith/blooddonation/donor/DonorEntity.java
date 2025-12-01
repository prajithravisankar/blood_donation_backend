package com.prajith.blooddonation.donor;

import jakarta.persistence.*;
import lombok.*;

/**
 * JPA entity that represents a row in the "donors" table.
 */
@Entity                      // Marks this class as a JPA entity (mapped to a DB table)
@Table(name = "donors")      // Maps it to the "donors" table in Postgres
@Getter                      // Lombok: generates getters for all fields
@Setter                      // Lombok: generates setters for all fields
@NoArgsConstructor           // Lombok: generates a no-arg constructor (required by JPA)
@AllArgsConstructor          // Lombok: generates an all-args constructor (convenient if we want to create objects manually)
@Builder                     // Lombok: enables DonorEntity.builder()...
public class DonorEntity {

    @Id                                          // Marks this field as PRIMARY KEY
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Tells DB to auto-generate ID (SERIAL / IDENTITY column)
    private Long id;

    @Column(nullable = false)
    // "name" column, cannot be null
    private String name;

    @Column(name = "blood_type", length = 5, nullable = false)
    // "blood_type" column, max length 5 (e.g., "A+", "AB-"), cannot be null
    private String bloodType;

    @Column(nullable = false, unique = true)
    // "email" column, cannot be null, must be unique across donors
    private String email;

    @Column(nullable = false)
    // "phone" column, cannot be null
    private String phone;

    @Column(nullable = false)
    // "city" column, cannot be null (useful later for location-based matching)
    private String city;
}
