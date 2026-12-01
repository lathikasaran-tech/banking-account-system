package com.banking.service;

import com.banking.dto.PasswordChangeRequest;
import com.banking.dto.ProfileUpdateRequest;
import com.banking.dto.RegisterRequest;
import com.banking.exception.BankingException;
import com.banking.model.User;
import com.banking.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;

/**
 * Handles customer registration, lookup, and profile management.
 */
@Service
public class UserService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registers a new customer with a BCrypt-hashed password and unique customer ID.
     */
    @Transactional
    public User registerCustomer(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BankingException("An account with this email address already exists.");
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BankingException("Password and confirmation password do not match.");
        }

        User user = new User();
        user.setCustomerId(generateUniqueCustomerId());
        user.setFullName(request.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setPhone(request.getPhone().trim());
        user.setAddress(request.getAddress().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("ROLE_USER");

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User getByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BankingException("Authenticated user not found."));
    }

    @Transactional
    public User updateProfile(User user, ProfileUpdateRequest request) {
        user.setFullName(request.getFullName().trim());
        user.setPhone(request.getPhone().trim());
        user.setAddress(request.getAddress().trim());
        return userRepository.save(user);
    }

    @Transactional
    public void changePassword(User user, PasswordChangeRequest request) {
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BankingException("Current password is incorrect.");
        }
        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new BankingException("New password and confirmation do not match.");
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new BankingException("New password must be different from your current password.");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    private String generateUniqueCustomerId() {
        String candidate;
        do {
            int suffix = 100000 + RANDOM.nextInt(900000);
            candidate = "CUST-" + suffix;
        } while (userRepository.existsByCustomerId(candidate));
        return candidate;
    }
}
