package com.jumio.rideshare.service;

import com.jumio.rideshare.dto.UpdateProfileRequest;
import com.jumio.rideshare.dto.UserRegistrationRequest;
import com.jumio.rideshare.entity.User;
import com.jumio.rideshare.exception.ResourceNotFoundException;
import com.jumio.rideshare.exception.RideBusinessException;
import com.jumio.rideshare.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service for user (rider) registration and profile management.
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    /**
     * Registers a new rider.
     *
     * @param request registration details
     * @return persisted User entity
     * @throws RideBusinessException if the email is already registered
     */
    @Transactional
    public User registerUser(UserRegistrationRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RideBusinessException("Email already registered: " + request.getEmail());
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .paymentInfo(request.getPaymentInfo())
                .walletBalance(0.0)
                .build();

        return userRepository.save(user);
    }

    /**
     * Retrieves a user by ID.
     *
     * @param id user ID
     * @return User entity
     * @throws ResourceNotFoundException if not found
     */
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    /**
     * Returns all registered users.
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Updates mutable profile fields for a user.
     * Only non-null fields in the request are applied.
     *
     * @param id      user ID
     * @param request fields to update
     * @return updated User entity
     */
    @Transactional
    public User updateUser(Long id, UpdateProfileRequest request) {
        User user = getUserById(id);

        if (request.getName() != null)        user.setName(request.getName());
        if (request.getPhone() != null)       user.setPhone(request.getPhone());
        if (request.getPaymentInfo() != null) user.setPaymentInfo(request.getPaymentInfo());

        return userRepository.save(user);
    }
}
