package com.jumio.rideshare.dto;

import lombok.Data;

/**
 * Request body for updating a user or driver's profile information.
 * All fields are optional — only non-null fields are updated.
 */
@Data
public class UpdateProfileRequest {

    /** Updated full name */
    private String name;

    /** Updated phone number */
    private String phone;

    /** Updated payment info (for riders) */
    private String paymentInfo;

    /** Updated vehicle make/model (for drivers) */
    private String makeModel;

    /** Updated vehicle capacity (for drivers) */
    private Integer capacity;
}
