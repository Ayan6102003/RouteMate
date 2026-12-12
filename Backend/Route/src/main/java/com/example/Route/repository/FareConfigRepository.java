
package com.example.Route.repository;

import com.example.Route.entity.FareConfig;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FareConfigRepository
        extends JpaRepository<FareConfig, Long> {

    // Retrieve the most recently configured fare rate
    Optional<FareConfig> findFirstByOrderByUpdatedAtDesc();
}
