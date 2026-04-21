package com.jumio.rideshare.controller;

import com.jumio.rideshare.dto.ApiResponse;
import com.jumio.rideshare.dto.PaymentRequest;
import com.jumio.rideshare.dto.PaymentResponse;
import com.jumio.rideshare.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for ride payment processing and retrieval.
 *
 * Base path: /api/payments
 */
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * POST /api/payments/pay
     * Process payment for a completed ride.
     * Debits the rider's wallet and credits the driver's wallet.
     */
    @PostMapping("/pay")
    public ResponseEntity<ApiResponse<PaymentResponse>> processPayment(
            @Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.processPayment(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment processed successfully.", response));
    }

    /**
     * GET /api/payments/ride/{rideId}
     * Retrieve payment details for a specific ride.
     */
    @GetMapping("/ride/{rideId}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByRide(@PathVariable Long rideId) {
        PaymentResponse response = paymentService.getPaymentByRideId(rideId);
        return ResponseEntity.ok(ApiResponse.success("Payment details retrieved.", response));
    }
}
