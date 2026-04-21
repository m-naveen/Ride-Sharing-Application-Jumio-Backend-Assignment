package com.jumio.rideshare.controller;

import com.jumio.rideshare.dto.ApiResponse;
import com.jumio.rideshare.dto.UpdateProfileRequest;
import com.jumio.rideshare.dto.UserRegistrationRequest;
import com.jumio.rideshare.entity.User;
import com.jumio.rideshare.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for rider (user) registration and profile management.
 *
 * Base path: /api/users
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * POST /api/users/register
     * Register a new rider account.
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<User>> registerUser(
            @Valid @RequestBody UserRegistrationRequest request) {
        User user = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully.", user));
    }

    /**
     * GET /api/users/{id}
     * Retrieve a rider profile by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<User>> getUser(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success("User retrieved.", user));
    }

    /**
     * GET /api/users
     * List all registered riders.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success("Users retrieved.", users));
    }

    /**
     * PUT /api/users/{id}
     * Update a rider's profile (name, phone, paymentInfo).
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<User>> updateUser(
            @PathVariable Long id,
            @RequestBody UpdateProfileRequest request) {
        User updated = userService.updateUser(id, request);
        return ResponseEntity.ok(ApiResponse.success("User profile updated.", updated));
    }
}
