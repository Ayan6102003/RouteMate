
package com.example.Route.dto;

public record AuthResponse(

        String message,
        String token,
        Long userId,
        String name,
        String email,
        String role

) {}
