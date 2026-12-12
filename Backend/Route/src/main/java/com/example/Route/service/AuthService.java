
package com.example.Route.service;

import com.example.Route.Role;
import com.example.Route.dto.AuthResponse;
import com.example.Route.dto.LoginRequest;
import com.example.Route.dto.RegisterRequest;
import com.example.Route.entity.User;
import com.example.Route.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final WalletService walletService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            WalletService walletService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.walletService = walletService;
    }

    // Register a new Driver or Passenger
    @Transactional
    public AuthResponse register(RegisterRequest request) {

        // Prevent public ADMIN registration
        if (request.role() == null ||
                request.role() == Role.ADMIN) {

            throw new IllegalArgumentException(
                    "Only DRIVER and PASSENGER registration is allowed publicly"
            );
        }

        // Check duplicate email
        if (userRepository.existsByEmail(request.email())) {

            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        // Check duplicate phone number
        if (userRepository.existsByPhone(request.phone())) {

            throw new IllegalArgumentException(
                    "Phone number is already registered"
            );
        }

        // Create user
        User user = User.builder()
                .name(request.name())
                .email(request.email())
                .phone(request.phone())
                .password(passwordEncoder.encode(request.password()))
                .role(request.role())
                .ratingAverage(0.0)
                .verified(false)
                .build();

        // Save user first
        User savedUser = userRepository.save(user);

        // Automatically create an empty wallet
        walletService.createWallet(savedUser.getId());

        return new AuthResponse(
                "Registration successful",
                null,
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole().name()
        );
    }

    // Login existing user
    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid email or password"
                        )
                );

        // Verify password
        if (!passwordEncoder.matches(
                request.password(),
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid email or password"
            );
        }

        // Generate JWT token
        String token = jwtService.generateToken(user);

        return new AuthResponse(
                "Login successful",
                token,
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }
}
