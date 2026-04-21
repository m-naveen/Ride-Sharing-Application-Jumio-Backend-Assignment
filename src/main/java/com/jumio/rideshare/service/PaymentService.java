package com.jumio.rideshare.service;

import com.jumio.rideshare.dto.PaymentRequest;
import com.jumio.rideshare.dto.PaymentResponse;
import com.jumio.rideshare.entity.Driver;
import com.jumio.rideshare.entity.Payment;
import com.jumio.rideshare.entity.Ride;
import com.jumio.rideshare.entity.User;
import com.jumio.rideshare.enums.PaymentStatus;
import com.jumio.rideshare.enums.RideStatus;
import com.jumio.rideshare.exception.ResourceNotFoundException;
import com.jumio.rideshare.exception.RideBusinessException;
import com.jumio.rideshare.repository.PaymentRepository;
import com.jumio.rideshare.repository.RideRepository;
import com.jumio.rideshare.repository.UserRepository;
import com.jumio.rideshare.repository.DriverRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for processing ride payments.
 *
 * Flow:
 *   1. Validate ride is COMPLETED and not already paid.
 *   2. Deduct fare from rider's wallet.
 *   3. Credit fare to driver's wallet.
 *   4. Persist Payment record with SUCCESS status.
 *   5. Update ride status to PAYMENT_COLLECTED.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final RideRepository    rideRepository;
    private final UserRepository    userRepository;
    private final DriverRepository  driverRepository;

    /**
     * Processes a payment for a completed ride.
     *
     * @param request payment details (rideId, userId, paymentMethod)
     * @return PaymentResponse with transaction details
     * @throws RideBusinessException      if ride is not in COMPLETED state or already paid
     * @throws ResourceNotFoundException  if ride or user not found
     */
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {

        // --- Validate ride ---
        Ride ride = rideRepository.findById(request.getRideId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ride not found with id: " + request.getRideId()));

        if (ride.getStatus() != RideStatus.COMPLETED) {
            throw new RideBusinessException(
                    "Payment can only be made for COMPLETED rides. Current status: " + ride.getStatus());
        }

        if (paymentRepository.existsByRideId(request.getRideId())) {
            throw new RideBusinessException(
                    "Payment already processed for ride: " + request.getRideId());
        }

        // --- Validate user ---
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + request.getUserId()));

        if (!user.getId().equals(ride.getRider().getId())) {
            throw new RideBusinessException("User does not match the rider for this ride.");
        }

        Driver driver = ride.getDriver();
        if (driver == null) {
            throw new RideBusinessException("No driver associated with this ride.");
        }

        double amount = ride.getFareAmount();

        // --- Wallet transaction ---
        // Deduct from rider wallet (allow negative for simplicity — real system would reject)
        user.setWalletBalance(user.getWalletBalance() - amount);
        userRepository.save(user);

        // Credit driver wallet
        driver.setWalletBalance(driver.getWalletBalance() + amount);
        driverRepository.save(driver);

        // --- Persist payment record ---
        Payment payment = Payment.builder()
                .ride(ride)
                .user(user)
                .driver(driver)
                .amount(amount)
                .status(PaymentStatus.SUCCESS)
                .paymentMethod(request.getPaymentMethod() != null
                        ? request.getPaymentMethod() : "WALLET")
                .build();

        Payment saved = paymentRepository.save(payment);

        // --- Update ride status ---
        ride.setStatus(RideStatus.PAYMENT_COLLECTED);
        rideRepository.save(ride);

        log.info("Payment {} processed — ride={} amount={} driver credited",
                saved.getId(), ride.getId(), amount);

        return PaymentResponse.builder()
                .paymentId(saved.getId())
                .rideId(ride.getId())
                .amount(amount)
                .status(PaymentStatus.SUCCESS)
                .paymentMethod(saved.getPaymentMethod())
                .paidAt(saved.getPaidAt())
                .message(String.format("Payment of ₹%.2f processed successfully.", amount))
                .build();
    }

    /**
     * Retrieves payment details for a given ride.
     *
     * @param rideId the ride ID
     * @return PaymentResponse
     * @throws ResourceNotFoundException if no payment exists for the ride
     */
    public PaymentResponse getPaymentByRideId(Long rideId) {
        Payment payment = paymentRepository.findByRideId(rideId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No payment found for ride: " + rideId));

        return PaymentResponse.builder()
                .paymentId(payment.getId())
                .rideId(rideId)
                .amount(payment.getAmount())
                .status(payment.getStatus())
                .paymentMethod(payment.getPaymentMethod())
                .paidAt(payment.getPaidAt())
                .message("Payment details retrieved.")
                .build();
    }
}
