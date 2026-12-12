
package com.example.Route.repository;

import com.example.Route.entity.Wallet;
import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {

    // Find wallet belonging to a particular user
    Optional<Wallet> findByUserId(Long userId);

    // Check whether a user already has a wallet
    boolean existsByUserId(Long userId);

    // Retrieve wallet with a database write lock
    // Useful when transferring money between wallets
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT w
            FROM Wallet w
            WHERE w.user.id = :userId
            """)
    Optional<Wallet> findByUserIdForUpdate(
            @Param("userId") Long userId
    );
}
