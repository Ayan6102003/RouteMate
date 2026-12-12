
package com.example.Route.service;

import com.example.Route.entity.User;
import com.example.Route.security.CustomUserDetails;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Objects;

@Service
public class JwtService {

    private final SecretKey secretKey;
    private final long expirationTime;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long expirationTime) {

        byte[] keyBytes = Decoders.BASE64.decode(secret);

        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
        this.expirationTime = expirationTime;
    }

    // Generate JWT token
    public String generateToken(User user) {

        Date currentDate = new Date();

        Date expirationDate =
                new Date(currentDate.getTime() + expirationTime);

        return Jwts.builder()
                .subject(user.getEmail())
                .claim("userId", user.getId())
                .claim("role", user.getRole().name())
                .issuedAt(currentDate)
                .expiration(expirationDate)
                .signWith(secretKey)
                .compact();
    }

    // Extract email
    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    // Extract user ID
    public Long extractUserId(String token) {
        return extractAllClaims(token).get("userId", Long.class);
    }

    // Extract role
    public String extractRole(String token) {
        return extractAllClaims(token).get("role", String.class);
    }

    // Extract all claims
    public Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Validate token against CustomUserDetails
    public boolean isTokenValid(
            String token,
            CustomUserDetails userDetails) {

        try {
            Claims claims = extractAllClaims(token);

            String email = claims.getSubject();
            Long userId = claims.get("userId", Long.class);
            String role = claims.get("role", String.class);

            return Objects.equals(email, userDetails.getUsername())
                    && Objects.equals(userId, userDetails.getUserId())
                    && Objects.equals(role, userDetails.getRole())
                    && claims.getExpiration() != null
                    && claims.getExpiration().after(new Date());

        } catch (Exception exception) {
            return false;
        }
    }

    // Validate token against User entity
    public boolean isTokenValid(String token, User user) {

        try {
            Claims claims = extractAllClaims(token);

            return Objects.equals(claims.getSubject(), user.getEmail())
                    && Objects.equals(
                    claims.get("userId", Long.class),
                    user.getId())
                    && Objects.equals(
                    claims.get("role", String.class),
                    user.getRole().name())
                    && claims.getExpiration() != null
                    && claims.getExpiration().after(new Date());

        } catch (Exception exception) {
            return false;
        }
    }
}
