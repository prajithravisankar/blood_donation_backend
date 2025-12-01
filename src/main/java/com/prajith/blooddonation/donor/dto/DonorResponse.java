package com.prajith.blooddonation.donor.dto;

import lombok.Builder;
import lombok.Value;

/**
 * DTO returned to clients when they ask for donor data.
 */
@Value          // Immutable DTO (only getters)
@Builder        // DonorResponse.builder()...
public class DonorResponse {

    Long id;
    String name;
    String bloodType;
    String email;
    String phone;
    String city;
}
