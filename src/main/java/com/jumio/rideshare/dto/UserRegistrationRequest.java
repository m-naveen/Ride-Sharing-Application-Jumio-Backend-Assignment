package com.jumio.rideshare.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Request body for registering a new rider.
 */
@Data
public class UserRegistrationRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @Email(message = "Valid email is required")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Phone number is required")
    private String phone;

    /** Payment method/info, e.g. "CARD-4242" or "UPI-naveen@upi" */
    private String paymentInfo;
}
