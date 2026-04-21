package com.jumio.rideshare.dto;

import com.jumio.rideshare.enums.PaymentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Response object returned after a payment is processed.
 */
@Data
@Builder
public class PaymentResponse {

    private Long paymentId;
    private Long rideId;
    private Double amount;
    private PaymentStatus status;
    private String paymentMethod;
    private LocalDateTime paidAt;
    private String message;
}
