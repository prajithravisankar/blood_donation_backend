package com.prajith.blooddonation.donor.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO for creating a new donor.
 * This represents the JSON body sent by the client.
 */
@Data
public class DonorCreateRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String bloodType;

    @Email
    @NotBlank
    private String email;

    @NotBlank
    private String phone;

    @NotBlank
    private String city;
}
