
package com.example.Route.entity;

import com.example.Route.WalletTransactionType;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "wallet_transactions",
        indexes = {
                @Index(
                        name = "idx_wallet_transaction_created",
                        columnList = "wallet_id, created_at"
                ),
                @Index(
                        name = "idx_wallet_transaction_booking",
                        columnList = "booking_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WalletTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Associated wallet
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "wallet_id", nullable = false)
    @ToString.Exclude
    private Wallet wallet;

    // Transaction category
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WalletTransactionType type;

    // Transaction amount
    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 10, fraction = 2)
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    // Available balance before transaction
    @NotNull
    @Digits(integer = 10, fraction = 2)
    @Column(
            name = "balance_before",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal balanceBefore;

    // Available balance after transaction
    @NotNull
    @Digits(integer = 10, fraction = 2)
    @Column(
            name = "balance_after",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal balanceAfter;

    // Held balance before transaction
    @NotNull
    @Digits(integer = 10, fraction = 2)
    @Column(
            name = "held_balance_before",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal heldBalanceBefore;

    // Held balance after transaction
    @NotNull
    @Digits(integer = 10, fraction = 2)
    @Column(
            name = "held_balance_after",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal heldBalanceAfter;

    // Related booking, if applicable
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    @ToString.Exclude
    private Booking booking;

    // External payment reference, if applicable
    @Size(max = 255)
    @Column(name = "reference_id", unique = true, length = 255)
    private String referenceId;

    // Transaction description
    @Size(max = 500)
    @Column(length = 500)
    private String description;

    // Transaction timestamp
    @Builder.Default
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @PrePersist
    protected void onCreate() {

        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
