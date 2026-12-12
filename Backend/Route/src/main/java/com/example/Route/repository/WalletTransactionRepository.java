
package com.example.Route.repository;

import com.example.Route.WalletTransactionType;
import com.example.Route.entity.WalletTransaction;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WalletTransactionRepository
        extends JpaRepository<WalletTransaction, Long> {

    // Get all transactions of a particular wallet
    List<WalletTransaction> findByWalletIdOrderByCreatedAtDesc(
            Long walletId
    );

    // Get transactions associated with a booking
    List<WalletTransaction> findByBookingIdOrderByCreatedAtDesc(
            Long bookingId
    );

    // Get transactions of a particular type for a wallet
    List<WalletTransaction> findByWalletIdAndTypeOrderByCreatedAtDesc(
            Long walletId,
            WalletTransactionType type
    );

    // Check whether a transaction reference already exists
    boolean existsByReferenceId(String referenceId);
}
